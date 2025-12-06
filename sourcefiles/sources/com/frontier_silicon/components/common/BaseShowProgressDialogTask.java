package com.frontier_silicon.components.common;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;
import com.frontier_silicon.NetRemoteLib.Discovery.IDiscoveryService;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import java.util.Timer;
import java.util.TimerTask;

public abstract class BaseShowProgressDialogTask<ResultT> extends AsyncTask<Integer, Integer, ResultT> {
    protected long TASK_TIMEOUT_MS = IDiscoveryService.SINGLE_SCAN_FOR_DEVICES_TIME_MS;
    protected Context mContext;
    protected boolean mDialogCancelable = true;
    protected String mDialogKey = "generic_key";
    protected String mLoadingMessage;
    protected ProgressDialog mProgressDlg;
    protected Timer mTimeoutTimer;
    protected BaseShowProgressDialogTask<ResultT>.TimeoutTask mTimeoutTimerTask;

    /* access modifiers changed from: protected */
    public void onPreExecute() {
        if (this.mContext != null && !DialogsHolder.isShowingOrActivityIsFinishing(this.mDialogKey, (Activity) this.mContext)) {
            showProgressDialog();
            initTimeoutTimer();
        }
    }

    /* access modifiers changed from: protected */
    public void showProgressDialog() {
        this.mProgressDlg = new ProgressDialog(this.mContext);
        this.mProgressDlg.setMessage(this.mLoadingMessage);
        this.mProgressDlg.setIndeterminate(true);
        this.mProgressDlg.setCancelable(this.mDialogCancelable);
        this.mProgressDlg.show();
        DialogsHolder.addDialogToCollection(this.mDialogKey, this.mProgressDlg);
    }

    /* access modifiers changed from: protected */
    public void initTimeoutTimer() {
        initTimeoutTimer(this.TASK_TIMEOUT_MS);
    }

    /* access modifiers changed from: protected */
    public void initTimeoutTimer(long timeoutMs) {
        this.mTimeoutTimerTask = new TimeoutTask();
        this.mTimeoutTimer = new Timer();
        this.mTimeoutTimer.schedule(this.mTimeoutTimerTask, timeoutMs);
    }

    private void stopTimeoutTimer() {
        if (this.mTimeoutTimer != null) {
            this.mTimeoutTimer.cancel();
            this.mTimeoutTimer.purge();
            this.mTimeoutTimer = null;
        }
        if (this.mTimeoutTimerTask != null) {
            this.mTimeoutTimerTask.cancel();
            this.mTimeoutTimerTask.dispose();
        }
    }

    private class TimeoutTask extends TimerTask {
        private boolean isDisposed;

        private TimeoutTask() {
            this.isDisposed = false;
        }

        public void run() {
            if (!this.isDisposed) {
                NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                    public void run() {
                        BaseShowProgressDialogTask.this.onPostExecute(null);
                    }
                }, true);
            }
        }

        public void dispose() {
            this.isDisposed = true;
        }
    }

    /* access modifiers changed from: protected */
    public void onPostExecute(ResultT result) {
        if (result != null) {
            stopTimeoutTimer();
        }
        DialogsHolder.dismissDialog(this.mProgressDlg, (Activity) this.mContext);
        this.mProgressDlg = null;
    }

    /* access modifiers changed from: protected */
    public void dispose() {
        this.mContext = null;
        this.mTimeoutTimerTask = null;
    }
}
