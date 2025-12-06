package com.zoundindustries.marshall.nowPlaying;

import android.os.Bundle;
import android.support.v4.app.Fragment;
import com.apps_lib.multiroom.UEActivityBase;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrPosition;
import com.zoundindustries.marshall.R;

public class NowPlayingGuestSpeakers extends UEActivityBase {
    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView((int) R.layout.activity_now_playing_guest_speakers);
        NowPlayingFragment nowPlayingFragment = new NowPlayingFragment();
        nowPlayingFragment.hideButtonsLayout();
        getSupportFragmentManager().beginTransaction().add((int) R.id.fragmentContainer, (Fragment) nowPlayingFragment).commit();
        Slidr.attach(this, new SlidrConfig.Builder().position(SlidrPosition.TOP).build());
        attachActivityToVolumePopup();
    }

    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(0, R.anim.slide_out_down);
    }
}
