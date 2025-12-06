package com.frontier_silicon.NetRemoteLib.Discovery;

import android.text.TextUtils;
import com.frontier_silicon.NetRemoteLib.Discovery.deviceDetailsRetriever.DeviceDetailsRetrieverRunnable;
import com.frontier_silicon.NetRemoteLib.Discovery.deviceDetailsRetriever.IDeviceDetailsListener;
import com.frontier_silicon.NetRemoteLib.Discovery.ping.IPingDeviceRecordListener;
import com.frontier_silicon.NetRemoteLib.Discovery.ping.PingDeviceRecordRunnable;
import com.frontier_silicon.NetRemoteLib.Discovery.scanner.IScanDeviceAvailabilityListener;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.loggerlib.LogLevel;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class ScannedDevicesHandler implements IScanDeviceAvailabilityListener, IPingDeviceRecordListener {
    private final int PING_DEVICES_INTERVAL = 60000;
    private String[] mFirmwareBlacklist = new String[0];
    private List<IPingDeviceRecordListener> mListeners = new CopyOnWriteArrayList();
    private Timer mPingMissingDevicesTimer;
    private PingMissingDevicesTimerTask mPingMissingDevicesTimerTask;
    private boolean mPingOnByeByeNotification = true;
    RadioListKeeper mRadioListKeeper;
    private BlockingQueue<Runnable> mRunnableQueue = new LinkedBlockingQueue(30);
    ThreadPoolExecutor mThreadPoolExecutor;
    private boolean mUseGetMultipleForDeviceDetailsRetrieval = false;
    private String[] mVendorIDList = new String[0];

    public ScannedDevicesHandler(RadioListKeeper radioListKeeper) {
        this.mRadioListKeeper = radioListKeeper;
        this.mThreadPoolExecutor = new ThreadPoolExecutor(4, 4, 2, TimeUnit.SECONDS, this.mRunnableQueue, new RejectedExecutionHandler() {
            public void rejectedExecution(Runnable runnable, ThreadPoolExecutor threadPoolExecutor) {
                NetRemote.log(LogLevel.Error, "ScannedDevicesHandler mThreadPoolExecutor: thread execution was rejected");
            }
        });
        this.mThreadPoolExecutor.allowCoreThreadTimeOut(true);
    }

    public void start() {
        startPingMissingDevicesTimer();
    }

    public void stop() {
        stopPingMissingDevicesTimer();
        this.mRunnableQueue.clear();
    }

    public void addListener(IPingDeviceRecordListener listener) {
        this.mListeners.add(listener);
    }

    public void onScanDeviceAvailable(DeviceRecord scanRecord) {
        this.mThreadPoolExecutor.submit(new DeviceDetailsRetrieverRunnable(scanRecord, this.mVendorIDList, this.mFirmwareBlacklist, this.mUseGetMultipleForDeviceDetailsRetrieval, this.mRadioListKeeper));
    }

    public void onScanDeviceDisappeared(DeviceRecord scanDeviceRecord) {
        DeviceRecord deviceRecord = getDeviceRecord(scanDeviceRecord);
        if (deviceRecord == null) {
            return;
        }
        if (this.mPingOnByeByeNotification) {
            this.mThreadPoolExecutor.submit(new PingDeviceRecordRunnable(deviceRecord, this));
        } else {
            onPingResult(deviceRecord, false);
        }
    }

    public void setVendorIDsList(String[] vendorIDList) {
        this.mVendorIDList = vendorIDList;
    }

    public void setFirmwareBlacklist(String[] firmwareBlacklist) {
        this.mFirmwareBlacklist = firmwareBlacklist;
    }

    /* access modifiers changed from: package-private */
    public void setUseGetMultipleForDeviceDetailsRetrieval(boolean useGetMultiple) {
        this.mUseGetMultipleForDeviceDetailsRetrieval = useGetMultiple;
    }

    public void setPingDeviceOnByeByeNotification(boolean pingOnByeBye) {
        this.mPingOnByeByeNotification = pingOnByeBye;
    }

    public void onPingResult(DeviceRecord deviceRecord, boolean pingOk) {
        if (pingOk) {
            deviceRecord.refreshTimeStamp();
        } else {
            this.mRadioListKeeper.onDeviceDetailsError(deviceRecord, IDeviceDetailsListener.EDeviceDetailsResult.TIMEOUT_ERROR);
        }
        for (IPingDeviceRecordListener listener : this.mListeners) {
            listener.onPingResult(deviceRecord, pingOk);
        }
    }

    private DeviceRecord getDeviceRecord(DeviceRecord scanDeviceRecord) {
        List<Radio> radios = this.mRadioListKeeper.getRadios();
        int size = radios.size();
        for (int i = 0; i < size; i++) {
            DeviceRecord deviceRecord = radios.get(i).getDeviceRecord();
            if (deviceRecord != null && TextUtils.equals(deviceRecord.ID, scanDeviceRecord.ID)) {
                return deviceRecord;
            }
        }
        return null;
    }

    private void startPingMissingDevicesTimer() {
        stopPingMissingDevicesTimer();
        this.mPingMissingDevicesTimerTask = new PingMissingDevicesTimerTask();
        this.mPingMissingDevicesTimer = new Timer();
        this.mPingMissingDevicesTimer.schedule(this.mPingMissingDevicesTimerTask, 60000, 60000);
    }

    private void stopPingMissingDevicesTimer() {
        if (this.mPingMissingDevicesTimer != null) {
            this.mPingMissingDevicesTimer.cancel();
            this.mPingMissingDevicesTimer.purge();
            this.mPingMissingDevicesTimer = null;
        }
        if (this.mPingMissingDevicesTimerTask != null) {
            this.mPingMissingDevicesTimerTask.dispose();
            this.mPingMissingDevicesTimerTask = null;
        }
    }

    private class PingMissingDevicesTimerTask extends TimerTask {
        private boolean isDisposed = false;

        PingMissingDevicesTimerTask() {
        }

        public void run() {
            if (this.isDisposed) {
                NetRemote.log(LogLevel.Info, "PingMissingDevicesTimerTask was canceled");
                cancel();
                return;
            }
            NetRemote.log(LogLevel.Info, "PingMissingDevicesTimerTask started");
            List<Radio> radios = ScannedDevicesHandler.this.mRadioListKeeper.getRadios();
            int size = radios.size();
            for (int i = 0; i < size; i++) {
                DeviceRecord deviceRecord = radios.get(i).getDeviceRecord();
                if (this.isDisposed) {
                    cancel();
                    return;
                }
                if (deviceRecord.hasTimedOut()) {
                    ScannedDevicesHandler.this.mThreadPoolExecutor.submit(new PingDeviceRecordRunnable(deviceRecord, ScannedDevicesHandler.this));
                }
            }
        }

        public void dispose() {
            this.isDisposed = true;
        }
    }
}
