package com.frontier_silicon.NetRemoteLib.Discovery.deviceDetailsRetriever;

import android.text.TextUtils;
import com.frontier_silicon.NetRemoteLib.Discovery.DeviceRecord;
import com.frontier_silicon.NetRemoteLib.Discovery.deviceDetailsRetriever.IDeviceDetailsListener;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomDeviceTransportOptimisation;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultichannelSystemCompatibilityid;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomCapsProtocolVersion;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomDeviceTransportOptimisation;
import com.frontier_silicon.NetRemoteLib.Node.NodePlatformOEMColorProduct;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysInfoFriendlyName;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysInfoNetRemoteVendorId;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysInfoVersion;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetWlanMacAddress;
import com.frontier_silicon.NetRemoteLib.Radio.IGetNodesCallback;
import com.frontier_silicon.NetRemoteLib.Radio.NodeResponse;
import com.frontier_silicon.NetRemoteLib.Radio.RadioHttp;
import com.frontier_silicon.NetRemoteLib.utils.VendorIDsUtil;
import java.util.Map;

public class DeviceDetailsRetrieverWithGetMultiple {
    public static final Long ZoundAudsyncVersion = 128L;
    public static final Long ZoundStereoAudsyncVersion = 129L;
    IDeviceDetailsListener mDeviceDetailsListener;
    DeviceRecord mDeviceRecord;
    private String[] mFirmwareBlacklist;
    RadioHttp mRadio;
    /* access modifiers changed from: private */
    public String[] mVendorIds;

    /* access modifiers changed from: package-private */
    public void retrieveInfo(DeviceRecord scanDeviceRecord, String[] vendorIds, String[] firmwareBlacklist, IDeviceDetailsListener deviceDetailsListener) {
        this.mDeviceRecord = scanDeviceRecord;
        this.mVendorIds = vendorIds;
        this.mFirmwareBlacklist = firmwareBlacklist;
        this.mDeviceDetailsListener = deviceDetailsListener;
        this.mRadio = new RadioHttp("GetMultiple Info Retriever " + scanDeviceRecord.fsApiLocation, scanDeviceRecord.ID, scanDeviceRecord.fsApiLocation);
        this.mRadio.setIsCheckingAvailability(false);
        this.mRadio.setIsAvailable(true);
        this.mRadio.setDDXMLLocation(scanDeviceRecord.deviceInfoLocation);
        makeRequestToSpeaker();
    }

