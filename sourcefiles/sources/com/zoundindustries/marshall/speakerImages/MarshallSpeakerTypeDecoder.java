package com.zoundindustries.marshall.speakerImages;

import com.apps_lib.multiroom.speakerImages.ESpeakerModelType;
import com.apps_lib.multiroom.speakerImages.SpeakerTypeDecoder;

public class MarshallSpeakerTypeDecoder extends SpeakerTypeDecoder {
    public ESpeakerModelType getSpeakerModelFromSSID(String ssid) {
        ESpeakerModelType speakerModelType = getMarshallSpeakerModel(ssid);
        if (speakerModelType == ESpeakerModelType.Unknown) {
            return getUrbanearsSpeakerModel(ssid, "");
        }
        return speakerModelType;
    }

    public ESpeakerModelType getSpeakerModelFromModelName(String modelName, String softwareVersion) {
        ESpeakerModelType speakerModelType = getMarshallSpeakerModel(modelName);
        if (speakerModelType == ESpeakerModelType.Unknown) {
            return getUrbanearsSpeakerModel(modelName, softwareVersion);
        }
        return speakerModelType;
    }

    public static boolean isMarshallSpeaker(String modelName) {
        if (getMarshallSpeakerModel(modelName) == ESpeakerModelType.Unknown) {
            return false;
        }
        return true;
    }

    public static boolean isUrbanearsSpeaker(String modelName) {
        if (getUrbanearsSpeakerModel(modelName, "") == ESpeakerModelType.Unknown) {
            return false;
        }
        return true;
    }
}
