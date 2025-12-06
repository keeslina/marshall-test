package com.apps_lib.multiroom.myHome.speakers;

import android.support.annotation.NonNull;
import com.apps_lib.multiroom.speakerImages.SpeakerManager;
import com.frontier_silicon.components.multiroom.MultiroomDeviceModel;

public class SpeakerModel implements Comparable {
    public MultiroomDeviceModel deviceModel;
    public boolean isInMultiMode;
    public String name;
    public SpeakerType type;

    public int compareTo(@NonNull Object o) {
        if (!(o instanceof SpeakerModel) || o == this) {
            return 0;
        }
        SpeakerModel otherSpeaker = (SpeakerModel) o;
        int retValue = this.deviceModel.isServer() ? -1 : otherSpeaker.deviceModel.isServer() ? 1 : 0;
        if (retValue == 0) {
            retValue = this.deviceModel.mRadio.getFriendlyName().compareToIgnoreCase(otherSpeaker.deviceModel.mRadio.getFriendlyName());
        }
        if (retValue == 0) {
            retValue = SpeakerManager.getInstance().getSpeakerModelFromModelName(this.deviceModel.mRadio.getModelName()).name().compareToIgnoreCase(SpeakerManager.getInstance().getSpeakerModelFromModelName(otherSpeaker.deviceModel.mRadio.getModelName()).name());
        }
        if (retValue == 0) {
            String thisInternalName = SpeakerNameManager.getInstance().getNameForRadio(this.deviceModel.mRadio);
            String otherInternalName = SpeakerNameManager.getInstance().getNameForRadio(otherSpeaker.deviceModel.mRadio);
            if (!(thisInternalName == null || otherInternalName == null)) {
                retValue = thisInternalName.compareToIgnoreCase(otherInternalName);
            }
        }
        if (retValue == 0) {
            return otherSpeaker.deviceModel.mRadio.getUDN().compareToIgnoreCase(this.deviceModel.mRadio.getUDN());
        }
        return retValue;
    }
}
