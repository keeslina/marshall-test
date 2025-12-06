package com.apps_lib.multiroom.connection;

import com.apps_lib.multiroom.browse_ir.model.BrowseIRManager;
import com.apps_lib.multiroom.nowPlaying.NowPlayingManager;
import com.apps_lib.multiroom.source.SourcesManager;
import com.frontier_silicon.NetRemoteLib.Radio.ConnectionErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.IConnectionCallback;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.components.common.BaseShowProgressDialogTask;
import com.frontier_silicon.components.connection.AfterConnectionNodesSetter;
import com.frontier_silicon.components.multiroom.MultiroomDeviceModel;
import com.frontier_silicon.components.multiroom.MultiroomGroupManager;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.util.concurrent.CountDownLatch;

public class ConnectToServerAndSelectedSpeakerTask extends BaseShowProgressDialogTask<Boolean> {
    /* access modifiers changed from: private */
    public boolean mConnectedToAllSpeakers = false;
    /* access modifiers changed from: private */
    public boolean mConnectedToSecondSpeaker = false;
    final CountDownLatch mCountDownLatch = new CountDownLatch(1);
    private boolean mFailSilently;
    private IConnectToServerAndSelectedSpeakerListener mListener;
    private MultiroomDeviceModel mMultiroomDeviceModel;
    final CountDownLatch mPresetsCountDownLatch = new CountDownLatch(1);
    private Radio mServerRadio;

    public ConnectToServerAndSelectedSpeakerTask(MultiroomDeviceModel deviceModel, boolean failSilently, IConnectToServerAndSelectedSpeakerListener listener) {
        this.mMultiroomDeviceModel = deviceModel;
        this.mFailSilently = failSilently;
        this.mListener = listener;
    }

    /* access modifiers changed from: protected */
    public void onPreExecute() {
    }

    /* access modifiers changed from: protected */
    public Boolean doInBackground(Integer... arg0) {
        this.mServerRadio = MultiroomGroupManager.getInstance().getServerOrUngroupedRadio(this.mMultiroomDeviceModel);
        if (this.mServerRadio == null) {
            return false;
        }
        connectToSecondSpeakerIfNeeded(this.mMultiroomDeviceModel.mRadio);
        this.mConnectedToAllSpeakers = MultiroomGroupManager.getInstance().connectToRadio(this.mServerRadio, this.mFailSilently);
        try {
            this.mCountDownLatch.await();
        } catch (InterruptedException e) {
            ThrowableExtension.printStackTrace(e);
        }
        ConnectionManager connectionManager = ConnectionManager.getInstance();
        connectionManager.setServerRadio(this.mServerRadio);
        connectionManager.setSelectedRadio(this.mMultiroomDeviceModel.mRadio);
        if (this.mConnectedToAllSpeakers) {
            connectionManager.setLastSelectedDeviceSN(this.mMultiroomDeviceModel.mRadio.getSN());
            prepareForNewRadio();
            try {
                this.mPresetsCountDownLatch.await();
            } catch (InterruptedException e2) {
                ThrowableExtension.printStackTrace(e2);
            }
        }
        return Boolean.valueOf(this.mConnectedToAllSpeakers);
    }

    private void connectToSecondSpeakerIfNeeded(Radio selectedRadio) {
        if (selectedRadio == null || this.mServerRadio.equals(selectedRadio)) {
            this.mCountDownLatch.countDown();
        } else {
            selectedRadio.connect(false, new IConnectionCallback() {
                public void onConnectionSuccess(Radio radio) {
                    boolean unused = ConnectToServerAndSelectedSpeakerTask.this.mConnectedToSecondSpeaker = true;
                    ConnectToServerAndSelectedSpeakerTask.this.mCountDownLatch.countDown();
                }

                public void onConnectionError(Radio radio, ConnectionErrorResponse error) {
                    boolean unused = ConnectToServerAndSelectedSpeakerTask.this.mConnectedToSecondSpeaker = false;
                    boolean unused2 = ConnectToServerAndSelectedSpeakerTask.this.mConnectedToAllSpeakers = false;
                    NetRemoteManager.getInstance().notifyRadioConnectionError(radio, error);
                    ConnectToServerAndSelectedSpeakerTask.this.mCountDownLatch.countDown();
                }

                public void onDisconnected(Radio radio, ConnectionErrorResponse error) {
                    boolean unused = ConnectToServerAndSelectedSpeakerTask.this.mConnectedToSecondSpeaker = false;
                    boolean unused2 = ConnectToServerAndSelectedSpeakerTask.this.mConnectedToAllSpeakers = false;
                    NetRemoteManager.getInstance().notifyRadioConnectionLost(radio, error);
                    ConnectToServerAndSelectedSpeakerTask.this.mCountDownLatch.countDown();
                }
            });
        }
    }

    private void prepareForNewRadio() {
        AfterConnectionNodesSetter.setCastAcceptanceToServerAndClientsSync(this.mServerRadio, this.mMultiroomDeviceModel.mGroupId);
        ConnectionManager.getInstance().saveLastConnectedDevice();
        SourcesManager.getInstance().bindToRadio(new IPresetDownloaderAtConnection() {
            public void onPresetDownloaderFinished() {
                ConnectToServerAndSelectedSpeakerTask.this.mPresetsCountDownLatch.countDown();
            }
        });
        NowPlayingManager.getInstance().bindToRadio(this.mServerRadio);
        BrowseIRManager.getInstance().onSpeakerConnected(this.mServerRadio);
    }

    /* access modifiers changed from: protected */
    public void onPostExecute(Boolean result) {
        super.onPostExecute(result);
        if (result == null) {
            if (this.mListener != null) {
                this.mListener.onConnected(false, this.mServerRadio, this.mConnectedToSecondSpeaker, this.mMultiroomDeviceModel);
            }
            dispose();
            return;
        }
        if (this.mListener != null) {
            this.mListener.onConnected(result.booleanValue(), this.mServerRadio, this.mConnectedToSecondSpeaker, this.mMultiroomDeviceModel);
        }
        dispose();
    }

    /* access modifiers changed from: protected */
    public void dispose() {
        this.mListener = null;
        this.mMultiroomDeviceModel = null;
        this.mServerRadio = null;
        super.dispose();
    }
}
