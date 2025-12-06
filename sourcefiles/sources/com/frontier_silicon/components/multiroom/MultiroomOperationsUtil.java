package com.frontier_silicon.components.multiroom;

import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomGroupDestroy;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomGroupState;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomGroupStreamable;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomSinglegroupState;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomCapsMaxClients;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomDeviceClientIndex;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomGroupAddClient;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomGroupAttachedClients;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomGroupCreate;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomGroupDestroy;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomGroupId;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomGroupRemoveClient;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomGroupState;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomGroupStreamable;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomSinglegroupState;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.frontier_silicon.components.multiroom.MultiroomOperationResult;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.util.Iterator;

class MultiroomOperationsUtil {
    private static final long WAIT_BEFORE_GET_CLIENT_ID_MS = 1000;
    private static final long WAIT_SHORT = 500;
    private MultiroomGroupManager mMultiroomManager = null;
    private NetRemoteManager mNetRemoteManager;

    public MultiroomOperationsUtil(MultiroomGroupManager multiroomManager, NetRemoteManager netRemoteManager) {
        this.mMultiroomManager = multiroomManager;
        this.mNetRemoteManager = netRemoteManager;
    }

    public MultiroomOperationResult performMultiroomOperation(MultiroomDeviceModel device, MultiroomGroupModel group) {
        if (MultiroomGroupManager.TEMP_GROUP_ID.equals(group.mGroupId)) {
            return createGroupAndAddDevice(device, group);
        }
        if ("".equals(group.mGroupId)) {
            return ungroupDevice(device);
        }
        if (MultiroomGroupManager.NO_MR_GROUP_ID.equals(group.mGroupId)) {
            return ungroupDevice(device);
        }
        return addDeviceToExistingGroup(device, group);
    }

    private MultiroomOperationResult ungroupDevice(MultiroomDeviceModel device) {
        MultiroomOperationResult opResult = new MultiroomOperationResult();
        boolean ungroupedOk = false;
        String clientUDN = device.mRadio.getUDN();
        String multiroomUDN = device.mMultiroomUDN;
        FsLogger.log("Ungrouping device " + clientUDN + " with multiroom udn " + multiroomUDN);
        if (device.isServer()) {
            ungroupedOk = removeServerOfGroup(device.mOldGroupId);
        } else if (device.isClient()) {
            ungroupedOk = removeClientFromGroup(multiroomUDN, device.mOldGroupId);
        }
        if (ungroupedOk) {
            opResult.mOperationResult = MultiroomOperationResult.OperationResult.SUCCESS;
            device.mGroupName = "";
            device.mGroupRole = BaseMultiroomGroupState.Ord.NO_GROUP;
            device.mGroupId = "";
        } else {
            opResult.mOperationResult = MultiroomOperationResult.OperationResult.UNGROUP_DEVICE_ERR;
        }
        opResult.mDevice = device;
        return opResult;
    }

