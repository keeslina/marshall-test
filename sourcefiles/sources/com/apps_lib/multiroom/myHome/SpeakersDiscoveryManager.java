package com.apps_lib.multiroom.myHome;

import com.apps_lib.multiroom.AppInBackgroundEvent;
import com.apps_lib.multiroom.multiroom.MultiroomRebuildGroups;
import com.apps_lib.multiroom.util.DisposableTimerTask;
import com.frontier_silicon.NetRemoteLib.Discovery.IRadioDiscoveryListener;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.loggerlib.FsLogger;
import java.util.Timer;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

public class SpeakersDiscoveryManager implements IRadioDiscoveryListener {
    private static SpeakersDiscoveryManager mInstance;
    private final int mRebuildPeriod = 10000;
    private Timer mTimer;
    private RebuildTimerTask mTimerTask;

    public static SpeakersDiscoveryManager getInstance() {
        if (mInstance == null) {
            mInstance = new SpeakersDiscoveryManager();
        }
        return mInstance;
    }

    private SpeakersDiscoveryManager() {
        EventBus.getDefault().register(this);
    }

    public void tryStartDiscovery() {
        NetRemoteManager.getInstance().addRadioDiscoveryListener(this);
        if (!NetRemoteManager.getInstance().isDiscoveryScanActive()) {
            NetRemoteManager.getInstance().startBackgroundRadioScan(false);
            startRebuildTimer();
        }
    }

    public void stopDiscovery() {
        NetRemoteManager.getInstance().removeRadioDiscoveryListener(this);
        NetRemoteManager.getInstance().stopBackgroundRadioScan();
        stopRebuildTimer();
    }

    public void rescan() {
        if (NetRemoteManager.getInstance().isDiscoveryScanActive()) {
            NetRemoteManager.getInstance().rescan();
        } else {
            tryStartDiscovery();
        }
    }

    public void onRadioFound(Radio radio) {
        FsLogger.log("DiscoveryManager: onRadioFound " + radio);
        rebuildGroupsAndDevices();
    }

    public void onRadioLost(Radio radio) {
        FsLogger.log("DiscoveryManager: onRadioLost " + radio);
        rebuildGroupsAndDevices();
    }

    public void onRadioUpdated(Radio radio) {
        FsLogger.log("DiscoveryManager: onRadioUpdated " + radio);
        rebuildGroupsAndDevices();
    }

    /* access modifiers changed from: private */
    public void rebuildGroupsAndDevices() {
        NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
            public void run() {
                MultiroomRebuildGroups.getInstance().rebuildMultiroomGroupsAndDevices();
            }
        }, true);
    }

    @Subscribe
    public void onSwapHomeSpeakerEvent(SwitchSpeakerBetweenSoloMultiEvent switchSpeakerBetweenSoloMultiEvent) {
        startRebuildTimer();
        MultiroomRebuildGroups.getInstance().clearQueue();
    }

    @Subscribe
    public void onAppNotVisible(AppInBackgroundEvent event) {
        stopDiscovery();
    }

    private void startRebuildTimer() {
        stopRebuildTimer();
        this.mTimerTask = new RebuildTimerTask();
        this.mTimer = new Timer();
        this.mTimer.schedule(this.mTimerTask, 10000, 10000);
    }

    private void stopRebuildTimer() {
        if (this.mTimer != null) {
            this.mTimer.cancel();
            this.mTimer.purge();
            this.mTimer = null;
        }
        if (this.mTimerTask != null) {
            this.mTimerTask.cancel();
            this.mTimerTask.dispose();
            this.mTimerTask = null;
        }
    }

    private class RebuildTimerTask extends DisposableTimerTask {
        private RebuildTimerTask() {
        }

        public void run() {
            if (this.mIsDisposed) {
                cancel();
            } else {
                SpeakersDiscoveryManager.this.rebuildGroupsAndDevices();
            }
        }
    }
}
