package com.frontier_silicon.components.multiroom;

import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class MultiroomRescanUtil {
    private static MultiroomRescanUtil mInstance;
    private final int KEEP_ALIVE_TIME = 1;
    private final TimeUnit KEEP_ALIVE_TIME_UNIT = TimeUnit.SECONDS;
    private final int corePoolSize = 0;
    private BlockingQueue<Runnable> mRebuildRunnablesQueue = new LinkedBlockingQueue(2);
    private ExecutorService mThreadPoolExecutor = new ThreadPoolExecutor(0, 1, 1, this.KEEP_ALIVE_TIME_UNIT, this.mRebuildRunnablesQueue, new RejectedExecutionHandler() {
        public void rejectedExecution(Runnable runnable, ThreadPoolExecutor threadPoolExecutor) {
            FsLogger.log("MultiroomRescanUtil: thread execution was rejected", LogLevel.Error);
        }
    });
    private final int maxPoolSize = 1;

    public static MultiroomRescanUtil getInstance() {
        if (mInstance == null) {
            mInstance = new MultiroomRescanUtil();
        }
        return mInstance;
    }

    private MultiroomRescanUtil() {
    }

    public synchronized boolean rescanMultiroomDevicesAndGroups(boolean forceRescanSSDP) {
        boolean z = true;
        synchronized (this) {
            if (this.mRebuildRunnablesQueue.size() > 1) {
                FsLogger.log("MultiroomRescanUtil: rebuild queue is full", LogLevel.Info);
                z = false;
            } else {
                FsLogger.log("MultiroomRescanUtil: adding task in rebuild queue", LogLevel.Info);
                this.mThreadPoolExecutor.submit(new RescanRunnable(forceRescanSSDP));
            }
        }
        return z;
    }

    private class RescanRunnable implements Runnable {
        private boolean mForceRescan;

        RescanRunnable(boolean forceRescan) {
            this.mForceRescan = forceRescan;
        }

        public void run() {
            MultiroomGroupManager.getInstance().rescanMultiroomGroupsAndDevices(this.mForceRescan);
        }
    }
}
