package com.apps_lib.multiroom.setup.tutorial;

import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;
import android.support.v4.view.ViewPager;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.R;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.setup.presets.ChoosePresetsTypeActivity;
import com.apps_lib.multiroom.widgets.CircleViewPagerIndicator;

public class SetupTutorialActivity extends UEActivityBase implements INavigationListener {
    /* access modifiers changed from: private */
    public boolean isActivityStarted = false;
    /* access modifiers changed from: private */
    public Button mButtonNext;
    /* access modifiers changed from: private */
    public Button mButtonSkip;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setup_tutorial);
        setupAppBar();
        setupControls();
    }

    private void setupControls() {
        setupSkipButton();
        setupNextButton();
        initViewPager();
    }

    private void setupSkipButton() {
        this.mButtonSkip = (Button) findViewById(R.id.buttonSkip);
        if (this.mButtonSkip != null) {
            this.mButtonSkip.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    NavigationHelper.goToActivity(SetupTutorialActivity.this, ChoosePresetsTypeActivity.class, NavigationHelper.AnimationType.SlideToLeft);
                }
            });
        }
    }

    private void setupNextButton() {
        this.mButtonNext = (Button) findViewById(R.id.buttonNext);
        if (this.mButtonNext != null) {
            this.mButtonNext.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    NavigationHelper.goToActivity(SetupTutorialActivity.this, ChoosePresetsTypeActivity.class, NavigationHelper.AnimationType.SlideToLeft);
                }
            });
        }
    }

    private void initViewPager() {
        SetupTutorialPagerAdapter mAdapter = new SetupTutorialPagerAdapter(getSupportFragmentManager());
        ViewPager mViewPager = (ViewPager) findViewById(R.id.viewPagerSetupTutorial);
        mViewPager.setAdapter(mAdapter);
        ((CircleViewPagerIndicator) findViewById(R.id.viewPagerIndicator)).setViewPager(mViewPager);
        mViewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                if (position == 3 && ((double) positionOffset) > 0.3d && !SetupTutorialActivity.this.isActivityStarted) {
                    NavigationHelper.goToActivity(SetupTutorialActivity.this, ChoosePresetsTypeActivity.class, NavigationHelper.AnimationType.SlideToLeft);
                    boolean unused = SetupTutorialActivity.this.isActivityStarted = true;
                }
            }

            public void onPageScrollStateChanged(int state) {
            }

            public void onPageSelected(int position) {
                SetupTutorialActivity.this.setTitle(SetupTutorialActivity.this.getTitleIdForPagePosition(position));
                if (position == 3) {
                    SetupTutorialActivity.this.mButtonNext.setVisibility(0);
                    SetupTutorialActivity.this.mButtonSkip.setVisibility(8);
                    return;
                }
                SetupTutorialActivity.this.mButtonNext.setVisibility(8);
                SetupTutorialActivity.this.mButtonSkip.setVisibility(0);
            }
        });
        mViewPager.setOffscreenPageLimit(5);
        setTitle(getTitleIdForPagePosition(mViewPager.getCurrentItem()));
    }

    /* access modifiers changed from: private */
    public int getTitleIdForPagePosition(int position) {
        switch (position) {
            case 0:
                return R.string.setup_cloud_play;
            case 1:
                return R.string.setup_internet_radio;
            case 2:
                return R.string.multi_mode;
            case 3:
                return R.string.common_chromecast_built_in;
            default:
                return -1;
        }
    }

    public void goToNextPage() {
    }

    public void goToPreviousPage() {
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case 16908332:
                NavigationHelper.goToHomeAndClearActivityStack(this);
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    private class SetupTutorialPagerAdapter extends FragmentPagerAdapter {
        private static final int NUM_FRAGMENTS = 4;

        public SetupTutorialPagerAdapter(FragmentManager supportFragmentManager) {
            super(supportFragmentManager);
        }

        public Fragment getItem(int position) {
            switch (position) {
                case 0:
                    return new CloudTutorialFirstPageFragment();
                case 1:
                    return new InternetRadioTutorialFragment();
                case 2:
                    return new SoloMultiTutorialFragment();
                case 3:
                    return new GoogleCastTutorialFragment();
                default:
                    return null;
            }
        }

        public int getCount() {
            return 4;
        }
    }
}
