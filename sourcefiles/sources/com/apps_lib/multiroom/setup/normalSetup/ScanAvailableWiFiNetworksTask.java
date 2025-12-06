package com.apps_lib.multiroom.setup.normalSetup;

import android.os.AsyncTask;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysNetWlanRegion;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysNetWlanScanList;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetWlanRegionFcc;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.frontier_silicon.components.setup.RadioNetworkConfig.RadioWiFiNetworkScanner;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

class ScanAvailableWiFiNetworksTask extends AsyncTask<Void, Integer, List<BaseSysNetWlanScanList.ListItem>> {
    /* access modifiers changed from: private */
    public int mCurrentProgress = -1;
    private final Object mLock = new Object();
    /* access modifiers changed from: private */
    public Timer mProgressTimer;
    private IScanAvailableWifiNetworksListener mScanWifiNetworksListener = null;

    static /* synthetic */ int access$108(ScanAvailableWiFiNetworksTask x0) {
        int i = x0.mCurrentProgress;
        x0.mCurrentProgress = i + 1;
        return i;
    }

    ScanAvailableWiFiNetworksTask(IScanAvailableWifiNetworksListener scanWifiNetworksListener) {
        this.mScanWifiNetworksListener = scanWifiNetworksListener;
        this.mProgressTimer = new Timer();
        this.mProgressTimer.schedule(new ScanWiFiTimerTask(), 0, 1000);
    }

    /* access modifiers changed from: protected */
    public List<BaseSysNetWlanScanList.ListItem> doInBackground(Void... arg0) {
        SetupManager setupManager = SetupManager.getInstance();
        retrieveWlanRegion();
        List<BaseSysNetWlanScanList.ListItem> scanList = new RadioWiFiNetworkScanner().scanAvailableWiFiNetworks(setupManager.getCurrentRadio(), (long) setupManager.getRegionId(), this);
        Collections.sort(scanList, new Comparator<BaseSysNetWlanScanList.ListItem>() {
            public int compare(BaseSysNetWlanScanList.ListItem lhs, BaseSysNetWlanScanList.ListItem rhs) {
                return RadioNodeUtil.getHumanReadableSSID(lhs.getSSID()).compareToIgnoreCase(RadioNodeUtil.getHumanReadableSSID(rhs.getSSID()));
            }
        });
        return scanList;
    }

    private void retrieveWlanRegion() {
        int regionId;
        SetupManager setupManager = SetupManager.getInstance();
        if (setupManager.getCurrentRadio() != null) {
            NodeSysNetWlanRegionFcc regionFcc = (NodeSysNetWlanRegionFcc) setupManager.getCurrentRadio().getNodeSyncGetter(NodeSysNetWlanRegionFcc.class).get();
            if (regionFcc == null || regionFcc.getValue().longValue() == 0) {
                regionId = BaseSysNetWlanRegion.Ord.EUROPE.ordinal();
            } else {
                regionId = BaseSysNetWlanRegion.Ord.USA.ordinal();
            }
            setupManager.setRegionId(regionId);
        }
    }

    /* access modifiers changed from: protected */
    public void onPostExecute(List<BaseSysNetWlanScanList.ListItem> scanList) {
        SetupManager setupManager = SetupManager.getInstance();
        this.mProgressTimer.cancel();
        synchronized (this.mLock) {
            setupManager.setScannedListOfWiFis(new ArrayList(scanList));
            if (this.mScanWifiNetworksListener != null) {
                this.mScanWifiNetworksListener.onReceiveWiFiNetworks(new ArrayList(scanList));
                this.mScanWifiNetworksListener = null;
            }
        }
        setupManager.removeScanWiFiTask();
    }

    /* access modifiers changed from: private */
    public void sendProgress(int progress) {
        synchronized (this.mLock) {
            if (this.mScanWifiNetworksListener != null) {
                this.mScanWifiNetworksListener.onProgress(progress);
            }
        }
    }

    private class ScanWiFiTimerTask extends TimerTask {
        private ScanWiFiTimerTask() {
        }

        public void run() {
            if (ScanAvailableWiFiNetworksTask.this.mCurrentProgress < 30) {
                ScanAvailableWiFiNetworksTask.access$108(ScanAvailableWiFiNetworksTask.this);
                ScanAvailableWiFiNetworksTask.this.sendProgress(ScanAvailableWiFiNetworksTask.this.mCurrentProgress);
                return;
            }
            ScanAvailableWiFiNetworksTask.this.mProgressTimer.cancel();
        }
    }

    /* access modifiers changed from: package-private */
    public void setScanWiFiListener(IScanAvailableWifiNetworksListener scanWifiNetworksListener) {
        synchronized (this.mLock) {
            this.mScanWifiNetworksListener = scanWifiNetworksListener;
        }
    }
}
