package com.frontier_silicon.components.multiroom;

import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomGroupState;
import com.frontier_silicon.NetRemoteLib.Node.NodeE8;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomClientStatus0;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomClientStatus1;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomClientStatus2;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomClientStatus3;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomDeviceListAllVersion;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomDeviceServerStatus;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomGroupAttachedClients;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomGroupId;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomGroupState;
import com.frontier_silicon.NetRemoteLib.Radio.INodeNotificationCallback;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.components.multiroom.MultiroomOperationResult;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

public class MultiroomGroupManager {
    private static final long MAX_WAIT_TIME_DEVICE_LIST_ALL_NOTIF_MS = 5000;
    public static final String NO_GROUP_ID = "";
    public static final String NO_GROUP_NAME = "";
    public static final String NO_MR_GROUP_ID = "NON_MR_GROUP_ID";
    public static final String NO_MR_GROUP_NAME = "STANDALONE_DEVICES";
    public static final long SERVER_NUM_ID = 255;
    public static final String STEREO_SECONDARY_GROUP_ID = "STEREO_SECONDARY_GROUP_ID";
    public static final String STEREO_SECONDARY_GROUP_NAME = "STEREO_SECONDARY_GROUP";
    public static final String TEMP_GROUP_ID = "TEMP_ID";
    public static final long WAIT_TIME_MS = 500;
    private static MultiroomGroupManager mInstance = null;
    private long mDeviceListAllVersion;
    private List<IMultiroomGroupingListener> mListeners;
    private MultiroomListUtil mMultiroomListUtil;
    private INodeNotificationCallback mMultiroomNodesNotifListener;
    private MultiroomOperationsUtil mMultiroomOpUtil;
    private MultiroomVolumeUtil mMultiroomVolUtil;
    private NetRemoteManager mNetRemoteManager;
    /* access modifiers changed from: private */
    public boolean mOperationInProgressBlockRescan;

    public static MultiroomGroupManager getInstance() {
        if (mInstance == null) {
            mInstance = new MultiroomGroupManager();
        }
        return mInstance;
    }

    private MultiroomGroupManager() {
        this.mNetRemoteManager = null;
        this.mDeviceListAllVersion = -1;
        this.mListeners = null;
        this.mOperationInProgressBlockRescan = false;
        this.mMultiroomOpUtil = null;
        this.mMultiroomListUtil = null;
        this.mMultiroomVolUtil = null;
        this.mListeners = new CopyOnWriteArrayList();
        this.mOperationInProgressBlockRescan = false;
    }

    public void init(NetRemoteManager netRemoteManager) {
        this.mNetRemoteManager = netRemoteManager;
        this.mMultiroomOpUtil = new MultiroomOperationsUtil(this, this.mNetRemoteManager);
        this.mMultiroomListUtil = new MultiroomListUtil(this, this.mNetRemoteManager);
        this.mMultiroomVolUtil = new MultiroomVolumeUtil(this, this.mNetRemoteManager);
    }

    public boolean listIsEmpty() {
        return this.mMultiroomListUtil.listIsEmpty();
    }

    public boolean addListener(IMultiroomGroupingListener listener) {
        return !this.mListeners.contains(listener) && this.mListeners.add(listener);
    }

    public boolean removeListener(IMultiroomGroupingListener listener) {
        return this.mListeners.remove(listener);
    }

    private void notifyListenerOnUpdate() {
        for (IMultiroomGroupingListener listener : this.mListeners) {
            listener.onGroupingUpdate();
        }
    }

    public boolean rescanMultiroomGroupsAndDevices(boolean forceRescan) {
        if (this.mOperationInProgressBlockRescan) {
            return false;
        }
        this.mOperationInProgressBlockRescan = true;
        if (forceRescan) {
            try {
                this.mNetRemoteManager.getNetRemote().getDiscoveryService().rescan();
                clearDevicesList();
            } catch (Throwable th) {
                this.mOperationInProgressBlockRescan = false;
                throw th;
            }
        }
        updateAllRadiosAndGroups();
        notifyListenerOnUpdate();
        this.mOperationInProgressBlockRescan = false;
        return true;
    }

    public void recreateGroupsAndDevicesSync() {
        FsLogger.log("recreateGroupsAndDevicesSync", LogLevel.Info);
        updateAllRadiosAndGroups();
        notifyListenerOnUpdate();
    }

