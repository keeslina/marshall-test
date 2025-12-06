package com.frontier_silicon.NetRemoteLib.Discovery.ping;

import com.frontier_silicon.NetRemoteLib.Discovery.DeviceRecord;

public class PingDeviceRecordRunnable implements Runnable {
    private DeviceRecord mDeviceRecord;
    private IPingDeviceRecordListener mListener;

    public PingDeviceRecordRunnable(DeviceRecord deviceRecord, IPingDeviceRecordListener listener) {
        this.mDeviceRecord = deviceRecord;
        this.mListener = listener;
    }

    public void run() {
        this.mListener.onPingResult(this.mDeviceRecord, new PingUtil().isRadioAvailable(this.mDeviceRecord));
        dispose();
    }

    private void dispose() {
        this.mDeviceRecord = null;
        this.mListener = null;
    }
}
