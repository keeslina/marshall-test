package com.apps_lib.multiroom.presets;

import com.apps_lib.multiroom.presets.spotify.SpotifyBlobDecoder;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;

public class BlobDecoderFactory {
    public static IBlobDecoder getBlobDecoder(String presetType) {
        if (presetType.contentEquals(PresetTypeNames.Spotify)) {
            return new SpotifyBlobDecoder();
        }
        FsLogger.log("No blob decoder found for " + presetType, LogLevel.Warning);
        return null;
    }
}
