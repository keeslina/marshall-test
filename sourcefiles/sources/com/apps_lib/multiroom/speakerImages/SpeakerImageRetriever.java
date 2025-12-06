package com.apps_lib.multiroom.speakerImages;

import com.frontier_silicon.NetRemoteLib.Radio.Radio;

public abstract class SpeakerImageRetriever {
    /* access modifiers changed from: protected */
    public abstract int getImageIdForESpeakerModelType(ESpeakerModelType eSpeakerModelType, ESpeakerImageSizeType eSpeakerImageSizeType);

    public int getImageIdForSSID(String ssid, ESpeakerImageSizeType sizeType) {
        return getImageIdForESpeakerModelType(SpeakerManager.getInstance().getSpeakerModelFromSSID(ssid), sizeType);
    }

    public void retrieveImageIdForRadio(final Radio radio, final ESpeakerImageSizeType sizeType, final ISpeakerImageIdListener listener) {
        SpeakerModelMapper.getModelNameForRadio(radio, new IModelNameListener() {
            public void onModelNameRetrieved(String modelName) {
                listener.onImageIdRetrieved(SpeakerImageRetriever.this.retrieveImageIdForModelName(modelName, radio.getFirmwareVersion(), sizeType));
            }
        });
    }

    /* access modifiers changed from: private */
    public int retrieveImageIdForModelName(String modelName, String softwareVersion, ESpeakerImageSizeType sizeType) {
        return getImageIdForESpeakerModelType(SpeakerManager.getInstance().getSpeakerModelFromModelName(modelName, softwareVersion), sizeType);
    }
}
