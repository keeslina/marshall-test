package com.apps_lib.multiroom.setup.normalSetup;

import android.content.Context;
import android.net.wifi.ScanResult;
import android.os.AsyncTask;
import android.text.TextUtils;
import com.apps_lib.multiroom.R;
import com.apps_lib.multiroom.setup.dateTimeConfig.DateTimeParams;
import com.apps_lib.multiroom.setup.dateTimeConfig.GetDateTimeIsSupportedTask;
import com.apps_lib.multiroom.setup.dateTimeConfig.IDateTimeCapsListener;
import com.frontier_silicon.NetRemoteLib.AccessPointUtil;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysCapsUtcSettingsList;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysNetWlanRegion;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysNetWlanScanList;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsClockSourceList;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.NetRemoteLib.Radio.RadioHttp;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.components.common.FsComponentsConfig;
import com.frontier_silicon.components.common.TaskHelper;
import com.frontier_silicon.components.setup.RadioNetworkConfig.GetEthernetIsSupportedTask;
import com.frontier_silicon.components.setup.RadioNetworkConfig.IGetEthernetIsSupportedListener;
import com.frontier_silicon.components.setup.RadioNetworkConfig.RadioNetworkConfigParams;
import com.frontier_silicon.loggerlib.FsLogger;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class SetupManager {
    private static SetupManager mInstance = null;
    private NodeSysCapsClockSourceList mClockSourceList = null;
    private Thread mCommitingNetworkConfigThread;
    private RadioNetworkConfigParams mConfigParams;
    private String mConnectingToSSID = "";
    private Radio mCurrentRadio = null;
    private GetDateTimeIsSupportedTask mDateTimeIsSuportedTask = null;
    private Boolean mDateTimeIsSupported = null;
    private DateTimeParams mDateTimeParams = null;
    private Boolean mEthernetIsSupported = null;
    private Radio mFoundRadioAfterSetup;
    private GetRadioFriendlyNameTask mFriendlyNameTask = null;
    private GetEthernetIsSupportedTask mGetEthernetIsSupportedTask;
    private boolean mIsConnectingToHeadlessAP = false;
    private boolean mIsConnectingToRadio = false;
    private AccessPointModel mLastSelectecAccessPoint = null;
    private String mRadioFriendlyName = "";
    private int mRegionId = BaseSysNetWlanRegion.Ord.EUROPE.ordinal();
    private String mSSIDOfCurrentRadioConnection = "";
    private ScanAvailableWiFiNetworksTask mScanWiFiTask = null;
    private ArrayList<BaseSysNetWlanScanList.ListItem> mScannedWiFis = null;
    private SetupDeviceRunnable mSetupDeviceRunnable;
    public boolean mShouldClearListOfWiFis = false;
    private volatile EStateOfCheckingHeadlessSetup mStateOfSettingUpHeadlessSetup = EStateOfCheckingHeadlessSetup.None;
    private Date mTimeOfLastApScan = null;
    private ArrayList<BaseSysCapsUtcSettingsList.ListItem> mUtcTimeZoneList = null;
    private int mWiFiNetworkId = -1;
    private Radio radioForLongClickedPresetSetup = null;

    public interface IGetFriendlyNameAsync {
        void onFriendlyNameRetrieved(String str);
    }

    public static SetupManager getInstance() {
        if (mInstance == null) {
            mInstance = new SetupManager();
        }
        return mInstance;
    }

    private SetupManager() {
    }

    public void saveCurrentWiFiNetworkId() {
        this.mWiFiNetworkId = AccessPointUtil.getCurrentWiFiNetworkId();
    }

    public void setSelectedAccessPoint(AccessPointModel apModel) {
        this.mLastSelectecAccessPoint = apModel;
    }

    public AccessPointModel getLastSelectedAccessPoint() {
        return this.mLastSelectecAccessPoint;
    }

    public void cleanNetRemote() {
        closeRadioConnection();
    }

    public Radio getCurrentRadio() {
        return this.mCurrentRadio;
    }

    public void connectToMicroAPRadio(String radioIPAddr) {
        closeRadio();
        resetConnectedToHeadlessAP();
        this.mIsConnectingToRadio = true;
        this.mSSIDOfCurrentRadioConnection = AccessPointUtil.getSSIDOfCurrentConnection();
        FsLogger.log("Connecting to NetRemote - " + this.mSSIDOfCurrentRadioConnection);
        this.mCurrentRadio = getStaticRadio(radioIPAddr, this.mSSIDOfCurrentRadioConnection);
        NetRemoteManager.getInstance().connectToRadio(this.mCurrentRadio, false, false, false);
    }

    private Radio getStaticRadio(String radioIPAddr, String ssidOfCurrentRadioConnection) {
        Radio radio = NetRemoteManager.getInstance().getNetRemote().createStaticRadioHTTP(radioIPAddr, ssidOfCurrentRadioConnection, "udn");
        ((RadioHttp) radio).setPIN(NetRemoteManager.RADIO_DEFAULT_PIN);
        return radio;
    }

    public boolean isConnectedToRadio() {
        return this.mCurrentRadio != null && this.mCurrentRadio.isConnectionOk();
    }

    public boolean isConnecting(ScanResult scanResult) {
        if (isConnectingToGivenAP(scanResult)) {
            return true;
        }
        if (!this.mIsConnectingToRadio || !isConnectedToGivenAP(scanResult)) {
            return false;
        }
        return true;
    }

    public boolean isConnectedToGivenRadio(ScanResult scanResult) {
        if (isConnectedToRadio() && scanResult.SSID.contentEquals(this.mSSIDOfCurrentRadioConnection)) {
            return isConnectedToGivenAP(scanResult);
        }
        return false;
    }

    public boolean isConnectedToAnotherRadioConnection(String ssid) {
        if (isConnectedToRadio() && !ssid.contentEquals(this.mSSIDOfCurrentRadioConnection)) {
            return true;
        }
        return false;
    }

    public boolean isConnectedToADifferentWiFiThanRadiosConnection() {
        return isConnectedToAnotherRadioConnection(AccessPointUtil.getSSIDOfCurrentConnection());
    }

    public boolean isConnectingToRadio() {
        return this.mIsConnectingToRadio;
    }

    public void setConnectingToRadio(boolean isConnectingToRadio) {
        this.mIsConnectingToRadio = isConnectingToRadio;
    }

    public boolean canConnectToAP(ScanResult scanResult) {
        return scanResult != null && !isConnectedToGivenRadio(scanResult);
    }

    public List<AccessPointModel> getCurrentAccessPoints(Context context) {
        List<ScanResult> scanResults = AccessPointUtil.getScanResults();
        List<AccessPointModel> suggestedDevices = new ArrayList<>();
        sortAccessPointsInAppropriateLists(context, scanResults, suggestedDevices, new ArrayList<>());
        List<AccessPointModel> allDevices = new ArrayList<>();
        allDevices.addAll(suggestedDevices);
        return allDevices;
    }

    private void sortAccessPointsInAppropriateLists(Context context, List<ScanResult> scanResults, List<AccessPointModel> suggestedDevices, List<AccessPointModel> otherDevices) {
        String[] namePartsForSuggestedDevices = getNamePartsForSuggestedDevices(context);
        if (scanResults != null) {
            for (ScanResult scanResult : scanResults) {
                AccessPointModel apModel = new AccessPointModel(scanResult);
                if (nameSeemsToBeHeadless(apModel, namePartsForSuggestedDevices)) {
                    suggestedDevices.add(apModel);
                } else {
                    otherDevices.add(apModel);
                }
            }
        }
    }

    private boolean nameSeemsToBeHeadless(AccessPointModel accessPointModel, String[] namePartsForSuggestedDevices) {
        String name;
        if (accessPointModel.getScanResult() == null || (name = accessPointModel.getScanResult().SSID) == null) {
            return false;
        }
        String name2 = name.toLowerCase();
        for (String huiName : namePartsForSuggestedDevices) {
            if (name2.contains(huiName.toLowerCase())) {
                if (name2.contains("minuet")) {
                    accessPointModel.setSpeakerName(name2);
                } else {
                    accessPointModel.setSpeakerName(huiName);
                }
                return true;
            }
        }
        return false;
    }

    private boolean nameSeemsToBeHeadless(String name, String[] namePartsForSuggestedDevices) {
        if (name == null) {
            return false;
        }
        String name2 = name.toLowerCase();
        for (String huiName : namePartsForSuggestedDevices) {
            if (name2.contains(huiName.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private String[] getNamePartsForSuggestedDevices(Context context) {
        return context.getResources().getStringArray(R.array.suggested_devices_name_parts_array);
    }

    public boolean shoudStartNewAccessPointsScan() {
        if (this.mTimeOfLastApScan != null && ((double) (new Date().getTime() - this.mTimeOfLastApScan.getTime())) / 1000.0d <= ((double) FsComponentsConfig.SECONDS_TO_WAIT_BEFORE_MAKING_NEW_AP_SCAN_WHEN_REQUESTED)) {
            return false;
        }
        return true;
    }

    public boolean startWiFiAccessPointScan() {
        this.mTimeOfLastApScan = new Date();
        return AccessPointUtil.startAccesPointsScan();
    }

    public void connectToAccessPoint(ScanResult accessPoint) {
        closeRadioConnection();
        this.mIsConnectingToHeadlessAP = true;
        this.mIsConnectingToRadio = true;
        this.mConnectingToSSID = accessPoint.SSID;
        AccessPointUtil.connectToAccessPoint(accessPoint);
    }

    public boolean isConnectedToAnyAP() {
        return AccessPointUtil.isConnectedToWiFi();
    }

    public void resetConnectedToHeadlessAP() {
        this.mIsConnectingToHeadlessAP = false;
        this.mConnectingToSSID = "";
        this.mRadioFriendlyName = "";
        this.mIsConnectingToRadio = false;
    }

    public boolean isConnectedToGivenAP(ScanResult scanResult) {
        return AccessPointUtil.isConnectedToGivenAP(scanResult);
    }

    public boolean isConnectingToGivenAP(ScanResult scanResult) {
        if (!this.mIsConnectingToHeadlessAP) {
            return false;
        }
        return scanResult.SSID.contentEquals(this.mConnectingToSSID);
    }

    public boolean isConnectingToHeadlessAP() {
        return this.mIsConnectingToHeadlessAP;
    }

    public String getSSIDOfConnectingAP() {
        return this.mConnectingToSSID;
    }

    public boolean isConnectedToHeadlessAP(Context context) {
        if (!isConnectedToAnyAP()) {
            return false;
        }
        return nameSeemsToBeHeadless(AccessPointUtil.getSSIDOfCurrentConnection(), getNamePartsForSuggestedDevices(context));
    }

    public void setEthernetIsSupported(boolean isSupported) {
        this.mEthernetIsSupported = Boolean.valueOf(isSupported);
    }

    public Boolean getEthernetIsSupported() {
        return this.mEthernetIsSupported;
    }

    public void setFoundRadioAfterSetup(Radio foundRadio) {
        this.mFoundRadioAfterSetup = foundRadio;
    }

    public Radio getFoundRadioAfterSetup() {
        return this.mFoundRadioAfterSetup;
    }

    public void getRadioFriendlyNameAsync(IGetFriendlyNameAsync getFriendlyNameInterface) {
        if (getFriendlyNameInterface != null) {
            if (!TextUtils.isEmpty(this.mRadioFriendlyName)) {
                getFriendlyNameInterface.onFriendlyNameRetrieved(this.mRadioFriendlyName);
            } else if (this.mFriendlyNameTask == null) {
                this.mFriendlyNameTask = new GetRadioFriendlyNameTask(getFriendlyNameInterface);
                TaskHelper.execute(this.mFriendlyNameTask);
            } else {
                this.mFriendlyNameTask.setInterfaceListener(getFriendlyNameInterface);
            }
        }
    }

    public void getDateTimeIsSupportedAsync(IDateTimeCapsListener dateTimeCapsListener) {
        if (dateTimeCapsListener != null) {
            if (this.mDateTimeIsSupported != null) {
                dateTimeCapsListener.onDateTimeSupportUpdate(this.mDateTimeIsSupported.booleanValue());
            } else if (this.mDateTimeIsSuportedTask == null) {
                this.mDateTimeIsSuportedTask = new GetDateTimeIsSupportedTask(getCurrentRadio(), dateTimeCapsListener);
                TaskHelper.execute(this.mDateTimeIsSuportedTask);
            } else {
                this.mDateTimeIsSuportedTask.setInterfaceListener(dateTimeCapsListener);
            }
        }
    }

    public void getEthernetIsSupportedAsync(IGetEthernetIsSupportedListener listener) {
        if (listener != null) {
            if (this.mEthernetIsSupported != null) {
                listener.onEthernetSupported(this.mEthernetIsSupported.booleanValue());
            } else if (this.mGetEthernetIsSupportedTask == null || this.mGetEthernetIsSupportedTask.getStatus() == AsyncTask.Status.FINISHED) {
                this.mGetEthernetIsSupportedTask = new GetEthernetIsSupportedTask(getCurrentRadio(), listener);
                TaskHelper.execute(this.mGetEthernetIsSupportedTask);
            } else {
                this.mGetEthernetIsSupportedTask.setInterfaceListener(listener);
            }
        }
    }

    public void scanAvailableWiFiNetworks(IScanAvailableWifiNetworksListener scanWifiNetworksListener) {
        if (scanWifiNetworksListener != null && this.mScannedWiFis != null) {
            scanWifiNetworksListener.onReceiveWiFiNetworks(this.mScannedWiFis);
        } else if (this.mScanWiFiTask == null) {
            this.mScanWiFiTask = new ScanAvailableWiFiNetworksTask(scanWifiNetworksListener);
            TaskHelper.execute(this.mScanWiFiTask);
        } else {
            this.mScanWiFiTask.setScanWiFiListener(scanWifiNetworksListener);
        }
    }

    public void setupDevice(IStateOfCheckingHeadlessSetupListener stateListener) {
        if (stateListener != null) {
            stateListener.onStateOfCheckingHeadlessSetupChanged(this.mStateOfSettingUpHeadlessSetup);
            if (isFinishedState(this.mStateOfSettingUpHeadlessSetup)) {
                return;
            }
        }
        if (!setupDeviceThreadIsRunning()) {
            if (this.mSetupDeviceRunnable != null) {
                this.mSetupDeviceRunnable.dispose();
            }
            this.mSetupDeviceRunnable = new SetupDeviceRunnable(stateListener);
            this.mCommitingNetworkConfigThread = new Thread(this.mSetupDeviceRunnable);
            this.mCommitingNetworkConfigThread.start();
            return;
        }
        this.mSetupDeviceRunnable.setListener(stateListener);
    }

    public boolean setupDeviceThreadIsRunning() {
        return this.mCommitingNetworkConfigThread != null && this.mCommitingNetworkConfigThread.isAlive() && !this.mCommitingNetworkConfigThread.isInterrupted();
    }

    public void skipSearchingForConfiguredDevice() {
        if (this.mSetupDeviceRunnable != null) {
            this.mSetupDeviceRunnable.setShouldStopTheTimer(true);
        }
    }

    private boolean isFinishedState(EStateOfCheckingHeadlessSetup stateOfSettingUpHeadlessSetup) {
        return stateOfSettingUpHeadlessSetup == EStateOfCheckingHeadlessSetup.CouldntConnectToWiFi || stateOfSettingUpHeadlessSetup == EStateOfCheckingHeadlessSetup.CouldntFindDeviceWithSSDP || stateOfSettingUpHeadlessSetup == EStateOfCheckingHeadlessSetup.NodesWereNotSetCorrectly || stateOfSettingUpHeadlessSetup == EStateOfCheckingHeadlessSetup.SuccesfullSetup || stateOfSettingUpHeadlessSetup == EStateOfCheckingHeadlessSetup.WaitOnConnectingWithWPS;
    }

    public EStateOfCheckingHeadlessSetup getStateOfSetup() {
        return this.mStateOfSettingUpHeadlessSetup;
    }

    public void setStateOfSetup(EStateOfCheckingHeadlessSetup stateOfSetup) {
        this.mStateOfSettingUpHeadlessSetup = stateOfSetup;
    }

    public void resetStateOfSetup() {
        this.mStateOfSettingUpHeadlessSetup = EStateOfCheckingHeadlessSetup.None;
        if (this.mSetupDeviceRunnable != null) {
            this.mSetupDeviceRunnable.setShouldStopTheTimer(false);
            this.mSetupDeviceRunnable.cleanTimer();
        }
    }

    public void setFriendlyName(String friendlyName) {
        this.mRadioFriendlyName = friendlyName;
    }

    public String getFriendlyName() {
        return this.mRadioFriendlyName;
    }

    public void setNetworkConfigParams(RadioNetworkConfigParams configParams) {
        this.mConfigParams = configParams;
        this.mConfigParams.mRegionId = (long) this.mRegionId;
    }

    public RadioNetworkConfigParams getConfigParams() {
        return this.mConfigParams;
    }

    public int getRegionId() {
        return this.mRegionId;
    }

    public void setRegionId(int regionId) {
        this.mRegionId = regionId;
    }

    public boolean reconnectToInitialWiFiNetwork() {
        return this.mWiFiNetworkId != -1 && AccessPointUtil.connectToNetworkId(this.mWiFiNetworkId);
    }

    public boolean tryReconnectToInitialWiFiNetwork() {
        return this.mWiFiNetworkId != -1 && AccessPointUtil.tryConnectToNetworkId(this.mWiFiNetworkId);
    }

    public void setScannedListOfWiFis(ArrayList<BaseSysNetWlanScanList.ListItem> scanList) {
        this.mScannedWiFis = scanList;
    }

    public void removeScannedListOfWiFis() {
        this.mScannedWiFis = null;
    }

    public Boolean getDateAndTimeSetupIsSupported() {
        return this.mDateTimeIsSupported;
    }

    public void setDateAndTimeSetupIsSupported(boolean isSupported) {
        this.mDateTimeIsSupported = Boolean.valueOf(isSupported);
    }

    public void setClockSourceList(NodeSysCapsClockSourceList clockSourceList) {
        this.mClockSourceList = clockSourceList;
    }

    public NodeSysCapsClockSourceList getClockSourceList() {
        return this.mClockSourceList;
    }

    public DateTimeParams getDateTimeParams() {
        return this.mDateTimeParams;
    }

    public void setDateTimeParams(DateTimeParams dateTimeParams) {
        this.mDateTimeParams = dateTimeParams;
    }

    public void setUtcTimeZoneList(ArrayList<BaseSysCapsUtcSettingsList.ListItem> utcTimeZoneList) {
        this.mUtcTimeZoneList = utcTimeZoneList;
    }

    public ArrayList<BaseSysCapsUtcSettingsList.ListItem> getUtcTimeZoneList() {
        return this.mUtcTimeZoneList;
    }

    public String getSSIDOfConfiguredRadio() {
        return this.mSSIDOfCurrentRadioConnection;
    }

    public void removeFriendlyNameTask() {
        if (this.mFriendlyNameTask != null) {
            this.mFriendlyNameTask.cancel(true);
            this.mFriendlyNameTask = null;
        }
    }

    public void removeDateAndTimeIsSupportedTask() {
        if (this.mDateTimeIsSuportedTask != null) {
            this.mDateTimeIsSuportedTask.cancel(true);
            this.mDateTimeIsSuportedTask = null;
        }
    }

    public void removeScanWiFiTask() {
        if (this.mScanWiFiTask != null) {
            this.mScanWiFiTask.cancel(true);
            this.mScanWiFiTask = null;
        }
    }

    public void removeEthernetIsSupportedTask() {
        if (this.mGetEthernetIsSupportedTask != null) {
            this.mGetEthernetIsSupportedTask.cancel(true);
            this.mGetEthernetIsSupportedTask = null;
        }
    }

    public void closeRadioConnection() {
        removeFriendlyNameTask();
        removeDateAndTimeIsSupportedTask();
        removeScanWiFiTask();
        removeEthernetIsSupportedTask();
        closeRadio();
        this.mDateTimeIsSupported = null;
        this.mEthernetIsSupported = null;
        this.mShouldClearListOfWiFis = true;
        this.mClockSourceList = null;
        this.mDateTimeParams = null;
        this.mUtcTimeZoneList = null;
        this.mFoundRadioAfterSetup = null;
        removeScannedListOfWiFis();
    }

    private void closeRadio() {
        if (this.mCurrentRadio != null) {
            this.mCurrentRadio.close();
            this.mCurrentRadio = null;
        }
    }

    public void setRadioForPresets(Radio radioForPresets) {
        this.radioForLongClickedPresetSetup = radioForPresets;
    }

    public Radio getRadioForPresets() {
        return this.radioForLongClickedPresetSetup;
    }
}
