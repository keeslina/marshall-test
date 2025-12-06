package com.apps_lib.multiroom.speakerImages;

public abstract class SpeakerTypeDecoder {
    /* access modifiers changed from: protected */
    public abstract ESpeakerModelType getSpeakerModelFromModelName(String str, String str2);

    /* access modifiers changed from: protected */
    public abstract ESpeakerModelType getSpeakerModelFromSSID(String str);

    protected SpeakerTypeDecoder() {
    }

    public static ESpeakerModelType getUrbanearsSpeakerModel(String ssidOrModelName, String softwareVersion) {
        if (ssidOrModelName.contains("Baggen") && softwareVersion.contains("unlocked")) {
            return ESpeakerModelType.BaggenUnlocked;
        }
        if (ssidOrModelName.contains("Stammen") && softwareVersion.contains("unlocked")) {
            return ESpeakerModelType.StammenUnlocked;
        }
        if (ssidOrModelName.contains("Baggen") && ssidOrModelName.contains("Dirty") && ssidOrModelName.contains("Pink")) {
            return ESpeakerModelType.BaggenDirtyPink;
        }
        if (ssidOrModelName.contains("Baggen") && ssidOrModelName.contains("Gold") && ssidOrModelName.contains("Fish")) {
            return ESpeakerModelType.BaggenGoldFish;
        }
        if (ssidOrModelName.contains("Baggen") && ssidOrModelName.contains("Indigo")) {
            return ESpeakerModelType.BaggenIndigo;
        }
        if (ssidOrModelName.contains("Baggen") && ssidOrModelName.contains("Concrete") && ssidOrModelName.contains("Grey")) {
            return ESpeakerModelType.BaggenConcreteGrey;
        }
        if (ssidOrModelName.contains("Baggen") && ssidOrModelName.contains("Plant") && ssidOrModelName.contains("Green")) {
            return ESpeakerModelType.BaggenPlantGreen;
        }
        if (ssidOrModelName.contains("Baggen") && ssidOrModelName.contains("Vinyl") && ssidOrModelName.contains("Black")) {
            return ESpeakerModelType.BaggenVinylBlack;
        }
        if (ssidOrModelName.contains("Stammen") && ssidOrModelName.contains("Vinyl") && ssidOrModelName.contains("Black")) {
            return ESpeakerModelType.StammenVinylBlack;
        }
        if (ssidOrModelName.contains("Stammen") && ssidOrModelName.contains("Plant") && ssidOrModelName.contains("Green")) {
            return ESpeakerModelType.StammenPlantGreen;
        }
        if (ssidOrModelName.contains("Stammen") && ssidOrModelName.contains("Concrete") && ssidOrModelName.contains("Grey")) {
            return ESpeakerModelType.StammenConcreteGrey;
        }
        if (ssidOrModelName.contains("Stammen") && ssidOrModelName.contains("Indigo")) {
            return ESpeakerModelType.StammenIndigo;
        }
        if (ssidOrModelName.contains("Stammen") && ssidOrModelName.contains("Gold") && ssidOrModelName.contains("Fish")) {
            return ESpeakerModelType.StammenGoldFish;
        }
        if (ssidOrModelName.contains("Stammen") && ssidOrModelName.contains("Dirty") && ssidOrModelName.contains("Pink")) {
            return ESpeakerModelType.StammenDirtyPink;
        }
        if (ssidOrModelName.contains("Lotsen") && ssidOrModelName.contains("Dirty") && ssidOrModelName.contains("Pink")) {
            return ESpeakerModelType.LotsenDirtyPink;
        }
        if (ssidOrModelName.contains("Lotsen") && ssidOrModelName.contains("Gold") && ssidOrModelName.contains("Fish")) {
            return ESpeakerModelType.LotsenGoldFish;
        }
        if (ssidOrModelName.contains("Lotsen") && ssidOrModelName.contains("Indigo")) {
            return ESpeakerModelType.LotsenIndigo;
        }
        if (ssidOrModelName.contains("Lotsen") && ssidOrModelName.contains("Concrete") && ssidOrModelName.contains("Grey")) {
            return ESpeakerModelType.LotsenConcreteGrey;
        }
        if (ssidOrModelName.contains("Lotsen") && ssidOrModelName.contains("Plant") && ssidOrModelName.contains("Green")) {
            return ESpeakerModelType.LotsenPlantGreen;
        }
        if (!ssidOrModelName.contains("Lotsen") || !ssidOrModelName.contains("Vinyl") || !ssidOrModelName.contains("Black")) {
            return ESpeakerModelType.Unknown;
        }
        return ESpeakerModelType.LotsenVinylBlack;
    }

    public static ESpeakerModelType getMarshallSpeakerModel(String ssidOrModelName) {
        if (ssidOrModelName.contains("Acton") && ssidOrModelName.contains("Black")) {
            return ESpeakerModelType.ActonBlack;
        }
        if (ssidOrModelName.contains("Acton") && ssidOrModelName.contains("Cream")) {
            return ESpeakerModelType.ActonCream;
        }
        if (ssidOrModelName.contains("Stanmore") && ssidOrModelName.contains("Black")) {
            return ESpeakerModelType.StanmoreBlack;
        }
        if (ssidOrModelName.contains("Stanmore") && ssidOrModelName.contains("Cream")) {
            return ESpeakerModelType.StanmoreCream;
        }
        if (ssidOrModelName.contains("Woburn") && ssidOrModelName.contains("Black")) {
            return ESpeakerModelType.WoburnBlack;
        }
        if (!ssidOrModelName.contains("Woburn") || !ssidOrModelName.contains("Cream")) {
            return ESpeakerModelType.Unknown;
        }
        return ESpeakerModelType.WoburnCream;
    }
}
