package com.frontier_silicon.components.connection;

import android.os.Handler;
import com.frontier_silicon.NetRemoteLib.AccessPointUtil;
import com.frontier_silicon.NetRemoteLib.Discovery.IRadioDiscoveryListener;
import com.frontier_silicon.NetRemoteLib.Discovery.scanner.IDiscoveryScanner;
import com.frontier_silicon.NetRemoteLib.Discovery.scanner.IScanListener;
import com.frontier_silicon.NetRemoteLib.IWifiConnection;
import com.frontier_silicon.NetRemoteLib.Radio.ConnectionErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.IConnectionCallback;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.NetRemoteLib.Radio.TransportErrorDetail;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import java.util.Iterator;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.CopyOnWriteArrayList;

public class ConnectionStateUtil implements IConnectionCallback, IScanListener, IRadioDiscoveryListener {
    private static final long RADIO_SEARCH_TIMEOUT_MS = 15000;
    private static ConnectionStateUtil mInstance;
    private CopyOnWriteArrayList<IConnectionStateListener> mConnectionStateListeners = new CopyOnWriteArrayList<>();
    private ConnectionStateModel mConnectionStateModel = new ConnectionStateModel();
    private ConnectionState mCurrentConnectionState = ConnectionState.NOT_CONNECTED_TO_RADIO;
    private Timer mFindRadiosTimeoutTimer;

    public static ConnectionStateUtil getInstance() {
        if (mInstance == null) {
            mInstance = new ConnectionStateUtil();
        }
        return mInstance;
    }

    private ConnectionStateUtil() {
    }

    public void init() {
        registerNetworkListeners();
        NetRemoteManager.getInstance().removeConnectionListener(this);
        NetRemoteManager.getInstance().addConnectionListener(this);
        NetRemoteManager.getInstance().removeScanListener(this);
        NetRemoteManager.getInstance().addScanListener(this);
        NetRemoteManager.getInstance().removeRadioDiscoveryListener(this);
        NetRemoteManager.getInstance().addRadioDiscoveryListener(this);
        initInitialState();
    }

    public boolean addListener(IConnectionStateListener listener, boolean callUpdateState) {
        boolean addOk = false;
        if (listener != null) {
            addOk = this.mConnectionStateListeners.add(listener);
            if (callUpdateState) {
                listener.onStateUpdate(this.mCurrentConnectionState);
            }
        }
        return addOk;
    }

    public boolean removeListener(IConnectionStateListener listener) {
        return this.mConnectionStateListeners.remove(listener);
    }

    private void notifyConnectionStateUpdated(ConnectionState newState) {
        Iterator<IConnectionStateListener> it = this.mConnectionStateListeners.iterator();
        while (it.hasNext()) {
            it.next().onStateUpdate(newState);
        }
    }

    public ConnectionState getConnectionState() {
        return this.mCurrentConnectionState;
    }

    private void setConnectionState(ConnectionState newState, boolean checkSameState) {
        boolean notifyStateUpdated = true;
        if (checkSameState) {
            notifyStateUpdated = this.mCurrentConnectionState != newState;
        }
        if (notifyStateUpdated) {
            this.mCurrentConnectionState = newState;
            notifyConnectionStateUpdated(newState);
        }
    }

    private ConnectionState getConnectionState(ConnectionStateModel connStateModel) {
        if (!AccessPointUtil.isConnectedToWiFiOrEthernet()) {
            FsLogger.log("not connected to WiFI or Ethernet", LogLevel.Info);
            return ConnectionState.NO_WIFI_OR_ETHERNET;
        }
        FsLogger.log("connected to WiFI or Ethernet", LogLevel.Info);
        if (connStateModel.mConnectToRadioInAPMode) {
            return ConnectionState.CONNECTED_RADIO_AP_MODE;
        }
        if (connStateModel.mRadiosSearching) {
            if (connStateModel.mRadiosFound) {
                return ConnectionState.SEARCHING_RADIOS_SPEAKER_FOUND;
            }
            return ConnectionState.SEARCHING_RADIOS_NO_SPEAKER_FOUND_YET;
        } else if (!connStateModel.mRadiosFound && connStateModel.mSearchingTimeElapsed) {
            return ConnectionState.NO_RADIOS_FOUND_AFTER_10_SECONDS;
        } else {
            if (connStateModel.mRadioInvalidSession) {
                return ConnectionState.INVALID_SESSION;
            }
            if (connStateModel.mPinError) {
                return ConnectionState.DISCONNECTED_PIN_ERROR;
            }
            if (connStateModel.mRadioConnectionLost) {
                return ConnectionState.DISCONNECTED;
            }
            if (connStateModel.mRadioConnected) {
                return ConnectionState.CONNECTED_TO_RADIO;
            }
            FsLogger.log("Not connected to radio");
            return ConnectionState.NOT_CONNECTED_TO_RADIO;
        }
    }

