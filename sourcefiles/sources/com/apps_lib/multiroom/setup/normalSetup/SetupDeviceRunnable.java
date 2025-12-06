package com.apps_lib.multiroom.setup.normalSetup;

import android.text.TextUtils;
import com.apps_lib.multiroom.setup.dateTimeConfig.DateTimeNodesSender;
import com.frontier_silicon.NetRemoteLib.AccessPointUtil;
import com.frontier_silicon.NetRemoteLib.Discovery.ping.PingUtil;
import com.frontier_silicon.NetRemoteLib.Discovery.scanner.IScanOnDemandListener;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Node.BaseCastTos;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysCfgIrAutoPlayFlag;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysClockTimeZone;
import com.frontier_silicon.NetRemoteLib.Node.NodeCastTos;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCfgIrAutoPlayFlag;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysInfoFriendlyName;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.components.common.CommonPreferences;
import com.frontier_silicon.components.common.FsComponentsConfig;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.frontier_silicon.components.setup.RadioNetworkConfig.EConnectionType;
import com.frontier_silicon.components.setup.RadioNetworkConfig.RadioNetworkConfigParams;
import com.frontier_silicon.components.setup.RadioNetworkConfig.RadioWiFiSetup;
import com.frontier_silicon.loggerlib.FsLogger;
import java.util.List;
import java.util.TimeZone;
import java.util.Timer;
import java.util.TimerTask;

class SetupDeviceRunnable implements Runnable {
    /* access modifiers changed from: private */
    public int mCurrentProgress = 0;
    /* access modifiers changed from: private */
    public List<Radio> mFoundRadios = null;
    private final Object mLock = new Object();
    /* access modifiers changed from: private */
    public Timer mProgressTimer;
    /* access modifiers changed from: private */
    public int mSecondsToAchieve = 0;
    private volatile boolean mShouldStopTheTimer = false;
    private IStateOfCheckingHeadlessSetupListener mStateListener;

    static /* synthetic */ int access$208(SetupDeviceRunnable x0) {
        int i = x0.mCurrentProgress;
        x0.mCurrentProgress = i + 1;
        return i;
    }

    SetupDeviceRunnable(IStateOfCheckingHeadlessSetupListener stateListener) {
        setListener(stateListener);
    }

    public void run() {
        setupDeviceImpl();
    }

    /* access modifiers changed from: package-private */
    public void setShouldStopTheTimer(boolean shouldStopTheTimer) {
        this.mShouldStopTheTimer = shouldStopTheTimer;
    }

    private synchronized void setupDeviceImpl() {
        SetupManager setupManager = SetupManager.getInstance();
        RadioNetworkConfigParams configParams = setupManager.getConfigParams();
        boolean isConfiguredOK = false;
        if (!(this.mStateListener == null || configParams == null)) {
            FsLogger.log("SetupManager:setupNetworkForRadio keyId= " + configParams.mSelectedAPKeyId + " region= " + configParams.mRegionId);
            sendConfiguringMessageDependingOnConfigParams(configParams);
            Radio radio = setupManager.getCurrentRadio();
            if (radio != null) {
                setRadioFriendlyName();
                setAutoPlayNode();
                setCastToSNode(radio);
                setTimeZone(radio);
                new DateTimeNodesSender(radio).setup(setupManager.getDateTimeParams());
                new GoogleCastSetupSetter(radio).setCastAcceptance();
                RadioWiFiSetup radioWiFiSetup = new RadioWiFiSetup(radio);
                boolean isConfiguredOK2 = radioWiFiSetup.setupNetwork(configParams);
                isConfiguredOK = radioWiFiSetup.closeSetupNetwork();
            }
            setupManager.closeRadioConnection();
            if (!isConfiguredOK) {
                setStateOfSetup(EStateOfCheckingHeadlessSetup.NodesWereNotSetCorrectly, setupManager);
                setupManager.cleanNetRemote();
            } else if (configParams.mConnectionType == EConnectionType.WPS) {
                setStateOfSetup(EStateOfCheckingHeadlessSetup.WaitOnConnectingWithWPS, setupManager);
                updateProgress(FsComponentsConfig.MAX_SECONDS_TO_CONNECT_WITH_WPS);
                int seconds = 0;
                while (true) {
                    RadioNodeUtil.waitMs(1000);
                    seconds++;
                    if (!this.mShouldStopTheTimer) {
                        if (seconds >= FsComponentsConfig.MAX_SECONDS_TO_CONNECT_WITH_WPS) {
                            break;
                        }
                    } else {
                        this.mShouldStopTheTimer = false;
                        break;
                    }
                }
                sendSetupComplete();
                setupManager.cleanNetRemote();
            } else if (configParams.mConnectionType == EConnectionType.Ethernet) {
                sendSetupComplete();
                setupManager.cleanNetRemote();
            } else if (configParams.mConnectionType == EConnectionType.WiFi) {
                setStateOfSetup(EStateOfCheckingHeadlessSetup.ConnectingToSelectedWiFi, setupManager);
                updateProgress(FsComponentsConfig.MAX_SECONDS_TO_WAIT_FOR_CONNECTING_TO_AP);
                boolean connectedToAP = connectToAPSelectedByUser(configParams);
                if (!connectedToAP) {
                    updateProgress(FsComponentsConfig.MAX_SECONDS_TO_WAIT_FOR_CONNECTING_TO_AP);
                    connectedToAP = connectToAPSelectedByUser(configParams);
                }
                if (!connectedToAP) {
                    setStateOfSetup(EStateOfCheckingHeadlessSetup.CouldntConnectToWiFi, setupManager);
                    setupManager.cleanNetRemote();
                } else {
                    setStateOfSetup(EStateOfCheckingHeadlessSetup.SearchingTheAudioDevice, setupManager);
                    updateProgress(FsComponentsConfig.MAX_SECONDS_TO_LOOK_FOR_CONFIGURED_RADIO);
                    Radio foundRadio = searchDeviceWithDiscovery(FsComponentsConfig.MAX_SECONDS_TO_LOOK_FOR_CONFIGURED_RADIO);
                    if (foundRadio == null) {
                        setStateOfSetup(EStateOfCheckingHeadlessSetup.CouldntFindDeviceWithSSDP, setupManager);
                        setupManager.cleanNetRemote();
                    } else {
                        sendSetupComplete();
                        setupManager.cleanNetRemote();
                        setupManager.setFoundRadioAfterSetup(foundRadio);
                    }
                }
            }
        }
    }

