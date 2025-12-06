package com.apps_lib.multiroom.presets;

import android.databinding.ObservableBoolean;
import android.databinding.ObservableField;
import android.text.TextUtils;

public class PresetItemModel {
    public String artistId;
    public ObservableField<String> artworkUrl = new ObservableField<>("");
    public String blob = "";
    public boolean isCurrentPresetReplaced = false;
    public ObservableBoolean isLoading = new ObservableBoolean(false);
    public String playlistUrl = "";
    public String presetId;
    public int presetIndex;
    public ObservableField<String> presetName = new ObservableField<>("");
    public ObservableField<PresetSubType> presetSubType = new ObservableField<>();
    public ObservableField<String> presetType = new ObservableField<>("");
    public String userId;

    public PresetItemModel() {
    }

    public PresetItemModel(String name, String type, String blob2, String artworkUrl2, PresetSubType subType, int presetIndex2) {
        this.presetName.set(name);
        this.presetType.set(type);
        this.artworkUrl.set(artworkUrl2);
        this.blob = blob2;
        this.presetSubType.set(subType);
        this.presetIndex = presetIndex2;
    }

    public int getFriendlyPresetIndex() {
        return this.presetIndex + 1;
    }

    public String getKeyForUrl() {
        if (!TextUtils.isEmpty(this.presetId)) {
            return this.presetId;
        }
        return this.blob;
    }
}
