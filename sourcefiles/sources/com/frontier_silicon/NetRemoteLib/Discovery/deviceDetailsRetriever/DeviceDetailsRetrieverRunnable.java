package com.frontier_silicon.NetRemoteLib.Discovery.deviceDetailsRetriever;

import com.frontier_silicon.NetRemoteLib.Discovery.DeviceRecord;
import com.frontier_silicon.NetRemoteLib.Discovery.deviceDetailsRetriever.IDeviceDetailsListener;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.loggerlib.LogLevel;

public class DeviceDetailsRetrieverRunnable implements Runnable {
    IDeviceDetailsListener mDeviceDetailsListener;
    private DeviceRecord mDeviceRecord;
    private String[] mFirmwareBlacklist;
    private boolean mUseGetMultipleForDeviceDetailsRetrieval;
    private String[] mVendorIds;

    public DeviceDetailsRetrieverRunnable(DeviceRecord deviceRecord, String[] vendorIds, String[] firmwareBlacklist, boolean useGetMultipleForDeviceDetailsRetrieval, IDeviceDetailsListener deviceDetailsListener) {
        this.mDeviceRecord = deviceRecord;
        this.mVendorIds = vendorIds;
        this.mFirmwareBlacklist = firmwareBlacklist;
        this.mUseGetMultipleForDeviceDetailsRetrieval = useGetMultipleForDeviceDetailsRetrieval;
        this.mDeviceDetailsListener = deviceDetailsListener;
    }

    public void run() {
        NetRemote.log(64, LogLevel.Info, "DeviceDetailsRetrieverRunnable start " + this.mDeviceRecord.deviceInfoLocation);
        if (this.mUseGetMultipleForDeviceDetailsRetrieval) {
            retrieveWithGetMultiple();
        } else {
            retrieveInfoFromDDXML();
        }
    }

    private void retrieveWithGetMultiple() {
        new DeviceDetailsRetrieverWithGetMultiple().retrieveInfo(this.mDeviceRecord, this.mVendorIds, this.mFirmwareBlacklist, new IDeviceDetailsListener() {
            public void onDeviceDetailsRetrieved(DeviceRecord deviceRecord) {
                if (DeviceDetailsRetrieverRunnable.this.mDeviceDetailsListener != null) {
                    DeviceDetailsRetrieverRunnable.this.mDeviceDetailsListener.onDeviceDetailsRetrieved(deviceRecord);
                }
                DeviceDetailsRetrieverRunnable.this.dispose();
            }

            public void onDeviceDetailsError(DeviceRecord deviceRecord, IDeviceDetailsListener.EDeviceDetailsResult error) {
                if (DeviceDetailsRetrieverRunnable.this.mDeviceDetailsListener != null) {
                    DeviceDetailsRetrieverRunnable.this.mDeviceDetailsListener.onDeviceDetailsError(deviceRecord, error);
                }
                DeviceDetailsRetrieverRunnable.this.dispose();
            }
        });
    }

    /* access modifiers changed from: package-private */
    public void retrieveInfoFromDDXML() {
        new DDXMLParser(this.mDeviceRecord, this.mVendorIds, this.mFirmwareBlacklist, new IDeviceDetailsListener() {
            public void onDeviceDetailsRetrieved(DeviceRecord deviceRecord) {
                if (DeviceDetailsRetrieverRunnable.this.mDeviceDetailsListener != null) {
                    DeviceDetailsRetrieverRunnable.this.mDeviceDetailsListener.onDeviceDetailsRetrieved(deviceRecord);
                }
                DeviceDetailsRetrieverRunnable.this.dispose();
            }

            public void onDeviceDetailsError(DeviceRecord deviceRecord, IDeviceDetailsListener.EDeviceDetailsResult error) {
                if (DeviceDetailsRetrieverRunnable.this.mDeviceDetailsListener != null) {
                    DeviceDetailsRetrieverRunnable.this.mDeviceDetailsListener.onDeviceDetailsError(deviceRecord, error);
                }
                DeviceDetailsRetrieverRunnable.this.dispose();
            }
        }).run();
    }

    /* access modifiers changed from: package-private */
    public void dispose() {
        this.mDeviceRecord = null;
        this.mVendorIds = null;
        this.mFirmwareBlacklist = null;
        this.mDeviceDetailsListener = null;
    }
}