    public MultiroomDeviceModel findServerForGroup(MultiroomGroupModel group) {
        for (MultiroomDeviceModel device : this.mMultiroomListUtil.getAllDevicesForGroup(group)) {
            if (device.isServer()) {
                return device;
            }
        }
        return null;
    }

    public boolean isCurrentDeviceInGroup(String groupId) {
        String currentGroupId = getCurrentGroupId();
        if (currentGroupId == null) {
            return false;
        }
        return currentGroupId.equalsIgnoreCase(groupId);
    }

    public boolean connectToRadio(Radio radio, boolean failSilently) {
        boolean connectedOk;
        if (radio == null) {
            return false;
        }
        FsLogger.log("try connect to radio " + radio);
        this.mNetRemoteManager.connectToRadio(radio, true, true, failSilently);
        Radio currentRadio = this.mNetRemoteManager.getCurrentRadio();
        if (currentRadio == null || !currentRadio.getUDN().equals(radio.getUDN())) {
            connectedOk = false;
        } else {
            connectedOk = true;
        }
        if (connectedOk) {
            FsLogger.log("Connected to another radio: " + this.mNetRemoteManager.getCurrentRadio(), LogLevel.Info);
            rescanMultiroomGroupsAndDevices(false);
            registerNotifCallback();
            return connectedOk;
        }
        FsLogger.log("Connected to another radio error", LogLevel.Error);
        return false;
    }

    public long getMaxVolumeSteps() {
        return this.mMultiroomVolUtil.getVolumeSteps();
    }

    public synchronized void updateAllRadiosAndGroups() {
        this.mMultiroomListUtil.updateAllRadiosAndGroups();
    }

    public long getNumClientsForCurrentGroup() {
        long numClients;
        Radio radio = this.mNetRemoteManager.getCurrentRadio();
        if (!this.mNetRemoteManager.checkConnection(radio)) {
            return 0;
        }
        NodeMultiroomGroupAttachedClients groupNumClientsNode = (NodeMultiroomGroupAttachedClients) radio.getNodeSyncGetter(NodeMultiroomGroupAttachedClients.class).get();
        if (groupNumClientsNode != null) {
            numClients = groupNumClientsNode.getValue().longValue();
        } else {
            numClients = 0;
        }
        return numClients;
    }

    public List<MultiroomDeviceModel> getGroupOfRadio(Radio radio) {
        NodeMultiroomGroupId groupIdNode = (NodeMultiroomGroupId) radio.getNodeSyncGetter(NodeMultiroomGroupId.class).get();
        if (groupIdNode != null) {
            return this.mMultiroomListUtil.getAllDevicesForGroupId(groupIdNode.getValue());
        }
        return new ArrayList();
    }

    public String getCurrentGroupName() {
        MultiroomDeviceModel currentDeviceModel = getCurrentSelectedDevice();
        if (currentDeviceModel == null || !this.mNetRemoteManager.checkConnection(currentDeviceModel.mRadio)) {
            return "";
        }
        return currentDeviceModel.mGroupName;
    }

    public String getCurrentGroupId() {
        MultiroomDeviceModel currentDeviceModel = getCurrentSelectedDevice();
        if (currentDeviceModel != null) {
            return currentDeviceModel.mGroupId;
        }
        return "";
    }

    public MultiroomDeviceModel getServerDeviceFromGroupId(String groupId) {
        return findServerForGroup(findGroup(groupId));
    }

    public String getClientFriendlyName(long clientId) {
        MultiroomDeviceModel clientDeviceModel = findClient(clientId);
        if (clientDeviceModel == null || clientDeviceModel.mRadio == null) {
            return "";
        }
        return clientDeviceModel.mRadio.getFriendlyName();
    }

    public MultiroomDeviceModel findClient(long clientId) {
        MultiroomGroupModel group = findGroup(getCurrentGroupId());
        if (group != null) {
            for (MultiroomDeviceModel device : this.mMultiroomListUtil.getAllDevicesForGroup(group)) {
                if (device.mClientId == clientId) {
                    return device;
                }
            }
        }
        return null;
    }

    public boolean isUngroupedDevicesGroup(String groupId) {
        return "".equals(groupId) || NO_MR_GROUP_ID.equals(groupId);
    }

    public boolean isSecondaryStereoGroup(String groupId) {
        return STEREO_SECONDARY_GROUP_ID.equals(groupId);
    }

