package com.frontier_silicon.components.multiroom;

import android.text.TextUtils;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.List;

public class MultiroomItemModel {
    public static final int MultiroomGroup = 2;
    public static final int MultiroomSpeaker = 1;
    public static final int SimpleSpeaker = 0;
    public static final int SingleGroup = 4;
    public static final int SingleGroupSpeaker = 3;
    private MultiroomDeviceModel mDeviceModel;
    private String mGroupId;
    private String mGroupName;
    private boolean mIsGroupHeader;
    private List<MultiroomDeviceModel> mMultiroomDeviceModels;
    private int mMultiroomItemModelType;
    private Radio mRadio;

    @Retention(RetentionPolicy.SOURCE)
    public @interface MultiroomItemModelType {
    }

    public MultiroomItemModel(String groupName, String groupId, List<MultiroomDeviceModel> devicesList) {
        this.mIsGroupHeader = false;
        this.mRadio = null;
        this.mIsGroupHeader = true;
        this.mGroupName = groupName;
        this.mGroupId = groupId;
        this.mMultiroomDeviceModels = devicesList;
        if (this.mMultiroomDeviceModels.size() > 0) {
            this.mMultiroomItemModelType = this.mMultiroomDeviceModels.get(0).mRadio.isSG() ? 4 : 2;
        }
    }

    public MultiroomItemModel(MultiroomDeviceModel deviceModel) {
        int i = 0;
        this.mIsGroupHeader = false;
        this.mRadio = null;
        this.mDeviceModel = deviceModel;
        this.mIsGroupHeader = false;
        this.mGroupName = deviceModel.mGroupName;
        this.mGroupId = deviceModel.mGroupId;
        this.mRadio = deviceModel.mRadio;
        if (this.mRadio.isSG()) {
            this.mMultiroomItemModelType = 3;
        } else {
            this.mMultiroomItemModelType = this.mRadio.isMultiroomCapable() ? 1 : i;
        }
    }

    public boolean getIsGroupHeader() {
        return this.mIsGroupHeader;
    }

    public String getGroupName() {
        return this.mGroupName;
    }

    public String getGroupId() {
        return this.mGroupId;
    }

    public List<MultiroomDeviceModel> getFrozenMultiroomDeviceModels() {
        return this.mMultiroomDeviceModels;
    }

    public int getType() {
        return this.mMultiroomItemModelType;
    }

    public Radio getRadio() {
        return this.mRadio;
    }

    public MultiroomDeviceModel getDeviceModel() {
        return this.mDeviceModel;
    }

    public boolean getIsActive() {
        if (this.mIsGroupHeader) {
            return MultiroomGroupManager.getInstance().isCurrentDeviceInGroup(this.mGroupId);
        }
        Radio currentRadio = NetRemoteManager.getInstance().getCurrentRadio();
        if (currentRadio == null || this.mRadio == null) {
            return false;
        }
        return currentRadio.getSN().equals(this.mRadio.getSN());
    }

    public String toString() {
        if (this.mIsGroupHeader) {
            return this.mGroupName;
        }
        if (!this.mDeviceModel.isStereoCapable() || TextUtils.isEmpty(this.mDeviceModel.mStereoSystemName)) {
            return this.mRadio.getFriendlyName();
        }
        return this.mDeviceModel.mStereoSystemName;
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        MultiroomItemModel other = (MultiroomItemModel) obj;
        if (this.mGroupId == null) {
            if (other.mGroupId != null) {
                return false;
            }
        } else if (!this.mGroupId.equals(other.mGroupId)) {
            return false;
        }
        if (this.mMultiroomItemModelType != other.getType()) {
            return false;
        }
        if (this.mDeviceModel == null) {
            if (other.mDeviceModel != null) {
                return false;
            }
            return true;
        } else if (!this.mDeviceModel.equals(other.mDeviceModel)) {
            return false;
        } else {
            return true;
        }
    }
}
