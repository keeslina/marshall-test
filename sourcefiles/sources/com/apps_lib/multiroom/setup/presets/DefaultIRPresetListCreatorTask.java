package com.apps_lib.multiroom.setup.presets;

import android.app.Activity;
import android.os.AsyncTask;
import com.apps_lib.multiroom.presets.BlobEncoderFactory;
import com.apps_lib.multiroom.presets.IBlobEncoder;
import com.apps_lib.multiroom.presets.PresetItemModel;
import com.apps_lib.multiroom.presets.PresetSubType;
import com.apps_lib.multiroom.presets.PresetTypeNames;
import com.apps_lib.multiroom.util.LocationDecoder;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class DefaultIRPresetListCreatorTask extends AsyncTask<Void, Void, List<PresetItemModel>> {
    private static final String DEFAULT_COUNTRY = "default";
    private static int DEFAULT_PRESETS_RAW_FILE_ID = -1;
    private static final String GROUP_OF_COUNTRIES = "countries";
    private static String PRESETS_SERVER_URL = "";
    private static final String STATION_ARTWORK_URL = "artworkUrl";
    private static final String STATION_ID = "stationId";
    private static final String STATION_NAME = "stationName";
    private Activity mActivity;
    private boolean mGetFileFromURL;
    /* access modifiers changed from: private */
    public IPresetListReadyCallback mReadyCallback;

    public interface IPresetListReadyCallback {
        void onIRPresetListReady(List<PresetItemModel> list);

        void onIRPresetReady(PresetItemModel presetItemModel);
    }

    public static void init(String serverURL, int rawFileID) {
        PRESETS_SERVER_URL = serverURL;
        DEFAULT_PRESETS_RAW_FILE_ID = rawFileID;
    }

    public DefaultIRPresetListCreatorTask(Activity activity, IPresetListReadyCallback readyCallback, boolean getFileFromURL) {
        this.mActivity = activity;
        this.mReadyCallback = readyCallback;
        this.mGetFileFromURL = getFileFromURL;
    }

    /* access modifiers changed from: protected */
    public List<PresetItemModel> doInBackground(Void... params) {
        JSONObject jsonCountryDefaults = null;
        String iso2Country = LocationDecoder.getCountryCodeSync();
        if (this.mGetFileFromURL) {
            jsonCountryDefaults = readURL(PRESETS_SERVER_URL);
        }
        if (jsonCountryDefaults == null) {
            jsonCountryDefaults = getDefaultsFromLocalJsonFile();
        }
        return getDefaultPresetListForCountry(jsonCountryDefaults, iso2Country);
    }

    /* access modifiers changed from: protected */
    public void onPostExecute(List<PresetItemModel> list) {
        this.mReadyCallback.onIRPresetListReady(list);
    }

    private List<PresetItemModel> getDefaultPresetListForCountry(JSONObject jsonObject, String iso2Country) {
        List<PresetItemModel> presetItemModelList = null;
        JSONArray jsonPresetList = null;
        try {
            jsonPresetList = jsonObject.getJSONObject(GROUP_OF_COUNTRIES).getJSONArray(iso2Country);
        } catch (JSONException e) {
            try {
                jsonPresetList = jsonObject.getJSONArray(DEFAULT_COUNTRY);
            } catch (JSONException e1) {
                ThrowableExtension.printStackTrace(e1);
            }
        }
        if (jsonPresetList == null) {
            return null;
        }
        try {
            List<PresetItemModel> presetItemModelList2 = new ArrayList<>();
            try {
                IBlobEncoder blobEncoder = BlobEncoderFactory.getNewBlobEncoder(PresetTypeNames.IR);
                for (int i = 0; i < jsonPresetList.length(); i++) {
                    JSONObject jsonPresetStation = jsonPresetList.getJSONObject(i);
                    PresetItemModel presetItemModel = new PresetItemModel(jsonPresetStation.getString(STATION_NAME), PresetTypeNames.IR, blobEncoder.encodeToString(jsonPresetStation.getString(STATION_ID)), jsonPresetStation.getString(STATION_ARTWORK_URL), PresetSubType.InternetRadio, i);
                    presetItemModelList2.add(presetItemModel);
                    notifyNewStation(presetItemModel);
                }
                return presetItemModelList2;
            } catch (JSONException e2) {
                e = e2;
                presetItemModelList = presetItemModelList2;
                ThrowableExtension.printStackTrace(e);
                return presetItemModelList;
            }
        } catch (JSONException e3) {
            e = e3;
            ThrowableExtension.printStackTrace(e);
            return presetItemModelList;
        }
    }

    /* JADX WARNING: type inference failed for: r11v3, types: [java.net.URLConnection] */
    /* JADX WARNING: Multi-variable type inference failed */
    /* JADX WARNING: Removed duplicated region for block: B:13:0x0039 A[SYNTHETIC, Splitter:B:13:0x0039] */
    /* JADX WARNING: Removed duplicated region for block: B:16:0x003e A[Catch:{ Exception -> 0x005e }] */
    /* JADX WARNING: Removed duplicated region for block: B:32:0x0066 A[SYNTHETIC, Splitter:B:32:0x0066] */
    /* JADX WARNING: Removed duplicated region for block: B:35:0x006b A[Catch:{ Exception -> 0x006f }] */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    private org.json.JSONObject readURL(java.lang.String r13) {
        /*
            r12 = this;
            java.lang.StringBuilder r8 = new java.lang.StringBuilder
            r8.<init>()
            r10 = 0
            r2 = 0
            r4 = 0
            java.net.URL r9 = new java.net.URL     // Catch:{ Exception -> 0x007c }
            r9.<init>(r13)     // Catch:{ Exception -> 0x007c }
            java.net.URLConnection r11 = r9.openConnection()     // Catch:{ Exception -> 0x007c }
            r0 = r11
            java.net.HttpURLConnection r0 = (java.net.HttpURLConnection) r0     // Catch:{ Exception -> 0x007c }
            r10 = r0
            java.io.BufferedInputStream r3 = new java.io.BufferedInputStream     // Catch:{ Exception -> 0x007c }
            java.io.InputStream r11 = r10.getInputStream()     // Catch:{ Exception -> 0x007c }
            r3.<init>(r11)     // Catch:{ Exception -> 0x007c }
            java.io.BufferedReader r7 = new java.io.BufferedReader     // Catch:{ Exception -> 0x0032, all -> 0x0079 }
            java.io.InputStreamReader r11 = new java.io.InputStreamReader     // Catch:{ Exception -> 0x0032, all -> 0x0079 }
            r11.<init>(r3)     // Catch:{ Exception -> 0x0032, all -> 0x0079 }
            r7.<init>(r11)     // Catch:{ Exception -> 0x0032, all -> 0x0079 }
        L_0x0028:
            java.lang.String r6 = r7.readLine()     // Catch:{ Exception -> 0x0032, all -> 0x0079 }
            if (r6 == 0) goto L_0x004c
            r8.append(r6)     // Catch:{ Exception -> 0x0032, all -> 0x0079 }
            goto L_0x0028
        L_0x0032:
            r1 = move-exception
            r2 = r3
        L_0x0034:
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r1)     // Catch:{ all -> 0x0063 }
            if (r2 == 0) goto L_0x003c
            r2.close()     // Catch:{ Exception -> 0x005e }
        L_0x003c:
            if (r10 == 0) goto L_0x0041
            r10.disconnect()     // Catch:{ Exception -> 0x005e }
        L_0x0041:
            org.json.JSONObject r5 = new org.json.JSONObject     // Catch:{ JSONException -> 0x0074 }
            java.lang.String r11 = r8.toString()     // Catch:{ JSONException -> 0x0074 }
            r5.<init>(r11)     // Catch:{ JSONException -> 0x0074 }
            r4 = r5
        L_0x004b:
            return r4
        L_0x004c:
            if (r3 == 0) goto L_0x0051
            r3.close()     // Catch:{ Exception -> 0x0058 }
        L_0x0051:
            if (r10 == 0) goto L_0x0056
            r10.disconnect()     // Catch:{ Exception -> 0x0058 }
        L_0x0056:
            r2 = r3
            goto L_0x0041
        L_0x0058:
            r1 = move-exception
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r1)
            r2 = r3
            goto L_0x0041
        L_0x005e:
            r1 = move-exception
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r1)
            goto L_0x0041
        L_0x0063:
            r11 = move-exception
        L_0x0064:
            if (r2 == 0) goto L_0x0069
            r2.close()     // Catch:{ Exception -> 0x006f }
        L_0x0069:
            if (r10 == 0) goto L_0x006e
            r10.disconnect()     // Catch:{ Exception -> 0x006f }
        L_0x006e:
            throw r11
        L_0x006f:
            r1 = move-exception
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r1)
            goto L_0x006e
        L_0x0074:
            r1 = move-exception
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r1)
            goto L_0x004b
        L_0x0079:
            r11 = move-exception
            r2 = r3
            goto L_0x0064
        L_0x007c:
            r1 = move-exception
            goto L_0x0034
        */
        throw new UnsupportedOperationException("Method not decompiled: com.apps_lib.multiroom.setup.presets.DefaultIRPresetListCreatorTask.readURL(java.lang.String):org.json.JSONObject");
    }

    private void notifyNewStation(final PresetItemModel presetItemModel) {
        this.mActivity.runOnUiThread(new Runnable() {
            public void run() {
                DefaultIRPresetListCreatorTask.this.mReadyCallback.onIRPresetReady(presetItemModel);
            }
        });
    }

    private JSONObject getDefaultsFromLocalJsonFile() {
        InputStream inputStream = null;
        try {
            inputStream = this.mActivity.getResources().openRawResource(DEFAULT_PRESETS_RAW_FILE_ID);
            byte[] bytes = new byte[1000];
            StringBuilder stringBuilder = new StringBuilder();
            while (true) {
                int count = inputStream.read(bytes, 0, 1000);
                if (count <= 0) {
                    break;
                }
                stringBuilder.append(new String(bytes, 0, count));
            }
            JSONObject jsonObject = new JSONObject(stringBuilder.toString());
            if (inputStream == null) {
                return jsonObject;
            }
            try {
                inputStream.close();
                return jsonObject;
            } catch (IOException e) {
                ThrowableExtension.printStackTrace(e);
                return jsonObject;
            }
        } catch (Exception e2) {
            ThrowableExtension.printStackTrace(e2);
            if (inputStream == null) {
                return null;
            }
            try {
                inputStream.close();
                return null;
            } catch (IOException e3) {
                ThrowableExtension.printStackTrace(e3);
                return null;
            }
        } catch (Throwable th) {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e4) {
                    ThrowableExtension.printStackTrace(e4);
                }
            }
            throw th;
        }
    }
}