    public boolean isCurrentDeviceInAnyMultiroomGroup() {
        MultiroomDeviceModel currentDeviceModel = getCurrentSelectedDevice();
        if (currentDeviceModel == null) {
            return false;
        }
        if ((currentDeviceModel.mGroupRole == BaseMultiroomGroupState.Ord.SERVER || currentDeviceModel.mGroupRole == BaseMultiroomGroupState.Ord.CLIENT) && !isUngroupedDevicesGroup(currentDeviceModel.mGroupId) && !isSecondaryStereoGroup(currentDeviceModel.mGroupId)) {
            return true;
        }
        return false;
    }

    public BaseMultiroomGroupState.Ord getCurrentDeviceGroupRole() {
        MultiroomDeviceModel currentRadioDevice = getCurrentSelectedDevice();
        if (currentRadioDevice == null) {
            return BaseMultiroomGroupState.Ord.NO_GROUP;
        }
        return currentRadioDevice.mGroupRole;
    }

    public MultiroomOperationResult destroyGroup(String groupId) {
        FsLogger.log("Destroy group id: " + groupId);
        MultiroomGroupModel group = findGroup(groupId);
        boolean destroyedOk = this.mMultiroomOpUtil.destroyGroup(group);
        updateAllRadiosAndGroups();
        MultiroomOperationResult opResult = new MultiroomOperationResult();
        opResult.mGroup = group;
        if (destroyedOk) {
            opResult.mOperationResult = MultiroomOperationResult.OperationResult.SUCCESS;
        } else {
            opResult.mOperationResult = MultiroomOperationResult.OperationResult.DESTROY_GROUP_ERR;
        }
        return opResult;
    }

    public List<MultiroomItemModel> getItemModelsFromCurrentGroup() {
        return this.mMultiroomListUtil.getItemModelsFromCurrentGroup();
    }

    public List<MultiroomDeviceModel> getDeviceModelsFromCurrentGroup() {
        return this.mMultiroomListUtil.getDeviceModelsFromCurrentGroup();
    }

    public boolean isGroupNameDuplicated(String groupName) {
        return this.mMultiroomListUtil.isGroupNameDuplicated(groupName);
    }

    public MultiroomGroupModel findGroup(String groupId) {
        return this.mMultiroomListUtil.findGroup(groupId);
    }

    public List<MultiroomDeviceModel> getAllDevicesForGroupId(String groupId) {
        return this.mMultiroomListUtil.getAllDevicesForGroupId(groupId);
    }

    public List<MultiroomDeviceModel> getAllDevicesForGroup(MultiroomGroupModel groupModel) {
        return this.mMultiroomListUtil.getAllDevicesForGroup(groupModel);
    }

    public int getNumDevicesInGroup(String groupId) {
        return getAllDevicesForGroupId(groupId).size();
    }

    public List<MultiroomItemModel> getFlatGroupDeviceList() {
        return this.mMultiroomListUtil.getFlatGroupDeviceList();
    }

    public MultiroomDeviceModel getCurrentSelectedDevice() {
        return this.mMultiroomListUtil.getSelectedDevice();
    }

    public void setVolume(int volume, long clientId, boolean forceUpdate) {
        this.mMultiroomVolUtil.setVolume(volume, clientId, forceUpdate);
    }

    private void setVolumeInSteps(int volume, int clientId, boolean forceUpdate) {
        this.mMultiroomVolUtil.setVolumeInSteps(volume, (long) clientId, forceUpdate);
    }

    public void initVolumeSteps() {
        this.mMultiroomVolUtil.updateVolumeSteps();
    }

    public int getVolume(long clientId) {
        return this.mMultiroomVolUtil.getVolume(clientId);
    }

    private int getVolumeInSteps(long clientId) {
        return this.mMultiroomVolUtil.getVolumeInSteps(clientId);
    }

    public int getMainVolume() {
        if (isCurrentDeviceInAnyMultiroomGroup()) {
            return getVolume(-1);
        }
        return getVolume(255);
    }

    public void setMainVolume(int volume, boolean forceUpdate) {
        if (isCurrentDeviceInAnyMultiroomGroup()) {
            setVolume(volume, -1, forceUpdate);
        } else {
            setVolume(volume, 255, forceUpdate);
        }
    }

    public int getMainVolumeInSteps() {
        if (isCurrentDeviceInAnyMultiroomGroup()) {
            return getVolumeInSteps(-1);
        }
        return getVolumeInSteps(255);
    }

    public void setMainVolumeInSteps(int volume, boolean forceUpdate) {
        if (isCurrentDeviceInAnyMultiroomGroup()) {
            setVolumeInSteps(volume, -1, forceUpdate);
        } else {
            setVolumeInSteps(volume, 255, forceUpdate);
        }
    }

