package com.apps_lib.multiroom.speakerImages;

import com.frontier_silicon.NetRemoteLib.Radio.Radio;

public class SpeakerManager {
    private static SpeakerManager instance;
    private SpeakerImageRetriever mSpakerImageRetriver;
    private SpeakerTypeDecoder mSpeakerTypeDecoder;

    private SpeakerManager() {
    }

    public static SpeakerManager getInstance() {
        return instance;
    }

    public static void init(SpeakerTypeDecoder speakerTypeDecoder, SpeakerImageRetriever speakerImageRetriever) {
        instance = new SpeakerManager();
        instance.mSpeakerTypeDecoder = speakerTypeDecoder;
        instance.mSpakerImageRetriver = speakerImageRetriever;
    }

    public final ESpeakerModelType getSpeakerModelFromSSID(String ssid) {
        return this.mSpeakerTypeDecoder.getSpeakerModelFromSSID(ssid);
    }

    public final ESpeakerModelType getSpeakerModelFromModelName(String modelName) {
        return this.mSpeakerTypeDecoder.getSpeakerModelFromModelName(modelName, "");
    }

    public final ESpeakerModelType getSpeakerModelFromModelName(String modelName, String softwareVersion) {
        return this.mSpeakerTypeDecoder.getSpeakerModelFromModelName(modelName, softwareVersion);
    }

    public final int getImageIdForSSID(String ssid, ESpeakerImageSizeType sizeType) {
        return this.mSpakerImageRetriver.getImageIdForSSID(ssid, sizeType);
    }

    public void retrieveImageIdForRadio(Radio radio, ESpeakerImageSizeType sizeType, ISpeakerImageIdListener listener) {
        this.mSpakerImageRetriver.retrieveImageIdForRadio(radio, sizeType, listener);
    }

    public void retrieveImageIdAndSoftwareVersionForRadio(Radio radio, ESpeakerImageSizeType sizeType, ISpeakerImageIdListener listener) {
        this.mSpakerImageRetriver.retrieveImageIdForRadio(radio, sizeType, listener);
    }
}
