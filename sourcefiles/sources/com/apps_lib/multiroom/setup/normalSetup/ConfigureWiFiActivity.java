package com.apps_lib.multiroom.setup.normalSetup;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Toast;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.R;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.databinding.ActivitySetupWifiBinding;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysNetWlanScanList;
import com.frontier_silicon.components.common.GuiUtils;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.frontier_silicon.components.setup.RadioNetworkConfig.EConnectionType;
import com.frontier_silicon.components.setup.RadioNetworkConfig.RadioNetworkConfigParams;
import com.frontier_silicon.loggerlib.FsLogger;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ConfigureWiFiActivity extends UEActivityBase {
    public static final String FRAGMENT_TAG = "TAG_SETUP_NEW_SPEAKER_FRAGMENT";
    private ActivitySetupWifiBinding mBinding;
    /* access modifiers changed from: private */
    public WiFiForRadioArrayAdapter mListAdapter;
    /* access modifiers changed from: private */
    public List<BaseSysNetWlanScanList.ListItem> mScanList = new ArrayList();
    /* access modifiers changed from: private */
    public ScanAvailableWiFiNetworksCallback mScanWiFiListener;
    private ProgressBar mScanningProgress;
    /* access modifiers changed from: private */
    public BaseSysNetWlanScanList.ListItem mSelectedAP;
    private SetupConnectionStateMediator mSetupConnectionStateMediator;
    private Date mTimeStampOfStartedScanListener;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View view = LayoutInflater.from(this).inflate(R.layout.activity_setup_wifi, (ViewGroup) null);
        this.mBinding = (ActivitySetupWifiBinding) DataBindingUtil.bind(view);
        setContentView(view);
        setupAppBar();
        enableUpNavigation();
        setTitle(R.string.setup_android_choose_wifi_title);
        this.mSetupConnectionStateMediator = new SetupConnectionStateMediator(this);
        setupControls();
    }

    public void onResume() {
        super.onResume();
        addWiFiNetworksToAdapter();
        this.mSetupConnectionStateMediator.onResume(this);
    }

    public void onPause() {
        super.onPause();
        this.mSetupConnectionStateMediator.onPause();
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_refresh, menu);
        return super.onCreateOptionsMenu(menu);
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        int i = item.getItemId();
        if (i == 16908332) {
            NavigationHelper.goToHomeAndReconnectToInitialWiFi(this);
            return true;
        } else if (i != R.id.action_rescan) {
            return super.onOptionsItemSelected(item);
        } else {
            rescanWiFi();
            return true;
        }
    }

    private void setupControls() {
        View listHeaderView = LayoutInflater.from(this).inflate(R.layout.list_item_header, (ViewGroup) null);
        View listFooterView = LayoutInflater.from(this).inflate(R.layout.list_item_footer, (ViewGroup) null);
        this.mBinding.listViewWiFiNetworks.addHeaderView(listHeaderView, (Object) null, false);
        this.mBinding.listViewWiFiNetworks.addFooterView(listFooterView, (Object) null, false);
        this.mScanningProgress = this.mBinding.progressScanning;
        this.mScanningProgress.setMax(34);
        updateScanningControls();
        this.mListAdapter = new WiFiForRadioArrayAdapter(this, 17367043, this.mScanList);
        this.mBinding.listViewWiFiNetworks.setAdapter(this.mListAdapter);
        this.mBinding.listViewWiFiNetworks.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position < ConfigureWiFiActivity.this.mListAdapter.getCount()) {
                    BaseSysNetWlanScanList.ListItem unused = ConfigureWiFiActivity.this.mSelectedAP = (BaseSysNetWlanScanList.ListItem) parent.getItemAtPosition(position);
                    if (ConfigureWiFiActivity.this.mSelectedAP != null) {
                        ConfigureWiFiActivity.this.setConfigNetworkParams();
                        if (ConfigureWiFiActivity.this.mSelectedAP.getPrivacy()) {
                            ConfigureWiFiActivity.this.goToPasswordPage();
                        } else {
                            ConfigureWiFiActivity.this.goToFinalisingPage();
                        }
                    }
                } else if (position == ConfigureWiFiActivity.this.mListAdapter.getCount()) {
                    ConfigureWiFiActivity.this.goToManualSetup();
                }
            }
        });
    }

    private void addWiFiNetworksToAdapter() {
        if (!SetupManager.getInstance().isConnectedToRadio()) {
            this.mSetupConnectionStateMediator.navigateToConnectionLost();
        } else if (!scanListenerIsValid()) {
            this.mSelectedAP = null;
            this.mScanWiFiListener = new ScanAvailableWiFiNetworksCallback();
            this.mTimeStampOfStartedScanListener = new Date();
            updateScanningControls();
            SetupManager.getInstance().scanAvailableWiFiNetworks(this.mScanWiFiListener);
        } else {
            SetupManager.getInstance().scanAvailableWiFiNetworks(this.mScanWiFiListener);
        }
    }

    /* access modifiers changed from: private */
    public void updateScanningControls() {
        int i;
        int i2 = 0;
        boolean mScanListenerIsValid = scanListenerIsValid();
        this.mScanningProgress.setProgress(0);
        ListView listView = this.mBinding.listViewWiFiNetworks;
        if (mScanListenerIsValid) {
            i = 8;
        } else {
            i = 0;
        }
        listView.setVisibility(i);
        ProgressBar progressBar = this.mScanningProgress;
        if (!mScanListenerIsValid) {
            i2 = 8;
        }
        progressBar.setVisibility(i2);
    }

    private boolean scanListenerIsValid() {
        if (this.mScanWiFiListener == null) {
            return false;
        }
        if (this.mTimeStampOfStartedScanListener == null || ((double) (new Date().getTime() - this.mTimeStampOfStartedScanListener.getTime())) / 1000.0d <= 34.0d) {
            return true;
        }
        return false;
    }

    /* access modifiers changed from: protected */
    public void rescanWiFi() {
        if (this.mListAdapter != null) {
            this.mListAdapter.clear();
            this.mListAdapter.notifyDataSetChanged();
            SetupManager.getInstance().removeScannedListOfWiFis();
            addWiFiNetworksToAdapter();
        }
    }

    /* access modifiers changed from: private */
    public void setConfigNetworkParams() {
        RadioNetworkConfigParams configParams = new RadioNetworkConfigParams();
        configParams.mConnectionType = EConnectionType.WiFi;
        if (this.mSelectedAP == null) {
            FsLogger.log("mSelectedAP was null when the user tried to commit wifi settings");
            Toast.makeText(getApplicationContext(), R.string.select_wifi_again, 0).show();
            return;
        }
        configParams.mSelectedAPKeyId = this.mSelectedAP.getKey().longValue();
        configParams.mSSID = RadioNodeUtil.getHumanReadableSSID(this.mSelectedAP.getSSID());
        SetupManager.getInstance().setNetworkConfigParams(configParams);
    }

    private class ScanAvailableWiFiNetworksCallback implements IScanAvailableWifiNetworksListener {
        private ScanAvailableWiFiNetworksCallback() {
        }

        public void onReceiveWiFiNetworks(ArrayList<BaseSysNetWlanScanList.ListItem> mAPList) {
            GuiUtils.replaceContentsOfList(ConfigureWiFiActivity.this.mScanList, mAPList);
            ConfigureWiFiActivity.this.mListAdapter.notifyDataSetChanged();
            ScanAvailableWiFiNetworksCallback unused = ConfigureWiFiActivity.this.mScanWiFiListener = null;
            ConfigureWiFiActivity.this.updateScanningControls();
        }

        public void onProgress(final int progress) {
            ConfigureWiFiActivity.this.runOnUiThread(new Runnable() {
                public void run() {
                    ConfigureWiFiActivity.this.onProgressChanged(progress);
                }
            });
        }
    }

    /* access modifiers changed from: private */
    public void onProgressChanged(int progress) {
        this.mScanningProgress.setProgress(progress);
    }

    /* access modifiers changed from: private */
    public void goToFinalisingPage() {
        NavigationHelper.goToActivity(this, SetupFinalizingActivity.class, NavigationHelper.AnimationType.SlideToLeft);
    }

    /* access modifiers changed from: private */
    public void goToPasswordPage() {
        NavigationHelper.goToActivity(this, ConfigureWiFiPasswordActivity.class, NavigationHelper.AnimationType.SlideToLeft);
    }

    /* access modifiers changed from: private */
    public void goToManualSetup() {
        NavigationHelper.goToActivity(this, HiddenSSIDActivity.class, NavigationHelper.AnimationType.SlideToLeft);
    }
}