    public boolean getMute(long clientId) {
        return this.mMultiroomVolUtil.getMute(clientId);
    }

    public void setMute(boolean mute, long clientId) {
        this.mMultiroomVolUtil.setMute(mute, clientId);
    }

    public boolean getMainMute() {
        if (isCurrentDeviceInAnyMultiroomGroup()) {
            return getMute(-1);
        }
        return getMute(255);
    }

    public long getMaxNumClients() {
        return this.mMultiroomOpUtil.getMaxNumClients();
    }

    private void deregisterNodesNotificationListener() {
        if (this.mMultiroomNodesNotifListener != null) {
            Radio radio = this.mNetRemoteManager.getCurrentRadio();
            if (this.mNetRemoteManager.checkConnection(radio)) {
                radio.removeNotificationListener(this.mMultiroomNodesNotifListener);
            }
        }
    }

    public void registerNotifCallback() {
        Radio radio = this.mNetRemoteManager.getCurrentRadio();
        if (this.mNetRemoteManager.checkConnection(radio)) {
            deregisterNodesNotificationListener();
            this.mMultiroomNodesNotifListener = new INodeNotificationCallback() {
                public void onNodeUpdated(final NodeInfo node) {
                    if (node instanceof NodeMultiroomDeviceListAllVersion) {
                        if (!MultiroomGroupManager.this.mOperationInProgressBlockRescan) {
                            new Thread(new Runnable() {
                                public void run() {
                                    MultiroomGroupManager.this.onDeviceListAllVersionChanged((NodeMultiroomDeviceListAllVersion) node);
                                }
                            }, "UpdateDeviceListAllThread").start();
                        }
                    } else if (node instanceof NodeMultiroomClientStatus0) {
                        MultiroomGroupManager.this.onClientStatusChanged(node, 0);
                    } else if (node instanceof NodeMultiroomClientStatus1) {
                        MultiroomGroupManager.this.onClientStatusChanged(node, 1);
                    } else if (node instanceof NodeMultiroomClientStatus2) {
                        MultiroomGroupManager.this.onClientStatusChanged(node, 2);
                    } else if (node instanceof NodeMultiroomClientStatus3) {
                        MultiroomGroupManager.this.onClientStatusChanged(node, 3);
                    } else if (node instanceof NodeMultiroomDeviceServerStatus) {
                        MultiroomGroupManager.this.onServerStatusChanged((NodeMultiroomDeviceServerStatus) node);
                    } else if (node instanceof NodeMultiroomGroupState) {
                        new Thread(new Runnable() {
                            public void run() {
                                MultiroomGroupManager.this.onGroupStateChanged((NodeMultiroomGroupState) node);
                            }
                        }, "UpdateDeviceListAllThread").start();
                    }
                }
            };
            radio.addNotificationListener(this.mMultiroomNodesNotifListener);
        }
    }

    /* access modifiers changed from: private */
    public void onGroupStateChanged(NodeMultiroomGroupState groupStateNode) {
        MultiroomDeviceModel currentDeviceModel = getCurrentSelectedDevice();
        if (!(currentDeviceModel == null || currentDeviceModel.mServerStatus == groupStateNode.getValue().longValue())) {
            currentDeviceModel.mServerStatus = groupStateNode.getValue().longValue();
        }
        refreshAll();
        FsLogger.log("NodeMultiroomGroupState changed " + groupStateNode.toString(), LogLevel.Info);
    }

    /* access modifiers changed from: private */
    public void onServerStatusChanged(NodeMultiroomDeviceServerStatus serverStatusNode) {
        MultiroomDeviceModel currentDeviceModel = getCurrentSelectedDevice();
        if (currentDeviceModel != null && currentDeviceModel.mServerStatus != serverStatusNode.getValue().longValue()) {
            currentDeviceModel.mServerStatus = serverStatusNode.getValue().longValue();
            notifyListenerOnUpdate();
        }
    }

    /* access modifiers changed from: private */
    public void onDeviceListAllVersionChanged(NodeMultiroomDeviceListAllVersion versionNode) {
        if (this.mDeviceListAllVersion != versionNode.getValue().longValue()) {
            this.mDeviceListAllVersion = versionNode.getValue().longValue();
            refreshAll();
        }
        FsLogger.log("NodeMultiroomDeviceListAllVersion changed " + versionNode.toString(), LogLevel.Warning);
    }

