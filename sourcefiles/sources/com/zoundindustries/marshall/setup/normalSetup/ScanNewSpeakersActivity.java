package com.zoundindustries.marshall.setup.normalSetup;

import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;
import android.support.v4.app.FragmentTransaction;
import android.support.v4.view.ViewPager;
import android.support.v7.app.AlertDialog;
import android.support.v7.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.factory.FragmentFactory;
import com.apps_lib.multiroom.setup.normalSetup.AccessPointModel;
import com.apps_lib.multiroom.setup.normalSetup.INewSpeakersFoundListener;
import com.apps_lib.multiroom.setup.normalSetup.INoNewSpeakerFoundListener;
import com.apps_lib.multiroom.setup.normalSetup.ISetupChildFragment;
import com.apps_lib.multiroom.setup.normalSetup.SetupManager;
import com.apps_lib.multiroom.util.PermissionsUtil;
import com.frontier_silicon.components.common.DialogsHolder;
import com.frontier_silicon.loggerlib.FsLogger;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.myHome.HomeSpeakersMediator;
import io.fabric.sdk.android.services.events.EventsFilesManager;
import java.util.List;

public class ScanNewSpeakersActivity extends UEActivityBase implements INewSpeakersFoundListener, INoNewSpeakerFoundListener {
    private boolean mScanIsRunning = false;
    private View mScanSpeakersFragment;
    private ViewPager mViewPager;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView((int) R.layout.activity_scan_new_speakers);
        loadNewSpeakerFragment();
        setupAppBar();
        hideShowToolbarImageView();
        initViewPager();
        PermissionsUtil.requestLocationPermission(this, true);
        showConnectionLostMessageIfNecessary();
    }

    private void loadNewSpeakerFragment() {
        try {
            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            transaction.add((int) R.id.layoutFragmentScanning, (Fragment) FragmentFactory.getInstanece().getScanNewSpeakerFragment().newInstance());
            transaction.commit();
        } catch (Exception e) {
            ThrowableExtension.printStackTrace(e);
        }
    }

    private void showConnectionLostMessageIfNecessary() {
        Bundle bundle = getIntent().getExtras();
        FsLogger.log("SETUP: checking if bundle was added");
        if (bundle != null) {
            FsLogger.log("SETUP: bundle was added");
            if (bundle.containsKey(NavigationHelper.CONNECTION_LOST_ARG)) {
                showRadioConnectionLostMessageDialog();
            }
        }
    }

    private void initViewPager() {
        NoSpeakerFoundPagerAdapter mNoSpeakerFoundPagerAdapter = new NoSpeakerFoundPagerAdapter(getSupportFragmentManager());
        this.mViewPager = (ViewPager) findViewById(R.id.viewPagerNoSpeakerFound);
        this.mViewPager.setAdapter(mNoSpeakerFoundPagerAdapter);
        this.mViewPager.setEnabled(false);
        this.mScanSpeakersFragment = findViewById(R.id.layoutFragmentScanning);
    }

    public void onNewSpeakersFound(List<AccessPointModel> deviceList) {
        this.mScanIsRunning = false;
        if (!deviceList.isEmpty() || HomeSpeakersMediator.mNotConfiguredRadios.size() != 0) {
            showScanningNewSpeakersFragment();
            return;
        }
        swapToolbarContent();
        showNoNewSpeakersFoundView();
    }

    public void goToNextPage() {
        int indexOfPage = this.mViewPager.getCurrentItem();
        if (indexOfPage == 0) {
            this.mViewPager.setCurrentItem(1, true);
        } else if (indexOfPage == 1) {
            this.mViewPager.setCurrentItem(2, true);
        } else if (indexOfPage == 2) {
            this.mViewPager.setCurrentItem(3, true);
        } else if (indexOfPage == 3) {
            this.mViewPager.setCurrentItem(2, true);
        }
    }

    public void cancelSetup() {
        NavigationHelper.goToHome(this);
    }

    public void scanNewSpeakers() {
        hideShowToolbarImageView();
        showScanningNewSpeakersFragment();
        scanForNewSpeakers();
    }

    private void showScanningNewSpeakersFragment() {
        this.mScanSpeakersFragment.setVisibility(0);
        this.mViewPager.setVisibility(8);
        invalidateOptionsMenu();
    }

    private void showNoNewSpeakersFoundView() {
        this.mViewPager.setCurrentItem(0, false);
        this.mScanSpeakersFragment.setVisibility(8);
        this.mViewPager.setVisibility(0);
        invalidateOptionsMenu();
        setTitle((int) R.string.f60setupguide_title);
    }

    private void swapToolbarContent() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        ((TextView) toolbar.findViewById(R.id.titleTextView)).setVisibility(0);
        ((ImageView) toolbar.findViewById(R.id.titleImageView)).setVisibility(8);
    }

    private void hideShowToolbarImageView() {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        ((TextView) toolbar.findViewById(R.id.titleTextView)).setVisibility(8);
        ((ImageView) toolbar.findViewById(R.id.titleImageView)).setVisibility(0);
    }

    private void scanForNewSpeakers() {
        this.mScanIsRunning = true;
        invalidateOptionsMenu();
        ((ISetupChildFragment) getSupportFragmentManager().findFragmentById(R.id.layoutFragmentScanning)).refreshContent();
    }

    private class NoSpeakerFoundPagerAdapter extends FragmentPagerAdapter {
        private static final int NO_SPEAKER_FOUND_HELP_SCREEN_1_IDX = 0;
        private static final int NO_SPEAKER_FOUND_HELP_SCREEN_2_IDX = 1;
        private static final int NO_SPEAKER_FOUND_HELP_SCREEN_3_IDX = 2;
        private static final int NO_SPEAKER_FOUND_HELP_SCREEN_4_IDX = 3;
        private static final int NUM_FRAGMENTS = 4;

        private NoSpeakerFoundPagerAdapter(FragmentManager supportFragmentManager) {
            super(supportFragmentManager);
        }

        public Fragment getItem(int position) {
            if (position == 0) {
                return getNoSpakerFoundFragment(position);
            }
            if (position == 1) {
                return getNoSpakerFoundFragment(position);
            }
            if (position == 2) {
                return getNoSpakerFoundFragment(position);
            }
            if (position == 3) {
                return getNoSpakerFoundFragment(position);
            }
            return null;
        }

        private Fragment getNoSpakerFoundFragment(int position) {
            try {
                return (Fragment) FragmentFactory.getInstanece().getNoSpeakerFoundFragmentClass(position).newInstance();
            } catch (Exception e) {
                ThrowableExtension.printStackTrace(e);
                return null;
            }
        }

        public int getCount() {
            return 4;
        }
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_refresh, menu);
        return super.onCreateOptionsMenu(menu);
    }

    public boolean onPrepareOptionsMenu(Menu menu) {
        if (this.mViewPager.getVisibility() == 0 || this.mScanIsRunning) {
            menu.findItem(R.id.action_rescan).setVisible(false);
        } else {
            menu.findItem(R.id.action_rescan).setVisible(true);
        }
        return super.onPrepareOptionsMenu(menu);
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        int i = item.getItemId();
        if (i == 16908332) {
            NavigationHelper.goToHomeAndReconnectToInitialWiFi(this);
            return true;
        } else if (i != R.id.action_rescan) {
            return super.onOptionsItemSelected(item);
        } else {
            scanForNewSpeakers();
            return true;
        }
    }

    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_right);
        SetupManager.getInstance().reconnectToInitialWiFiNetwork();
    }

    private void showRadioConnectionLostMessageDialog() {
        if (DialogsHolder.isShowing("setup_connection_lost")) {
            DialogsHolder.dismissDialog("setup_connection_lost");
        }
        if (!DialogsHolder.isShowingOrActivityIsFinishing("setup_connection_lost", this)) {
            String radioName = getRadioName();
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle((int) R.string.f90startingconnection_lost_title);
            builder.setMessage((CharSequence) getString(R.string.f89startingconnection_lost_description, new Object[]{radioName}));
            builder.setPositiveButton(17039370, (DialogInterface.OnClickListener) null);
            Dialog mConnectionLostDialog = builder.create();
            DialogsHolder.addDialogToCollection("setup_connection_lost", mConnectionLostDialog);
            mConnectionLostDialog.show();
        }
    }

    private String getRadioName() {
        if (SetupManager.getInstance().getCurrentRadio() == null) {
            return getString(R.string.f92startingselected_audio_device);
        }
        String radioFriendlyName = SetupManager.getInstance().getCurrentRadio().getFriendlyName();
        return getRadioNameAndMac(radioFriendlyName) + " " + getRadioColor(radioFriendlyName);
    }

    private String getRadioNameAndMac(String radioFullName) {
        String[] radioName = radioFullName.split(EventsFilesManager.ROLL_OVER_FILE_NAME_SEPARATOR);
        return radioName[0] + " " + radioName[radioName.length - 1];
    }

    private String getRadioColor(String radioFullName) {
        String[] radioName = radioFullName.split(EventsFilesManager.ROLL_OVER_FILE_NAME_SEPARATOR);
        if (radioName.length == 3) {
            return radioName[1];
        }
        return radioName[1] + " " + radioName[2];
    }
}
