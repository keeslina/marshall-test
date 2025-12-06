package com.frontier_silicon.NetRemoteLib.Discovery.deviceSerializer;

import android.content.Context;
import android.text.TextUtils;
import android.util.Base64;
import com.frontier_silicon.NetRemoteLib.Discovery.DeviceRecord;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.NetRemoteLib.Radio.RadioHttp;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.io.File;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class DeviceDetailsSerializer {
    private static final int FILE_READ_BUFF_SIZE = 1024;
    private static final String JSON_FILE_SUFFIX = ".json";
    private static final String KEY_ALL_DEVICES = "ALL_DEVICES";
    private static final String KEY_RADIO_BASE_API = "RADIO_BASE_API";
    private static final String KEY_RADIO_DDXML_URL = "RADIO_DDXML_URL";
    private static final String KEY_RADIO_FIRMWARE_VERSION = "RADIO_FIRMWARE_VERSION";
    private static final String KEY_RADIO_FRIENDLY_NAME = "RADIO_FRIENDLY_NAME";
    private static final String KEY_RADIO_HAS_AVS = "RADIO_HAS_AVS";
    private static final String KEY_RADIO_HAS_GOOGLE_CAST = "RADIO_HAS_GOOGLE_CAST";
    private static final String KEY_RADIO_ICON_URL = "RADIO_ICON_URL";
    private static final String KEY_RADIO_IS_MR = "RADIO_IS_MR";
    private static final String KEY_RADIO_IS_SG = "RADIO_IS_SG";
    private static final String KEY_RADIO_IS_STEREO_CAPABLE = "RADIO_IS_STEREO_CAPABLE";
    private static final String KEY_RADIO_MINUET = "RADIO_IS_MINUET";
    private static final String KEY_RADIO_MODEL_NAME = "RADIO_MODEL_NAME";
    private static final String KEY_RADIO_MODEL_NUMBER = "RADIO_MODEL_NUMBER";
    private static final String KEY_RADIO_MR_VER = "RADIO_MR_VER";
    private static final String KEY_RADIO_SN = "RADIO_SN";
    private static final String KEY_RADIO_UDN = "RADIO_UDN";
    private static final String KEY_RADIO_VENDOR_ID = "RADIO_VENDOR_ID";
    private static final String KEY_RADIO_VENICE = "RADIO_IS_VENICE";
    private static final String RADIO_ICON_PORT = ":8080";
    private String mFileFullPath = null;
    private final String mFileName;

    public DeviceDetailsSerializer(Context context, String wifiSSID) {
        this.mFileName = getFileNameUID(wifiSSID) + JSON_FILE_SUFFIX;
        File externalFileDir = null;
        try {
            externalFileDir = context.getExternalFilesDir((String) null);
        } catch (Exception e) {
            NetRemote.log(LogLevel.Error, e.toString());
        }
        if (externalFileDir != null) {
            this.mFileFullPath = externalFileDir.getAbsolutePath() + "/" + this.mFileName;
        }
    }

    /* JADX WARNING: Removed duplicated region for block: B:40:0x0094 A[SYNTHETIC, Splitter:B:40:0x0094] */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public java.util.List<com.frontier_silicon.NetRemoteLib.Discovery.DeviceRecord> loadDeviceRecords() {
        /*
            r12 = this;
            java.util.ArrayList r1 = new java.util.ArrayList
            r1.<init>()
            java.lang.String r8 = ""
            com.frontier_silicon.loggerlib.LogLevel r9 = com.frontier_silicon.loggerlib.LogLevel.Info
            java.lang.StringBuilder r10 = new java.lang.StringBuilder
            r10.<init>()
            java.lang.String r11 = "DeviceDetailsSerializer: loadDeviceRecords from "
            java.lang.StringBuilder r10 = r10.append(r11)
            java.lang.String r11 = r12.mFileFullPath
            java.lang.StringBuilder r10 = r10.append(r11)
            java.lang.String r10 = r10.toString()
            com.frontier_silicon.NetRemoteLib.NetRemote.log((com.frontier_silicon.loggerlib.LogLevel) r9, (java.lang.String) r10)
            java.lang.String r9 = r12.mFileFullPath
            boolean r9 = android.text.TextUtils.isEmpty(r9)
            if (r9 == 0) goto L_0x0032
            com.frontier_silicon.loggerlib.LogLevel r9 = com.frontier_silicon.loggerlib.LogLevel.Info
            java.lang.String r10 = "DeviceDetailsSerializer: loadDeviceRecords cannot run because mFileFullPath is empty"
            com.frontier_silicon.NetRemoteLib.NetRemote.log((com.frontier_silicon.loggerlib.LogLevel) r9, (java.lang.String) r10)
            r2 = r1
        L_0x0031:
            return r2
        L_0x0032:
            r5 = 0
            java.io.File r4 = new java.io.File     // Catch:{ Exception -> 0x00a0 }
            java.lang.String r9 = r12.mFileFullPath     // Catch:{ Exception -> 0x00a0 }
            r4.<init>(r9)     // Catch:{ Exception -> 0x00a0 }
            boolean r9 = r4.exists()     // Catch:{ Exception -> 0x00a0 }
            if (r9 != 0) goto L_0x004c
            if (r5 == 0) goto L_0x0045
            r5.close()     // Catch:{ IOException -> 0x0047 }
        L_0x0045:
            r2 = r1
            goto L_0x0031
        L_0x0047:
            r3 = move-exception
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r3)
            goto L_0x0045
        L_0x004c:
            java.io.FileReader r6 = new java.io.FileReader     // Catch:{ Exception -> 0x00a0 }
            java.lang.String r9 = r12.mFileFullPath     // Catch:{ Exception -> 0x00a0 }
            r6.<init>(r9)     // Catch:{ Exception -> 0x00a0 }
            java.lang.StringBuilder r7 = new java.lang.StringBuilder     // Catch:{ Exception -> 0x006b, all -> 0x009d }
            r7.<init>()     // Catch:{ Exception -> 0x006b, all -> 0x009d }
            r9 = 1024(0x400, float:1.435E-42)
            char[] r0 = new char[r9]     // Catch:{ Exception -> 0x006b, all -> 0x009d }
        L_0x005c:
            int r9 = r6.read(r0)     // Catch:{ Exception -> 0x006b, all -> 0x009d }
            if (r9 < 0) goto L_0x007b
            java.lang.String r9 = new java.lang.String     // Catch:{ Exception -> 0x006b, all -> 0x009d }
            r9.<init>(r0)     // Catch:{ Exception -> 0x006b, all -> 0x009d }
            r7.append(r9)     // Catch:{ Exception -> 0x006b, all -> 0x009d }
            goto L_0x005c
        L_0x006b:
            r3 = move-exception
            r5 = r6
        L_0x006d:
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r3)     // Catch:{ all -> 0x0091 }
            if (r5 == 0) goto L_0x0075
            r5.close()     // Catch:{ IOException -> 0x008c }
        L_0x0075:
            java.util.List r1 = r12.deserializeDeviceDetailsJSON(r8)
            r2 = r1
            goto L_0x0031
        L_0x007b:
            java.lang.String r8 = r7.toString()     // Catch:{ Exception -> 0x006b, all -> 0x009d }
            if (r6 == 0) goto L_0x00a2
            r6.close()     // Catch:{ IOException -> 0x0086 }
            r5 = r6
            goto L_0x0075
        L_0x0086:
            r3 = move-exception
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r3)
            r5 = r6
            goto L_0x0075
        L_0x008c:
            r3 = move-exception
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r3)
            goto L_0x0075
        L_0x0091:
            r9 = move-exception
        L_0x0092:
            if (r5 == 0) goto L_0x0097
            r5.close()     // Catch:{ IOException -> 0x0098 }
        L_0x0097:
            throw r9
        L_0x0098:
            r3 = move-exception
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r3)
            goto L_0x0097
        L_0x009d:
            r9 = move-exception
            r5 = r6
            goto L_0x0092
        L_0x00a0:
            r3 = move-exception
            goto L_0x006d
        L_0x00a2:
            r5 = r6
            goto L_0x0075
        */
        throw new UnsupportedOperationException("Method not decompiled: com.frontier_silicon.NetRemoteLib.Discovery.deviceSerializer.DeviceDetailsSerializer.loadDeviceRecords():java.util.List");
    }

    /* JADX WARNING: Removed duplicated region for block: B:20:0x0053 A[SYNTHETIC, Splitter:B:20:0x0053] */
    /* JADX WARNING: Removed duplicated region for block: B:26:0x005f A[SYNTHETIC, Splitter:B:26:0x005f] */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public boolean saveRadios(java.util.List<com.frontier_silicon.NetRemoteLib.Radio.Radio> r9) {
        /*
            r8 = this;
            r3 = 0
            java.lang.String r5 = r8.mFileFullPath
            boolean r5 = android.text.TextUtils.isEmpty(r5)
            if (r5 == 0) goto L_0x0012
            com.frontier_silicon.loggerlib.LogLevel r5 = com.frontier_silicon.loggerlib.LogLevel.Info
            java.lang.String r6 = "DeviceDetailsSerializer: saveRadios cannot run because mFileFullPath is empty"
            com.frontier_silicon.NetRemoteLib.NetRemote.log((com.frontier_silicon.loggerlib.LogLevel) r5, (java.lang.String) r6)
            r5 = 0
        L_0x0011:
            return r5
        L_0x0012:
            com.frontier_silicon.loggerlib.LogLevel r5 = com.frontier_silicon.loggerlib.LogLevel.Info
            java.lang.StringBuilder r6 = new java.lang.StringBuilder
            r6.<init>()
            java.lang.String r7 = "DeviceDetailsSerializer: saveRadios to "
            java.lang.StringBuilder r6 = r6.append(r7)
            java.lang.String r7 = r8.mFileFullPath
            java.lang.StringBuilder r6 = r6.append(r7)
            java.lang.String r6 = r6.toString()
            com.frontier_silicon.NetRemoteLib.NetRemote.log((com.frontier_silicon.loggerlib.LogLevel) r5, (java.lang.String) r6)
            java.lang.String r4 = r8.getDeviceDetailsFromRadiosJSON(r9)
            r1 = 0
            java.io.FileWriter r2 = new java.io.FileWriter     // Catch:{ IOException -> 0x004d }
            java.lang.String r5 = r8.mFileFullPath     // Catch:{ IOException -> 0x004d }
            r2.<init>(r5)     // Catch:{ IOException -> 0x004d }
            r2.write(r4)     // Catch:{ IOException -> 0x006b, all -> 0x0068 }
            r2.flush()     // Catch:{ IOException -> 0x006b, all -> 0x0068 }
            r3 = 1
            if (r2 == 0) goto L_0x006e
            r2.close()     // Catch:{ IOException -> 0x0047 }
            r1 = r2
        L_0x0045:
            r5 = r3
            goto L_0x0011
        L_0x0047:
            r0 = move-exception
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r0)
            r1 = r2
            goto L_0x0045
        L_0x004d:
            r0 = move-exception
        L_0x004e:
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r0)     // Catch:{ all -> 0x005c }
            if (r1 == 0) goto L_0x0045
            r1.close()     // Catch:{ IOException -> 0x0057 }
            goto L_0x0045
        L_0x0057:
            r0 = move-exception
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r0)
            goto L_0x0045
        L_0x005c:
            r5 = move-exception
        L_0x005d:
            if (r1 == 0) goto L_0x0062
            r1.close()     // Catch:{ IOException -> 0x0063 }
        L_0x0062:
            throw r5
        L_0x0063:
            r0 = move-exception
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r0)
            goto L_0x0062
        L_0x0068:
            r5 = move-exception
            r1 = r2
            goto L_0x005d
        L_0x006b:
            r0 = move-exception
            r1 = r2
            goto L_0x004e
        L_0x006e:
            r1 = r2
            goto L_0x0045
        */
        throw new UnsupportedOperationException("Method not decompiled: com.frontier_silicon.NetRemoteLib.Discovery.deviceSerializer.DeviceDetailsSerializer.saveRadios(java.util.List):boolean");
    }

    private String getDeviceDetailsFromRadiosJSON(List<Radio> radios) {
        try {
            JSONObject allDevicesDetailsJSON = new JSONObject();
            JSONArray devicesListJSONArray = new JSONArray();
            for (Radio radio : radios) {
                NetRemote.log(LogLevel.Info, "DeviceDetailsSerializer: serializing radio " + radio);
                JSONObject deviceJSONObj = getDeviceJSONObject(radio);
                if (deviceJSONObj != null) {
                    devicesListJSONArray.put(deviceJSONObj);
                } else {
                    NetRemote.log(LogLevel.Error, "DeviceDetailsSerializer: ERROR serializing radio " + radio);
                }
            }
            allDevicesDetailsJSON.put(KEY_ALL_DEVICES, devicesListJSONArray);
            return allDevicesDetailsJSON.toString();
        } catch (JSONException e) {
            ThrowableExtension.printStackTrace(e);
            return "";
        }
    }

    private String getFileNameUID(String wifiSSID) {
        return Base64.encodeToString(wifiSSID.getBytes(), 2);
    }

    private List<DeviceRecord> deserializeDeviceDetailsJSON(String serializedJSON) {
        List<DeviceRecord> deviceRecords = new ArrayList<>();
        if (!TextUtils.isEmpty(serializedJSON)) {
            try {
                JSONArray devicesArrayJSON = new JSONObject(serializedJSON).getJSONArray(KEY_ALL_DEVICES);
                for (int idx = 0; idx < devicesArrayJSON.length(); idx++) {
                    DeviceRecord deviceRecord = getDeviceRecord((JSONObject) devicesArrayJSON.get(idx));
                    if (deviceRecord != null) {
                        NetRemote.log(LogLevel.Info, "DeviceDetailsSerializer: deserialized device record " + deviceRecord);
                        deviceRecords.add(deviceRecord);
                    } else {
                        NetRemote.log(LogLevel.Error, "DeviceDetailsSerializer: error deserializing json object at idx= " + idx);
                    }
                }
            } catch (JSONException e) {
                ThrowableExtension.printStackTrace(e);
            }
        }
        return deviceRecords;
    }

    private JSONObject getDeviceJSONObject(Radio radio) {
        int idx;
        String sn = radio.getSN();
        String friendlyName = radio.getFriendlyName();
        String udn = radio.getUDN();
        boolean isMRCapable = radio.isMultiroomCapable();
        String mrVer = radio.getMultiroomVersion();
        String vendorID = radio.getVendorID();
        String baseAPI = ((RadioHttp) radio).getApiBase();
        String modelName = radio.getModelName();
        String modelNumber = radio.getModelNumber();
        String deviceInfoLocation = radio.getDDXMLLocation();
        boolean isMinuet = radio.getIsMinuet();
        boolean isVenice = radio.getIsVenice();
        boolean isSG = radio.isSG();
        boolean isStereoCapable = radio.isStereoCapable();
        boolean hasGoogleCast = radio.hasGoogleCast();
        String firmwareVersion = radio.getFirmwareVersion();
        boolean hasAVS = radio.hasAVS();
        URI imageUri = radio.getImageURL();
        String iconUrlFull = imageUri != null ? imageUri.toString() : null;
        String iconUrl = null;
        if (!TextUtils.isEmpty(iconUrlFull) && (idx = iconUrlFull.lastIndexOf(RADIO_ICON_PORT)) >= 0) {
            iconUrl = iconUrlFull.substring(idx + RADIO_ICON_PORT.length());
        }
        JSONObject jsonObject = null;
        if (!isAllDataValid(sn, friendlyName, udn, baseAPI, deviceInfoLocation)) {
            return null;
        }
        try {
            JSONObject jsonObject2 = new JSONObject();
            try {
                jsonObject2.put(KEY_RADIO_SN, sn);
                jsonObject2.put(KEY_RADIO_FRIENDLY_NAME, friendlyName);
                jsonObject2.put(KEY_RADIO_UDN, udn);
                jsonObject2.put(KEY_RADIO_IS_MR, isMRCapable);
                jsonObject2.put(KEY_RADIO_MR_VER, mrVer);
                jsonObject2.put(KEY_RADIO_VENDOR_ID, vendorID);
                jsonObject2.put(KEY_RADIO_BASE_API, baseAPI);
                jsonObject2.put(KEY_RADIO_MODEL_NAME, modelName);
                jsonObject2.put(KEY_RADIO_MODEL_NUMBER, modelNumber);
                jsonObject2.put(KEY_RADIO_ICON_URL, iconUrl);
                jsonObject2.put(KEY_RADIO_DDXML_URL, deviceInfoLocation);
                jsonObject2.put(KEY_RADIO_MINUET, isMinuet);
                jsonObject2.put(KEY_RADIO_VENICE, isVenice);
                jsonObject2.put(KEY_RADIO_IS_SG, isSG);
                jsonObject2.put(KEY_RADIO_IS_STEREO_CAPABLE, isStereoCapable);
                jsonObject2.put(KEY_RADIO_HAS_GOOGLE_CAST, hasGoogleCast);
                jsonObject2.put(KEY_RADIO_FIRMWARE_VERSION, firmwareVersion);
                jsonObject2.put(KEY_RADIO_HAS_AVS, hasAVS);
                return jsonObject2;
            } catch (JSONException e) {
                e = e;
                jsonObject = jsonObject2;
                ThrowableExtension.printStackTrace(e);
                return jsonObject;
            }
        } catch (JSONException e2) {
            e = e2;
            ThrowableExtension.printStackTrace(e);
            return jsonObject;
        }
    }

    private DeviceRecord getDeviceRecord(JSONObject deviceDetailsJSON) {
        DeviceRecord deviceRecord = new DeviceRecord();
        try {
            deviceRecord.serialNumber = deviceDetailsJSON.getString(KEY_RADIO_SN);
            deviceRecord.friendlyName = deviceDetailsJSON.getString(KEY_RADIO_FRIENDLY_NAME);
            deviceRecord.UDN = deviceDetailsJSON.getString(KEY_RADIO_UDN);
            deviceRecord.isMultiroomCapable = deviceDetailsJSON.getBoolean(KEY_RADIO_IS_MR);
            deviceRecord.multiroomVersion = deviceDetailsJSON.optString(KEY_RADIO_MR_VER);
            deviceRecord.vendorID = deviceDetailsJSON.optString(KEY_RADIO_VENDOR_ID);
            deviceRecord.fsApiLocation = deviceDetailsJSON.getString(KEY_RADIO_BASE_API);
            deviceRecord.modelName = deviceDetailsJSON.getString(KEY_RADIO_MODEL_NAME);
            deviceRecord.modelNumber = deviceDetailsJSON.optString(KEY_RADIO_MODEL_NUMBER);
            deviceRecord.imageURL = deviceDetailsJSON.optString(KEY_RADIO_ICON_URL);
            deviceRecord.deviceInfoLocation = deviceDetailsJSON.getString(KEY_RADIO_DDXML_URL);
            deviceRecord.isMinuet = deviceDetailsJSON.optBoolean(KEY_RADIO_MINUET);
            deviceRecord.isVenice = deviceDetailsJSON.optBoolean(KEY_RADIO_VENICE, true);
            deviceRecord.isSG = deviceDetailsJSON.optBoolean(KEY_RADIO_IS_SG);
            deviceRecord.isStereoCapable = deviceDetailsJSON.optBoolean(KEY_RADIO_IS_STEREO_CAPABLE);
            deviceRecord.hasGoogleCast = deviceDetailsJSON.optBoolean(KEY_RADIO_HAS_GOOGLE_CAST);
            deviceRecord.firmwareVersion = deviceDetailsJSON.optString(KEY_RADIO_FIRMWARE_VERSION);
            deviceRecord.hasAVS = deviceDetailsJSON.optBoolean(KEY_RADIO_HAS_AVS);
        } catch (JSONException e) {
            NetRemote.log(LogLevel.Error, e.getMessage());
            ThrowableExtension.printStackTrace(e);
        }
        return deviceRecord;
    }

    private boolean isAllDataValid(String sn, String friendlyName, String udn, String fsAPIURL, String ddXMLURL) {
        return (sn == null || friendlyName == null || udn == null || fsAPIURL == null || ddXMLURL == null) ? false : true;
    }
}
