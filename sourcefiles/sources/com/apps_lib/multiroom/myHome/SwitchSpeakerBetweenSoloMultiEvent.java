package com.apps_lib.multiroom.myHome;

import com.apps_lib.multiroom.myHome.speakers.SpeakerModel;

public class SwitchSpeakerBetweenSoloMultiEvent {
    public boolean mIsChecked;
    public SpeakerModel mSpeakerModel;

    public SwitchSpeakerBetweenSoloMultiEvent(SpeakerModel speakerModel, boolean isChecked) {
        this.mSpeakerModel = speakerModel;
        this.mIsChecked = isChecked;
    }
}