    private void onRadioFound(boolean radioFound) {
        this.mConnectionStateModel.mRadiosSearching = false;
        this.mConnectionStateModel.mRadiosFound = radioFound;
        if (radioFound) {
            stopFindRadiosTimeoutTimer();
        }
        setConnectionState(getConnectionState(this.mConnectionStateModel), true);
    }

    public void onConnectionSuccess(Radio radio) {
        this.mConnectionStateModel.mRadioConnectionLost = false;
        this.mConnectionStateModel.mRadioInvalidSession = false;
        this.mConnectionStateModel.mRadiosSearching = false;
        this.mConnectionStateModel.mPinError = false;
        this.mConnectionStateModel.mRadiosFound = true;
        this.mConnectionStateModel.mRadioConnected = true;
        this.mConnectionStateModel.mNotificationTimeout = false;
        setConnectionState(getConnectionState(this.mConnectionStateModel), false);
    }

    public void onConnectionError(Radio radio, ConnectionErrorResponse error) {
        this.mConnectionStateModel.mRadioConnectionLost = true;
        this.mConnectionStateModel.mRadioInvalidSession = false;
        this.mConnectionStateModel.mRadioConnected = false;
        if (NetRemoteManager.isPinError(error)) {
            this.mConnectionStateModel.mPinError = true;
        }
        this.mConnectionStateModel.mNotificationTimeout = false;
        setConnectionState(getConnectionState(this.mConnectionStateModel), false);
    }

    public void onDisconnected(Radio radio, ConnectionErrorResponse error) {
        this.mConnectionStateModel.mRadioConnectionLost = true;
        this.mConnectionStateModel.mRadioConnected = false;
        if (NetRemoteManager.isPinError(error)) {
            this.mConnectionStateModel.mPinError = true;
        }
        boolean isSessionStolen = false;
        boolean notificationTimeout = false;
        if (error != null && AccessPointUtil.isConnectedToWiFiOrEthernet()) {
            isSessionStolen = error.getErrorCode() == ErrorResponse.ErrorCode.InvalidSession;
            notificationTimeout = error.getTransportDetail() != null && error.getTransportDetail().getErrorCode() == TransportErrorDetail.ErrorCode.NotificationTimeout;
        }
        this.mConnectionStateModel.mRadioInvalidSession = isSessionStolen;
        this.mConnectionStateModel.mNotificationTimeout = notificationTimeout;
        setConnectionState(getConnectionState(this.mConnectionStateModel), false);
    }

    public void onRadioFound(Radio radio) {
        onRadioFound(true);
    }

    public void onRadioLost(Radio radio) {
        if (NetRemoteManager.getInstance().getRadios().size() == 0 && !NetRemoteManager.getInstance().checkConnection()) {
            this.mConnectionStateModel.mRadiosFound = false;
            this.mConnectionStateModel.mSearchingTimeElapsed = true;
            this.mConnectionStateModel.mNotificationTimeout = false;
            setConnectionState(getConnectionState(this.mConnectionStateModel), true);
        }
    }

    public void onRadioUpdated(Radio radio) {
        onRadioFound(true);
    }

    public void onScanError(IDiscoveryScanner.ScanError error) {
        onRadioFound(false);
    }

    public void onScanStart() {
        FsLogger.log("ConnectionStateUtil: scan started");
        onStartDiscoveryScan();
    }

    public void updateState() {
        setConnectionState(getConnectionState(this.mConnectionStateModel), true);
    }

