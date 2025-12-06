package com.frontier_silicon.components;

import android.content.Context;
import android.text.TextUtils;
import com.frontier_silicon.NetRemoteLib.Discovery.IRadioDiscoveryListener;
import com.frontier_silicon.NetRemoteLib.Discovery.scanner.IScanListener;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomDeviceListAll;
import com.frontier_silicon.NetRemoteLib.Radio.ConnectionErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.IConnectionCallback;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.NetRemoteLib.Radio.TransportErrorDetail;
import com.frontier_silicon.components.common.IRadioPINManager;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.frontier_silicon.components.connection.BeforeConnectionNodesSetter;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class NetRemoteManager {
    public static final String RADIO_DEFAULT_PIN = "1234";
    public static final String RADIO_HUI_DEFAULT_ADDRESS = "172.24.0.1";
    private static NetRemoteManager mInstance = null;
    private BeforeConnectionNodesSetter mBeforeConnectionNodesSetter = new BeforeConnectionNodesSetter();
    /* access modifiers changed from: private */
    public NetRemote mNetRemote;
    private List<IConnectionCallback> mRadioConnListeners = new CopyOnWriteArrayList();
    boolean mRadioConnectionCompleted = true;
    private IRadioPINManager mRadioPINManager = null;

    public static NetRemoteManager getInstance() {
        if (mInstance == null) {
            mInstance = new NetRemoteManager();
        }
        return mInstance;
    }

    private NetRemoteManager() {
    }

    public boolean initNetRemote(Context context, String[] vendorIDList, String[] firmwareBlacklist, String[] bonjourServiceTypeList, int scannersFlag, boolean cacheRadios, boolean useGetMultipleForDeviceDetailsRetrieval, boolean showAlsoMissingSpeakers) {
        this.mNetRemote = new NetRemote(context, scannersFlag);
        this.mNetRemote.setVendorIDsList(vendorIDList);
        this.mNetRemote.setFirmwareBlacklist(firmwareBlacklist);
        this.mNetRemote.setBonjourServiceTypeList(bonjourServiceTypeList);
        this.mNetRemote.getRadioListKeeper().cacheRadiosForFutureUse(cacheRadios);
        this.mNetRemote.getDiscoveryService().setUseGetMultipleForDeviceDetailsRetrieval(useGetMultipleForDeviceDetailsRetrieval);
        this.mNetRemote.setShowAlsoMissingSpeakers(showAlsoMissingSpeakers);
        return true;
    }

    public void setLogTraceFlag(int logFlagValue) {
        NetRemote.setLogTraceFlag(logFlagValue);
    }

    public Radio getCurrentRadio() {
        return this.mNetRemote.getCurrentRadio();
    }

    public NetRemote getNetRemote() {
        return this.mNetRemote;
    }

    public void setCurrentRadio(Radio radio) {
        this.mNetRemote.setCurrentRadio(radio);
    }

    public synchronized void connectToRadio(final Radio radio, final boolean synchronous, boolean setNodesBeforeConnection, final boolean failSilently) {
        if (this.mRadioConnectionCompleted && radio != null) {
            this.mRadioConnectionCompleted = false;
            radio.setPIN(getPIN(radio));
            if (!setNodesBeforeConnection) {
                connectToRadioAfterNameOfPhoneWasSet(radio, synchronous, failSilently);
            } else {
                this.mBeforeConnectionNodesSetter.setNeededNodes(radio, synchronous, new RadioNodeUtil.INodeSetResultListener() {
                    public void onNodeSetResult(boolean success) {
                        if (success) {
                            NetRemoteManager.this.connectToRadioAfterNameOfPhoneWasSet(radio, synchronous, failSilently);
                        } else {
                            NetRemoteManager.this.mRadioConnectionCompleted = true;
                        }
                    }
                });
            }
        }
    }

    /* access modifiers changed from: package-private */
    public void connectToRadioAfterNameOfPhoneWasSet(Radio radio, boolean synchronous, final boolean failSilently) {
        Radio currentRadio = this.mNetRemote.getCurrentRadio();
        if (currentRadio != null) {
            currentRadio.close();
            setCurrentRadio((Radio) null);
        }
        FsLogger.log("connectToRadio: Try connect to radio " + radio);
        radio.connect(synchronous, new IConnectionCallback() {
            long mStartOfConnect = System.currentTimeMillis();

            public void onConnectionSuccess(Radio radio) {
                FsLogger.log("Connected to " + radio + " connectedOk: " + radio.isConnectionOk());
                NetRemoteManager.this.setCurrentRadio(radio);
                NetRemoteManager.this.mRadioConnectionCompleted = true;
                NetRemoteManager.this.notifyRadioConnected(radio);
            }

            public void onConnectionError(Radio radio, ConnectionErrorResponse error) {
                FsLogger.log("Error connecting to " + radio + " " + error, LogLevel.Error);
                Radio currentRadio = NetRemoteManager.this.mNetRemote.getCurrentRadio();
                if (currentRadio == null || currentRadio.equals(radio)) {
                    NetRemoteManager.this.setCurrentRadio((Radio) null);
                } else {
                    FsLogger.log("NetRemoteManager: connection error received for different speaker than current connection");
                }
                NetRemoteManager.this.mRadioConnectionCompleted = true;
                if (canFailSilently(error)) {
                    FsLogger.log("Failing silently", LogLevel.Error);
                } else {
                    NetRemoteManager.this.notifyRadioConnectionError(radio, error);
                }
            }

            public void onDisconnected(Radio radio, ConnectionErrorResponse error) {
                FsLogger.log("Connection lost to " + radio + " " + error, LogLevel.Error);
                Radio currentRadio = NetRemoteManager.this.mNetRemote.getCurrentRadio();
                if (currentRadio == null || currentRadio.equals(radio)) {
                    NetRemoteManager.this.setCurrentRadio((Radio) null);
                } else {
                    FsLogger.log("NetRemoteManager: disconnected error received for different speaker than current connection");
                }
                NetRemoteManager.this.mRadioConnectionCompleted = true;
                if (canFailSilently(error)) {
                    FsLogger.log("Failing silently", LogLevel.Error);
                } else {
                    NetRemoteManager.this.notifyRadioConnectionLost(radio, error);
                }
            }

            private boolean canFailSilently(ConnectionErrorResponse error) {
                boolean failHappenedFast;
                boolean z = true;
                if (NetRemoteManager.isSessionStolenError(error)) {
                    return false;
                }
                if (System.currentTimeMillis() - this.mStartOfConnect < 60000) {
                    failHappenedFast = true;
                } else {
                    failHappenedFast = false;
                }
                if (!failSilently || !failHappenedFast) {
                    z = false;
                }
                return z;
            }
        });
    }

    public static boolean isPinError(ErrorResponse error) {
        TransportErrorDetail errorTransportDetail = error.getTransportDetail();
        if (errorTransportDetail == null || errorTransportDetail.getErrorCode() != TransportErrorDetail.ErrorCode.PinError) {
            return false;
        }
        return true;
    }

    public static boolean isSessionStolenError(ErrorResponse error) {
        TransportErrorDetail errorTransportDetail = error.getTransportDetail();
        if (errorTransportDetail == null || errorTransportDetail.getErrorCode() != TransportErrorDetail.ErrorCode.InvalidSession) {
            return false;
        }
        return true;
    }

    public boolean addConnectionListener(IConnectionCallback listener) {
        return !this.mRadioConnListeners.contains(listener) && this.mRadioConnListeners.add(listener);
    }

    public boolean removeConnectionListener(IConnectionCallback listener) {
        return this.mRadioConnListeners.remove(listener);
    }

    /* access modifiers changed from: package-private */
    public void notifyRadioConnected(Radio radio) {
        for (IConnectionCallback listener : this.mRadioConnListeners) {
            listener.onConnectionSuccess(radio);
        }
    }

    public void notifyRadioConnectionError(Radio radio, ConnectionErrorResponse error) {
        for (IConnectionCallback listener : this.mRadioConnListeners) {
            listener.onConnectionError(radio, error);
        }
    }

    public void notifyRadioConnectionLost(Radio radio, ConnectionErrorResponse error) {
        for (IConnectionCallback listener : this.mRadioConnListeners) {
            listener.onDisconnected(radio, error);
        }
    }

    public boolean checkConnection() {
        return checkConnection(this.mNetRemote.getCurrentRadio());
    }

    public boolean checkConnection(Radio radio) {
        if (radio != null && radio.isConnectionOk()) {
            return true;
        }
        FsLogger.log("NetRemoteManager checkConnection failed: No Radio connection", LogLevel.Error);
        return false;
    }

    public Radio getRadioFromSN(String serialNumber) {
        if (TextUtils.isEmpty(serialNumber)) {
            return null;
        }
        for (Radio radio : this.mNetRemote.getAllRadios()) {
            if (serialNumber.equals(radio.getSN())) {
                return radio;
            }
        }
        return null;
    }

    public void setRadioPINManager(IRadioPINManager radioPINManager) {
        this.mRadioPINManager = radioPINManager;
    }

    public String getPIN(Radio radio) {
        String radioSN = radio.getSN();
        if (this.mRadioPINManager == null || !this.mRadioPINManager.isPINSaved(radioSN)) {
            return RADIO_DEFAULT_PIN;
        }
        return this.mRadioPINManager.getPIN(radioSN);
    }

    public boolean addScanListener(IScanListener listener) {
        return this.mNetRemote.getDiscoveryService().addListener(listener);
    }

    public boolean removeScanListener(IScanListener listener) {
        return this.mNetRemote.getDiscoveryService().removeListener(listener);
    }

    public boolean addRadioDiscoveryListener(IRadioDiscoveryListener listener) {
        return this.mNetRemote.addRadioDiscoveryListener(listener);
    }

    public boolean removeRadioDiscoveryListener(IRadioDiscoveryListener listener) {
        return this.mNetRemote.removeRadioDiscoveryListener(listener);
    }

    public void startBackgroundRadioScan(boolean clearExistingRadios) {
        stopBackgroundRadioScan();
        FsLogger.log("startBackgroundRadioScan: NetRemote start background scan");
        this.mNetRemote.getDiscoveryService().start(clearExistingRadios);
    }

    public void stopBackgroundRadioScan() {
        FsLogger.log("stopBackgroundRadioScan: NetRemote stop background scan");
        this.mNetRemote.getDiscoveryService().stop();
    }

    public void resumeRadios() {
        this.mNetRemote.resume();
    }

    public void pauseRadios() {
        this.mNetRemote.pause();
    }

    public void rescan() {
        this.mNetRemote.getDiscoveryService().rescan();
    }

    public List<Radio> getRadios() {
        return this.mNetRemote.getRadios();
    }

    public boolean matchUDN(String ssdpUDN, String multiroomUDN) {
        if (TextUtils.isEmpty(ssdpUDN) || TextUtils.isEmpty(multiroomUDN)) {
            return false;
        }
        String[] udnParts = ssdpUDN.split("-");
        String finalPartSSDP = "";
        if (udnParts.length > 0) {
            finalPartSSDP = udnParts[udnParts.length - 1];
        }
        if (finalPartSSDP.contains(":")) {
            finalPartSSDP = finalPartSSDP.replace(":", "");
        }
        String[] udnParts2 = multiroomUDN.split("-");
        String finalPartUDN = "";
        if (udnParts2.length > 0) {
            finalPartUDN = udnParts2[udnParts2.length - 1];
        }
        if (finalPartUDN.contains(":")) {
            finalPartUDN = finalPartUDN.replace(":", "");
        }
        return finalPartSSDP.equalsIgnoreCase(finalPartUDN);
    }

    private void resetAllConnectionData() {
        this.mNetRemote.closeCurrentRadio();
        this.mRadioConnectionCompleted = true;
    }

    public void resetNetRemote() {
        resetAllConnectionData();
        this.mNetRemote.networkReInit();
    }

    public Radio getRadio(String udn) {
        for (Radio radio : this.mNetRemote.getAllRadios()) {
            if (matchUDN(radio.getUDN(), udn)) {
                return radio;
            }
        }
        return null;
    }

    public boolean isDiscoveryScanActive() {
        return this.mNetRemote.getDiscoveryService().isRunning();
    }

    public void allowSpeakerToBeAddedFromDeviceListAll(boolean allow) {
        this.mNetRemote.getDiscoveryService().allowSpeakerToBeAddedFromDeviceListAll(allow);
    }

    public void tryToAddSpeakerFromDeviceListAll(BaseMultiroomDeviceListAll.ListItem item) {
        this.mNetRemote.getDiscoveryService().tryToAddSpeakerFromDeviceListAll(item);
    }
}
