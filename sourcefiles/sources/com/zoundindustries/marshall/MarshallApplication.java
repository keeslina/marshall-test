package com.zoundindustries.marshall;

import com.apps_lib.multiroom.MainApplication;
import com.apps_lib.multiroom.factory.ActivityFactory;
import com.apps_lib.multiroom.factory.FragmentFactory;
import com.apps_lib.multiroom.persistence.PersistenceMgr;
import com.apps_lib.multiroom.presets.spotify.SpotifyManager;
import com.apps_lib.multiroom.setup.presets.DefaultIRPresetListCreatorTask;
import com.apps_lib.multiroom.speakerImages.SpeakerManager;
import com.zoundindustries.marshall.factory.MarshallActivityCreator;
import com.zoundindustries.marshall.factory.MarshallFragmentCreator;
import com.zoundindustries.marshall.speakerImages.MarshallSpeakerImageRetriever;
import com.zoundindustries.marshall.speakerImages.MarshallSpeakerTypeDecoder;

public class MarshallApplication extends MainApplication {
    private final String CLIENT_ID = "a1eab887f6f440fba0d6c53a2b24c024";
    private final String PRESET_SERVER_URL = "https://bitbucket.org/zoundindustries/radiopresets/src/master/marshall_radio_presets.json";
    private final String REDIRECT_URL = "marshall://spotify-callback";
    private final String SERVER_ENDPOINT = "https://marshallapp-dev-spotify.herokuapp.com";

    public final MainApplication.ECurrentApplication getCurrentApplication() {
        return MainApplication.ECurrentApplication.MARSHALL_APP;
    }

    public void onCreate() {
        super.onCreate();
        PersistenceMgr.getInstance().init(this);
        SpeakerManager.init(new MarshallSpeakerTypeDecoder(), new MarshallSpeakerImageRetriever());
        ActivityFactory.init(new MarshallActivityCreator());
        FragmentFactory.init(new MarshallFragmentCreator());
        VibratorService.init(this);
        DefaultIRPresetListCreatorTask.init("https://bitbucket.org/zoundindustries/radiopresets/src/master/marshall_radio_presets.json", R.raw.radio_presets);
        SpotifyManager.getInstance().init(getApplicationContext(), "marshall://spotify-callback", "a1eab887f6f440fba0d6c53a2b24c024", "https://marshallapp-dev-spotify.herokuapp.com");
    }
}
