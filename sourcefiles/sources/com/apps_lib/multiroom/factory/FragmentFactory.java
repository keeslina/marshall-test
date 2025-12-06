package com.apps_lib.multiroom.factory;

import android.support.v4.app.Fragment;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;

public class FragmentFactory {
    private static FragmentFactory INSTANCE;
    private FragmentCreator mFragmentCreator;

    public static void init(FragmentCreator fragmentCreator) {
        INSTANCE = new FragmentFactory();
        INSTANCE.mFragmentCreator = fragmentCreator;
    }

    public static FragmentFactory getInstanece() {
        return INSTANCE;
    }

    public Class getScanExistingSpeakersFragment() {
        return this.mFragmentCreator.getScanExistingSpeakersFragment();
    }

    public Class getHomeFragment() {
        return this.mFragmentCreator.getHomeFragment();
    }

    public Class getConnectionLostFragment() {
        return this.mFragmentCreator.getConnectionLostFragment();
    }

    public Class getNoWiFiFragment() {
        return this.mFragmentCreator.getNoWiFiFragment();
    }

    public Class getScanNewSpeakerFragment() {
        return this.mFragmentCreator.getScanNewSpeakerFragment();
    }

    public static Fragment getFragment(EHomeFragmentTag tag) {
        switch (tag) {
            case ScanExistingSpeakers:
                return createFragmentFromClass(INSTANCE.getScanExistingSpeakersFragment());
            case HomeFragment:
                return createFragmentFromClass(INSTANCE.getHomeFragment());
            case ConnectionLostFragment:
                return createFragmentFromClass(INSTANCE.getConnectionLostFragment());
            case NoWiFiFragment:
                return createFragmentFromClass(INSTANCE.getNoWiFiFragment());
            default:
                return null;
        }
    }

    private static Fragment createFragmentFromClass(Class theClass) {
        try {
            return (Fragment) theClass.newInstance();
        } catch (Exception e) {
            ThrowableExtension.printStackTrace(e);
            return null;
        }
    }

    public Class getNoSpeakerFoundFragmentClass(int tag) {
        return this.mFragmentCreator.getNoSpeakerFoundFragment(tag);
    }
}
