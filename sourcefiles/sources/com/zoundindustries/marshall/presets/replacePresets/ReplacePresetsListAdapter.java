package com.zoundindustries.marshall.presets.replacePresets;

import android.content.Context;
import android.databinding.Observable;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.content.ContextCompat;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.URLUtil;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.apps_lib.multiroom.nowPlaying.NowPlayingManager;
import com.apps_lib.multiroom.presets.PresetItemModel;
import com.apps_lib.multiroom.presets.PresetSubType;
import com.apps_lib.multiroom.presets.PresetTypeNames;
import com.apps_lib.multiroom.presets.spotify.SpotifyManager;
import com.apps_lib.multiroom.util.ZoundUtil;
import com.bumptech.glide.Glide;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import com.zoundindustries.marshall.R;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class ReplacePresetsListAdapter extends ArrayAdapter<PresetItemModel> {
    private int mLayoutId;
    private Map<PresetItemModel, Observable.OnPropertyChangedCallback> mObservableCallbackMap = new HashMap();
    private int positionOfReplacedPreset = -1;

    ReplacePresetsListAdapter(Context context, int resource, List<PresetItemModel> list) {
        super(context, resource, list);
        this.mLayoutId = resource;
    }

    /* access modifiers changed from: package-private */
    public void presetWasReplacedAt(int position) {
        this.positionOfReplacedPreset = position;
    }

    @NonNull
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        int i = 0;
        View v = convertView;
        if (v == null) {
            v = ((LayoutInflater) getContext().getSystemService("layout_inflater")).inflate(this.mLayoutId, (ViewGroup) null);
        }
        PresetItemModel presetItemModel = (PresetItemModel) getItem(position);
        if (presetItemModel != null) {
            boolean isEmpty = TextUtils.isEmpty(presetItemModel.presetName.get()) && TextUtils.isEmpty(presetItemModel.presetType.get());
            ImageView presetImageView = (ImageView) v.findViewById(R.id.presetImageView);
            if (isEmpty || TextUtils.isEmpty(presetItemModel.artworkUrl.get())) {
                presetImageView.setImageResource(R.drawable.artwork_placeholder_black_empty);
            } else {
                trySettingArtwork(presetItemModel.artworkUrl.get(), presetImageView, true, position);
            }
            addOnPropertyChangeOnCallback(presetItemModel, presetImageView);
            TextView presetIndexTextView = (TextView) v.findViewById(R.id.indexOfPresetTextView);
            presetIndexTextView.setText(String.valueOf(presetItemModel.getFriendlyPresetIndex()));
            presetIndexTextView.setAlpha(this.positionOfReplacedPreset == presetItemModel.presetIndex ? 1.0f : 0.2f);
            ((TextView) v.findViewById(R.id.presetNameTextView)).setText(isEmpty ? getContext().getString(R.string.empty_preset) : presetItemModel.presetName.get());
            TextView presetTypeTextView = (TextView) v.findViewById(R.id.presetTypeTextView);
            if (isEmpty) {
                i = 8;
            }
            presetTypeTextView.setVisibility(i);
            if (!isEmpty) {
                presetTypeTextView.setText(PresetSubType.getFriendlyNameFromSubType(presetItemModel.presetSubType.get(), getContext()));
            }
        }
        return v;
    }

    /* access modifiers changed from: private */
    public void trySettingArtwork(String artworkUrl, ImageView presetImageView, boolean firstLoad, int presetIndex) {
        boolean canLoadArtwork = false;
        PresetItemModel presetItemModel = (PresetItemModel) getItem(presetIndex);
        if (!firstLoad) {
            NodeSysCapsValidModes.Mode currentMode = NowPlayingManager.getInstance().getNowPlayingDataModel().currentMode.get();
            canLoadArtwork = currentMode == NodeSysCapsValidModes.Mode.IR || (currentMode == NodeSysCapsValidModes.Mode.Spotify && SpotifyManager.getInstance().getSpotifyAuthenticator().isSpotifyLinked());
        } else if (presetItemModel != null) {
            canLoadArtwork = presetItemModel.presetType.get().equals(PresetTypeNames.IR) || (presetItemModel.presetType.get().equals(PresetTypeNames.Spotify) && SpotifyManager.getInstance().getSpotifyAuthenticator().isSpotifyLinked());
        }
        if (!canLoadArtwork) {
            presetImageView.setImageDrawable(ContextCompat.getDrawable(getContext(), R.drawable.artwork_placeholder_black_empty));
            if (presetItemModel.presetType.get().equals(PresetTypeNames.Spotify) && !SpotifyManager.getInstance().getSpotifyAuthenticator().isSpotifyLinked()) {
                presetItemModel.artworkUrl.set("");
            }
        } else if (URLUtil.isValidUrl(artworkUrl) && !ZoundUtil.isDestroyed(presetImageView.getContext())) {
            try {
                Glide.with(presetImageView.getContext()).load(artworkUrl).into(presetImageView);
            } catch (IllegalArgumentException e) {
                ThrowableExtension.printStackTrace(e);
            }
        }
    }

    private void addOnPropertyChangeOnCallback(final PresetItemModel presetItemModel, final ImageView presetImageView) {
        Observable.OnPropertyChangedCallback callback = new Observable.OnPropertyChangedCallback() {
            public void onPropertyChanged(Observable observable, int i) {
                NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                    public void run() {
                        ReplacePresetsListAdapter.this.trySettingArtwork(presetItemModel.artworkUrl.get(), presetImageView, false, presetItemModel.presetIndex);
                        ReplacePresetsListAdapter.this.notifyDataSetChanged();
                    }
                }, true);
            }
        };
        Observable.OnPropertyChangedCallback oldCallback = this.mObservableCallbackMap.get(presetItemModel);
        if (oldCallback != null) {
            this.mObservableCallbackMap.remove(presetItemModel);
            presetItemModel.artworkUrl.removeOnPropertyChangedCallback(oldCallback);
        }
        presetItemModel.artworkUrl.addOnPropertyChangedCallback(callback);
        this.mObservableCallbackMap.put(presetItemModel, callback);
    }

    public void onDestroy() {
        for (PresetItemModel presetItemModel : new ArrayList<>(this.mObservableCallbackMap.keySet())) {
            presetItemModel.artworkUrl.removeOnPropertyChangedCallback(this.mObservableCallbackMap.get(presetItemModel));
            this.mObservableCallbackMap.remove(presetItemModel);
        }
        this.mObservableCallbackMap.clear();
    }
}
