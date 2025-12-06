package com.frontier_silicon.NetRemoteLib.Discovery.deviceSerializer;

import android.content.Context;

public class DeviceDetailsDeserializerRunnable implements Runnable {
    private Context mContext;
    private IDeviceDetailsDeserializerListener mListener;
    private String mWifiSSID;

    public DeviceDetailsDeserializerRunnable(Context context, String wifiSSID, IDeviceDetailsDeserializerListener listener) {
        this.mContext = context;
        this.mWifiSSID = wifiSSID;
        this.mListener = listener;
    }

    public void run() {
        this.mListener.onDeviceDetailsDeserialized(new DeviceDetailsSerializer(this.mContext, this.mWifiSSID).loadDeviceRecords());
        dispose();
    }

    public void dispose() {
        this.mContext = null;
        this.mWifiSSID = null;
        this.mListener = null;
    }
}
