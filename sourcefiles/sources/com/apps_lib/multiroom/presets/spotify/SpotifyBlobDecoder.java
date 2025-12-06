package com.apps_lib.multiroom.presets.spotify;

import android.text.TextUtils;
import android.util.Base64;
import com.apps_lib.multiroom.presets.IBlobDecoder;
import com.apps_lib.multiroom.presets.PresetItemModel;
import com.apps_lib.multiroom.presets.PresetSubType;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;

public class SpotifyBlobDecoder implements IBlobDecoder {
    public void decodeBlob(PresetItemModel presetItemModel) {
        String encodedBlob = presetItemModel.blob;
        if (encodedBlob == null) {
            FsLogger.log("Spotify blob is null ", LogLevel.Error);
            return;
        }
        try {
            byte[] decodedBytes = Base64.decode(encodedBlob, 0);
            if (decodedBytes.length < 2) {
                FsLogger.log("Spotify blob is corrupted. " + encodedBlob, LogLevel.Error);
                return;
            }
            String rawString = null;
            try {
                rawString = new String(decodedBytes, 2, decodedBytes[1]);
            } catch (Exception e) {
                FsLogger.log("Something went wrong on decoding spotify blob", LogLevel.Error);
                ThrowableExtension.printStackTrace(e);
            }
            if (!TextUtils.isEmpty(rawString)) {
                String[] splitString = rawString.split(":");
                FsLogger.log(rawString, LogLevel.Info);
                presetItemModel.userId = getUserIdFromSplitBlob(splitString);
                presetItemModel.presetSubType.set(getSubType(splitString));
                if (presetItemModel.presetSubType.get() != null) {
                    presetItemModel.presetId = getSplitValueString(splitString, PresetSubType.stringFromPresetSubType(presetItemModel.presetSubType.get()));
                }
                if (presetItemModel.presetSubType.get() != null && presetItemModel.presetSubType.get() == PresetSubType.SpotifyArtist) {
                    presetItemModel.artistId = getArtistIdFromSplitBob(splitString);
                }
            }
        } catch (IllegalArgumentException e2) {
            FsLogger.log("Spotify blob not valid: " + presetItemModel.blob, LogLevel.Error);
        }
    }

    private PresetSubType getSubType(String[] splitBlob) {
        if (arrayContainsString(splitBlob, PresetSubType.SPOTIFY_PLAYLIST_SUBTYPE)) {
            return PresetSubType.presetSubTypeFromString(PresetSubType.SPOTIFY_PLAYLIST_SUBTYPE);
        }
        if (arrayContainsString(splitBlob, PresetSubType.SPOTIFY_ALBUM_SUBTYPE)) {
            return PresetSubType.presetSubTypeFromString(PresetSubType.SPOTIFY_ALBUM_SUBTYPE);
        }
        if (arrayContainsString(splitBlob, PresetSubType.SPOTIFY_ARTIST_SUBTYPE)) {
            return PresetSubType.presetSubTypeFromString(PresetSubType.SPOTIFY_ARTIST_SUBTYPE);
        }
        return null;
    }

    private String getUserIdFromSplitBlob(String[] splitBlob) {
        return getSplitValueString(splitBlob, "user");
    }

    private String getArtistIdFromSplitBob(String[] splitBlob) {
        return getSplitValueString(splitBlob, PresetSubType.SPOTIFY_ARTIST_SUBTYPE);
    }

    private String getSplitValueString(String[] splitBlob, String part) {
        for (int i = 0; i < splitBlob.length; i++) {
            if (splitBlob[i].contentEquals(part)) {
                return splitBlob[i + 1];
            }
        }
        return "";
    }

    private boolean arrayContainsString(String[] splitBlob, String part) {
        for (String contentEquals : splitBlob) {
            if (contentEquals.contentEquals(part)) {
                return true;
            }
        }
        return false;
    }
}
