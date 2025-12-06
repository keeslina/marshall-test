package com.zoundindustries.marshall.myHome;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.support.v4.content.res.ResourcesCompat;
import android.support.v4.view.GravityCompat;
import android.support.v4.widget.DrawerLayout;
import android.support.v7.app.ActionBarDrawerToggle;
import android.support.v7.widget.Toolbar;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;
import com.apps_lib.multiroom.IUEChildFragment;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.factory.ActivityFactory;
import com.apps_lib.multiroom.factory.EHomeFragmentTag;
import com.apps_lib.multiroom.factory.FragmentFactory;
import com.apps_lib.multiroom.myHome.IDrawerActivity;
import com.apps_lib.multiroom.myHome.IFragmentSwitcher;
import com.apps_lib.multiroom.myHome.NavDrawerItem;
import com.apps_lib.multiroom.myHome.NavDrawerListAdapter;
import com.apps_lib.multiroom.setup.normalSetup.SetupManager;
import com.frontier_silicon.NetRemoteLib.AccessPointUtil;
import com.frontier_silicon.NetRemoteLib.Discovery.IRadioDiscoveryListener;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.components.connection.ConnectionStateUtil;
import com.frontier_silicon.components.multiroom.MultiroomGroupManager;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.connection.ConnectionLostFragment;
import com.zoundindustries.marshall.help.HelpActivity;
import com.zoundindustries.marshall.settings.multi.MultiSpeakersActivity;
import java.math.BigInteger;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.ByteOrder;
import java.util.ArrayList;

