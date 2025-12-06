package com.frontier_silicon.components.multiroom;

public class MultiroomGroupModel {
    public String mGroupId;
    public String mGroupName;
    public int mNumClients;

    public int hashCode() {
        int hashCode;
        if (this.mGroupId == null) {
            hashCode = 0;
        } else {
            hashCode = this.mGroupId.hashCode();
        }
        return hashCode + 31;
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
        MultiroomGroupModel other = (MultiroomGroupModel) obj;
        if (this.mGroupId == null) {
            if (other.mGroupId != null) {
                return false;
            }
            return true;
        } else if (!this.mGroupId.equals(other.mGroupId)) {
            return false;
        } else {
            return true;
        }
    }
}
