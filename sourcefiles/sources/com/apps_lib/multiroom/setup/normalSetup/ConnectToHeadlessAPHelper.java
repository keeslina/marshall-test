package com.apps_lib.multiroom.setup.normalSetup;

import android.content.Context;
import android.net.wifi.ScanResult;
import com.apps_lib.multiroom.R;
import com.apps_lib.multiroom.util.DisposableTimerTask;
import com.frontier_silicon.NetRemoteLib.AccessPointUtil;
import com.frontier_silicon.components.common.FsComponentsConfig;
import com.frontier_silicon.components.common.GuiUtils;
import com.frontier_silicon.loggerlib.FsLogger;
import java.util.Timer;

public class ConnectToHeadlessAPHelper {
    private static ConnectToHeadlessAPHelper mInstance;
    private IConnectToHeadlessAPListener mConnectToAPListener;
    private Timer mConnectToAPTimer;
    /* access modifiers changed from: private */
    public SetupManager mSetupManager;
    private DisposableTimerTask mTimerTask;

    private ConnectToHeadlessAPHelper() {
        this.mSetupManager = null;
        this.mConnectToAPListener = null;
        this.mConnectToAPTimer = null;
        this.mSetupManager = SetupManager.getInstance();
    }

    public static ConnectToHeadlessAPHelper getInstance() {
        if (mInstance == null) {
            mInstance = new ConnectToHeadlessAPHelper();
        }
        return mInstance;
    }

    public void setConnectToHeadlessAPListener(IConnectToHeadlessAPListener listener) {
        this.mConnectToAPListener = listener;
    }

    public void removeConnectToHeadlessAPListener() {
        this.mConnectToAPListener = null;
    }

    private void onConnectedWiFi(Context context) {
    }

    /* access modifiers changed from: private */
    public void notifyOnConnectFailed() {
        if (this.mConnectToAPListener != null) {
            this.mConnectToAPListener.onConnectToApFailed();
        }
    }

    public boolean isTryingToConnectToAnAPChosenByUser(String ssid) {
        return this.mSetupManager.isConnectingToHeadlessAP() && ssid.equals(this.mSetupManager.getSSIDOfConnectingAP());
    }

    public boolean isConnectedToHeadlessAPButDifferentRadioConnection(Context context, String ssid) {
        return this.mSetupManager.isConnectedToHeadlessAP(context) && this.mSetupManager.isConnectedToAnotherRadioConnection(ssid);
    }

    private class ConnectToAPFailedTimerTask extends DisposableTimerTask {
        private ConnectToAPFailedTimerTask() {
        }

        public void run() {
            if (this.mIsDisposed) {
                cancel();
                return;
            }
            ConnectToHeadlessAPHelper.this.cleanConnectToAPTimer();
            ConnectToHeadlessAPHelper.this.mSetupManager.reconnectToInitialWiFiNetwork();
            ConnectToHeadlessAPHelper.this.notifyOnConnectFailed();
        }
    }

    private void startConnectToAPTimer() {
        cleanConnectToAPTimer();
        this.mTimerTask = new ConnectToAPFailedTimerTask();
        this.mConnectToAPTimer = new Timer();
        this.mConnectToAPTimer.schedule(this.mTimerTask, (long) (FsComponentsConfig.SECONDS_TO_WAIT_UNTIL_CURRENTLY_CONNECTING_AP_SHOULD_BE_DISMISSED * 1000));
    }

    public void cleanConnectToAPTimer() {
        if (this.mConnectToAPTimer != null) {
            this.mConnectToAPTimer.cancel();
            this.mConnectToAPTimer.purge();
            this.mConnectToAPTimer = null;
        }
        if (this.mTimerTask != null) {
            this.mTimerTask.cancel();
            this.mTimerTask.dispose();
            this.mTimerTask = null;
        }
    }

    public void tryConnectToAP(Context context, AccessPointModel apModel) {
        if (apModel != null && !apModel.getIsGroupHeader()) {
            ScanResult scanResult = apModel.getScanResult();
            if (checkIfShouldTryConnectToAP(context, scanResult)) {
                this.mSetupManager.connectToAccessPoint(scanResult);
                FsLogger.log("Connecting to AP - " + scanResult.SSID);
                startConnectToAPTimer();
            }
        }
    }

    private boolean checkIfShouldTryConnectToAP(Context context, ScanResult scanResult) {
        if (!this.mSetupManager.canConnectToAP(scanResult)) {
            return false;
        }
        if (AccessPointUtil.isOpenAP(scanResult)) {
            return true;
        }
        GuiUtils.showToast(context.getString(R.string.cannot_connect_to_encrypted_ap), context);
        return false;
    }
}
