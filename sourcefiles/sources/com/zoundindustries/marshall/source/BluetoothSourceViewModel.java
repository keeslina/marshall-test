package com.zoundindustries.marshall.source;

import android.app.Activity;
import android.content.Intent;
import android.databinding.Observable;
import android.databinding.ObservableBoolean;
import android.databinding.ObservableField;
import android.os.AsyncTask;
import android.os.Build;
import android.view.View;
import com.apps_lib.multiroom.connection.ConnectionManager;
import com.frontier_silicon.NetRemoteLib.Node.BaseBluetoothConnectedDevices;
import com.frontier_silicon.NetRemoteLib.Node.BaseBluetoothDiscoverableState;
import com.frontier_silicon.NetRemoteLib.Node.NodeBluetoothConnectedDevices;
import com.frontier_silicon.NetRemoteLib.Node.NodeBluetoothConnectedDevicesListVersion;
import com.frontier_silicon.NetRemoteLib.Node.NodeBluetoothDiscoverableState;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeListItem;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes;
import com.frontier_silicon.NetRemoteLib.Radio.INodeNotificationCallback;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.frontier_silicon.components.common.TaskHelper;
import com.frontier_silicon.components.common.nodeCommunication.IListNodeListener;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import com.zoundindustries.marshall.R;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public class BluetoothSourceViewModel extends SourceViewModelBase {
    public ObservableField<String> connectedDeviceText = new ObservableField<>("");
    public ObservableField<String> connectionNotificationMsg = new ObservableField<>("");
    public ObservableBoolean isConnectedDeviceAvailable = new ObservableBoolean(false);
    public ObservableBoolean isParingModeEnabled = new ObservableBoolean(false);
    private IActiveStatusProvider mActiveStatusProvider;
    /* access modifiers changed from: private */
    public Activity mActivity;
    private CheckBTConnectionTask mCheckBTConnectionTask;
    private INodeNotificationCallback mNotificationCallback;
    public ObservableBoolean pairingModeButtonEnabled = new ObservableBoolean(true);

    BluetoothSourceViewModel(Activity activity, IActiveStatusProvider activeStatusProvider) {
        super(NodeSysCapsValidModes.Mode.Bluetooth);
        this.mActiveStatusProvider = activeStatusProvider;
        this.mActivity = activity;
        createNotificationCallback();
        this.connectedDeviceText.addOnPropertyChangedCallback(new Observable.OnPropertyChangedCallback() {
            public void onPropertyChanged(Observable observable, int i) {
                if (BluetoothSourceViewModel.this.connectedDeviceText.get().length() > 0) {
                    BluetoothSourceViewModel.this.isConnectedDeviceAvailable.set(true);
                } else {
                    BluetoothSourceViewModel.this.isConnectedDeviceAvailable.set(false);
                }
            }
        });
    }

    private void createNotificationCallback() {
        this.mNotificationCallback = new INodeNotificationCallback() {
            public void onNodeUpdated(NodeInfo node) {
                if ((node instanceof NodeBluetoothDiscoverableState) || (node instanceof NodeBluetoothConnectedDevicesListVersion)) {
                    BluetoothSourceViewModel.this.runCheckBTStateTask();
                }
            }
        };
    }

    public void reattachNodeListeners() {
        Radio radio = ConnectionManager.getInstance().getSelectedRadio();
        if (!(radio == null || this.mNotificationCallback == null)) {
            radio.removeNotificationListener(this.mNotificationCallback);
            radio.addNotificationListener(this.mNotificationCallback);
        }
        super.reattachNodeListeners();
    }

    public Radio getActionableRadio() {
        return ConnectionManager.getInstance().getSelectedRadio();
    }

    public void onResume() {
        if (this.mActivity != null && !this.mActivity.isFinishing()) {
            runCheckBTStateTask();
        }
    }

    public void onEnterPairingModeClicked(View v) {
        Radio radio;
        if (this.mActiveStatusProvider.isActive() && (radio = NetRemoteManager.getInstance().getCurrentRadio()) != null) {
            RadioNodeUtil.setNodeToRadioAsync(radio, new NodeBluetoothDiscoverableState(BaseBluetoothDiscoverableState.Ord.DISCOVERABLE), new RadioNodeUtil.INodeSetResultListener() {
                public void onNodeSetResult(boolean success) {
                    BluetoothSourceViewModel.this.enablePairingMode(success);
                }
            });
            this.connectionNotificationMsg.set(this.mActivity.getString(R.string.bt_remainder_to_activate, new Object[]{Build.MODEL}));
        }
    }

    public void onBluetoothSettingsClicked(View v) {
        Intent intentOpenBluetoothSettings = new Intent();
        intentOpenBluetoothSettings.setAction("android.settings.BLUETOOTH_SETTINGS");
        this.mActivity.startActivity(intentOpenBluetoothSettings);
    }

    /* access modifiers changed from: private */
    public void runCheckBTStateTask() {
        if (this.mCheckBTConnectionTask != null) {
            this.mCheckBTConnectionTask.cancel(true);
            this.mCheckBTConnectionTask = null;
        }
        this.mCheckBTConnectionTask = new CheckBTConnectionTask(ConnectionManager.getInstance().getSelectedRadio());
        TaskHelper.execute(this.mCheckBTConnectionTask);
    }

    /* access modifiers changed from: private */
    public void updateConnectedDevice(String connectedDeviceName, boolean enablePairingMode) {
        if (connectedDeviceName.length() > 0) {
            this.isConnectedDeviceAvailable.set(true);
        }
        this.connectedDeviceText.set(connectedDeviceName);
        enablePairingMode(enablePairingMode);
    }

    /* access modifiers changed from: private */
    public void enablePairingMode(boolean enable) {
        this.pairingModeButtonEnabled.set(!enable);
        this.isParingModeEnabled.set(enable);
    }

    public void dispose() {
        this.mActivity = null;
        Radio selectedRadio = ConnectionManager.getInstance().getSelectedRadio();
        if (selectedRadio != null) {
            selectedRadio.removeNotificationListener(this.mNotificationCallback);
            this.mNotificationCallback = null;
        }
        if (this.mCheckBTConnectionTask != null) {
            this.mCheckBTConnectionTask.cancel(true);
            this.mCheckBTConnectionTask = null;
        }
        super.dispose();
    }

    private class CheckBTConnectionTask extends AsyncTask<Void, Void, Void> {
        /* access modifiers changed from: private */
        public String mConnectedRadioName = "";
        /* access modifiers changed from: private */
        public CountDownLatch mCountDownLatch;
        /* access modifiers changed from: private */
        public boolean mEnablePairingMode = false;
        private Radio mRadio;

        CheckBTConnectionTask(Radio radio) {
            this.mRadio = radio;
            this.mCountDownLatch = new CountDownLatch(2);
        }

        /* access modifiers changed from: protected */
        public Void doInBackground(Void... params) {
            try {
                checkPairingMode();
                retrieveConnectedDevices();
                this.mCountDownLatch.await();
            } catch (InterruptedException e) {
                ThrowableExtension.printStackTrace(e);
            }
            if (this.mEnablePairingMode && this.mConnectedRadioName.length() > 0) {
                this.mEnablePairingMode = false;
            }
            BluetoothSourceViewModel.this.updateConnectedDevice(this.mConnectedRadioName, this.mEnablePairingMode);
            return null;
        }

        /* access modifiers changed from: protected */
        public void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
        }

        private void checkPairingMode() {
            if (this.mRadio == null) {
                BluetoothSourceViewModel.this.enablePairingMode(false);
            } else {
                RadioNodeUtil.getNodeFromRadioAsync(this.mRadio, NodeBluetoothDiscoverableState.class, new RadioNodeUtil.INodeResultListener() {
                    public void onNodeResult(NodeInfo node) {
                        if (BluetoothSourceViewModel.this.mActivity != null) {
                            NodeBluetoothDiscoverableState stateNode = (NodeBluetoothDiscoverableState) node;
                            boolean unused = CheckBTConnectionTask.this.mEnablePairingMode = stateNode != null && stateNode.getValueEnum() == BaseBluetoothDiscoverableState.Ord.DISCOVERABLE;
                            CheckBTConnectionTask.this.mCountDownLatch.countDown();
                        }
                    }
                });
            }
        }

        private void retrieveConnectedDevices() {
            if (this.mRadio != null) {
                RadioNodeUtil.getListNodeItems(this.mRadio, NodeBluetoothConnectedDevices.class, false, new IListNodeListener() {
                    public void onListNodeResult(List connectedDevicesList, boolean isListComplete) {
                        if (connectedDevicesList != null) {
                            Iterator it = connectedDevicesList.iterator();
                            while (it.hasNext()) {
                                BaseBluetoothConnectedDevices.ListItem deviceListItem = (BaseBluetoothConnectedDevices.ListItem) it.next();
                                if (deviceListItem.getDeviceState() == NodeListItem.DeviceState.Connected) {
                                    String unused = CheckBTConnectionTask.this.mConnectedRadioName = deviceListItem.getDeviceName();
                                }
                            }
                        }
                        CheckBTConnectionTask.this.mCountDownLatch.countDown();
                    }
                });
            }
        }
    }

    public void onActivateClicked(View view) {
        if (this.mActiveStatusProvider.isActive()) {
            super.onActivateClicked(view);
        }
    }
}
