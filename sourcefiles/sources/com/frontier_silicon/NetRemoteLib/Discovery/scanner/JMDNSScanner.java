package com.frontier_silicon.NetRemoteLib.Discovery.scanner;

import android.content.Context;
import android.net.wifi.WifiManager;
import com.frontier_silicon.NetRemoteLib.Discovery.DeviceRecord;
import com.frontier_silicon.NetRemoteLib.Discovery.scanner.IDiscoveryScanner;
import com.frontier_silicon.NetRemoteLib.EventHelper;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.utils.VendorIDsUtil;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import javax.jmdns.JmDNS;
import javax.jmdns.ServiceEvent;
import javax.jmdns.ServiceInfo;
import javax.jmdns.ServiceListener;
import javax.jmdns.impl.constants.DNSConstants;

public class JMDNSScanner implements IDiscoveryScanner {
    private static final String DNS_RECORD_DEVICE_INFO_LOCATION = "DeviceInfoLocation";
    private static final String DNS_RECORD_FSAPI_LOCATION = "FsAPILocation";
    private static final String DNS_RECORD_VENDOR_ID = "VendorID";
    private final int HEARTBEAT_INTERVAL = 120000;
    private final int INITIAL_HEARTBEAT = 5000;
    private final Map<String, DeviceRecord> mAllScanDeviceRecords = new HashMap(10);
    private EventHelper<Long, IScanDeviceAvailabilityListener> mCallbacks = null;
    Context mContext;
    private Long mEventIndex = 0L;
    private Timer mHeartbeatTimer;
    private HeartbeatTimerTask mHeartbeatTimerTask;
    JmDNS mJmDNS;
    final ReentrantLock mLock = new ReentrantLock();
    private WifiManager.MulticastLock mMulticastLock;
    private final Map<String, DeviceRecord> mScanDeviceRecordsByIP = new HashMap(10);
    private ServiceListener mServiceListener;
    private String[] mServiceTypeList;
    private BlockingQueue<Runnable> mStartScanRunnablesQueue = new LinkedBlockingQueue(5);
    ExecutorService mStartScanThreadPoolExecutor;
    private String[] mVendorsIdList;

