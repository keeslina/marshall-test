package com.apps_lib.multiroom.setup.update;

import android.databinding.ObservableField;
import com.apps_lib.multiroom.setup.normalSetup.SetupManager;
import com.frontier_silicon.NetRemoteLib.Discovery.ping.PingUtil;
import com.frontier_silicon.NetRemoteLib.Discovery.scanner.IScanOnDemandListener;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysIsuControl;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysIsuControl;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysIsuSoftwareUpdateProgress;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.components.common.FsComponentsConfig;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.frontier_silicon.loggerlib.FsLogger;
import java.util.List;

public class UpdateManager {
    private static UpdateManager ourInstance;
    private UpdateRunnable mUpdateRunnable;
    private Thread mUpdateThread;
    ObservableField<String> updatePercent = new ObservableField<>();
    public ObservableField<EUpdateState> updateState = new ObservableField<>(EUpdateState.None);

    public static UpdateManager getInstance() {
        if (ourInstance == null) {
            ourInstance = new UpdateManager();
        }
        return ourInstance;
    }

    private UpdateManager() {
    }

    /* access modifiers changed from: package-private */
    public void startOrAttachToUpdate() {
        if (this.mUpdateThread == null || !this.mUpdateThread.isAlive() || this.mUpdateThread.isInterrupted()) {
            if (this.mUpdateRunnable != null) {
                this.mUpdateRunnable.dispose();
            }
            this.mUpdateRunnable = new UpdateRunnable();
            this.mUpdateThread = new Thread(this.mUpdateRunnable);
            this.mUpdateThread.start();
        }
    }

    public void updateRadio(final Radio radio) {
        new Thread(new Runnable() {
            public void run() {
                if (radio != null && !radio.getNodeSyncSetter(new NodeSysIsuControl(BaseSysIsuControl.Ord.UPDATE_FIRMWARE)).set()) {
                }
            }
        }).start();
    }

    /* access modifiers changed from: private */
    public synchronized void setUpdateState(EUpdateState updateState2) {
        this.updateState.set(updateState2);
    }

    /* access modifiers changed from: private */
    public synchronized void setUpdatePercent(String updatePercent2) {
        this.updatePercent.set(updatePercent2);
    }

    private class UpdateRunnable implements Runnable {
        List<Radio> mFoundRadios;
        String mRadioSN;

        private UpdateRunnable() {
            this.mFoundRadios = null;
        }

        public void run() {
            UpdateManager.this.setUpdateState(EUpdateState.CheckingUpdate);
            final Radio radio = getRadio();
            if (radio == null) {
                UpdateManager.this.setUpdateState(EUpdateState.Error);
                return;
            }
            this.mRadioSN = radio.getSN();
            new CheckForUpdateRunnable(radio, new ICheckForUpdateListener() {
                public void onAvailableUpdate() {
                    UpdateManager.this.setUpdateState(EUpdateState.DownloadingUpdate);
                    UpdateRunnable.this.startUpdateProcess(radio);
                }

                public void onNoAvailableUpdate() {
                    UpdateManager.this.setUpdateState(EUpdateState.Finished);
                }

                public void onCheckFailed() {
                    UpdateManager.this.setUpdateState(EUpdateState.Error);
                }
            }).run();
        }

        /* access modifiers changed from: private */
        public void startUpdateProcess(Radio radio) {
            if (!radio.getNodeSyncSetter(new NodeSysIsuControl(BaseSysIsuControl.Ord.UPDATE_FIRMWARE)).set()) {
                UpdateManager.this.setUpdateState(EUpdateState.Error);
                return;
            }
            UpdateManager.this.setUpdatePercent("0");
            waitUpdatePercentToBeGreaterThanZero(radio);
            checkUpdateProgress(radio);
        }

        /* JADX WARNING: Code restructure failed: missing block: B:6:0x0032, code lost:
            r0 = r0 + 1;
         */
        /* Code decompiled incorrectly, please refer to instructions dump. */
        private void waitUpdatePercentToBeGreaterThanZero(com.frontier_silicon.NetRemoteLib.Radio.Radio r8) {
            /*
                r7 = this;
                r3 = 60
                r0 = 0
                r2 = 1
            L_0x0004:
                if (r2 == 0) goto L_0x0052
                com.frontier_silicon.components.common.RadioNodeUtil.waitDefaultMs()
                java.lang.Class<com.frontier_silicon.NetRemoteLib.Node.NodeSysIsuSoftwareUpdateProgress> r5 = com.frontier_silicon.NetRemoteLib.Node.NodeSysIsuSoftwareUpdateProgress.class
                com.frontier_silicon.NetRemoteLib.Radio.nodeCommunication.NodeSyncGetter r5 = r8.getNodeSyncGetter(r5)
                com.frontier_silicon.NetRemoteLib.Node.NodeInfo r1 = r5.get()
                com.frontier_silicon.NetRemoteLib.Node.NodeSysIsuSoftwareUpdateProgress r1 = (com.frontier_silicon.NetRemoteLib.Node.NodeSysIsuSoftwareUpdateProgress) r1
                if (r1 == 0) goto L_0x0050
                java.lang.Long r5 = r1.getValue()
                int r5 = r5.intValue()
                java.lang.Integer r4 = java.lang.Integer.valueOf(r5)
                com.apps_lib.multiroom.setup.update.UpdateManager r5 = com.apps_lib.multiroom.setup.update.UpdateManager.this
                java.lang.String r6 = r4.toString()
                r5.setUpdatePercent(r6)
                int r5 = r4.intValue()
                if (r5 != 0) goto L_0x004e
                int r0 = r0 + 1
                if (r0 > r3) goto L_0x004e
                r2 = 1
            L_0x0037:
                java.lang.StringBuilder r5 = new java.lang.StringBuilder
                r5.<init>()
                java.lang.String r6 = "Current retries: "
                java.lang.StringBuilder r5 = r5.append(r6)
                java.lang.StringBuilder r5 = r5.append(r0)
                java.lang.String r5 = r5.toString()
                com.frontier_silicon.loggerlib.FsLogger.log(r5)
                goto L_0x0004
            L_0x004e:
                r2 = 0
                goto L_0x0037
            L_0x0050:
                r2 = 0
                goto L_0x0004
            L_0x0052:
                return
            */
            throw new UnsupportedOperationException("Method not decompiled: com.apps_lib.multiroom.setup.update.UpdateManager.UpdateRunnable.waitUpdatePercentToBeGreaterThanZero(com.frontier_silicon.NetRemoteLib.Radio.Radio):void");
        }

