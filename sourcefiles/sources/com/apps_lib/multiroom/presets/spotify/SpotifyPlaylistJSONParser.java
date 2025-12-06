package com.apps_lib.multiroom.presets.spotify;

import android.text.TextUtils;
import com.apps_lib.multiroom.presets.BlobDecoderFactory;
import com.apps_lib.multiroom.presets.IBlobDecoder;
import com.apps_lib.multiroom.presets.PresetItemModel;
import com.apps_lib.multiroom.presets.PresetSubType;
import com.apps_lib.multiroom.presets.PresetTypeNames;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class SpotifyPlaylistJSONParser {
    public static List<PresetItemModel> getPlaylists(String jsonContent) {
        List<PresetItemModel> playlists = new ArrayList<>();
        if (!TextUtils.isEmpty(jsonContent)) {
            try {
                JSONArray playlistsJSONArray = new JSONObject(jsonContent).getJSONArray("presets");
                int i = 0;
                while (i < playlistsJSONArray.length() && i != 7) {
                    JSONObject playlistInfo = playlistsJSONArray.getJSONObject(i);
                    PresetItemModel presetItemModel = new PresetItemModel();
                    presetItemModel.presetName.set(playlistInfo.getString("name"));
                    presetItemModel.blob = playlistInfo.getString("blob");
                    FsLogger.log("Downloaded blob: " + presetItemModel.blob, LogLevel.Info);
                    presetItemModel.presetType.set(PresetTypeNames.Spotify);
                    presetItemModel.presetIndex = i;
                    presetItemModel.presetSubType.set(PresetSubType.presetSubTypeFromString(playlistInfo.getString("type")));
                    presetItemModel.artworkUrl.set(getImageUrlFromJsonArray(playlistInfo.getJSONArray("images")));
                    IBlobDecoder blobDecoder = BlobDecoderFactory.getBlobDecoder(presetItemModel.presetType.get());
                    if (blobDecoder != null) {
                        blobDecoder.decodeBlob(presetItemModel);
                    }
                    playlists.add(presetItemModel);
                    i++;
                }
            } catch (JSONException e) {
                ThrowableExtension.printStackTrace(e);
            }
        }
        return playlists;
    }

    public static String getImageUrlFromPlaylistObject(String jsonContent) {
        try {
            return getImageUrlFromJsonArray(new JSONObject(jsonContent).getJSONArray("images"));
        } catch (JSONException e) {
            ThrowableExtension.printStackTrace(e);
            return "";
        }
    }

    private static String getImageUrlFromJsonArray(JSONArray imagesJsonArray) {
        if (imagesJsonArray.length() > 0) {
            try {
                return imagesJsonArray.getJSONObject(0).getString("url");
            } catch (JSONException e) {
                ThrowableExtension.printStackTrace(e);
            }
        }
        return "";
    }
}
