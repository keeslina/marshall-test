package com.zoundindustries.marshall.setup.update;

import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;

class UpdateAdapter extends FragmentPagerAdapter {
    public static int PAGES_COUNT = 5;

    UpdateAdapter(FragmentManager fm) {
        super(fm);
    }

    public Fragment getItem(int position) {
        switch (position) {
            case 0:
                return new UpdateFragment1();
            case 1:
                return new UpdateFragment2();
            case 2:
                return new UpdateFragment3();
            case 3:
                return new UpdateFragment4();
            case 4:
                return new UpdateFragment5();
            default:
                return null;
        }
    }

    public int getCount() {
        return PAGES_COUNT;
    }
}