    private void makeRequestToSpeaker() {
        this.mRadio.getNodesMultiple(new Class[]{NodeSysInfoFriendlyName.class, NodeSysNetWlanMacAddress.class, NodePlatformOEMColorProduct.class, NodeMultiroomDeviceTransportOptimisation.class, NodeSysInfoNetRemoteVendorId.class, NodeMultiroomCapsProtocolVersion.class, NodeMultichannelSystemCompatibilityid.class, NodeSysInfoVersion.class}, true, new IGetNodesCallback() {
            public void onResult(Map<Class, NodeResponse> nodeResponses) {
                NodeSysInfoFriendlyName friendlyNameNode = (NodeSysInfoFriendlyName) nodeResponses.get(NodeSysInfoFriendlyName.class).mNodeInfo;
                NodeSysNetWlanMacAddress macAddressNode = (NodeSysNetWlanMacAddress) nodeResponses.get(NodeSysNetWlanMacAddress.class).mNodeInfo;
                NodePlatformOEMColorProduct colorProductNode = (NodePlatformOEMColorProduct) nodeResponses.get(NodePlatformOEMColorProduct.class).mNodeInfo;
                NodeMultiroomDeviceTransportOptimisation transportOptimisationNode = (NodeMultiroomDeviceTransportOptimisation) nodeResponses.get(NodeMultiroomDeviceTransportOptimisation.class).mNodeInfo;
                NodeSysInfoNetRemoteVendorId vendorIdNode = (NodeSysInfoNetRemoteVendorId) nodeResponses.get(NodeSysInfoNetRemoteVendorId.class).mNodeInfo;
                NodeMultiroomCapsProtocolVersion multiroomVersionNode = (NodeMultiroomCapsProtocolVersion) nodeResponses.get(NodeMultiroomCapsProtocolVersion.class).mNodeInfo;
                NodeMultichannelSystemCompatibilityid compatibilityidNode = (NodeMultichannelSystemCompatibilityid) nodeResponses.get(NodeMultichannelSystemCompatibilityid.class).mNodeInfo;
                NodeSysInfoVersion currentVersionNode = (NodeSysInfoVersion) nodeResponses.get(NodeSysInfoVersion.class).mNodeInfo;
                if ((TextUtils.isEmpty(DeviceDetailsRetrieverWithGetMultiple.this.mDeviceRecord.serialNumber) || DeviceDetailsRetrieverWithGetMultiple.this.mDeviceRecord.serialNumber.contentEquals(macAddressNode.getValue())) && VendorIDsUtil.isInVendorIDsList(vendorIdNode.getValue(), DeviceDetailsRetrieverWithGetMultiple.this.mVendorIds)) {
                    DeviceDetailsRetrieverWithGetMultiple.this.mDeviceRecord.isMinuet = true;
                    DeviceDetailsRetrieverWithGetMultiple.this.mDeviceRecord.isMultiroomCapable = true;
                    DeviceDetailsRetrieverWithGetMultiple.this.mDeviceRecord.isSG = true;
                    DeviceDetailsRetrieverWithGetMultiple.this.mDeviceRecord.multiroomVersion = multiroomVersionNode.getValue().toString();
                    if (compatibilityidNode != null) {
                        DeviceDetailsRetrieverWithGetMultiple.this.mDeviceRecord.isStereoCapable = true;
                    }
                    DeviceDetailsRetrieverWithGetMultiple.this.mDeviceRecord.friendlyName = friendlyNameNode.getValue();
                    DeviceDetailsRetrieverWithGetMultiple.this.mDeviceRecord.serialNumber = macAddressNode.getValue();
                    DeviceDetailsRetrieverWithGetMultiple.this.mDeviceRecord.UDN = macAddressNode.getValue();
                    DeviceDetailsRetrieverWithGetMultiple.this.mDeviceRecord.modelName = colorProductNode.getValue();
                    DeviceDetailsRetrieverWithGetMultiple.this.mDeviceRecord.transportOptimized = Boolean.valueOf(transportOptimisationNode.getValueEnum() == BaseMultiroomDeviceTransportOptimisation.Ord.ENABLED);
                    DeviceDetailsRetrieverWithGetMultiple.this.mDeviceRecord.hasGoogleCast = true;
                    DeviceDetailsRetrieverWithGetMultiple.this.mDeviceRecord.firmwareVersion = currentVersionNode.getValue();
                    if (DeviceDetailsRetrieverWithGetMultiple.this.mDeviceDetailsListener != null) {
                        DeviceDetailsRetrieverWithGetMultiple.this.mDeviceDetailsListener.onDeviceDetailsRetrieved(DeviceDetailsRetrieverWithGetMultiple.this.mDeviceRecord);
                    }
                    DeviceDetailsRetrieverWithGetMultiple.this.dispose();
                    return;
                }
                if (DeviceDetailsRetrieverWithGetMultiple.this.mDeviceDetailsListener != null) {
                    DeviceDetailsRetrieverWithGetMultiple.this.mDeviceDetailsListener.onDeviceDetailsError(DeviceDetailsRetrieverWithGetMultiple.this.mDeviceRecord, IDeviceDetailsListener.EDeviceDetailsResult.XML_PARSE_ERROR);
                }
                DeviceDetailsRetrieverWithGetMultiple.this.dispose();
            }
        });
    }

    /* access modifiers changed from: package-private */
    public void dispose() {
        this.mDeviceRecord = null;
        this.mVendorIds = null;
        this.mFirmwareBlacklist = null;
        this.mDeviceDetailsListener = null;
        this.mRadio.close();
    }
}