    private void setCastToSNode(Radio radio) {
        radio.setNode((NodeInfo) new NodeCastTos(CommonPreferences.getInstance().getCastTosAcceptance() ? BaseCastTos.Ord.ACTIVE : BaseCastTos.Ord.INACTIVE), true);
        RadioNodeUtil.waitDefaultMs();
    }

    private void setTimeZone(Radio radio) {
        radio.setNode((NodeInfo) new BaseSysClockTimeZone(TimeZone.getDefault().getID()), true);
    }

    private void sendConfiguringMessageDependingOnConfigParams(RadioNetworkConfigParams configParams) {
        SetupManager setupManager = SetupManager.getInstance();
        if (configParams.mConnectionType == EConnectionType.WPS) {
            setStateOfSetup(EStateOfCheckingHeadlessSetup.ConfiguringWithWPS, setupManager);
            updateProgress(FsComponentsConfig.MAX_SECOND_TO_CONFIG_WITH_WPS);
            return;
        }
        setStateOfSetup(EStateOfCheckingHeadlessSetup.ConfiguringAudioDevice, setupManager);
        updateProgress(FsComponentsConfig.MAX_SECONDS_TO_CONFIGURE_THE_DEVICE);
    }

    private void setStateOfSetup(EStateOfCheckingHeadlessSetup stateOfSetup, SetupManager setupManager) {
        setupManager.setStateOfSetup(stateOfSetup);
        sendNewState(stateOfSetup);
    }

    private void setRadioFriendlyName() {
        SetupManager setupManager = SetupManager.getInstance();
        String friendlyName = setupManager.getFriendlyName();
        if (!TextUtils.isEmpty(friendlyName)) {
            setupManager.getCurrentRadio().setNode((NodeInfo) new NodeSysInfoFriendlyName(friendlyName), true);
            RadioNodeUtil.waitDefaultMs();
        }
    }

    private void setAutoPlayNode() {
        SetupManager.getInstance().getCurrentRadio().setNode((NodeInfo) new NodeSysCfgIrAutoPlayFlag(BaseSysCfgIrAutoPlayFlag.Ord.AUTOPLAY_ON), true);
        RadioNodeUtil.waitDefaultMs();
    }

    private synchronized boolean connectToAPSelectedByUser(RadioNetworkConfigParams configParams) {
        int seconds = 0;
        FsLogger.log("Connecting to " + configParams.mSSID);
        AccessPointUtil.connectToAccessPoint(configParams.mSSID, configParams.mWiFiPasscode);
        while (!AccessPointUtil.isConnectedToGivenAP(configParams.mSSID) && seconds < FsComponentsConfig.MAX_SECONDS_TO_WAIT_FOR_CONNECTING_TO_AP) {
            seconds++;
            RadioNodeUtil.waitMs(1000);
        }
        return AccessPointUtil.isConnectedToGivenAP(configParams.mSSID);
    }

