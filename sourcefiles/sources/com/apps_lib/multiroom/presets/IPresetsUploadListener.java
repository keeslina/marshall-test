package com.apps_lib.multiroom.presets;

import java.util.List;

public interface IPresetsUploadListener {
    void onComplete(List<PresetItemModel> list, boolean z);

    void onUploadingPreset(PresetItemModel presetItemModel, int i);
}
