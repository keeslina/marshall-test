package com.zoundindustries.marshall.factory;

import com.apps_lib.multiroom.factory.FragmentCreator;
import com.zoundindustries.marshall.connection.ConnectionLostFragment;
import com.zoundindustries.marshall.connection.NoWiFiFragment;
import com.zoundindustries.marshall.myHome.HomeFragment;
import com.zoundindustries.marshall.myHome.ScanExistingSpeakersFragment;
import com.zoundindustries.marshall.setup.normalSetup.NoNewSpeakerFound1Fragment;
import com.zoundindustries.marshall.setup.normalSetup.NoNewSpeakerFound2Fragment;
import com.zoundindustries.marshall.setup.normalSetup.NoNewSpeakerFound3Fragment;
import com.zoundindustries.marshall.setup.normalSetup.NoNewSpeakerFound4Fragment;
import com.zoundindustries.marshall.setup.normalSetup.ScanNewSpeakersFragment;

public class MarshallFragmentCreator extends FragmentCreator {
    public Class getScanExistingSpeakersFragment() {
        return ScanExistingSpeakersFragment.class;
    }

    public Class getHomeFragment() {
        return HomeFragment.class;
    }

    public Class getConnectionLostFragment() {
        return ConnectionLostFragment.class;
    }

    public Class getNoWiFiFragment() {
        return NoWiFiFragment.class;
    }

    public Class getScanNewSpeakerFragment() {
        return ScanNewSpeakersFragment.class;
    }

    public Class getNoSpeakerFoundFragment(int tag) {
        switch (tag) {
            case 0:
                return NoNewSpeakerFound1Fragment.class;
            case 1:
                return NoNewSpeakerFound2Fragment.class;
            case 2:
                return NoNewSpeakerFound3Fragment.class;
            case 3:
                return NoNewSpeakerFound4Fragment.class;
            default:
                return null;
        }
    }
}
