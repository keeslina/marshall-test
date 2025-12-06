package com.apps_lib.multiroom.connection;

import android.os.AsyncTask;
import com.frontier_silicon.NetRemoteLib.Discovery.IDiscoveryService;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.components.common.CommonPreferences;
import com.frontier_silicon.components.common.TaskHelper;
import com.frontier_silicon.components.multiroom.IMultiroomGroupingListener;
import com.frontier_silicon.components.multiroom.MultiroomDeviceModel;
import com.frontier_silicon.components.multiroom.MultiroomGroupManager;
import com.nostra13.universalimageloader.core.download.BaseImageDownloader;
import org.greenrobot.eventbus.EventBus;

public class ConnectionManager implements IMultiroomGroupingListener {
    private static ConnectionManager mInstance;
    private final int CONNECT_TO_RADIO_TIMEOUT = BaseImageDownloader.DEFAULT_HTTP_READ_TIMEOUT;
    private ConnectToServerAndSelectedSpeakerTask mConnectToAnotherRadioTask;
    private long mConnectToRadioTaskStartTime = 0;
    private String mLastSelectedDeviceSN;
    private Radio mSelectedRadio;
    private Radio mServerRadio;
    private boolean mShouldAutoConnectToLastSpeaker = false;

    private ConnectionManager() {
    }

    public static ConnectionManager getInstance() {
        if (mInstance == null) {
            mInstance = new ConnectionManager();
        }
        return mInstance;
    }

    public boolean connect(MultiroomDeviceModel deviceModel, boolean failSilently, final IConnectToSpeakerListener listener) {
        if (!connectToAnotherRadioIsAllowed()) {
            return false;
        }
        MultiroomGroupManager.getInstance().removeListener(this);
        MultiroomGroupManager.getInstance().addListener(this);
        this.mConnectToAnotherRadioTask = new ConnectToServerAndSelectedSpeakerTask(deviceModel, failSilently, new IConnectToServerAndSelectedSpeakerListener() {
            public void onConnected(boolean success, Radio serverRadio, boolean secondSpeakerWasConnected, MultiroomDeviceModel selectedSpeakerDeviceModel) {
                if (listener != null) {
                    listener.onConnectedToServerOrRadio(success, selectedSpeakerDeviceModel.mRadio);
                }
                EventBus.getDefault().post(new NewConnectionWasMadeEvent());
            }
        });
        TaskHelper.execute(this.mConnectToAnotherRadioTask);
        this.mConnectToRadioTaskStartTime = System.currentTimeMillis();
        return true;
    }

    private boolean connectToAnotherRadioIsAllowed() {
        return this.mConnectToAnotherRadioTask == null || this.mConnectToAnotherRadioTask.getStatus() == AsyncTask.Status.FINISHED || System.currentTimeMillis() - this.mConnectToRadioTaskStartTime > IDiscoveryService.SINGLE_SCAN_FOR_DEVICES_TIME_MS;
    }

    /* access modifiers changed from: package-private */
    public void setSelectedRadio(Radio selectedSpeakerDeviceModel) {
        this.mSelectedRadio = selectedSpeakerDeviceModel;
    }

    public Radio getSelectedRadio() {
        return this.mSelectedRadio;
    }

    /* access modifiers changed from: package-private */
    public void setServerRadio(Radio serverRadio) {
        this.mServerRadio = serverRadio;
    }

    public void setShouldAutoConnectToLastSpeaker(boolean autoConnect) {
        this.mShouldAutoConnectToLastSpeaker = autoConnect;
    }

    public boolean getShouldAutoConnectToLastSpeaker() {
        return this.mShouldAutoConnectToLastSpeaker;
    }