    private void refreshAll() {
        int count = 0;
        while (this.mOperationInProgressBlockRescan && ((long) count) < 10) {
            try {
                Thread.sleep(500);
                count++;
            } catch (InterruptedException e) {
            }
        }
        if (!this.mOperationInProgressBlockRescan) {
            this.mOperationInProgressBlockRescan = true;
            try {
                updateAllRadiosAndGroups();
                notifyListenerOnUpdate();
            } finally {
                this.mOperationInProgressBlockRescan = false;
            }
        }
    }

    /* access modifiers changed from: private */
    public void onClientStatusChanged(NodeInfo node, int clientId) {
        NodeE8<?> nodeEnum = (NodeE8) node;
        FsLogger.log("NodeMultiroomClientStatus" + clientId + " changed " + node.toString(), LogLevel.Warning);
        MultiroomDeviceModel clientDevice = findClient((long) clientId);
        if (clientDevice != null) {
            clientDevice.mSyncStatus = nodeEnum.getValue().longValue();
            notifyListenerOnUpdate();
        }
    }

    public boolean isTempGroup(String groupId) {
        return TEMP_GROUP_ID.equals(groupId);
    }

    public boolean isOperationInProgress() {
        return this.mOperationInProgressBlockRescan;
    }

    public void setOperationInProgress(boolean inProgress) {
        this.mOperationInProgressBlockRescan = inProgress;
    }

    public MultiroomOperationResult addDeviceToGroup(MultiroomDeviceModel device, MultiroomGroupModel group) {
        MultiroomGroupModel oldGroup = new MultiroomGroupModel();
        oldGroup.mGroupName = device.mGroupName;
        oldGroup.mGroupId = device.mOldGroupId;
        updateDeviceListBeforeRemovingServer(device, group);
        MultiroomOperationResult opResult = this.mMultiroomOpUtil.performMultiroomOperation(device, group);
        if (opResult.mOperationResult == MultiroomOperationResult.OperationResult.SUCCESS) {
            if (!"".equals(group.mGroupId)) {
                this.mMultiroomListUtil.addDeviceToMap(device);
            } else {
                this.mMultiroomListUtil.removeDeviceFromGroupMap(device, oldGroup);
            }
        }
        return opResult;
    }

    private void updateDeviceListBeforeRemovingServer(MultiroomDeviceModel device, MultiroomGroupModel group) {
        boolean isRemoveOp = "".equals(group.mGroupId) || NO_MR_GROUP_ID.equals(group.mGroupId);
        if (device.isServer() && isRemoveOp) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
            }
            updateAllRadiosAndGroups();
        }
    }

    private void clearDevicesList() {
        this.mMultiroomListUtil.clearDevicesList();
    }

    public MultiroomDeviceModel getDeviceByUdn(String udn) {
        return this.mMultiroomListUtil.getDeviceByUdn(udn);
    }

    public MultiroomDeviceModel getAnyDeviceFromGroupId(String groupId) {
        List<MultiroomDeviceModel> multiroomDeviceModels = this.mMultiroomListUtil.getAllDevicesForGroupId(groupId);
        if (multiroomDeviceModels.size() > 0) {
            return multiroomDeviceModels.get(0);
        }
        return null;
    }

    public Radio getServerOrUngroupedRadio(MultiroomDeviceModel deviceModel) {
        if (deviceModel == null) {
            FsLogger.log("Received deviceModel was null in getServerOrUngroupedRadio");
            return null;
        } else if (isUngroupedDevicesGroup(deviceModel.mGroupId) || deviceModel.mGroupRole == BaseMultiroomGroupState.Ord.SERVER) {
            return deviceModel.mRadio;
        } else {
            MultiroomDeviceModel serverDeviceModel = getServerDeviceFromGroupId(deviceModel.mGroupId);
            if (serverDeviceModel != null) {
                return serverDeviceModel.mRadio;
            }
            return null;
        }
    }

    public Set<MultiroomGroupModel> getGroupsFromDeviceMap() {
        return this.mMultiroomListUtil.getGroupsFromDeviceMap();
    }

    public void sendSingleGroupCommand(Radio radio, boolean checked) {
        this.mMultiroomOpUtil.sendSingleGroupCommand(radio, checked);
    }

    public List<MultiroomDeviceModel> getAllMultiroomDeviceModels() {
        return this.mMultiroomListUtil.getAllMultiroomDeviceModels();
    }
}
