package com.apps_lib.multiroom.factory;

public class ActivityFactory {
    private static ActivityFactory INSTANCE = null;
    public static final String SPEAKER_JUST_CONNECTED = "SPEAKER_JUST_CONNECTED";
    private ActivityCreator mActivityCreator;

    public static void init(ActivityCreator activityCreator) {
        INSTANCE = new ActivityFactory();
        INSTANCE.mActivityCreator = activityCreator;
    }

    private ActivityFactory() {
    }

    public static ActivityFactory getActivityFactory() {
        return INSTANCE;
    }

    public Class getHomeActivity() {
        return this.mActivityCreator.getHomeActivity();
    }

    public Class getSetupActivity() {
        return this.mActivityCreator.getSetupActivity();
    }

    public Class getVolumeActivity() {
        return this.mActivityCreator.getVolumeActivity();
    }

    public Class getSourcesActivity() {
        return this.mActivityCreator.getSourcesActivity();
    }

    public Class getSettingsActivity() {
        return this.mActivityCreator.getSettingsActivity();
    }

    public Class getAboutScreenActivity() {
        return this.mActivityCreator.getAboutScreenActivity();
    }

    public Class getCastTosActivity() {
        return this.mActivityCreator.getCastTosActivity();
    }

    public Class getPresetAddingFailedActivity() {
        return this.mActivityCreator.getPresetAddingFailedActivity();
    }

    public Class getSetPresetsActivity() {
        return this.mActivityCreator.getSetPresetsActivity();
    }

    public Class getFinalSetupActivity() {
        return this.mActivityCreator.getFinalSetupActivity();
    }

    public Class getSpotifyLinkingSuccessActivity() {
        return this.mActivityCreator.getSpotifyLinkingSuccessActivity();
    }

    public Class getSpotifyAuthenticationActivity() {
        return this.mActivityCreator.getSpotifyAuthenticationActivity();
    }
}