    /* JADX WARNING: Code restructure failed: missing block: B:4:0x0011, code lost:
        r0 = com.frontier_silicon.components.multiroom.MultiroomGroupManager.getInstance().getDeviceByUdn(r4.mSelectedRadio.getUDN());
     */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public void onGroupingUpdate() {
        /*
            r4 = this;
            com.frontier_silicon.NetRemoteLib.Radio.Radio r2 = r4.mServerRadio
            if (r2 == 0) goto L_0x0010
            com.frontier_silicon.components.NetRemoteManager r2 = com.frontier_silicon.components.NetRemoteManager.getInstance()
            com.frontier_silicon.NetRemoteLib.Radio.Radio r3 = r4.mServerRadio
            boolean r2 = r2.checkConnection(r3)
            if (r2 != 0) goto L_0x0011
        L_0x0010:
            return
        L_0x0011:
            com.frontier_silicon.components.multiroom.MultiroomGroupManager r2 = com.frontier_silicon.components.multiroom.MultiroomGroupManager.getInstance()
            com.frontier_silicon.NetRemoteLib.Radio.Radio r3 = r4.mSelectedRadio
            java.lang.String r3 = r3.getUDN()
            com.frontier_silicon.components.multiroom.MultiroomDeviceModel r0 = r2.getDeviceByUdn(r3)
            com.frontier_silicon.components.multiroom.MultiroomGroupManager r2 = com.frontier_silicon.components.multiroom.MultiroomGroupManager.getInstance()
            com.frontier_silicon.NetRemoteLib.Radio.Radio r1 = r2.getServerOrUngroupedRadio(r0)
            if (r1 == 0) goto L_0x0010
            com.frontier_silicon.NetRemoteLib.Radio.Radio r2 = r4.mServerRadio
            boolean r2 = r1.equals(r2)
            if (r2 != 0) goto L_0x0010
            java.lang.StringBuilder r2 = new java.lang.StringBuilder
            r2.<init>()
            java.lang.String r3 = "New server was detected for "
            java.lang.StringBuilder r2 = r2.append(r3)
            com.frontier_silicon.NetRemoteLib.Radio.Radio r3 = r4.mSelectedRadio
            java.lang.StringBuilder r2 = r2.append(r3)
            java.lang.String r2 = r2.toString()
            com.frontier_silicon.loggerlib.LogLevel r3 = com.frontier_silicon.loggerlib.LogLevel.Warning
            com.frontier_silicon.loggerlib.FsLogger.log(r2, r3)
            r2 = 0
            r3 = 0
            r4.connect(r0, r2, r3)
            goto L_0x0010
        */
        throw new UnsupportedOperationException("Method not decompiled: com.apps_lib.multiroom.connection.ConnectionManager.onGroupingUpdate():void");
    }

    /* access modifiers changed from: package-private */
    public void setLastSelectedDeviceSN(String serialNumber) {
        this.mLastSelectedDeviceSN = serialNumber;
    }

    public String getLastSelectedDeviceSN() {
        return this.mLastSelectedDeviceSN;
    }

    public Radio getLastSelectedDevice() {
        return NetRemoteManager.getInstance().getRadioFromSN(this.mLastSelectedDeviceSN);
    }

    private String getNameOfSelectedSpeaker() {
        if (this.mSelectedRadio == null) {
            return "";
        }
        return this.mSelectedRadio.getFriendlyName();
    }

    public String getNameOfSelectedSpeakerUpperCase() {
        return getNameOfSelectedSpeaker().toUpperCase();
    }

    public boolean isInMultiMode() {
        if (this.mSelectedRadio == null || this.mServerRadio == null) {
            return false;
        }
        MultiroomDeviceModel deviceModel = MultiroomGroupManager.getInstance().getDeviceByUdn(this.mSelectedRadio.getUDN());
        return !MultiroomGroupManager.getInstance().isUngroupedDevicesGroup(deviceModel != null ? deviceModel.mGroupId : "");
    }

    public void saveLastConnectedDevice() {
        CommonPreferences.getInstance().setLastConnectedDeviceSN(getLastSelectedDeviceSN());
    }

    public void restoreLastConnectedDevice() {
        setLastSelectedDeviceSN(CommonPreferences.getInstance().getLastConnectedDeviceSN());
    }
}