    /* access modifiers changed from: private */
    public void resetStateModel() {
        this.mConnectionStateModel.mRadiosSearching = false;
        this.mConnectionStateModel.mRadiosFound = false;
        this.mConnectionStateModel.mRadioConnectionLost = false;
        this.mConnectionStateModel.mRadioInvalidSession = false;
        this.mConnectionStateModel.mRadioConnected = false;
        this.mConnectionStateModel.mSearchingTimeElapsed = false;
        this.mConnectionStateModel.mPinError = false;
        this.mConnectionStateModel.mNotificationTimeout = false;
    }

    public void resetDisconnectState() {
        this.mConnectionStateModel.mRadioInvalidSession = false;
        this.mConnectionStateModel.mNotificationTimeout = false;
        this.mConnectionStateModel.mRadioConnectionLost = false;
        this.mConnectionStateModel.mPinError = false;
        updateState();
    }

    public ConnectionStateModel getConnectionStateModel() {
        return this.mConnectionStateModel;
    }

    /* access modifiers changed from: private */
    public void onWifiChanged() {
        FsLogger.log("ConnectionStateUtil: wifi changed", LogLevel.Info);
        setConnectionState(getConnectionState(this.mConnectionStateModel), true);
    }

    private void registerNetworkListeners() {
        NetRemoteManager.getInstance().getNetRemote().addWifiConnectionListener(new IWifiConnection() {
            public void onConnected() {
                new Handler().postDelayed(new Runnable() {
                    public void run() {
                        ConnectionStateUtil.this.onWifiChanged();
                    }
                }, 1000);
            }

            public void onDisconnected() {
                new Handler().postDelayed(new Runnable() {
                    public void run() {
                        ConnectionStateUtil.this.resetStateModel();
                        ConnectionStateUtil.this.onWifiChanged();
                    }
                }, 100);
            }
        });
    }

    private void initInitialState() {
        if (NetRemoteManager.getInstance().isDiscoveryScanActive()) {
            onStartDiscoveryScan();
        } else {
            onWifiChanged();
        }
    }

    /* access modifiers changed from: private */
    public void onRadioSearchTimeout() {
        this.mConnectionStateModel.mSearchingTimeElapsed = true;
        this.mConnectionStateModel.mRadiosSearching = false;
        setConnectionState(getConnectionState(this.mConnectionStateModel), true);
    }

    private void onStartDiscoveryScan() {
        initFindRadiosTimeoutTimer(RADIO_SEARCH_TIMEOUT_MS);
        this.mConnectionStateModel.mRadiosSearching = true;
        this.mConnectionStateModel.mRadiosFound = false;
        this.mConnectionStateModel.mRadioConnectionLost = false;
        this.mConnectionStateModel.mRadioInvalidSession = false;
        this.mConnectionStateModel.mSearchingTimeElapsed = false;
        this.mConnectionStateModel.mPinError = false;
        setConnectionState(getConnectionState(this.mConnectionStateModel), true);
    }

    private synchronized void initFindRadiosTimeoutTimer(long timeoutMs) {
        stopFindRadiosTimeoutTimer();
        if (this.mFindRadiosTimeoutTimer == null) {
            TimerTask mFindRadiosTimeoutTimerTask = new FindRadiosTimeoutTask();
            this.mFindRadiosTimeoutTimer = new Timer();
            this.mFindRadiosTimeoutTimer.schedule(mFindRadiosTimeoutTimerTask, timeoutMs);
        }
    }

    /* access modifiers changed from: private */
    public synchronized void stopFindRadiosTimeoutTimer() {
        if (this.mFindRadiosTimeoutTimer != null) {
            this.mFindRadiosTimeoutTimer.cancel();
            this.mFindRadiosTimeoutTimer.purge();
            this.mFindRadiosTimeoutTimer = null;
        }
    }

    private class FindRadiosTimeoutTask extends TimerTask {
        private FindRadiosTimeoutTask() {
        }

        public void run() {
            ConnectionStateUtil.this.onRadioSearchTimeout();
            ConnectionStateUtil.this.stopFindRadiosTimeoutTimer();
        }
    }
}
