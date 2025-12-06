package com.apps_lib.multiroom.presets;

import com.apps_lib.multiroom.presets.ir.BlobEncoder;

public class BlobEncoderFactory {
    public static IBlobEncoder getNewBlobEncoder(String presetType) {
        if (presetType.contentEquals(PresetTypeNames.IR)) {
            return new BlobEncoder();
        }
        return null;
    }
}
