package com.apps_lib.multiroom.setup.presets;

import android.content.Context;
import android.support.annotation.NonNull;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.URLUtil;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.apps_lib.multiroom.R;
import com.apps_lib.multiroom.presets.PresetItemModel;
import com.apps_lib.multiroom.presets.PresetSubType;
import com.bumptech.glide.Glide;
import java.util.List;

public class PresetsListAdapter extends ArrayAdapter<PresetItemModel> {
    private int mLayoutId;

    public PresetsListAdapter(Context context, int resource, List<PresetItemModel> list) {
        super(context, resource, list);
        this.mLayoutId = resource;
    }

    @NonNull
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        boolean isEmpty;
        int i;
        int i2 = 0;
        View v = convertView;
        Context context = getContext();
        if (v == null) {
            v = ((LayoutInflater) context.getSystemService("layout_inflater")).inflate(this.mLayoutId, (ViewGroup) null);
        }
        PresetItemModel presetItemModel = (PresetItemModel) getItem(position);
        if (presetItemModel != null) {
            if (!TextUtils.isEmpty(presetItemModel.presetName.get()) || presetItemModel.presetType != null) {
                isEmpty = false;
            } else {
                isEmpty = true;
            }
            ImageView presetImageView = (ImageView) v.findViewById(R.id.presetImageView);
            if (isEmpty) {
                i = 4;
            } else {
                i = 0;
            }
            presetImageView.setVisibility(i);
            if (URLUtil.isValidUrl(presetItemModel.artworkUrl.get())) {
                Glide.with(context).load(presetItemModel.artworkUrl.get()).into(presetImageView);
            }
            ((TextView) v.findViewById(R.id.indexOfPresetTextView)).setText(String.valueOf(presetItemModel.getFriendlyPresetIndex()));
            ((TextView) v.findViewById(R.id.presetNameTextView)).setText(isEmpty ? context.getString(R.string.empty_preset) : presetItemModel.presetName.get());
            TextView presetTypeTextView = (TextView) v.findViewById(R.id.presetTypeTextView);
            if (isEmpty) {
                i2 = 8;
            }
            presetTypeTextView.setVisibility(i2);
            if (!isEmpty) {
                presetTypeTextView.setText(PresetSubType.getFriendlyNameFromSubType(presetItemModel.presetSubType.get(), context));
            }
        }
        return v;
    }
}
