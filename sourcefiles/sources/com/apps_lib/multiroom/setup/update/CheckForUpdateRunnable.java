package com.apps_lib.multiroom.setup.update;

import com.frontier_silicon.NetRemoteLib.Node.BaseSysIsuControl;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysIsuState;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysIsuControl;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysIsuState;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.FsComponentsConfig;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;

public class CheckForUpdateRunnable implements Runnable {
    private volatile int mCalledCallbacks = 0;
    private final Object mLock = new Object();
    private Radio mRadio = null;
    private NodeSysIsuState mStateNode = null;
    private ICheckForUpdateListener mUpdateListener;

    public CheckForUpdateRunnable(Radio radio, ICheckForUpdateListener updateListener) {
        this.mRadio = radio;
        setNewListener(updateListener);
    }

    public void run() {
        if (checkUpdateState(this.mRadio, true)) {
            waitToCheckUpdateAndReturnState(this.mRadio);
            checkUpdateState(this.mRadio, false);
            if (this.mCalledCallbacks < 1) {
                onUpdateNotAvailable();
            }
        }
    }

    public void resetListener() {
        synchronized (this.mLock) {
            this.mUpdateListener = null;
        }
    }

    private boolean checkUpdateState(Radio radio, boolean startCheckIfNeeded) {
        FsLogger.log(">>> CheckForUpdateRunnable: ISU state check for " + radio);
        NodeSysIsuState stateNode = (NodeSysIsuState) radio.getNodeSyncGetter(NodeSysIsuState.class).get();
        if (stateNode != null) {
            FsLogger.log(">>> CheckForUpdateRunnable: ISU state for " + radio + " " + stateNode.getValueEnum());
            switch ((BaseSysIsuState.Ord) stateNode.getValueEnum()) {
                case UPDATE_AVAILABLE:
                    onAvailableUpdate();
                    return false;
                case IDLE:
                case UPDATE_NOT_AVAILABLE:
                    if (startCheckIfNeeded) {
                        return startScanningForUpdate(radio);
                    }
                    onUpdateNotAvailable();
                    return false;
                case CHECK_IN_PROGRESS:
                case CHECK_FAILED:
                    if (startCheckIfNeeded) {
                        return startScanningForUpdate(radio);
                    }
                    onCheckFailed();
                    return false;
                default:
                    onCheckFailed();
                    return false;
            }
        } else {
            onCheckFailed();
            return false;
        }
    }

    private boolean startScanningForUpdate(Radio radio) {
        return radio.getNodeSyncSetter(new NodeSysIsuControl(BaseSysIsuControl.Ord.CHECK_FOR_UPDATE)).set();
    }

    private NodeSysIsuState waitToCheckUpdateAndReturnState(Radio radio) {
        this.mStateNode = null;
        int count = 0;
        do {
            getUpdateState(radio);
            try {
                Thread.sleep((long) FsComponentsConfig.MILLISECONDS_TO_WAIT_BETWEEN_CHECKING_ISU);
            } catch (InterruptedException e) {
                if (count >= FsComponentsConfig.MAX_RETRIES_FOR_CHECKING_ISU) {
                    break;
                }
            }
            FsLogger.log(">>> CheckForUpdateRunnable: wait checking " + radio + " " + count, LogLevel.Warning);
            count++;
            if (!isUpdateInProgress(this.mStateNode)) {
                break;
            }
        } while (count >= FsComponentsConfig.MAX_RETRIES_FOR_CHECKING_ISU);
        return this.mStateNode;
    }

    private boolean isUpdateInProgress(NodeSysIsuState stateNode) {
        return stateNode == null || this.mStateNode.getValueEnum() == BaseSysIsuState.Ord.CHECK_IN_PROGRESS;
    }

    private void getUpdateState(Radio radio) {
        this.mStateNode = (NodeSysIsuState) radio.getNodeSyncGetter(NodeSysIsuState.class).get();
    }

    private void onAvailableUpdate() {
        synchronized (this.mLock) {
            if (this.mUpdateListener != null) {
                this.mUpdateListener.onAvailableUpdate();
                this.mCalledCallbacks++;
                disposeIfPossible();
            }
        }
    }

    private void onUpdateNotAvailable() {
        synchronized (this.mLock) {
            if (this.mUpdateListener != null) {
                this.mUpdateListener.onNoAvailableUpdate();
                this.mCalledCallbacks++;
                disposeIfPossible();
            }
        }
    }

    private void onCheckFailed() {
        synchronized (this.mLock) {
            if (this.mUpdateListener != null) {
                this.mUpdateListener.onCheckFailed();
                this.mCalledCallbacks++;
                disposeIfPossible();
            }
        }
    }

    private void setNewListener(ICheckForUpdateListener updateListener) {
        synchronized (this.mLock) {
            this.mUpdateListener = updateListener;
        }
    }

    private void disposeIfPossible() {
        if (this.mCalledCallbacks >= 1) {
            FsLogger.log(">>> CheckForUpdateRunnable: disposeIfPossible " + this.mRadio, LogLevel.Error);
            synchronized (this.mLock) {
                this.mRadio = null;
            }
            resetListener();
        }
    }
}
