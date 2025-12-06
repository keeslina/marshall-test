package com.apps_lib.multiroom.presets;

public interface IPresetTypeManager {
    void retrieveArtworkUrlAsync(PresetItemModel presetItemModel, IPresetArtworkUrlListener iPresetArtworkUrlListener);
}