    private boolean removeServerOfGroup(String groupId) {
        FsLogger.log("Remove server of group: " + groupId, LogLevel.Warning);
        Radio serverRadio = null;
        MultiroomDeviceModel serverDevice = this.mMultiroomManager.getServerDeviceFromGroupId(groupId);
        if (serverDevice != null) {
            serverRadio = serverDevice.mRadio;
        }
        if (serverRadio == null) {
            return false;
        }
        long numClients = 0;
        NodeMultiroomGroupAttachedClients groupNumClientsNode = (NodeMultiroomGroupAttachedClients) serverRadio.getNodeSyncGetter(NodeMultiroomGroupAttachedClients.class, true).get();
        if (groupNumClientsNode != null) {
            numClients = groupNumClientsNode.getValue().longValue();
        }
        if (numClients <= 0) {
            return destroyGroup(this.mMultiroomManager.findGroup(groupId));
        }
        boolean becomeOk = false;
        Iterator<MultiroomDeviceModel> it = this.mMultiroomManager.getAllDevicesForGroupId(groupId).iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            MultiroomDeviceModel device = it.next();
            if (device.mGroupRole == BaseMultiroomGroupState.Ord.CLIENT && (becomeOk = makeClientIntoServer(device.mRadio))) {
                serverDevice.mGroupRole = BaseMultiroomGroupState.Ord.CLIENT;
                device.mGroupRole = BaseMultiroomGroupState.Ord.SERVER;
                break;
            }
        }
        if (!becomeOk) {
            return false;
        }
        RadioNodeUtil.waitMs(4000);
        return removeClientFromGroup(serverDevice.mMultiroomUDN, groupId);
    }

    private boolean removeClientFromGroup(String clientUDN, String groupId) {
        boolean removedOk = false;
        FsLogger.log("Remove client " + clientUDN + " from group " + groupId, LogLevel.Warning);
        Radio radio = null;
        MultiroomDeviceModel serverDevice = this.mMultiroomManager.getServerDeviceFromGroupId(groupId);
        if (serverDevice != null) {
            radio = serverDevice.mRadio;
        }
        if (radio != null && !(removedOk = radio.getNodeSyncSetter(new NodeMultiroomGroupRemoveClient(clientUDN)).set())) {
            FsLogger.log("Error removing client " + clientUDN, LogLevel.Error);
        }
        return removedOk;
    }

    private MultiroomOperationResult addDeviceToExistingGroup(MultiroomDeviceModel device, MultiroomGroupModel group) {
        MultiroomOperationResult opResult = new MultiroomOperationResult();
        MultiroomOperationResult.OperationResult result = MultiroomOperationResult.OperationResult.ADD_CLIENT_ERR;
        FsLogger.log("Add device to existing group " + group.mGroupName + " " + device.mRadio);
        if (device.isServer()) {
            device.mGroupRole = BaseMultiroomGroupState.Ord.NO_GROUP;
        }
        MultiroomDeviceModel serverDevice = this.mMultiroomManager.findServerForGroup(group);
        if (serverDevice == null) {
            FsLogger.log("No server found for group " + group.mGroupName + " " + group.mGroupId, LogLevel.Error);
        } else if (!isMultiroomVersionCompatible(device, serverDevice)) {
            result = MultiroomOperationResult.OperationResult.DIFFERENT_MR_VERSION_ERR;
        } else if (serverDevice.mRadio.getNodeSyncSetter(new NodeMultiroomGroupAddClient(device.mMultiroomUDN)).set()) {
            result = MultiroomOperationResult.OperationResult.SUCCESS;
            device.mGroupName = group.mGroupName;
            device.mGroupId = group.mGroupId;
            device.mGroupRole = BaseMultiroomGroupState.Ord.CLIENT;
            if (device.mRadio != null) {
                try {
                    Thread.sleep(WAIT_BEFORE_GET_CLIENT_ID_MS);
                } catch (InterruptedException e) {
                }
                NodeMultiroomDeviceClientIndex clientIdNode = (NodeMultiroomDeviceClientIndex) device.mRadio.getNodeSyncGetter(NodeMultiroomDeviceClientIndex.class, true).get();
                if (clientIdNode != null) {
                    device.mClientId = clientIdNode.getValue().longValue();
                } else {
                    device.mClientId = 255;
                }
            }
        }
        opResult.mDevice = device;
        opResult.mOperationResult = result;
        return opResult;
    }

    public boolean destroyGroup(MultiroomGroupModel group) {
        boolean destroyedOk = false;
        if (group != null) {
            FsLogger.log("Destroy group " + group.mGroupName + " " + group.mGroupId, LogLevel.Warning);
            MultiroomDeviceModel serverDevice = this.mMultiroomManager.findServerForGroup(group);
            if (serverDevice != null) {
                destroyedOk = serverDevice.mRadio.getNodeSyncSetter(new NodeMultiroomGroupDestroy(BaseMultiroomGroupDestroy.Ord.DESTROY)).set();
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    ThrowableExtension.printStackTrace(e);
                }
            }
        }
        return destroyedOk;
    }

    private boolean isMultiroomVersionCompatible(MultiroomDeviceModel device1, MultiroomDeviceModel device2) {
        if (device1.mRadio == null || device2.mRadio == null) {
            return false;
        }
        String versionDevice1 = device1.mRadio.getMultiroomVersion();
        String versionDevice2 = device2.mRadio.getMultiroomVersion();
        if (versionDevice1 == null || versionDevice2 == null) {
            return false;
        }
        return versionDevice1.equals(versionDevice2);
    }

    private MultiroomOperationResult createGroupAndAddDevice(MultiroomDeviceModel device, MultiroomGroupModel group) {
        MultiroomOperationResult opResult = new MultiroomOperationResult();
        MultiroomOperationResult.OperationResult result = MultiroomOperationResult.OperationResult.CREATE_GROUP_ERR;
        Radio radio = device.mRadio;
        FsLogger.log("createGroupAndAddDevice: " + group.mGroupName + " for " + radio);
        if (radio != null) {
            if (!isCurrentModeStreamable(radio)) {
                result = MultiroomOperationResult.OperationResult.STREAMABLE_MODE_NEEDED_ERR;
            } else if (radio.getNodeSyncSetter(new NodeMultiroomGroupCreate(group.mGroupName)).set()) {
                result = MultiroomOperationResult.OperationResult.SUCCESS;
                device.mGroupName = group.mGroupName;
                device.mGroupRole = BaseMultiroomGroupState.Ord.SERVER;
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    ThrowableExtension.printStackTrace(e);
                }
                NodeMultiroomGroupId groupIdNode = (NodeMultiroomGroupId) radio.getNodeSyncGetter(NodeMultiroomGroupId.class, true).get();
                if (groupIdNode != null) {
                    device.mGroupId = groupIdNode.getValue();
                } else {
                    device.mGroupId = "";
                }
            }
        }
        opResult.mDevice = device;
        opResult.mOperationResult = result;
        return opResult;
    }

    private boolean isCurrentModeStreamable(Radio radio) {
        NodeMultiroomGroupStreamable streamableNode = (NodeMultiroomGroupStreamable) radio.getNodeSyncGetter(NodeMultiroomGroupStreamable.class, true).get();
        return streamableNode != null && streamableNode.getValueEnum() == BaseMultiroomGroupStreamable.Ord.TRUE;
    }

    public long getMaxNumClients() {
        long maxClients = 0;
        Radio radio = this.mNetRemoteManager.getCurrentRadio();
        if (!this.mNetRemoteManager.checkConnection(radio)) {
            return 0;
        }
        NodeMultiroomCapsMaxClients maxClientsNode = (NodeMultiroomCapsMaxClients) radio.getNodeSyncGetter(NodeMultiroomCapsMaxClients.class).get();
        if (maxClientsNode != null) {
            maxClients = maxClientsNode.getValue().longValue();
        }
        return maxClients;
    }

    public boolean makeClientIntoServer(Radio radio) {
        FsLogger.log("makeClientIntoServer " + radio);
        return radio.getNodeSyncSetter(new NodeMultiroomGroupState(BaseMultiroomGroupState.Ord.SERVER)).set();
    }

    public void sendSingleGroupCommand(Radio radio, boolean checked) {
        BaseMultiroomSinglegroupState.Ord ord = checked ? BaseMultiroomSinglegroupState.Ord.MULTIROOM : BaseMultiroomSinglegroupState.Ord.SINGLE;
        if (radio != null) {
            radio.setNode((NodeInfo) new NodeMultiroomSinglegroupState(ord), false);
        }
    }
}
