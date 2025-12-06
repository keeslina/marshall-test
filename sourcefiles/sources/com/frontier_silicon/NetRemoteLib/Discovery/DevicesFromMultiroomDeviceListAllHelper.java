package com.frontier_silicon.NetRemoteLib.Discovery;

import com.frontier_silicon.NetRemoteLib.Discovery.deviceDetailsRetriever.DeviceDetailsRetrieverWithGetMultiple;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomDeviceListAll;
import java.util.HashMap;
import java.util.Map;

public class DevicesFromMultiroomDeviceListAllHelper {
    private boolean mAllowSpeakerToBeAddedFromDeviceListAll = true;
    private Map<String, Boolean> mDeviceListAllItems = new HashMap(10);
    private boolean mUseGetMultipleForDeviceDetailsRetrieval = false;

    /* access modifiers changed from: package-private */
    public void clear() {
        this.mDeviceListAllItems.clear();
    }

    /* access modifiers changed from: package-private */
    public void setUseGetMultipleForDeviceDetailsRetrieval(boolean useGetMultiple) {
        this.mUseGetMultipleForDeviceDetailsRetrieval = useGetMultiple;
    }

    /* access modifiers changed from: package-private */
    public boolean deviceWasAlreadyHandled(BaseMultiroomDeviceListAll.ListItem item) {
        return this.mDeviceListAllItems.get(item.getIPAddress()) != null;
    }

    /* access modifiers changed from: package-private */
    public boolean itemFromDeviceListAllIsValid(BaseMultiroomDeviceListAll.ListItem item) {
        if (this.mUseGetMultipleForDeviceDetailsRetrieval && !item.getAudioSyncVersion().equals(DeviceDetailsRetrieverWithGetMultiple.ZoundAudsyncVersion.toString()) && !item.getAudioSyncVersion().equals(DeviceDetailsRetrieverWithGetMultiple.ZoundStereoAudsyncVersion.toString())) {
            return false;
        }
        return true;
    }

    /* access modifiers changed from: package-private */
    public DeviceRecord getDeviceRecord(BaseMultiroomDeviceListAll.ListItem item) {
        DeviceRecord scanDeviceRecord = new DeviceRecord();
        scanDeviceRecord.ID = item.getUDN();
        scanDeviceRecord.IP = item.getIPAddress();
        scanDeviceRecord.deviceInfoLocation = "http://" + item.getIPAddress() + ":8080/dd.xml";
        scanDeviceRecord.fsApiLocation = "http://" + item.getIPAddress() + ":80/fsapi";
        return scanDeviceRecord;
    }

    /* access modifiers changed from: package-private */
    public void registerItemForDeviceListAll(BaseMultiroomDeviceListAll.ListItem item) {
        this.mDeviceListAllItems.put(item.getIPAddress(), true);
    }

    public void allowSpeakerToBeAddedFromDeviceListAll(boolean allow) {
        this.mAllowSpeakerToBeAddedFromDeviceListAll = allow;
    }

    public boolean speakerIsAllowedToBeAddedFromDeviceListAll() {
        return this.mAllowSpeakerToBeAddedFromDeviceListAll;
    }
}
