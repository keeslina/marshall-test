package com.frontier_silicon.components.multiroom;

import android.text.TextUtils;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultichannelSystemState;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomClientStatus0;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomDeviceListAll;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomDeviceServerStatus;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomGroupState;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeListItem;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultichannelSystemId;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultichannelSystemName;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultichannelSystemState;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomClientStatus0;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomClientStatus1;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomClientStatus2;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomClientStatus3;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomDeviceListAll;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomDeviceServerStatus;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomGroupId;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomGroupName;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomGroupState;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.frontier_silicon.components.common.nodeCommunication.IListNodeListener;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class DeviceListAllRetriever {
    private MultiroomGroupManager mMultiroomGroupManager;
    private NetRemoteManager mNetRemoteManager;
    private List<Radio> mRadioList;
    private List<MultiroomDeviceModel> mResults = new ArrayList();
    private List<Radio> mStereoAndSimpleMinuetSpeakers = new ArrayList();
    List<BaseMultiroomDeviceListAll.ListItem> mTempMultiroomDeviceListAllItems = null;
    private List<Radio> mVeniceSpeakers = new ArrayList();

    public DeviceListAllRetriever(List<Radio> radioList, MultiroomGroupManager multiroomGroupManager, NetRemoteManager netRemoteManager) {
        this.mRadioList = radioList;
        this.mMultiroomGroupManager = multiroomGroupManager;
        this.mNetRemoteManager = netRemoteManager;
    }

    public List<MultiroomDeviceModel> getDeviceListAllResults() {
        splitRadioList();
        retrieveDeviceListAllFromListOfSpeakers(this.mVeniceSpeakers);
        retrieveDeviceListAllFromListOfSpeakers(this.mStereoAndSimpleMinuetSpeakers);
        dispose();
        return this.mResults;
    }

    private void splitRadioList() {
        List<Radio> simpleMinuetSpeakers = new ArrayList<>();
        for (Radio radio : this.mRadioList) {
            if (radio.getIsVenice() && radio.isMultiroomCapable()) {
                this.mVeniceSpeakers.add(radio);
            } else if (radio.isStereoCapable()) {
                this.mStereoAndSimpleMinuetSpeakers.add(radio);
            } else if (radio.getIsMinuet()) {
                simpleMinuetSpeakers.add(radio);
            }
        }
        this.mStereoAndSimpleMinuetSpeakers.addAll(simpleMinuetSpeakers);
        Radio radio2 = this.mNetRemoteManager.getCurrentRadio();
        if (radio2 != null) {
            if (radio2.getIsVenice()) {
                moveConnectedSpeakerToFirstPosition(radio2, this.mVeniceSpeakers);
            } else if (radio2.isStereoCapable()) {
                moveConnectedSpeakerToFirstPosition(radio2, this.mStereoAndSimpleMinuetSpeakers);
            } else if (this.mStereoAndSimpleMinuetSpeakers.size() == simpleMinuetSpeakers.size()) {
                moveConnectedSpeakerToFirstPosition(radio2, this.mStereoAndSimpleMinuetSpeakers);
            }
        }
    }

    private void moveConnectedSpeakerToFirstPosition(Radio radio, List<Radio> radioList) {
        if (radio != null && radioList.contains(radio)) {
            radioList.remove(radio);
            radioList.add(0, radio);
        }
    }

    private boolean retrieveDeviceListAllFromListOfSpeakers(List<Radio> radioList) {
        if (radioList.size() == 0) {
            return false;
        }
        List<BaseMultiroomDeviceListAll.ListItem> rawDeviceList = getDeviceListAllResults(radioList);
        if (rawDeviceList != null) {
            filterDeviceListBasedOnSpeakerType(rawDeviceList, radioList);
        }
        return true;
    }

    private List<BaseMultiroomDeviceListAll.ListItem> getDeviceListAllResults(List<Radio> radioList) {
        Radio radio;
        List<BaseMultiroomDeviceListAll.ListItem> deviceList = new ArrayList<>();
        Iterator<Radio> radiosIterator = radioList.iterator();
        while (true) {
            if (!radiosIterator.hasNext()) {
                break;
            }
            radio = radiosIterator.next();
            if (radio.isCheckingAvailability() || !radio.isAvailable()) {
                FsLogger.log(">>>>> TRY ANOTHER RADIO for addAllFoundDeviceNoConnection", LogLevel.Warning);
            } else {
                FsLogger.log("getting device.listAll: " + radio.getFriendlyName() + " " + radio.getIpAddress());
                deviceList = getDeviceListAllFromRadio(radio);
                if (deviceList != null && (deviceList.size() != 0 || !radiosIterator.hasNext())) {
                    this.mResults.add(getDeviceModelForRadio(radio));
                }
            }
        }
        this.mResults.add(getDeviceModelForRadio(radio));
        return deviceList;
    }

    private void filterDeviceListBasedOnSpeakerType(List<BaseMultiroomDeviceListAll.ListItem> rawDeviceList, List<Radio> radioList) {
        for (BaseMultiroomDeviceListAll.ListItem listItem : rawDeviceList) {
            Radio radio = getRadio(listItem.getUDN(), radioList);
            if (radio != null) {
                buildMultiroomDeviceModelFromNodeListItem(listItem, radio);
            } else if (getRadio(listItem.getUDN(), this.mRadioList) == null) {
                this.mNetRemoteManager.tryToAddSpeakerFromDeviceListAll(listItem);
            }
        }
    }

    public Radio getRadio(String udn, List<Radio> radios) {
        for (Radio radio : radios) {
            if (this.mNetRemoteManager.matchUDN(radio.getUDN(), udn)) {
                return radio;
            }
        }
        return null;
    }

    private List<BaseMultiroomDeviceListAll.ListItem> getDeviceListAllFromRadio(Radio radio) {
        RadioNodeUtil.getListNodeItems(radio, NodeMultiroomDeviceListAll.class, true, new IListNodeListener<NodeListItem>() {
            public void onListNodeResult(List resultList, boolean isListComplete) {
                DeviceListAllRetriever.this.mTempMultiroomDeviceListAllItems = resultList;
            }
        });
        if (this.mTempMultiroomDeviceListAllItems == null) {
            this.mTempMultiroomDeviceListAllItems = new ArrayList();
        }
        return this.mTempMultiroomDeviceListAllItems;
    }

    private void buildMultiroomDeviceModelFromNodeListItem(BaseMultiroomDeviceListAll.ListItem item, Radio radio) {
        String udn = item.getUDN();
        MultiroomDeviceModel device = new MultiroomDeviceModel(radio);
        device.mGroupId = item.getGroupId();
        device.mGroupName = item.getGroupName();
        device.mClientId = item.getClientNumber().longValue();
        device.mGroupRole = BaseMultiroomGroupState.Ord.values()[item.getGroupRole().ordinal()];
        if (this.mMultiroomGroupManager.isCurrentDeviceInGroup(device.mGroupId)) {
            device.mSyncStatus = getClientSyncStatus(item.getClientNumber().longValue());
        } else {
            device.mSyncStatus = (long) BaseMultiroomClientStatus0.Ord.READY_TO_STREAM.ordinal();
        }
        device.mServerStatus = (long) BaseMultiroomDeviceServerStatus.Ord.STREAM_PRESENTABLE.ordinal();
        device.mMultiroomUDN = udn;
        NodeListItem.SystemRole stereoRole = item.getSystemRole();
        if (stereoRole != null) {
            device.mStereoRole = (long) stereoRole.ordinal();
        }
        device.mStereoSystemId = item.getSystemId();
        device.mStereoSystemName = item.getSystemName();
        if (TextUtils.isEmpty(device.mGroupId) && stereoRole == NodeListItem.SystemRole.Secondary) {
            device.mGroupId = MultiroomGroupManager.STEREO_SECONDARY_GROUP_ID;
            device.mGroupName = MultiroomGroupManager.STEREO_SECONDARY_GROUP_NAME;
        }
        this.mResults.add(device);
    }

    private long getClientSyncStatus(long clientId) {
        NodeMultiroomClientStatus3 clientStatusNode;
        NodeMultiroomClientStatus2 clientStatusNode2;
        NodeMultiroomClientStatus1 clientStatusNode3;
        long syncStatus = -1;
        Radio radio = this.mNetRemoteManager.getCurrentRadio();
        if (!this.mNetRemoteManager.checkConnection(radio)) {
            return -1;
        }
        if (clientId == 0) {
            try {
                NodeMultiroomClientStatus0 clientStatusNode4 = (NodeMultiroomClientStatus0) radio.getNodeSyncGetter(NodeMultiroomClientStatus0.class, true).get();
                if (clientStatusNode4 != null) {
                    syncStatus = clientStatusNode4.getValue().longValue();
                }
            } catch (Exception e) {
                FsLogger.log("getClientSyncStatus " + e, LogLevel.Error);
                ThrowableExtension.printStackTrace(e);
            }
        }
        if (clientId == 1 && (clientStatusNode3 = (NodeMultiroomClientStatus1) radio.getNodeSyncGetter(NodeMultiroomClientStatus1.class, true).get()) != null) {
            syncStatus = clientStatusNode3.getValue().longValue();
        }
        if (clientId == 2 && (clientStatusNode2 = (NodeMultiroomClientStatus2) radio.getNodeSyncGetter(NodeMultiroomClientStatus2.class, true).get()) != null) {
            syncStatus = clientStatusNode2.getValue().longValue();
        }
        if (clientId == 3 && (clientStatusNode = (NodeMultiroomClientStatus3) radio.getNodeSyncGetter(NodeMultiroomClientStatus3.class, true).get()) != null) {
            syncStatus = clientStatusNode.getValue().longValue();
        }
        return syncStatus;
    }

    private MultiroomDeviceModel getDeviceModelForRadio(final Radio radio) {
        final MultiroomDeviceModel device = new MultiroomDeviceModel(radio);
        RadioNodeUtil.getNodesFromRadio(radio, getNodeClassesForUpdatingMultiroomStatusOfRadio(), true, true, new RadioNodeUtil.INodesResultListener() {
            public void onNodesResult(Map<Class, NodeInfo> nodes) {
                DeviceListAllRetriever.this.buildMultiroomDeviceModel(device, radio, nodes);
            }
        });
        return device;
    }

    private Class[] getNodeClassesForUpdatingMultiroomStatusOfRadio() {
        return new Class[]{NodeMultiroomGroupName.class, NodeMultiroomGroupId.class, NodeMultiroomGroupState.class, NodeMultiroomDeviceServerStatus.class, NodeMultichannelSystemState.class, NodeMultichannelSystemName.class, NodeMultichannelSystemId.class};
    }

    /* access modifiers changed from: private */
    public void buildMultiroomDeviceModel(MultiroomDeviceModel device, Radio radio, Map<Class, NodeInfo> nodes) {
        NodeMultiroomGroupName groupNameNode = (NodeMultiroomGroupName) nodes.get(NodeMultiroomGroupName.class);
        NodeMultiroomGroupId groupIdNode = (NodeMultiroomGroupId) nodes.get(NodeMultiroomGroupId.class);
        NodeMultiroomGroupState groupRoleNode = (NodeMultiroomGroupState) nodes.get(NodeMultiroomGroupState.class);
        NodeMultiroomDeviceServerStatus serverStatusNode = (NodeMultiroomDeviceServerStatus) nodes.get(NodeMultiroomDeviceServerStatus.class);
        NodeMultichannelSystemState stereoRoleNode = (NodeMultichannelSystemState) nodes.get(NodeMultichannelSystemState.class);
        NodeMultichannelSystemName stereoSystemNameNode = (NodeMultichannelSystemName) nodes.get(NodeMultichannelSystemName.class);
        NodeMultichannelSystemId stereoSystemIdNode = (NodeMultichannelSystemId) nodes.get(NodeMultichannelSystemId.class);
        if (groupNameNode != null) {
            device.mGroupName = groupNameNode.getValue();
        } else {
            device.mGroupName = radio.isMultiroomCapable() ? "" : MultiroomGroupManager.NO_MR_GROUP_NAME;
        }
        if (groupIdNode != null) {
            device.mGroupId = groupIdNode.getValue();
        } else {
            device.mGroupId = radio.isMultiroomCapable() ? "" : MultiroomGroupManager.NO_MR_GROUP_ID;
        }
        if (groupRoleNode != null) {
            device.mGroupRole = (BaseMultiroomGroupState.Ord) groupRoleNode.getValueEnum();
        }
        if (device.mGroupRole == BaseMultiroomGroupState.Ord.NO_GROUP && "".equals(device.mGroupName)) {
            device.mGroupId = "";
        }
        if (serverStatusNode != null) {
            device.mServerStatus = serverStatusNode.getValue().longValue();
        }
        if (stereoRoleNode != null) {
            device.mStereoRole = stereoRoleNode.getValue().longValue();
            if (stereoRoleNode.getValueEnum() == BaseMultichannelSystemState.Ord.SECONDARY) {
                device.mGroupName = MultiroomGroupManager.STEREO_SECONDARY_GROUP_NAME;
                device.mGroupId = MultiroomGroupManager.STEREO_SECONDARY_GROUP_ID;
            }
        }
        if (stereoSystemNameNode != null) {
            device.mStereoSystemName = stereoSystemNameNode.getValue();
        }
        if (stereoSystemIdNode != null) {
            device.mStereoSystemId = stereoSystemIdNode.getValue();
        }
        device.mClientId = 255;
        device.mSyncStatus = (long) BaseMultiroomClientStatus0.Ord.READY_TO_STREAM.ordinal();
    }

    private void dispose() {
        this.mRadioList = null;
        this.mMultiroomGroupManager = null;
        this.mNetRemoteManager = null;
        this.mVeniceSpeakers.clear();
        this.mStereoAndSimpleMinuetSpeakers.clear();
    }
}
