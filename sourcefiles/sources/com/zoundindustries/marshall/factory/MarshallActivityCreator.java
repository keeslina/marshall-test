package com.zoundindustries.marshall.factory;

import com.apps_lib.multiroom.factory.ActivityCreator;
import com.zoundindustries.marshall.about.AboutScreenActivity;
import com.zoundindustries.marshall.castTos.CastTosIntroductionActivity;
import com.zoundindustries.marshall.myHome.HomeActivity;
import com.zoundindustries.marshall.settings.solo.speaker.SettingsSpeakerActivity;
import com.zoundindustries.marshall.setup.normalSetup.FinalSetupActivity;
import com.zoundindustries.marshall.setup.normalSetup.ScanNewSpeakersActivity;
import com.zoundindustries.marshall.setup.presets.PresetsAddingFailedActivity;
import com.zoundindustries.marshall.setup.presets.PresetsListActivity;
import com.zoundindustries.marshall.setup.presets.SetPresetsActivity;
import com.zoundindustries.marshall.setup.presets.SpotifyAuthenticationActivity;
import com.zoundindustries.marshall.setup.presets.SpotifyLinkingSuccessActivity;
import com.zoundindustries.marshall.source.SourcesActivity;
import com.zoundindustries.marshall.volume.VolumeActivity;

public class MarshallActivityCreator extends ActivityCreator {
    public final Class getHomeActivity() {
        return HomeActivity.class;
    }

    public final Class getSetupActivity() {
        return ScanNewSpeakersActivity.class;
    }

    public final Class getVolumeActivity() {
        return VolumeActivity.class;
    }

    public Class getSourcesActivity() {
        return SourcesActivity.class;
    }

    public Class getSettingsActivity() {
        return SettingsSpeakerActivity.class;
    }

    public Class getAboutScreenActivity() {
        return AboutScreenActivity.class;
    }

    public Class getCastTosActivity() {
        return CastTosIntroductionActivity.class;
    }

    public Class getPresetAddingFailedActivity() {
        return PresetsAddingFailedActivity.class;
    }

    public Class getSetPresetsActivity() {
        return SetPresetsActivity.class;
    }

    public Class getFinalSetupActivity() {
        return FinalSetupActivity.class;
    }

    public Class getPresetsListActivity() {
        return PresetsListActivity.class;
    }

    public Class getSpotifyLinkingSuccessActivity() {
        return SpotifyLinkingSuccessActivity.class;
    }

    public Class getSpotifyAuthenticationActivity() {
        return SpotifyAuthenticationActivity.class;
    }
}
