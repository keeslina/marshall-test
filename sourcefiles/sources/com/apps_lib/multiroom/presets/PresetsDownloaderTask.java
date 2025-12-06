package com.apps_lib.multiroom.presets;

import android.os.AsyncTask;
import android.text.TextUtils;
import com.apps_lib.multiroom.presets.spotify.SpotifyManager;
import com.frontier_silicon.NetRemoteLib.Node.BaseNavPresets;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavPresets;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.RadioNavigationUtil;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.frontier_silicon.components.common.nodeCommunication.IListNodeListener;
import java.util.List;

public class PresetsDownloaderTask extends AsyncTask<Void, Void, Boolean> {
    private IPresetsUpdateListener mListener;
    /* access modifiers changed from: private */
    public List<PresetItemModel> mPresetItemModels;
    private Radio mRadio;

    public PresetsDownloaderTask(List<PresetItemModel> presetItemModelList, Radio radio, IPresetsUpdateListener listener) {
        this.mPresetItemModels = presetItemModelList;
        this.mRadio = radio;
        this.mListener = listener;
    }

    public synchronized void setListener(IPresetsUpdateListener listener) {
        this.mListener = listener;
    }

    public Radio getRadio() {
        return this.mRadio;
    }

    /* access modifiers changed from: protected */
    public Boolean doInBackground(Void... params) {
        for (int i = 0; i < 7; i++) {
            this.mPresetItemModels.get(i).isLoading.set(true);
        }
        RadioNavigationUtil.resetNavigationToRootIfNeeded(this.mRadio);
        RadioNodeUtil.getListNodeItems(this.mRadio, NodeNavPresets.class, -1, 7, true, new IListNodeListener() {
            public void onListNodeResult(List resultList, boolean isListComplete) {
                int count;
                if (resultList != null) {
                    count = resultList.size();
                } else {
                    count = 0;
                }
                int i = 0;
                while (i < 7) {
                    PresetItemModel presetItemModel = (PresetItemModel) PresetsDownloaderTask.this.mPresetItemModels.get(i);
                    presetItemModel.isLoading.set(false);
                    if (i < count) {
                        BaseNavPresets.ListItem listItem = (BaseNavPresets.ListItem) resultList.get(i);
                        presetItemModel.presetName.set(listItem.getName());
                        presetItemModel.presetType.set(listItem.getType());
                        presetItemModel.blob = listItem.getBlob();
                        presetItemModel.playlistUrl = listItem.getPlaylistUrl();
                        presetItemModel.presetIndex = listItem.getKey().intValue();
                        if (TextUtils.isEmpty(presetItemModel.presetType.get())) {
                            presetItemModel.artworkUrl.set(listItem.getArtworkUrl());
                        } else if (presetItemModel.presetType.get().contentEquals(PresetTypeNames.IR)) {
                            presetItemModel.presetSubType.set(PresetSubType.InternetRadio);
                            presetItemModel.artworkUrl.set(listItem.getArtworkUrl());
                        } else if (presetItemModel.presetType.get().contentEquals(PresetTypeNames.Spotify)) {
                            PresetsDownloaderTask.this.decodeBlob(presetItemModel);
                            if (presetItemModel.presetSubType.get() == PresetSubType.SpotifyPlaylist || presetItemModel.presetSubType.get() == PresetSubType.SpotifyArtist) {
                                SpotifyManager.getInstance().retrieveArtworkUrlAsync(presetItemModel, (IPresetArtworkUrlListener) null);
                            } else {
                                presetItemModel.artworkUrl.set(listItem.getArtworkUrl());
                            }
                        }
                        i++;
                    } else {
                        return;
                    }
                }
            }
        });
        return true;
    }

    /* access modifiers changed from: protected */
    public void onPostExecute(Boolean result) {
        synchronized (this) {
            if (this.mListener != null) {
                this.mListener.onComplete(result.booleanValue());
            }
        }
        dispose();
        super.onPostExecute(result);
    }

    /* access modifiers changed from: private */
    public void decodeBlob(PresetItemModel presetItemModel) {
        IBlobDecoder blobDecoder = BlobDecoderFactory.getBlobDecoder(presetItemModel.presetType.get());
        if (blobDecoder != null) {
            blobDecoder.decodeBlob(presetItemModel);
        }
    }

    private void dispose() {
        this.mListener = null;
        this.mRadio = null;
        this.mPresetItemModels = null;
    }
}
