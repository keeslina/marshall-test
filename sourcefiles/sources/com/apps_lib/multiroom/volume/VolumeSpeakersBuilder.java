package com.apps_lib.multiroom.volume;

import com.apps_lib.multiroom.myHome.speakers.SpeakerModel;
import com.apps_lib.multiroom.myHome.speakers.SpeakerType;
import com.apps_lib.multiroom.myHome.speakers.SpeakersBuilder;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomGroupState;
import com.frontier_silicon.components.multiroom.MultiroomDeviceModel;

public class VolumeSpeakersBuilder extends SpeakersBuilder {
    public VolumeSpeakersBuilder() {
        super(false);
    }

    public void addOtherMultiModelsAfterHeader() {
        MultiroomDeviceModel serverDeviceModel = null;
        for (SpeakerModel speakerModel : this.mMultiHomeSpeakers) {
            MultiroomDeviceModel deviceModel = speakerModel.deviceModel;
            if (deviceModel != null && deviceModel.mGroupRole == BaseMultiroomGroupState.Ord.SERVER) {
                serverDeviceModel = deviceModel;
            }
        }
        SpeakerModel masterVolumeModel = new SpeakerModel();
        masterVolumeModel.type = SpeakerType.MasterVolume;
        masterVolumeModel.deviceModel = serverDeviceModel;
        this.mFinalListOfHomeSpeakerModels.add(masterVolumeModel);
    }
}