        private void checkUpdateProgress(Radio radio) {
            boolean shouldCheckProgress = true;
            FsLogger.log("Start checkUpdateProgress function");
            while (shouldCheckProgress) {
                RadioNodeUtil.waitDefaultMs();
                NodeSysIsuSoftwareUpdateProgress nodeIsuProgress = (NodeSysIsuSoftwareUpdateProgress) radio.getNodeSyncGetter(NodeSysIsuSoftwareUpdateProgress.class).get();
                if (nodeIsuProgress != null) {
                    Integer updatePercent = Integer.valueOf(nodeIsuProgress.getValue().intValue());
                    UpdateManager.this.setUpdatePercent(updatePercent.toString());
                    if (updatePercent.intValue() == 0 || updatePercent.intValue() == 100) {
                        shouldCheckProgress = false;
                        startWaitForRealUpdate();
                    }
                } else {
                    shouldCheckProgress = false;
                    startWaitForRealUpdate();
                }
            }
        }

        private void startWaitForRealUpdate() {
            FsLogger.log("startWaitForRealUpdate function");
            UpdateManager.this.setUpdateState(EUpdateState.Updating);
            RadioNodeUtil.waitMs(90000);
            Radio foundRadio = searchDeviceWithDiscovery(FsComponentsConfig.MAX_SECONDS_TO_LOOK_FOR_CONFIGURED_RADIO);
            if (foundRadio != null) {
                SetupManager.getInstance().setFoundRadioAfterSetup(foundRadio);
                UpdateManager.this.setUpdateState(EUpdateState.Finished);
                return;
            }
            UpdateManager.this.setUpdateState(EUpdateState.Error);
        }

        private synchronized Radio searchDeviceWithDiscovery(int secondsAvailable) {
            Radio foundRadio;
            this.mFoundRadios = null;
            if (secondsAvailable == 0) {
                FsLogger.log("Couldn't find " + this.mRadioSN + " in the allocated time");
                foundRadio = null;
            } else {
                FsLogger.log("Starting scan for " + this.mRadioSN);
                NetRemote netRemote = NetRemoteManager.getInstance().getNetRemote();
                if (netRemote == null) {
                    foundRadio = null;
                } else {
                    netRemote.getDiscoveryService().singleScanOnDemand(false, new IScanOnDemandListener() {
                        public void onScanResults(List<Radio> allRadios) {
                            UpdateRunnable.this.mFoundRadios = allRadios;
                        }
                    });
                    while (this.mFoundRadios == null && secondsAvailable > 0) {
                        secondsAvailable--;
                        RadioNodeUtil.waitMs(1000);
                    }
                    if (this.mFoundRadios == null || (foundRadio = radioIsInScanResults(this.mFoundRadios)) == null) {
                        foundRadio = secondsAvailable > 0 ? searchDeviceWithDiscovery(secondsAvailable) : null;
                    } else {
                        FsLogger.log("Found with Discovery and PING OK " + this.mRadioSN);
                    }
                }
            }
            return foundRadio;
        }

        private Radio radioIsInScanResults(List<Radio> foundRadios) {
            for (int i = 0; i < foundRadios.size(); i++) {
                Radio radio = foundRadios.get(i);
                String sn = radio.getSN();
                if (this.mRadioSN.contentEquals(sn)) {
                    FsLogger.log("Found with Discovery: " + sn + " pinging radio " + radio);
                    if (new PingUtil().isRadioAvailable(radio)) {
                        return radio;
                    }
                    return null;
                }
            }
            return null;
        }

        private Radio getRadio() {
            Radio radio = SetupManager.getInstance().getFoundRadioAfterSetup();
            if (radio == null) {
                return NetRemoteManager.getInstance().getCurrentRadio();
            }
            return radio;
        }

        public void dispose() {
        }
    }
}
