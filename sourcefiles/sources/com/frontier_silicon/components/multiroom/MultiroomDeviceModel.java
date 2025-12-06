package com.frontier_silicon.components.multiroom;

import android.text.TextUtils;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultichannelSystemState;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomGroupState;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;

public class MultiroomDeviceModel {
    public long mClientId = 255;
    public String mFrozenFriendlyName;
    public boolean mFrozenIsAvailable;
    public boolean mFrozenIsCheckingAvailability;
    public String mGroupId;
    public String mGroupName;
    public BaseMultiroomGroupState.Ord mGroupRole = BaseMultiroomGroupState.Ord.NO_GROUP;
    public boolean mIsIncompleteStereoSystem = false;
    public String mMultiroomUDN = "";
    public String mOldGroupId = "";
    public Radio mRadio;
    public long mServerStatus = 1;
    public long mStereoRole = -1;
    public String mStereoSystemId = "";
    public String mStereoSystemName = "";
    public long mSyncStatus = -1;

    public MultiroomDeviceModel(Radio radio) {
        this.mRadio = radio;
        this.mFrozenFriendlyName = radio.getFriendlyName();
        this.mFrozenIsCheckingAvailability = radio.isCheckingAvailability();
        this.mFrozenIsAvailable = radio.isAvailable();
    }

    public int hashCode() {
        int hashCode;
        int hashCode2;
        int i = 0;
        if (this.mGroupId == null) {
            hashCode = 0;
        } else {
            hashCode = this.mGroupId.hashCode();
        }
        int i2 = (hashCode + 31) * 31;
        if (this.mGroupName == null) {
            hashCode2 = 0;
        } else {
            hashCode2 = this.mGroupName.hashCode();
        }
        int ordinal = (((i2 + hashCode2) * 31) + (this.mGroupRole.ordinal() ^ (this.mGroupRole.ordinal() >>> 32))) * 31;
        if (this.mRadio != null) {
            i = this.mRadio.hashCode();
        }
        return ordinal + i;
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
        MultiroomDeviceModel other = (MultiroomDeviceModel) obj;
        if (this.mGroupId == null) {
            if (other.mGroupId != null) {
                return false;
            }
        } else if (!this.mGroupId.equals(other.mGroupId)) {
            return false;
        }
        if (this.mGroupName == null) {
            if (other.mGroupName != null) {
                return false;
            }
        } else if (!this.mGroupName.equals(other.mGroupName)) {
            return false;
        }
        if (this.mGroupRole != other.mGroupRole) {
            return false;
        }
        if (this.mStereoSystemId == null) {
            if (other.mStereoSystemId != null) {
                return false;
            }
        } else if (!this.mStereoSystemId.equals(other.mStereoSystemId)) {
            return false;
        }
        if (this.mRadio == null) {
            if (other.mRadio != null) {
                return false;
            }
            return true;
        } else if (!this.mRadio.equals(other.mRadio)) {
            return false;
        } else {
            return true;
        }
    }

    public final boolean isServer() {
        return this.mGroupRole == BaseMultiroomGroupState.Ord.SERVER;
    }

    public final boolean isClient() {
        return this.mGroupRole == BaseMultiroomGroupState.Ord.CLIENT;
    }

    public final boolean isLonely() {
        return this.mGroupRole == BaseMultiroomGroupState.Ord.NO_GROUP;
    }

    public boolean isStereoCapable() {
        return this.mRadio != null && this.mRadio.isStereoCapable();
    }

    public boolean isSecondaryStereo() {
        return this.mStereoRole == ((long) BaseMultichannelSystemState.Ord.SECONDARY.ordinal());
    }

    public boolean isPrimaryStereo() {
        return this.mStereoRole == ((long) BaseMultichannelSystemState.Ord.PRIMARY.ordinal());
    }

    public boolean isStereoSystem() {
        return this.mStereoRole == ((long) BaseMultichannelSystemState.Ord.SECONDARY.ordinal()) || this.mStereoRole == ((long) BaseMultichannelSystemState.Ord.PRIMARY.ordinal());
    }

    public String toString() {
        if (!isStereoCapable() || TextUtils.isEmpty(this.mStereoSystemName)) {
            return this.mRadio.getFriendlyName();
        }
        return this.mStereoSystemName;
    }
}
