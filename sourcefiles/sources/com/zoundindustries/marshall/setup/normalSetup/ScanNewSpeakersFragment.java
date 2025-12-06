package com.zoundindustries.marshall.setup.normalSetup;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.databinding.DataBindingUtil;
import android.net.DhcpInfo;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.os.Handler;
import android.support.v4.app.Fragment;
import android.support.v7.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.myHome.SpeakersDiscoveryManager;
import com.apps_lib.multiroom.setup.normalSetup.AccessPointModel;
import com.apps_lib.multiroom.setup.normalSetup.ConfigureFriendlyNameActivity;
import com.apps_lib.multiroom.setup.normalSetup.ConnectToHeadlessAPHelper;
import com.apps_lib.multiroom.setup.normalSetup.IConnectToHeadlessAPListener;
import com.apps_lib.multiroom.setup.normalSetup.INewSpeakersFoundListener;
import com.apps_lib.multiroom.setup.normalSetup.IScanAvailableWifiNetworksListener;
import com.apps_lib.multiroom.setup.normalSetup.ISetupChildFragment;
import com.apps_lib.multiroom.setup.normalSetup.SetupManager;
import com.frontier_silicon.NetRemoteLib.AccessPointUtil;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.components.common.DialogsHolder;
import com.frontier_silicon.components.common.ExternalAppsOpener;
import com.frontier_silicon.components.common.GuiUtils;
import com.frontier_silicon.components.connection.ConnectionState;
import com.frontier_silicon.components.connection.ConnectionStateUtil;
import com.frontier_silicon.components.connection.IConnectionStateListener;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.FragmentScanNewSpeakersBinding;
import com.zoundindustries.marshall.setup.update.UpdateActivity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class ScanNewSpeakersFragment extends Fragment implements IConnectionStateListener, ISetupChildFragment {
    public static final String FRAGMENT_TAG = "TAG_SCAN_NEW_SPEAKER_FRAGMENT";
    protected int NUM_SECONDS_AP_RESCAN = 5;
    protected List<AccessPointModel> mAccessPointsList = new ArrayList();
    protected AccessPointsArrayAdapter mAdapter;
    protected Context mAppContext;
    protected FragmentScanNewSpeakersBinding mBinding;
    protected ConnectToHeadlessAPHelper mConnectHelper = ConnectToHeadlessAPHelper.getInstance();
    protected IConnectToHeadlessAPListener mConnectToAPListener;
    protected int mCurrentTimeProgressOfRescan = -1;
    protected int mNumberOfConnectionAttempts = 0;
    protected Timer mProgressTimer;
    protected boolean mRefreshButtonWasPressed = false;
    protected AccessPointModel mSelectedSpeakerAP;
    protected SetupManager mSetupManager = SetupManager.getInstance();
    protected BroadcastReceiver mWiFiScanReceiver;

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.mBinding = (FragmentScanNewSpeakersBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_scan_new_speakers, container, false);
        return this.mBinding.getRoot();
    }

    /* access modifiers changed from: protected */
    public void setupControls() {
        this.mBinding.listNewSpeakers.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position - ScanNewSpeakersFragment.this.mAdapter.getAccessPointCount() < 0 || ScanNewSpeakersFragment.this.mAdapter.getRadioCount() <= 0) {
                    SpeakersDiscoveryManager.getInstance().stopDiscovery();
                    ScanNewSpeakersFragment.this.connectToSelectedAP(parent, position);
                    return;
                }
                Activity activity = ScanNewSpeakersFragment.this.getActivity();
                Intent intent = new Intent(activity, UpdateActivity.class);
                SetupManager.getInstance().setRadioForPresets(ScanNewSpeakersFragment.this.mAdapter.getRadioForIndex(position));
                activity.startActivity(intent);
            }
        });
        this.mAdapter = new AccessPointsArrayAdapter(getActivity(), R.layout.list_item_new_speaker, this.mAccessPointsList);
        this.mBinding.listNewSpeakers.setAdapter(this.mAdapter);
        this.mBinding.skipButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                NavigationHelper.goToHome(ScanNewSpeakersFragment.this.getActivity());
            }
        });
    }

    /* access modifiers changed from: protected */
    public void connectToAP(AdapterView<?> adapterView, int position) {
        ExternalAppsOpener.openGoogleHome(getActivity());
    }

    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        setupControls();
        this.mAppContext = getActivity().getApplicationContext();
    }

    public void onResume() {
        super.onResume();
        this.mSetupManager.closeRadioConnection();
        registerNetworkListeners();
        if (this.mConnectToAPListener == null) {
            this.mConnectToAPListener = new ConnectToAPListener();
        }
        this.mConnectHelper.setConnectToHeadlessAPListener(this.mConnectToAPListener);
        startScanForNewSpeakers();
        ConnectionStateUtil.getInstance().addListener(this, false);
    }

    public void onPause() {
        super.onPause();
        unregisterNetworkListeners();
        this.mConnectHelper.removeConnectToHeadlessAPListener();
        stopScanForNewSpeakers();
        ConnectionStateUtil.getInstance().removeListener(this);
        this.mSelectedSpeakerAP = null;
    }

    private void startScanForNewSpeakers() {
        rescanWiFiAccessPoints();
    }

    private void stopScanForNewSpeakers() {
        cleanScanTimer();
    }

    /* access modifiers changed from: protected */
    public void getAvailableWiFiAccessPoints() {
        List<AccessPointModel> devicesList = SetupManager.getInstance().getCurrentAccessPoints(this.mAppContext);
        GuiUtils.replaceContentsOfList(this.mAccessPointsList, devicesList);
        Collections.sort(this.mAccessPointsList, new AccessPointModel.NameComparator());
        int numDevicesFound = this.mAdapter.getCount();
        cleanScanTimer();
        updateScanningControls(false);
        this.mAdapter.notifyDataSetChanged();
        this.mBinding.textFoundNumberOfSpeakers.setText(getResources().getString(R.string.f43setupandroidfound_speakers, new Object[]{Integer.valueOf(numDevicesFound)}));
        if (this.mRefreshButtonWasPressed) {
            this.mBinding.listNewSpeakers.setSelectionAfterHeaderView();
            this.mRefreshButtonWasPressed = false;
        }
        notifyParentActivityOnNewSpeakersFound(devicesList);
    }

    private void notifyParentActivityOnNewSpeakersFound(List<AccessPointModel> devicesList) {
        Activity parentActivity = getActivity();
        if (parentActivity != null) {
            try {
                ((INewSpeakersFoundListener) parentActivity).onNewSpeakersFound(devicesList);
            } catch (Exception e) {
                ThrowableExtension.printStackTrace(e);
            }
        }
    }

    private void updateScanningControls(boolean forceShowScanning) {
        boolean mScanning;
        int i;
        int i2;
        int i3;
        int i4 = 8;
        if (this.mProgressTimer != null || forceShowScanning) {
            mScanning = true;
        } else {
            mScanning = false;
        }
        LinearLayout linearLayout = this.mBinding.searchingForSpeakersLayout;
        if (mScanning) {
            i = 0;
        } else {
            i = 8;
        }
        linearLayout.setVisibility(i);
        LinearLayout linearLayout2 = this.mBinding.layoutSpeakersFoundText;
        if (mScanning) {
            i2 = 8;
        } else {
            i2 = 0;
        }
        linearLayout2.setVisibility(i2);
        ListView listView = this.mBinding.listNewSpeakers;
        if (mScanning) {
            i3 = 8;
        } else {
            i3 = 0;
        }
        listView.setVisibility(i3);
        Button button = this.mBinding.skipButton;
        if (!mScanning) {
            i4 = 0;
        }
        button.setVisibility(i4);
        if (!mScanning) {
            getActivity().setTitle(R.string.select_a_speaker_caps);
        }
    }

    /* access modifiers changed from: protected */
    public void rescanWiFiAccessPoints() {
        if (!AccessPointUtil.isWifiEnabled()) {
            showNoWiFiDialog();
        } else if (!AccessPointUtil.checkLocationIfAndroid6OrMore(getContext())) {
            showLocationDialog();
            updateScanningControls(false);
        } else {
            cleanScanTimer();
            if (this.mProgressTimer == null) {
                this.mProgressTimer = new Timer();
                this.mProgressTimer.schedule(new ScanWiFiTimerTask(), 0, 1000);
                updateScanningControls(false);
                this.mAdapter.clear();
                SetupManager.getInstance().startWiFiAccessPointScan();
            }
        }
    }

    private void showNoWiFiDialog() {
        if (!DialogsHolder.isShowingOrActivityIsFinishing("hui_no_wifi_dialog", getActivity())) {
            AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
            builder.setTitle((int) R.string.no_wifi);
            builder.setMessage((int) R.string.offer_enable_wifi);
            builder.setPositiveButton(17039379, (DialogInterface.OnClickListener) new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int which) {
                    ((WifiManager) ScanNewSpeakersFragment.this.mAppContext.getSystemService("wifi")).setWifiEnabled(true);
                }
            });
            builder.setNegativeButton((CharSequence) getString(R.string.go_to_settings), (DialogInterface.OnClickListener) new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int which) {
                    ScanNewSpeakersFragment.this.startActivity(new Intent("android.settings.SETTINGS"));
                }
            });
            AlertDialog dlg = builder.create();
            DialogsHolder.addDialogToCollection("hui_no_wifi_dialog", dlg);
            dlg.show();
        }
    }

    private void showLocationDialog() {
        if (!DialogsHolder.isShowingOrActivityIsFinishing("hui_no_location_dialog", getActivity())) {
            AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
            builder.setTitle((int) R.string.no_location_title);
            builder.setMessage((int) R.string.no_location_message);
            builder.setPositiveButton((CharSequence) getString(R.string.go_to_settings), (DialogInterface.OnClickListener) new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int which) {
                    ScanNewSpeakersFragment.this.startActivity(new Intent("android.settings.LOCATION_SOURCE_SETTINGS"));
                }
            });
            builder.setNegativeButton(17039360, (DialogInterface.OnClickListener) null);
            AlertDialog dlg = builder.create();
            DialogsHolder.addDialogToCollection("hui_no_location_dialog", dlg);
            dlg.show();
        }
    }

    public void refreshContent() {
        rescanWiFiAccessPoints();
        this.mRefreshButtonWasPressed = true;
    }

    class ScanWiFiTimerTask extends TimerTask {
        ScanWiFiTimerTask() {
        }

        public void run() {
            Activity activity = ScanNewSpeakersFragment.this.getActivity();
            if (activity == null) {
                ScanNewSpeakersFragment.this.cleanScanTimer();
            } else {
                activity.runOnUiThread(new Runnable() {
                    public void run() {
                        if (ScanNewSpeakersFragment.this.mCurrentTimeProgressOfRescan < ScanNewSpeakersFragment.this.NUM_SECONDS_AP_RESCAN) {
                            ScanNewSpeakersFragment.this.mCurrentTimeProgressOfRescan++;
                            return;
                        }
                        ScanNewSpeakersFragment.this.cleanScanTimer();
                        ScanNewSpeakersFragment.this.getAvailableWiFiAccessPoints();
                    }
                });
            }
        }
    }

    /* access modifiers changed from: private */
    public void cleanScanTimer() {
        if (this.mProgressTimer != null) {
            this.mProgressTimer.cancel();
            this.mProgressTimer.purge();
        }
        this.mProgressTimer = null;
        this.mCurrentTimeProgressOfRescan = -1;
    }

    private void registerNetworkListeners() {
        unregisterNetworkListeners();
        this.mWiFiScanReceiver = new WifiScanReceiver();
        this.mAppContext.registerReceiver(this.mWiFiScanReceiver, new IntentFilter("android.net.wifi.SCAN_RESULTS"));
    }

    private void unregisterNetworkListeners() {
        if (this.mWiFiScanReceiver != null) {
            this.mAppContext.unregisterReceiver(this.mWiFiScanReceiver);
            this.mWiFiScanReceiver = null;
        }
    }

    private class WifiScanReceiver extends BroadcastReceiver {
        private WifiScanReceiver() {
        }

        public void onReceive(Context c, Intent intent) {
            ScanNewSpeakersFragment.this.getAvailableWiFiAccessPoints();
        }
    }

    private class ConnectToAPListener implements IConnectToHeadlessAPListener {
        private ConnectToAPListener() {
        }

        public void onConnectToApFailed() {
            Activity activity = ScanNewSpeakersFragment.this.getActivity();
            if (activity != null) {
                activity.runOnUiThread(new Runnable() {
                    public void run() {
                        FsLogger.log(">>>>>>>> onConnectToApFailed", LogLevel.Error);
                        ScanNewSpeakersFragment.this.mSetupManager.resetConnectedToHeadlessAP();
                        ScanNewSpeakersFragment.this.mAdapter.notifyDataSetChanged();
                        ScanNewSpeakersFragment.this.showCannotConnectDialog();
                    }
                });
            }
        }
    }

    public void onStateUpdate(final ConnectionState newState) {
        FsLogger.log(">>>>>>>> STATE UPDATED: " + newState);
        getActivity().runOnUiThread(new Runnable() {
            public void run() {
                switch (AnonymousClass8.$SwitchMap$com$frontier_silicon$components$connection$ConnectionState[newState.ordinal()]) {
                    case 1:
                        SetupManager.getInstance().closeRadioConnection();
                        ScanNewSpeakersFragment.this.mNumberOfConnectionAttempts = 0;
                        break;
                    case 2:
                        ScanNewSpeakersFragment.this.onRadioConnected();
                        break;
                    case 3:
                        if (ScanNewSpeakersFragment.this.mNumberOfConnectionAttempts >= 3) {
                            ScanNewSpeakersFragment.this.mSetupManager.resetConnectedToHeadlessAP();
                            if (ScanNewSpeakersFragment.this.mSelectedSpeakerAP != null) {
                                GuiUtils.showToast(ScanNewSpeakersFragment.this.getActivity().getString(R.string.error_connecting_to_radio), ScanNewSpeakersFragment.this.getContext());
                                break;
                            }
                        } else {
                            FsLogger.log("SETUP trying again to reconnect", LogLevel.Error);
                            ScanNewSpeakersFragment.this.connectToGatewayRadioDelayed();
                            break;
                        }
                        break;
                    default:
                        ScanNewSpeakersFragment.this.mConnectHelper.cleanConnectToAPTimer();
                        ScanNewSpeakersFragment.this.connectToGatewayRadio();
                        break;
                }
                ScanNewSpeakersFragment.this.mAdapter.notifyDataSetChanged();
            }
        });
    }

    /* renamed from: com.zoundindustries.marshall.setup.normalSetup.ScanNewSpeakersFragment$8  reason: invalid class name */
    static /* synthetic */ class AnonymousClass8 {
        static final /* synthetic */ int[] $SwitchMap$com$frontier_silicon$components$connection$ConnectionState = new int[ConnectionState.values().length];

        static {
            try {
                $SwitchMap$com$frontier_silicon$components$connection$ConnectionState[ConnectionState.NO_WIFI_OR_ETHERNET.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$com$frontier_silicon$components$connection$ConnectionState[ConnectionState.CONNECTED_TO_RADIO.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$com$frontier_silicon$components$connection$ConnectionState[ConnectionState.DISCONNECTED.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
        }
    }

    /* access modifiers changed from: private */
    public void onRadioConnected() {
        if (NetRemoteManager.getInstance().checkConnection()) {
            this.mSetupManager.setConnectingToRadio(false);
            this.mSetupManager.scanAvailableWiFiNetworks((IScanAvailableWifiNetworksListener) null);
            if (this.mSelectedSpeakerAP != null) {
                openNextActivity();
            } else {
                this.mAdapter.notifyDataSetChanged();
            }
        }
    }

    /* access modifiers changed from: protected */
    public void connectToGatewayRadio() {
        if (AccessPointUtil.isConnectedToHeadlessAP(this.mAppContext.getResources().getStringArray(R.array.suggested_devices_name_parts_array))) {
            this.mNumberOfConnectionAttempts++;
            DhcpInfo dhcpInfo = ((WifiManager) this.mAppContext.getSystemService("wifi")).getDhcpInfo();
            FsLogger.log(">>> GATEWAY: " + AccessPointUtil.integerIPv4ToHumanReadableIPv4(dhcpInfo.serverAddress));
            this.mSetupManager.connectToMicroAPRadio(AccessPointUtil.integerIPv4ToHumanReadableIPv4(dhcpInfo.serverAddress));
            return;
        }
        FsLogger.log("SETUP not connecting to speaker", LogLevel.Info);
        this.mSetupManager.resetConnectedToHeadlessAP();
    }

    /* access modifiers changed from: private */
    public void connectToGatewayRadioDelayed() {
        new Handler().postDelayed(new Runnable() {
            public void run() {
                ScanNewSpeakersFragment.this.connectToGatewayRadio();
            }
        }, 2000);
    }

    /* access modifiers changed from: protected */
    public void openNextActivity() {
        Activity parentActivity = getActivity();
        if (parentActivity != null) {
            NavigationHelper.goToActivity(parentActivity, ConfigureFriendlyNameActivity.class, NavigationHelper.AnimationType.SlideToLeft);
        }
    }

    /* access modifiers changed from: protected */
    public void showCannotConnectDialog() {
        Activity parentActivity = getActivity();
        if (parentActivity != null && !DialogsHolder.isShowingOrActivityIsFinishing("hui_cannot_connect", parentActivity)) {
            AlertDialog.Builder builder = new AlertDialog.Builder(parentActivity);
            builder.setTitle((int) R.string.f55setupcannot_connect_title);
            builder.setMessage((CharSequence) getString(R.string.f37setupandroidcannot_connect_description));
            builder.setPositiveButton(17039370, (DialogInterface.OnClickListener) null);
            AlertDialog dialog = builder.create();
            DialogsHolder.addDialogToCollection("hui_cannot_connect", dialog);
            dialog.show();
        }
    }

    /* access modifiers changed from: protected */
    public void connectToSelectedAP(AdapterView<?> parent, int position) {
        connectToAP(parent, position);
    }
}