    public JMDNSScanner(Context context) {
        this.mContext = context;
        this.mStartScanThreadPoolExecutor = new ThreadPoolExecutor(0, 1, 1, TimeUnit.SECONDS, this.mStartScanRunnablesQueue, new RejectedExecutionHandler() {
            public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
                NetRemote.log(LogLevel.Error, "JMDNSScanner mStartScanThreadPoolExecutor: thread execution was rejected");
            }
        });
    }

    public void setEventHelper(EventHelper<Long, IScanDeviceAvailabilityListener> eventHelper, long index) {
        this.mCallbacks = eventHelper;
        this.mEventIndex = Long.valueOf(index);
    }

    public void unregisterDeviceAvailabilityCallback(IScanDeviceAvailabilityListener callback) {
        this.mCallbacks.deregisterCallback(this.mEventIndex, callback);
    }

    public void registerDeviceAvailabilityCallback(boolean callbackOnMainThread, IScanDeviceAvailabilityListener callback) {
        this.mCallbacks.registerCallback(this.mEventIndex, callbackOnMainThread, callback);
    }

    public synchronized void start(final IDiscoveryScanner.IDiscoveryScannerListener listener, final boolean singleScan) {
        NetRemote.log(64, LogLevel.Info, "JMDNSScanner: start method");
        this.mStartScanThreadPoolExecutor.submit(new Runnable() {
            public void run() {
                boolean jmDNSInitialized = true;
                NetRemote.log(LogLevel.Info, "JMDNSScanner: Start thread");
                JMDNSScanner.this.acquireMulticastLock(JMDNSScanner.this.mContext);
                NetRemote.log(64, LogLevel.Info, "JMDNSScanner: acquired multicast lock");
                JMDNSScanner.this.mLock.lock();
                try {
                    if (JMDNSScanner.this.mJmDNS == null) {
                        jmDNSInitialized = JMDNSScanner.this.initJMDNS();
                    }
                    if (jmDNSInitialized) {
                        JMDNSScanner.this.mStartScanThreadPoolExecutor.submit(new Runnable() {
                            public void run() {
                                JMDNSScanner.this.addServiceListener(listener);
                                if (!singleScan) {
                                    JMDNSScanner.this.startHeartbeatTimer();
                                }
                            }
                        });
                    } else {
                        NetRemote.log(LogLevel.Error, "JMDNSScanner: Init error");
                    }
                } finally {
                    JMDNSScanner.this.mLock.unlock();
                }
            }
        });
    }

    public synchronized void stop() {
        NetRemote.log(LogLevel.Info, "JMDNSScanner: Stop");
        if (this.mLock.tryLock()) {
            try {
                removeServiceListeners();
                this.mLock.unlock();
            } catch (Throwable th) {
                this.mLock.unlock();
                throw th;
            }
        }
        stopHeartbeatTimer();
        releaseMulticastLock();
        closeJMDNS();
    }

    /* access modifiers changed from: package-private */
    public void runHeartbeatScan() {
        if (this.mJmDNS != null) {
            NetRemote.log(64, LogLevel.Info, "JMDNSScanner: heartbeat scan");
            if (this.mServiceListener != null && this.mLock.tryLock()) {
                try {
                    removeServiceListeners();
                } finally {
                    this.mLock.unlock();
                }
            }
            addServiceListener((IDiscoveryScanner.IDiscoveryScannerListener) null);
        }
    }

    /* access modifiers changed from: package-private */
    public void removeServiceListeners() {
        if (this.mJmDNS != null && this.mServiceListener != null) {
            for (String serviceType : this.mServiceTypeList) {
                this.mJmDNS.removeServiceListener(serviceType, this.mServiceListener);
            }
            this.mServiceListener = null;
        }
    }

    public synchronized void close() {
        stop();
        this.mCallbacks.clearAllCallbacks();
        clearAllDeviceRecords();
    }

    public void setVendorIDList(String[] vendorIDs) {
        this.mVendorsIdList = vendorIDs;
    }

    public void clean() {
        clearAllDeviceRecords();
    }

    public boolean speakerIsHandledByScanner(String ipAddress) {
        return this.mScanDeviceRecordsByIP.get(ipAddress) != null;
    }

    public void setServiceTypeList(String[] serviceTypeList) {
        this.mServiceTypeList = serviceTypeList;
    }

    /* access modifiers changed from: package-private */
    public boolean initJMDNS() {
        NetRemote.log(64, LogLevel.Info, "JMDNSScanner: trying to init jmdns");
        try {
            InetAddress addr = getLocalIpAddress(this.mContext);
            this.mJmDNS = JmDNS.create(addr, addr.getHostAddress());
            NetRemote.log(64, LogLevel.Info, "JMDNSScanner: initialized jmdns");
            return true;
        } catch (IOException e) {
            ThrowableExtension.printStackTrace(e);
            return false;
        }
    }

    private void closeJMDNS() {
        NetRemote.log(64, LogLevel.Info, "JMDNSScanner: starting closeJMDNS");
        this.mStartScanThreadPoolExecutor.submit(new Runnable() {
            public void run() {
                JMDNSScanner.this.mLock.lock();
                try {
                    NetRemote.log(LogLevel.Info, "JMDNSScanner: started closeJMDNS");
                    if (JMDNSScanner.this.mJmDNS != null) {
                        JMDNSScanner.this.mJmDNS.close();
                    }
                } catch (IOException e) {
                    ThrowableExtension.printStackTrace(e);
                } finally {
                    JMDNSScanner.this.mJmDNS = null;
                    JMDNSScanner.this.mLock.unlock();
                }
                NetRemote.log(LogLevel.Info, "JMDNSScanner: finished closeJMDNS");
            }
        });
    }

    /* access modifiers changed from: package-private */
    public void addServiceListener(IDiscoveryScanner.IDiscoveryScannerListener listener) {
        NetRemote.log(LogLevel.Warning, "JMDNSScanner: addServiceListener");
        this.mServiceListener = new ServiceListener() {
            public void serviceResolved(ServiceEvent serviceEvent) {
                NetRemote.log(LogLevel.Info, "JMDNSScanner: Service resolved " + serviceEvent.getName());
                ServiceInfo serviceInfo = serviceEvent.getInfo();
                if (JMDNSScanner.this.isInVendorIDsList(serviceInfo)) {
                    JMDNSScanner.this.sendScannedDeviceToHandler(serviceInfo);
                }
            }

            public void serviceRemoved(ServiceEvent serviceEvent) {
                NetRemote.log(LogLevel.Error, "JMDNSScanner: Service lost " + serviceEvent.getName());
                JMDNSScanner.this.handleServiceLost(serviceEvent);
            }

            public void serviceAdded(ServiceEvent serviceEvent) {
                NetRemote.log(LogLevel.Info, "JMDNSScanner: Service found " + serviceEvent.getName());
                if (JMDNSScanner.this.mLock.tryLock()) {
                    try {
                        if (JMDNSScanner.this.mJmDNS != null) {
                            JMDNSScanner.this.mJmDNS.requestServiceInfo(serviceEvent.getType(), serviceEvent.getName());
                        } else {
                            NetRemote.log(LogLevel.Error, "JMDNSScanner - serviceAdded: mJmDNS is null");
                        }
                    } finally {
                        JMDNSScanner.this.mLock.unlock();
                    }
                }
            }
        };
        this.mLock.lock();
        try {
            if (this.mJmDNS != null) {
                for (String serviceType : this.mServiceTypeList) {
                    this.mJmDNS.addServiceListener(serviceType, this.mServiceListener);
                }
                if (listener != null) {
                    listener.onScannerStarted(IDiscoveryScanner.ScanError.NO_ERROR);
                }
            }
        } catch (NullPointerException e) {
            if (listener != null) {
                listener.onScannerStarted(IDiscoveryScanner.ScanError.UNKNOWN_ERROR);
            }
        } finally {
            this.mLock.unlock();
        }
    }

    /* access modifiers changed from: package-private */
    public boolean isInVendorIDsList(ServiceInfo serviceInfo) {
        return VendorIDsUtil.isInVendorIDsList(serviceInfo.getPropertyString(DNS_RECORD_VENDOR_ID), this.mVendorsIdList);
    }

    private void clearAllDeviceRecords() {
        synchronized (this.mAllScanDeviceRecords) {
            this.mAllScanDeviceRecords.clear();
            this.mScanDeviceRecordsByIP.clear();
        }
    }

    /* access modifiers changed from: package-private */
    public void sendScannedDeviceToHandler(ServiceInfo serviceInfo) {
        final DeviceRecord deviceRecord = new DeviceRecord();
        String ipAddress = getIpAddress(serviceInfo);
        if (ipAddress != null) {
            deviceRecord.ID = serviceInfo.getName();
            deviceRecord.IP = ipAddress;
            deviceRecord.deviceInfoLocation = generateDDXMLLocation(serviceInfo, ipAddress);
            deviceRecord.fsApiLocation = generateFSAPILocation(serviceInfo, ipAddress);
            deviceRecord.vendorID = serviceInfo.getPropertyString(DNS_RECORD_VENDOR_ID);
            this.mCallbacks.callCallbacks(this.mEventIndex, new EventHelper.CallCallbackCodeFragment() {
                public void run(Object callbackObject, Object tag) {
                    ((IScanDeviceAvailabilityListener) callbackObject).onScanDeviceAvailable(deviceRecord);
                }
            });
            synchronized (this.mAllScanDeviceRecords) {
                this.mAllScanDeviceRecords.put(serviceInfo.getName(), deviceRecord);
                this.mScanDeviceRecordsByIP.put(ipAddress, deviceRecord);
            }
            return;
        }
        NetRemote.log(LogLevel.Error, "JMDNSScanner: sendScannedDeviceToHandler: null IPv4 address for " + serviceInfo.getName());
    }

    /* access modifiers changed from: package-private */
    public void handleServiceLost(ServiceEvent serviceEvent) {
        DeviceRecord scanDeviceRecord;
        synchronized (this.mAllScanDeviceRecords) {
            scanDeviceRecord = this.mAllScanDeviceRecords.get(serviceEvent.getInfo().getName());
            if (scanDeviceRecord != null) {
                this.mScanDeviceRecordsByIP.remove(scanDeviceRecord.IP);
            }
        }
        final DeviceRecord finalScanDeviceRecord = scanDeviceRecord;
        this.mCallbacks.callCallbacks(this.mEventIndex, new EventHelper.CallCallbackCodeFragment() {
            public void run(Object callbackObject, Object tag) {
                ((IScanDeviceAvailabilityListener) callbackObject).onScanDeviceDisappeared(finalScanDeviceRecord);
            }
        });
        NetRemote.log(LogLevel.Warning, "JMDNSScanner: Device disappeared with BYE BYE " + scanDeviceRecord.ID);
    }

    private String getIpAddress(ServiceInfo serviceInfo) {
        String ipAddr = null;
        for (Inet4Address anIpv4Addr : serviceInfo.getInet4Addresses()) {
            ipAddr = anIpv4Addr.getHostAddress();
            if (!ipAddr.contentEquals(NetRemoteManager.RADIO_HUI_DEFAULT_ADDRESS)) {
                break;
            }
        }
        return ipAddr;
    }

    private String generateDDXMLLocation(ServiceInfo serviceInfo, String ipAddress) {
        return "http://" + ipAddress + ":" + serviceInfo.getPort() + serviceInfo.getPropertyString(DNS_RECORD_DEVICE_INFO_LOCATION);
    }

    private String generateFSAPILocation(ServiceInfo serviceInfo, String ipAddress) {
        return "http://" + ipAddress + ":" + serviceInfo.getPort() + serviceInfo.getPropertyString(DNS_RECORD_FSAPI_LOCATION);
    }

    /* access modifiers changed from: package-private */
    public void acquireMulticastLock(Context context) {
        releaseMulticastLock();
        NetRemote.log(LogLevel.Info, "JMDNSScanner: Starting Multicast Lock...");
        this.mMulticastLock = ((WifiManager) context.getSystemService("wifi")).createMulticastLock("JMDNSMulticastLock");
        this.mMulticastLock.setReferenceCounted(true);
        this.mMulticastLock.acquire();
    }

    private void releaseMulticastLock() {
        if (this.mMulticastLock != null && this.mMulticastLock.isHeld()) {
            NetRemote.log(LogLevel.Info, "JMDNSScanner: Releasing Multicast Lock...");
            this.mMulticastLock.release();
            this.mMulticastLock = null;
        }
    }

    private InetAddress getLocalIpAddress(Context context) {
        int ipAddress = ((WifiManager) context.getSystemService("wifi")).getConnectionInfo().getIpAddress();
        try {
            return InetAddress.getByName(String.format(Locale.ENGLISH, "%d.%d.%d.%d", new Object[]{Integer.valueOf(ipAddress & 255), Integer.valueOf((ipAddress >> 8) & 255), Integer.valueOf((ipAddress >> 16) & 255), Integer.valueOf((ipAddress >> 24) & 255)}));
        } catch (UnknownHostException e) {
            ThrowableExtension.printStackTrace(e);
            return null;
        }
    }

    /* access modifiers changed from: package-private */
    public void startHeartbeatTimer() {
        stopHeartbeatTimer();
        this.mHeartbeatTimerTask = new HeartbeatTimerTask();
        this.mHeartbeatTimer = new Timer();
        this.mHeartbeatTimer.schedule(this.mHeartbeatTimerTask, DNSConstants.CLOSE_TIMEOUT, 120000);
    }

    private void stopHeartbeatTimer() {
        if (this.mHeartbeatTimer != null) {
            this.mHeartbeatTimer.cancel();
            this.mHeartbeatTimer.purge();
            this.mHeartbeatTimer = null;
        }
        if (this.mHeartbeatTimerTask != null) {
            this.mHeartbeatTimerTask.dispose();
            this.mHeartbeatTimerTask = null;
        }
    }

    public void onPingResult(DeviceRecord deviceRecord, boolean pingOk) {
        if (!pingOk && deviceRecord != null) {
            this.mAllScanDeviceRecords.remove(deviceRecord.ID);
            this.mScanDeviceRecordsByIP.remove(deviceRecord.IP);
        }
    }

    private class HeartbeatTimerTask extends TimerTask {
        private boolean isDisposed = false;

        HeartbeatTimerTask() {
        }

        public void run() {
            if (this.isDisposed) {
                NetRemote.log(LogLevel.Info, "JMDNSScanner: Heartbeat timer was canceled");
                cancel();
                return;
            }
            NetRemote.log(LogLevel.Info, "JMDNSScanner: Heartbeat started");
            JMDNSScanner.this.runHeartbeatScan();
        }

        public void dispose() {
            this.isDisposed = true;
        }
    }
}
