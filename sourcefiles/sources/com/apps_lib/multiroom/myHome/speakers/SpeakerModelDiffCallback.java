package com.apps_lib.multiroom.myHome.speakers;

import android.support.v7.util.DiffUtil;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.multiroom.MultiroomDeviceModel;
import java.util.List;

public class SpeakerModelDiffCallback extends DiffUtil.Callback {
    private List<SpeakerModel> mNewList;
    private List<SpeakerModel> mOldList;

    public SpeakerModelDiffCallback(List<SpeakerModel> oldList, List<SpeakerModel> newList) {
        this.mOldList = oldList;
        this.mNewList = newList;
    }

    public int getOldListSize() {
        return this.mOldList.size();
    }

    public int getNewListSize() {
        return this.mNewList.size();
    }

    public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
        SpeakerModel oldSpeakerModel = this.mOldList.get(oldItemPosition);
        SpeakerModel newSpeakerModel = this.mNewList.get(newItemPosition);
        if (!isSpeakerModelTypeTheSame(oldSpeakerModel, newSpeakerModel)) {
            return false;
        }
        MultiroomDeviceModel oldDeviceModel = oldSpeakerModel.deviceModel;
        MultiroomDeviceModel newDeviceModel = newSpeakerModel.deviceModel;
        if (oldDeviceModel != null) {
            if (newDeviceModel != null) {
                return oldDeviceModel.equals(newDeviceModel);
            }
            return false;
        } else if (newDeviceModel == null) {
            return true;
        } else {
            return false;
        }
    }

    public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
        SpeakerModel oldSpeakerModel = this.mOldList.get(oldItemPosition);
        SpeakerModel newSpeakerModel = this.mNewList.get(newItemPosition);
        if (!isSpeakerModelTypeTheSame(oldSpeakerModel, newSpeakerModel) || oldSpeakerModel.isInMultiMode != newSpeakerModel.isInMultiMode) {
            return false;
        }
        MultiroomDeviceModel oldDeviceModel = oldSpeakerModel.deviceModel;
        MultiroomDeviceModel newDeviceModel = newSpeakerModel.deviceModel;
        if (oldDeviceModel != null && newDeviceModel == null) {
            return false;
        }
        if (oldDeviceModel == null && newDeviceModel != null) {
            return false;
        }
        if (oldDeviceModel == null && newDeviceModel == null) {
            return true;
        }
        Radio oldRadio = null;
        Radio newRadio = null;
        if (oldDeviceModel != null) {
            oldRadio = oldDeviceModel.mRadio;
        }
        if (newDeviceModel != null) {
            newRadio = newDeviceModel.mRadio;
        }
        if (oldRadio == null) {
            if (newRadio == null) {
                return true;
            }
            return false;
        } else if (newRadio != null) {
            return oldRadio.areContentsTheSame(newRadio);
        } else {
            return false;
        }
    }

    private boolean isSpeakerModelTypeTheSame(SpeakerModel oldSpeakerModel, SpeakerModel newSpeakerModel) {
        if (oldSpeakerModel.type == newSpeakerModel.type && oldSpeakerModel.name == newSpeakerModel.name) {
            return true;
        }
        return false;
    }
}