    private synchronized Radio searchDeviceWithDiscovery(int secondsAvailable) {
        Radio foundRadio;
        SetupManager setupManager = SetupManager.getInstance();
        this.mFoundRadios = null;
        String friendlyName = setupManager.getFriendlyName();
        FsLogger.log("Starting SSDP scan for " + friendlyName);
        if (TextUtils.isEmpty(friendlyName) || secondsAvailable == 0) {
            foundRadio = null;
        } else {
            NetRemote netRemote = NetRemoteManager.getInstance().getNetRemote();
            if (netRemote == null) {
                foundRadio = null;
            } else {
                netRemote.getDiscoveryService().singleScanOnDemand(false, new IScanOnDemandListener() {
                    public void onScanResults(List<Radio> allRadios) {
                        List unused = SetupDeviceRunnable.this.mFoundRadios = allRadios;
                    }
                });
                while (true) {
                    if (this.mFoundRadios == null && secondsAvailable > 0) {
                        secondsAvailable--;
                        RadioNodeUtil.waitMs(1000);
                        if (this.mShouldStopTheTimer) {
                            this.mShouldStopTheTimer = false;
                            foundRadio = null;
                            break;
                        }
                    }
                }
                if (this.mFoundRadios == null || (foundRadio = radioIsInScanResults(this.mFoundRadios, friendlyName)) == null) {
                    foundRadio = secondsAvailable > 0 ? searchDeviceWithDiscovery(secondsAvailable) : null;
                } else {
                    FsLogger.log("Found with Discovery and PING OK " + friendlyName);
                }
            }
        }
        return foundRadio;
    }

    private Radio radioIsInScanResults(List<Radio> foundRadios, String searchedFriendlyName) {
        for (int i = 0; i < foundRadios.size(); i++) {
            Radio radio = foundRadios.get(i);
            String friendlyName = radio.getFriendlyName();
            if (searchedFriendlyName.contentEquals(friendlyName)) {
                FsLogger.log("Found with Discovery: " + friendlyName + " pinging radio " + radio);
                if (new PingUtil().isRadioAvailable(radio)) {
                    return radio;
                }
                return null;
            }
        }
        return null;
    }

    private void sendSetupComplete() {
        sendNewState(EStateOfCheckingHeadlessSetup.SuccesfullSetup);
    }

    private void updateProgress(int maxDuration) {
        if (this.mProgressTimer != null) {
            this.mProgressTimer.cancel();
            this.mCurrentProgress = this.mSecondsToAchieve;
            sendProgress(this.mSecondsToAchieve);
        }
        this.mSecondsToAchieve += maxDuration;
        this.mProgressTimer = new Timer();
        this.mProgressTimer.schedule(new ProgressTimerTask(), 1000, 1000);
    }

    private class ProgressTimerTask extends TimerTask {
        private ProgressTimerTask() {
        }

        public void run() {
            if (SetupDeviceRunnable.this.mCurrentProgress < SetupDeviceRunnable.this.mSecondsToAchieve) {
                SetupDeviceRunnable.access$208(SetupDeviceRunnable.this);
                SetupDeviceRunnable.this.sendProgress(SetupDeviceRunnable.this.mCurrentProgress);
                return;
            }
            SetupDeviceRunnable.this.sendProgress(SetupDeviceRunnable.this.mSecondsToAchieve);
            SetupDeviceRunnable.this.mProgressTimer.cancel();
        }
    }

    private void sendNewState(EStateOfCheckingHeadlessSetup state) {
        synchronized (this.mLock) {
            if (this.mStateListener != null) {
                this.mStateListener.onStateOfCheckingHeadlessSetupChanged(state);
            }
        }
    }

    /* access modifiers changed from: private */
    public void sendProgress(int progress) {
        synchronized (this.mLock) {
            if (this.mStateListener != null) {
                this.mStateListener.onProgress(progress);
            }
        }
    }

    /* access modifiers changed from: package-private */
    public void cleanTimer() {
        if (this.mProgressTimer != null) {
            this.mProgressTimer.cancel();
            this.mProgressTimer.purge();
            this.mProgressTimer = null;
        }
    }

    public void dispose() {
        setShouldStopTheTimer(false);
        cleanTimer();
        synchronized (this.mLock) {
            this.mStateListener = null;
        }
    }

    public void setListener(IStateOfCheckingHeadlessSetupListener stateListener) {
        synchronized (this.mLock) {
            this.mStateListener = stateListener;
        }
    }
}
