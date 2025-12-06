package com.frontier_silicon.components.multiroom;

import android.text.TextUtils;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomClientStatus0;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomDeviceServerStatus;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomGroupState;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public class MultiroomListUtil {
    private static final String MULTIROOM_UDN_PREFIX = "46C19E4A-472B-11E1-9F67-";
    private HashMap<MultiroomGroupModel, List<MultiroomDeviceModel>> mGroupDeviceMap;
    private final Object mLock = new Object();
    private MultiroomGroupManager mMultiroomManager;
    private NetRemoteManager mNetRemoteManager;

    public MultiroomListUtil(MultiroomGroupManager multiroomManager, NetRemoteManager netRemoteManager) {
        this.mMultiroomManager = multiroomManager;
        this.mNetRemoteManager = netRemoteManager;
        this.mGroupDeviceMap = new HashMap<>();
    }

    public Set<MultiroomGroupModel> getGroupsFromDeviceMap() {
        Set<MultiroomGroupModel> groupsList = new HashSet<>();
        synchronized (this.mLock) {
            groupsList.addAll(this.mGroupDeviceMap.keySet());
        }
        return groupsList;
    }

    public List<MultiroomDeviceModel> getAllMultiroomDeviceModels() {
        List<MultiroomDeviceModel> allDeviceModels = new ArrayList<>();
        for (MultiroomGroupModel groupModel : getGroupsFromDeviceMap()) {
            List<MultiroomDeviceModel> deviceModels = this.mGroupDeviceMap.get(groupModel);
            if (deviceModels != null) {
                synchronized (this.mLock) {
                    allDeviceModels.addAll(deviceModels);
                }
            }
        }
        return allDeviceModels;
    }

    public MultiroomDeviceModel getSelectedDevice() {
        Radio currentRadio = this.mNetRemoteManager.getCurrentRadio();
        if (currentRadio != null) {
            return getDeviceByUdn(currentRadio.getUDN());
        }
        return null;
    }

    public List<MultiroomItemModel> getFlatGroupDeviceList() {
        List<MultiroomItemModel> groupsAndDevicesFlatList = new ArrayList<>();
        MultiroomGroupModel secondaryStereoGroupModel = null;
        for (MultiroomGroupModel group : new ArrayList<>(getGroupsFromDeviceMap())) {
            if (this.mMultiroomManager.isUngroupedDevicesGroup(group.mGroupId)) {
                for (MultiroomDeviceModel device : getAllDevicesForGroup(group)) {
                    if (device.mRadio != null) {
                        groupsAndDevicesFlatList.add(new MultiroomItemModel(device));
                    }
                }
            } else if (this.mMultiroomManager.isSecondaryStereoGroup(group.mGroupId)) {
                secondaryStereoGroupModel = group;
            } else {
                MultiroomItemModel groupItem = new MultiroomItemModel(group.mGroupName, group.mGroupId, getOrderedDevicesForGroup(group));
                if (groupItem.getGroupName() == null || groupItem.getGroupId() == null || groupItem.getGroupId().isEmpty() || groupItem.getGroupName().isEmpty()) {
                    FsLogger.log("GroupItem removed: " + groupItem.toString());
                } else {
                    groupsAndDevicesFlatList.add(groupItem);
                }
            }
        }
        markMissingStereoSpeakers(secondaryStereoGroupModel, groupsAndDevicesFlatList);
        Collections.sort(groupsAndDevicesFlatList, new Comparator<MultiroomItemModel>() {
            public int compare(MultiroomItemModel lhs, MultiroomItemModel rhs) {
                String lhsString = lhs.toString();
                if (lhsString == null) {
                    return 1;
                }
                if (rhs.toString() == null) {
                    return -1;
                }
                if (lhs.getType() == rhs.getType()) {
                    return lhsString.compareToIgnoreCase(rhs.toString());
                }
                if (lhs.getType() >= rhs.getType()) {
                    return -1;
                }
                return 1;
            }
        });
        return groupsAndDevicesFlatList;
    }

    private void markMissingStereoSpeakers(MultiroomGroupModel secondaryStereoGroupModel, List<MultiroomItemModel> groupsAndDevicesFlatList) {
        List<MultiroomDeviceModel> secondaryDeviceModels = getAllDevicesForGroup(secondaryStereoGroupModel);
        HashMap<String, MultiroomDeviceModel> secondaryStereoSpeakersForAdding = new HashMap<>();
        for (MultiroomDeviceModel secondaryDeviceModel : secondaryDeviceModels) {
            secondaryStereoSpeakersForAdding.put(secondaryDeviceModel.mStereoSystemId, secondaryDeviceModel);
        }
        for (MultiroomItemModel multiroomItemModel : groupsAndDevicesFlatList) {
            if (multiroomItemModel.getIsGroupHeader()) {
                for (MultiroomDeviceModel deviceModel : multiroomItemModel.getFrozenMultiroomDeviceModels()) {
                    markPrimaryAsFaultyOrRemoveSecondary(deviceModel, secondaryStereoSpeakersForAdding);
                }
            } else {
                markPrimaryAsFaultyOrRemoveSecondary(multiroomItemModel.getDeviceModel(), secondaryStereoSpeakersForAdding);
            }
        }
        for (MultiroomDeviceModel secondaryDeviceModel2 : secondaryStereoSpeakersForAdding.values()) {
            secondaryDeviceModel2.mIsIncompleteStereoSystem = true;
            groupsAndDevicesFlatList.add(new MultiroomItemModel(secondaryDeviceModel2));
        }
    }

    private void markPrimaryAsFaultyOrRemoveSecondary(MultiroomDeviceModel deviceModel, HashMap<String, MultiroomDeviceModel> secondaryStereoSpeakersForAdding) {
        if (!deviceModel.isPrimaryStereo()) {
            return;
        }
        if (secondaryStereoSpeakersForAdding.containsKey(deviceModel.mStereoSystemId)) {
            secondaryStereoSpeakersForAdding.remove(deviceModel.mStereoSystemId);
            deviceModel.mIsIncompleteStereoSystem = false;
            return;
        }
        deviceModel.mIsIncompleteStereoSystem = true;
    }

    private List<MultiroomDeviceModel> getOrderedDevicesForGroup(MultiroomGroupModel multiroomGroupModel) {
        List<MultiroomDeviceModel> deviceList = getAllDevicesForGroup(multiroomGroupModel);
        Collections.sort(deviceList, new Comparator<MultiroomDeviceModel>() {
            public int compare(MultiroomDeviceModel lhs, MultiroomDeviceModel rhs) {
                if (lhs.mGroupRole == BaseMultiroomGroupState.Ord.SERVER) {
                    return -1;
                }
                if (rhs.mGroupRole == BaseMultiroomGroupState.Ord.SERVER) {
                    return 1;
                }
                if (lhs.mRadio == null || rhs.mRadio == null) {
                    return 0;
                }
                return lhs.toString().compareToIgnoreCase(rhs.toString());
            }
        });
        return deviceList;
    }

    public List<MultiroomItemModel> getItemModelsFromCurrentGroup() {
        List<MultiroomItemModel> array = new ArrayList<>();
        MultiroomDeviceModel currentDeviceModel = getSelectedDevice();
        if (currentDeviceModel == null) {
            return array;
        }
        String groupId = currentDeviceModel.mGroupId;
        if (!"".equals(groupId)) {
            return getItemsFromGroup(groupId);
        }
        MultiroomItemModel itemModel = getItemModelOfCurrentDevice();
        if (itemModel == null) {
            return array;
        }
        array.add(itemModel);
        return array;
    }

    private MultiroomItemModel getItemModelOfCurrentDevice() {
        List<MultiroomItemModel> allItems = getFlatGroupDeviceList();
        MultiroomDeviceModel currentDeviceModel = getSelectedDevice();
        if (currentDeviceModel == null) {
            return null;
        }
        for (int i = 0; i < allItems.size(); i++) {
            MultiroomItemModel item = allItems.get(i);
            if (item.getGroupId().contentEquals(currentDeviceModel.mGroupId) && item.getRadio() != null && item.getRadio().getFriendlyName().contentEquals(currentDeviceModel.mRadio.getFriendlyName())) {
                return item;
            }
        }
        return null;
    }

    private List<MultiroomItemModel> getItemsFromGroup(String groupId) {
        List<MultiroomDeviceModel> allDevicesInGroup = getAllDevicesForGroupId(groupId);
        List<MultiroomItemModel> itemsFromGroup = new ArrayList<>();
        for (MultiroomDeviceModel device : allDevicesInGroup) {
            MultiroomItemModel item = new MultiroomItemModel(device);
            if (item.getGroupId().equals(groupId) && !item.getIsGroupHeader()) {
                itemsFromGroup.add(item);
            }
        }
        return itemsFromGroup;
    }

    public void clearDevicesList() {
        synchronized (this.mLock) {
            this.mGroupDeviceMap.clear();
        }
    }

    public void addDeviceToMap(MultiroomDeviceModel device) {
        addDeviceToMap(device, this.mGroupDeviceMap);
    }

    private void addDeviceToMap(MultiroomDeviceModel device, HashMap<MultiroomGroupModel, List<MultiroomDeviceModel>> groupDeviceMap) {
        if (device != null) {
            MultiroomGroupModel group = new MultiroomGroupModel();
            group.mGroupName = device.mGroupName;
            group.mGroupId = device.mGroupId;
            if (device.mRadio != null && TextUtils.isEmpty(device.mMultiroomUDN)) {
                device.mMultiroomUDN = getMultiroomUDN(device.mRadio.getUDN());
            }
            List<MultiroomDeviceModel> devicesList = groupDeviceMap.get(group);
            if (devicesList == null) {
                devicesList = new ArrayList<>();
            }
            synchronized (this.mLock) {
                if (!isDeviceInList(device, devicesList)) {
                    devicesList.add(device);
                    groupDeviceMap.put(group, devicesList);
                }
            }
        }
    }

    private String getMultiroomUDN(String ssdpUDN) {
        if (TextUtils.isEmpty(ssdpUDN)) {
            return "";
        }
        String[] udnParts = ssdpUDN.split("-");
        if (udnParts.length <= 0) {
            return "";
        }
        return MULTIROOM_UDN_PREFIX + udnParts[udnParts.length - 1];
    }

    public void removeDeviceFromGroupMap(MultiroomDeviceModel device, MultiroomGroupModel group) {
        List<MultiroomDeviceModel> devicesList = this.mGroupDeviceMap.get(group);
        if (devicesList != null) {
            synchronized (this.mLock) {
                if (isDeviceInList(device, devicesList)) {
                    devicesList.remove(device);
                    this.mGroupDeviceMap.put(group, devicesList);
                }
            }
        }
    }

    /* access modifiers changed from: protected */
    public MultiroomGroupModel findGroup(String groupId) {
        if (groupId != null) {
            for (MultiroomGroupModel group : getGroupsFromDeviceMap()) {
                if (groupId.equalsIgnoreCase(group.mGroupId)) {
                    return group;
                }
            }
        }
        return null;
    }

    public List<MultiroomDeviceModel> getAllDevicesForGroupId(String groupId) {
        return getAllDevicesForGroup(findGroup(groupId));
    }

    public List<MultiroomDeviceModel> getAllDevicesForGroup(MultiroomGroupModel groupModel) {
        List<MultiroomDeviceModel> devices;
        List<MultiroomDeviceModel> list = new ArrayList<>();
        if (!(groupModel == null || (devices = this.mGroupDeviceMap.get(groupModel)) == null)) {
            synchronized (this.mLock) {
                list.addAll(devices);
            }
        }
        return list;
    }

    public List<MultiroomDeviceModel> getDeviceModelsFromCurrentGroup() {
        List<MultiroomDeviceModel> list = new ArrayList<>();
        MultiroomDeviceModel currentDeviceModel = getSelectedDevice();
        if (currentDeviceModel != null) {
            String groupId = currentDeviceModel.mGroupId;
            if ("".equals(groupId)) {
                list.add(currentDeviceModel);
            } else {
                list.addAll(getAllDevicesForGroupId(groupId));
            }
        }
        return list;
    }

    private boolean isDeviceInList(MultiroomDeviceModel device, List<MultiroomDeviceModel> deviceList) {
        for (MultiroomDeviceModel dev : deviceList) {
            if (dev.mRadio.getUDN().equalsIgnoreCase(device.mRadio.getUDN())) {
                return true;
            }
        }
        return false;
    }

    public void addNonMultiroomDevicesToMap(List<Radio> radios, HashMap<MultiroomGroupModel, List<MultiroomDeviceModel>> groupDeviceMap) {
        for (Radio radio : radios) {
            if (!radio.isMultiroomCapable()) {
                addDeviceToMap(getNonMultiroomDeviceItemFromRadio(radio), groupDeviceMap);
            }
        }
    }

    private MultiroomDeviceModel getNonMultiroomDeviceItemFromRadio(Radio radio) {
        MultiroomDeviceModel device = new MultiroomDeviceModel(radio);
        device.mGroupName = MultiroomGroupManager.NO_MR_GROUP_NAME;
        device.mGroupId = MultiroomGroupManager.NO_MR_GROUP_ID;
        device.mGroupRole = BaseMultiroomGroupState.Ord.NO_GROUP;
        device.mSyncStatus = (long) BaseMultiroomClientStatus0.Ord.READY_TO_STREAM.ordinal();
        device.mServerStatus = (long) BaseMultiroomDeviceServerStatus.Ord.STREAM_PRESENTABLE.ordinal();
        return device;
    }

    public void addMultiroomDevicesFromDiscoveryToMap(List<Radio> radios, HashMap<MultiroomGroupModel, List<MultiroomDeviceModel>> groupDeviceMap) {
        for (Radio radio : radios) {
            if (radio.isMultiroomCapable() && getDeviceByUdn(radio.getUDN(), groupDeviceMap) == null) {
                addDeviceToMap(getMultiroomDeviceItemFromRadio(radio), groupDeviceMap);
            }
        }
    }

    private MultiroomDeviceModel getMultiroomDeviceItemFromRadio(Radio radio) {
        MultiroomDeviceModel device = new MultiroomDeviceModel(radio);
        device.mGroupName = "";
        device.mGroupId = "";
        device.mGroupRole = BaseMultiroomGroupState.Ord.NO_GROUP;
        device.mSyncStatus = (long) BaseMultiroomClientStatus0.Ord.READY_TO_STREAM.ordinal();
        device.mServerStatus = (long) BaseMultiroomDeviceServerStatus.Ord.STREAM_PRESENTABLE.ordinal();
        return device;
    }

    public boolean isGroupNameDuplicated(String groupName) {
        for (MultiroomGroupModel group : getGroupsFromDeviceMap()) {
            if (group != null && group.mGroupName != null && group.mGroupName.equalsIgnoreCase(groupName)) {
                return true;
            }
        }
        return false;
    }

    public boolean listIsEmpty() {
        return this.mGroupDeviceMap.size() == 0;
    }

    public boolean isStillCheckingRadios(List<Radio> radios) {
        for (Radio radio : radios) {
            if (!radio.isCheckingAvailability() && radio.isAvailable()) {
                return false;
            }
        }
        return true;
    }

    public void updateAllRadiosAndGroups() {
        List<Radio> radios = this.mNetRemoteManager.getRadios();
        showRadioListFromNetRemote_Debug(radios);
        HashMap<MultiroomGroupModel, List<MultiroomDeviceModel>> groupDeviceMap = new HashMap<>();
        if (isStillCheckingRadios(radios)) {
            FsLogger.log("updateAllRadiosAndGroups: still checking radios", LogLevel.Error);
            addNonMultiroomDevicesToMap(radios, groupDeviceMap);
            addMultiroomDevicesFromDiscoveryToMap(radios, groupDeviceMap);
        } else {
            FsLogger.log("updateAllRadiosAndGroups: all radios are available");
            addAllFoundDevices(radios, groupDeviceMap);
            addNonMultiroomDevicesToMap(radios, groupDeviceMap);
            addMultiroomDevicesFromDiscoveryToMap(radios, groupDeviceMap);
        }
        copyMultiroomDevicesToFinalContainer(groupDeviceMap);
    }

    private void copyMultiroomDevicesToFinalContainer(HashMap<MultiroomGroupModel, List<MultiroomDeviceModel>> groupDeviceMap) {
        synchronized (this.mLock) {
            this.mGroupDeviceMap.clear();
            this.mGroupDeviceMap.putAll(groupDeviceMap);
        }
    }

    private void addAllFoundDevices(List<Radio> radiosList, HashMap<MultiroomGroupModel, List<MultiroomDeviceModel>> groupDeviceMap) {
        List<MultiroomDeviceModel> deviceListAllResults = new DeviceListAllRetriever(radiosList, this.mMultiroomManager, this.mNetRemoteManager).getDeviceListAllResults();
        FsLogger.log(">>>>>> RADIOS from NodeMultiroomDeviceListAll", LogLevel.Warning);
        for (MultiroomDeviceModel deviceModel : deviceListAllResults) {
            FsLogger.log("   " + deviceModel.mFrozenIsAvailable + " group: " + deviceModel.mGroupName + " role: " + deviceModel.mGroupRole + " clientNum: " + deviceModel.mClientId + " " + deviceModel.mMultiroomUDN);
            addDeviceToMap(deviceModel, groupDeviceMap);
        }
    }

    private void showRadioListFromNetRemote_Debug(List<Radio> radios) {
        FsLogger.log(">>>>>> RADIOS", LogLevel.Warning);
        for (Radio radio : radios) {
            FsLogger.log("   " + radio + " mr: " + radio.isMultiroomCapable() + " " + radio.getDetailDescription() + " " + radio.getUDN());
        }
    }

    public MultiroomDeviceModel getDeviceByUdn(String udn) {
        return getDeviceByUdn(udn, this.mGroupDeviceMap);
    }

    private MultiroomDeviceModel getDeviceByUdn(String udn, HashMap<MultiroomGroupModel, List<MultiroomDeviceModel>> groupDeviceMap) {
        MultiroomDeviceModel device;
        synchronized (this.mLock) {
            Iterator<MultiroomGroupModel> it = groupDeviceMap.keySet().iterator();
            loop0:
            while (true) {
                if (!it.hasNext()) {
                    device = null;
                    break;
                }
                Iterator<MultiroomDeviceModel> it2 = groupDeviceMap.get(it.next()).iterator();
                while (true) {
                    if (it2.hasNext()) {
                        device = it2.next();
                        if (device.mRadio != null && this.mNetRemoteManager.matchUDN(udn, device.mRadio.getUDN())) {
                            break loop0;
                        }
                    }
                }
            }
        }
        return device;
    }
}