public class HomeActivity extends UEActivityBase implements IFragmentSwitcher, IDrawerActivity, IRadioDiscoveryListener {
    private static final String STATE_NAVIGATION_DRAWER_SETTINGS_ENABLED = "settings_enabled";
    private final int FRAGMENT_CONTAINER_ID = R.id.layoutContentFragment;
    /* access modifiers changed from: private */
    public Boolean exit = false;
    /* access modifiers changed from: private */
    public DrawerLayout mDrawerLayout;
    private ActionBarDrawerToggle mDrawerToggle;
    private boolean mIsFirstRun = true;
    private boolean mIsSpeakerSettingsDisplayed = true;
    private ArrayList<NavDrawerItem> mNavDrawerItems = new ArrayList<>();
    private String mSpeakerIPAddress;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView((int) R.layout.activity_my_home);
        setupControls();
        checkIfOnBoardingNeeded(getIntent());
    }

    public void onSaveInstanceState(Bundle savedInstanceState) {
        savedInstanceState.putBoolean(STATE_NAVIGATION_DRAWER_SETTINGS_ENABLED, this.mIsSpeakerSettingsDisplayed);
        super.onSaveInstanceState(savedInstanceState);
    }

    /* access modifiers changed from: protected */
    public void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        this.mIsSpeakerSettingsDisplayed = savedInstanceState.getBoolean(STATE_NAVIGATION_DRAWER_SETTINGS_ENABLED, true);
    }

    /* access modifiers changed from: protected */
    public void onStart() {
        super.onStart();
        Bundle extras = getIntent().getExtras();
        if (extras == null || !extras.getBoolean("DISCONNECTED", false)) {
            addMainFragment(extras);
        } else {
            getSupportFragmentManager().beginTransaction().add((int) R.id.layoutContentFragment, (Fragment) new ConnectionLostFragment()).commit();
        }
    }

    public void onResume() {
        if (currentNetworkIsAP()) {
            NavigationHelper.startSetupActivity(this);
        }
        initNavigationDrawer(this.mIsSpeakerSettingsDisplayed);
        super.onResume();
        hideToolbar();
    }

    /* access modifiers changed from: protected */
    public void onPause() {
        super.onPause();
        NetRemoteManager.getInstance().addRadioDiscoveryListener(this);
    }

    private void initNavigationDrawer(boolean displaySpeakerSettings) {
        boolean z;
        if (!displaySpeakerSettings || !AccessPointUtil.isConnectedToWiFiOrEthernet()) {
            z = false;
        } else {
            z = true;
        }
        this.mIsSpeakerSettingsDisplayed = z;
        setupAppBar();
        this.mDrawerLayout = (DrawerLayout) findViewById(R.id.drawer_layout);
        this.mDrawerToggle = new ActionBarDrawerToggle(this, this.mDrawerLayout, (Toolbar) findViewById(R.id.toolbar), R.string.f25hamburgeropen_desc, R.string.f23hamburgerclose_desc);
        this.mDrawerToggle.setDrawerIndicatorEnabled(false);
        this.mDrawerToggle.setHomeAsUpIndicator(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_hamburger_menu, getTheme()));
        this.mDrawerToggle.setToolbarNavigationClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (HomeActivity.this.mDrawerLayout.isDrawerVisible((int) GravityCompat.START)) {
                    HomeActivity.this.mDrawerLayout.closeDrawer((int) GravityCompat.START);
                } else {
                    HomeActivity.this.mDrawerLayout.openDrawer((int) GravityCompat.START);
                }
            }
        });
        this.mDrawerLayout.addDrawerListener(this.mDrawerToggle);
        this.mDrawerToggle.syncState();
        this.mNavDrawerItems.clear();
        this.mNavDrawerItems.add(new NavDrawerItem(getString(R.string.hamburger_menu_setup), R.drawable.hamburger_setup_icon));
        if (this.mIsSpeakerSettingsDisplayed) {
            this.mNavDrawerItems.add(new NavDrawerItem(getString(R.string.hamburger_menu_settings), R.drawable.hamburger_settings_icon));
        }
        this.mNavDrawerItems.add(new NavDrawerItem(getString(R.string.hamburger_menu_help), R.drawable.hamburger_help_icon));
        this.mNavDrawerItems.add(new NavDrawerItem(getString(R.string.hamburger_menu_shop), R.drawable.hamburger_shop_icon));
        this.mNavDrawerItems.add(new NavDrawerItem(getString(R.string.hamburger_menu_about), R.drawable.hamburger_about_icon));
        ListView mDrawerList = (ListView) findViewById(R.id.navList);
        mDrawerList.setAdapter(new NavDrawerListAdapter(this, this.mNavDrawerItems));
        mDrawerList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
                HomeActivity.this.onNavDrawerListItemClicked(position);
            }
        });
    }

    private void addMainFragment(Bundle savedInstanceState) {
        if (findViewById(R.id.layoutContentFragment) != null && savedInstanceState == null) {
            hideAllActionButtons();
            EHomeFragmentTag fragmentTag = getTagOfNeededFragment();
            Fragment fragment = FragmentFactory.getFragment(fragmentTag);
            adjustHeaderContent(fragmentTag);
            if (fragment != null) {
                fragment.setArguments(getIntent().getExtras());
                getSupportFragmentManager().beginTransaction().replace(R.id.layoutContentFragment, fragment).commitAllowingStateLoss();
            }
        }
    }

    private void adjustHeaderContent(EHomeFragmentTag fragmentTag) {
        if (fragmentTag.equals(EHomeFragmentTag.ConnectionLostFragment) || fragmentTag.equals(EHomeFragmentTag.NoWiFiFragment) || fragmentTag.equals(EHomeFragmentTag.ScanExistingSpeakers)) {
            hideToolbar();
        } else {
            showToolbar();
        }
    }

    private void hideToolbar() {
        if (getSupportActionBar() != null && this.mIsFirstRun) {
            this.mIsFirstRun = false;
            getSupportActionBar().hide();
            this.mDrawerLayout.setDrawerLockMode(1);
        }
    }

    private void showToolbar() {
        if (getSupportActionBar() != null && !getSupportActionBar().isShowing()) {
            getSupportActionBar().show();
            this.mDrawerLayout.setDrawerLockMode(0);
        }
    }

    public void switchFragment(EHomeFragmentTag fragmentTag) {
        if (fragmentTag.equals(EHomeFragmentTag.NoWiFiFragment)) {
            initNavigationDrawer(false);
        }
        FragmentManager fragmentManager = getSupportFragmentManager();
        Fragment currentFragment = fragmentManager.findFragmentById(R.id.layoutContentFragment);
        if (currentFragment == null || !((IUEChildFragment) currentFragment).getStaticTag().equals(fragmentTag)) {
            runOnUiThread(new Runnable() {
                public void run() {
                    HomeActivity.this.hideAllActionButtons();
                }
            });
            Fragment newFragment = FragmentFactory.getFragment(fragmentTag);
            adjustHeaderContent(fragmentTag);
            FragmentTransaction transaction = fragmentManager.beginTransaction();
            transaction.replace(R.id.layoutContentFragment, newFragment);
            transaction.commit();
        }
    }

    /* access modifiers changed from: private */
    public void hideAllActionButtons() {
        findViewById(R.id.buttonRefresh).setVisibility(8);
        findViewById(R.id.buttonVolume).setVisibility(8);
    }

    private EHomeFragmentTag getTagOfNeededFragment() {
        switch (ConnectionStateUtil.getInstance().getConnectionState()) {
            case NO_WIFI_OR_ETHERNET:
                return EHomeFragmentTag.NoWiFiFragment;
            case DISCONNECTED:
            case INVALID_SESSION:
                return EHomeFragmentTag.ConnectionLostFragment;
            default:
                if (canGoToHome()) {
                    return EHomeFragmentTag.HomeFragment;
                }
                return EHomeFragmentTag.ScanExistingSpeakers;
        }
    }

    private boolean canGoToHome() {
        return (NetRemoteManager.getInstance().getRadios().size() == 0 || MultiroomGroupManager.getInstance().getFlatGroupDeviceList().size() == 0) ? false : true;
    }

    private void setupControls() {
        ImageView closeNavigation = (ImageView) findViewById(R.id.close_drawer);
        if (closeNavigation != null) {
            closeNavigation.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    HomeActivity.this.mDrawerLayout.closeDrawer((int) GravityCompat.START);
                }
            });
        }
    }

    /* access modifiers changed from: protected */
    public void onDestroy() {
        this.mDrawerLayout.removeDrawerListener(this.mDrawerToggle);
        this.mDrawerLayout = null;
        this.mDrawerToggle = null;
        super.onDestroy();
    }

    public void onBackPressed() {
        if (this.mDrawerLayout.isDrawerOpen((int) GravityCompat.START)) {
            this.mDrawerLayout.closeDrawer((int) GravityCompat.START);
        } else {
            closeAppWhenDoubleTapBack();
        }
    }

    private void closeAppWhenDoubleTapBack() {
        if (this.exit.booleanValue()) {
            finish();
            return;
        }
        Toast.makeText(this, getString(R.string.press_back_again), 0).show();
        this.exit = true;
        new Handler().postDelayed(new Runnable() {
            public void run() {
                Boolean unused = HomeActivity.this.exit = false;
            }
        }, 3000);
    }

    public void refreshNavigationDrawer(boolean displaySpeakerSettings) {
        initNavigationDrawer(displaySpeakerSettings);
    }

    /* access modifiers changed from: private */
    public void onNavDrawerListItemClicked(int position) {
        if (!this.mIsSpeakerSettingsDisplayed) {
            switch (position) {
                case 0:
                    openSetupNewSpeakerActivity();
                    break;
                case 1:
                    openHelpActivity();
                    break;
                case 2:
                    openWebShop();
                    break;
                case 3:
                    openAboutActivity();
                    break;
            }
        } else {
            switch (position) {
                case 0:
                    openSetupNewSpeakerActivity();
                    break;
                case 1:
                    openSettingsActivity();
                    break;
                case 2:
                    openHelpActivity();
                    break;
                case 3:
                    openWebShop();
                    break;
                case 4:
                    openAboutActivity();
                    break;
            }
        }
        this.mDrawerLayout.closeDrawer((int) GravityCompat.START);
    }

    private void openSettingsActivity() {
        NavigationHelper.goToActivity(this, MultiSpeakersActivity.class, NavigationHelper.AnimationType.SlideToLeft);
    }

    private void openWebShop() {
        NavigationHelper.openWebViewActivityForURL(this, NavigationHelper.AnimationType.Normal, getResources().getString(R.string.link_marshall_shop));
    }

    private void openSetupNewSpeakerActivity() {
        NavigationHelper.startSetupActivity(this);
    }

    private void openAboutActivity() {
        NavigationHelper.goToActivity(this, ActivityFactory.getActivityFactory().getAboutScreenActivity(), NavigationHelper.AnimationType.SlideToLeft);
    }

    private void openHelpActivity() {
        NavigationHelper.goToActivity(this, HelpActivity.class, NavigationHelper.AnimationType.SlideToLeft);
    }

    private boolean currentNetworkIsAP() {
        String ipAddressString;
        int ipAddress = AccessPointUtil.getWifiManager().getDhcpInfo().gateway;
        if (ByteOrder.nativeOrder().equals(ByteOrder.LITTLE_ENDIAN)) {
            ipAddress = Integer.reverseBytes(ipAddress);
        }
        try {
            ipAddressString = InetAddress.getByAddress(BigInteger.valueOf((long) ipAddress).toByteArray()).getHostAddress();
        } catch (UnknownHostException e) {
            ipAddressString = null;
        }
        return ipAddressString != null && ipAddressString.equals(NetRemoteManager.RADIO_HUI_DEFAULT_ADDRESS);
    }

    public void onRadioFound(Radio radio) {
        if (this.mSpeakerIPAddress != null && this.mSpeakerIPAddress.length() > 0 && radio.getIpAddress().equals(this.mSpeakerIPAddress)) {
            onRadioMatch(radio);
            NetRemoteManager.getInstance().removeRadioDiscoveryListener(this);
        }
    }

    public void onRadioLost(Radio radio) {
    }

    public void onRadioUpdated(Radio radio) {
    }

    private void onRadioMatch(Radio radio) {
        if (radio != null) {
            SetupManager.getInstance().setRadioForPresets(radio);
            NavigationHelper.goToActivity(this, ActivityFactory.getActivityFactory().getSetPresetsActivity(), NavigationHelper.AnimationType.SlideToLeft, true);
            Toast.makeText(this, "Radio: " + radio.getFriendlyName(), 0).show();
            return;
        }
        Toast.makeText(this, "Radio: NOT FOUND", 0).show();
    }

    private void checkIfOnBoardingNeeded(Intent intent) {
        this.mSpeakerIPAddress = intent.getStringExtra("ip_address");
        if (this.mSpeakerIPAddress != null && this.mSpeakerIPAddress.length() > 0) {
            NetRemoteManager.getInstance().addRadioDiscoveryListener(this);
            NetRemoteManager.getInstance().startBackgroundRadioScan(false);
            Toast.makeText(this, "Registered for radio updates for ip:" + this.mSpeakerIPAddress, 0).show();
        }
    }
}
