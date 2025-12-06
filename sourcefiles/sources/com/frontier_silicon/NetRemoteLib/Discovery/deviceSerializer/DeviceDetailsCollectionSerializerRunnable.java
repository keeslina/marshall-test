package com.frontier_silicon.NetRemoteLib.Discovery.deviceSerializer;

import android.content.Context;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import java.util.List;

public class DeviceDetailsCollectionSerializerRunnable implements Runnable {
    private Context mContext;
    private IDeviceDetailsSerializerListener mListener;
    private List<Radio> mRadios;
    private String mWiFiSSID;

    public DeviceDetailsCollectionSerializerRunnable(Context context, String wifiSSID, List<Radio> radios, IDeviceDetailsSerializerListener listener) {
        this.mContext = context;
        this.mWiFiSSID = wifiSSID;
        this.mRadios = radios;
        this.mListener = listener;
    }

    public void run() {
        new DeviceDetailsSerializer(this.mContext, this.mWiFiSSID).saveRadios(this.mRadios);
        if (this.mListener != null) {
            this.mListener.onDeviceDetailsSaved();
        }
        dispose();
    }

    private void dispose() {
        this.mContext = null;
        this.mWiFiSSID = null;
        this.mRadios = null;
        this.mListener = null;
    }
}
