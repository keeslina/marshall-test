package com.frontier_silicon.NetRemoteLib.Discovery.deviceSerializer;

import android.content.Context;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.loggerlib.LogLevel;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class DeviceDetailsSerializerManager {
    private static DeviceDetailsSerializerManager mInstance;
    private BlockingQueue<Runnable> mSerializerRunnableQueue = new LinkedBlockingQueue(30);
    private ExecutorService mSerializerThreadPoolExecutor = new ThreadPoolExecutor(0, 1, 1, TimeUnit.SECONDS, this.mSerializerRunnableQueue, new RejectedExecutionHandler() {
        public void rejectedExecution(Runnable runnable, ThreadPoolExecutor threadPoolExecutor) {
            NetRemote.log(LogLevel.Error, "mSerializerThreadPoolExecutor: thread execution was rejected");
        }
    });

    public static DeviceDetailsSerializerManager getInstance() {
        if (mInstance == null) {
            mInstance = new DeviceDetailsSerializerManager();
        }
        return mInstance;
    }

    private DeviceDetailsSerializerManager() {
    }

    public void loadDeviceRecords(Context context, String wifiSSID, IDeviceDetailsDeserializerListener listener) {
        this.mSerializerThreadPoolExecutor.submit(new DeviceDetailsDeserializerRunnable(context, wifiSSID, listener));
    }

    public void saveAllRadios(Context context, String wifiSSID, List<Radio> radios, IDeviceDetailsSerializerListener listener) {
        this.mSerializerThreadPoolExecutor.submit(new DeviceDetailsCollectionSerializerRunnable(context, wifiSSID, radios, listener));
    }
}
