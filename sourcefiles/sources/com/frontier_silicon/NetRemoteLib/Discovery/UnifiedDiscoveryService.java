package com.frontier_silicon.NetRemoteLib.Discovery;

import android.content.Context;
import com.frontier_silicon.NetRemoteLib.AccessPointUtil;
import com.frontier_silicon.NetRemoteLib.Discovery.scanner.IDiscoveryScanner;
import com.frontier_silicon.NetRemoteLib.Discovery.scanner.IScanDeviceAvailabilityListener;
import com.frontier_silicon.NetRemoteLib.Discovery.scanner.IScanListener;
import com.frontier_silicon.NetRemoteLib.Discovery.scanner.IScanOnDemandListener;
import com.frontier_silicon.NetRemoteLib.Discovery.scanner.JMDNSScanner;
import com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner;
import com.frontier_silicon.NetRemoteLib.EventHelper;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomDeviceListAll;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.loggerlib.LogLevel;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.CopyOnWriteArrayList;

public class UnifiedDiscoveryService implements IDiscoveryService {
    private Context mContext;
    private DevicesFromMultiroomDeviceListAllHelper mDevicesFromMultiroomDeviceListAllHelper = new DevicesFromMultiroomDeviceListAllHelper();
    boolean mIsScanRunning = false;
    private List<IScanListener> mListeners = new CopyOnWriteArrayList();
    RadioListKeeper mRadioListKeeper;
    private ScannedDevicesHandler mScannedDevicesHandler = null;
    private EventHelper<Long, IScanDeviceAvailabilityListener> mScannerCallbacks = new EventHelper<>();
    List<IDiscoveryScanner> mScanners = new ArrayList();

    public UnifiedDiscoveryService(Context context, RadioListKeeper radioListKeeper, ScannedDevicesHandler scannedDevicesHandler, int scannersFlag) {
        this.mContext = context;
        this.mRadioListKeeper = radioListKeeper;
        this.mScannedDevicesHandler = scannedDevicesHandler;
        initScanners(scannersFlag);
    }

    private void initScanners(int scannersFlag) {
        if ((scannersFlag & 1) > 0) {
            this.mScanners.add(new SSDPScanner());
        }
        if ((scannersFlag & 2) > 0) {
            this.mScanners.add(new JMDNSScanner(this.mContext));
        }
        registerDeviceAvailabilityCallbackToScanners();
    }

    public void start(boolean clearExistingRadios) {
        startDiscoveryScanners(clearExistingRadios, false);
        this.mRadioListKeeper.restoreAllRadios(this.mContext, AccessPointUtil.getSSIDOfCurrentConnection());
    }

    public void stop() {
        stopDiscoveryScanners();
    }

    public void rescan() {
        NetRemote.log(LogLevel.Warning, "UnifiedDiscoveryService: rescan. All radios will be cleared!");
        List<Radio> availableRadios = this.mRadioListKeeper.getAvailableRadios();
        cleanup();
        this.mRadioListKeeper.saveAllRadios();
        checkRadiosIfAvailable(availableRadios);
        startDiscoveryScanners(true, false);
    }

    private void checkRadiosIfAvailable(List<Radio> availableRadios) {
        for (Radio radio : availableRadios) {
            this.mScannedDevicesHandler.onScanDeviceAvailable(radio.getDeviceRecord());
        }
    }

    public void cleanup() {
        this.mRadioListKeeper.cleanup();
        this.mDevicesFromMultiroomDeviceListAllHelper.clear();
        for (IDiscoveryScanner discoveryScanner : this.mScanners) {
            discoveryScanner.clean();
        }
    }

    public void reInit() {
        boolean wasRunning = this.mIsScanRunning;
        stopDiscoveryScanners();
        cleanup();
        if (wasRunning) {
            start(true);
        }
    }

    public synchronized void close() {
        this.mIsScanRunning = false;
        for (IDiscoveryScanner discoveryScanner : this.mScanners) {
            discoveryScanner.close();
        }
        this.mScanners.clear();
    }

    public void singleScanOnDemand(final boolean callbackOnMainThread, final IScanOnDemandListener callback) {
        startDiscoveryScanners(true, true);
        new Timer().schedule(new TimerTask() {
            public void run() {
                final List<Radio> results = UnifiedDiscoveryService.this.mRadioListKeeper.getRadios();
                UnifiedDiscoveryService.this.stopDiscoveryScanners();
                NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                    public void run() {
                        callback.onScanResults(results);
                    }
                }, callbackOnMainThread);
            }
        }, IDiscoveryService.SINGLE_SCAN_FOR_DEVICES_TIME_MS);
    }

    public boolean isRunning() {
        return this.mIsScanRunning;
    }

    private synchronized void registerDeviceAvailabilityCallbackToScanners() {
        long callbackIndex;
        long callbackIndex2 = 0;
        try {
            Iterator<IDiscoveryScanner> it = this.mScanners.iterator();
            while (true) {
                try {
                    callbackIndex = callbackIndex2;
                    if (it.hasNext()) {
                        IDiscoveryScanner discoveryScanner = it.next();
                        callbackIndex2 = callbackIndex + 1;
                        discoveryScanner.setEventHelper(this.mScannerCallbacks, callbackIndex);
                        discoveryScanner.registerDeviceAvailabilityCallback(false, this.mScannedDevicesHandler);
                        this.mScannedDevicesHandler.addListener(discoveryScanner);
                    } else {
                        return;
                    }
                } catch (Throwable th) {
                    th = th;
                    long j = callbackIndex;
                    throw th;
                }
            }
        } catch (Throwable th2) {
            th = th2;
        }
    }

    public boolean addListener(IScanListener listener) {
        return !this.mListeners.contains(listener) && this.mListeners.add(listener);
    }

    public boolean removeListener(IScanListener listener) {
        return this.mListeners.remove(listener);
    }

    public void allowSpeakerToBeAddedFromDeviceListAll(boolean allow) {
        this.mDevicesFromMultiroomDeviceListAllHelper.allowSpeakerToBeAddedFromDeviceListAll(allow);
    }

    public void tryToAddSpeakerFromDeviceListAll(BaseMultiroomDeviceListAll.ListItem item) {
        if (this.mDevicesFromMultiroomDeviceListAllHelper.speakerIsAllowedToBeAddedFromDeviceListAll() && !this.mDevicesFromMultiroomDeviceListAllHelper.deviceWasAlreadyHandled(item)) {
            boolean isHandledByScanner = false;
            for (IDiscoveryScanner discoveryScanner : this.mScanners) {
                isHandledByScanner |= discoveryScanner.speakerIsHandledByScanner(item.getIPAddress());
            }
            if (!isHandledByScanner && this.mDevicesFromMultiroomDeviceListAllHelper.itemFromDeviceListAllIsValid(item)) {
                this.mScannedDevicesHandler.onScanDeviceAvailable(this.mDevicesFromMultiroomDeviceListAllHelper.getDeviceRecord(item));
            }
            this.mDevicesFromMultiroomDeviceListAllHelper.registerItemForDeviceListAll(item);
        }
    }

    public void setUseUpnpRootDeviceQueryInSsdp(boolean useUpnpRoot) {
        for (IDiscoveryScanner discoveryScanner : this.mScanners) {
            if (discoveryScanner instanceof SSDPScanner) {
                ((SSDPScanner) discoveryScanner).setUseUpnpRootDeviceQueryInSsdp(useUpnpRoot);
            }
        }
    }

    public synchronized void setVendorIDsList(String[] vendorIDs) {
        for (IDiscoveryScanner discoveryScanner : this.mScanners) {
            discoveryScanner.setVendorIDList(vendorIDs);
        }
    }

    public void setBonjourServiceTypeList(String[] bonjourServiceTypeList) {
        for (IDiscoveryScanner discoveryScanner : this.mScanners) {
            if (discoveryScanner instanceof JMDNSScanner) {
                ((JMDNSScanner) discoveryScanner).setServiceTypeList(bonjourServiceTypeList);
            }
        }
    }

    public void setUseGetMultipleForDeviceDetailsRetrieval(boolean useGetMultiple) {
        this.mScannedDevicesHandler.setUseGetMultipleForDeviceDetailsRetrieval(useGetMultiple);
        this.mDevicesFromMultiroomDeviceListAllHelper.setUseGetMultipleForDeviceDetailsRetrieval(useGetMultiple);
    }

    private synchronized void startDiscoveryScanners(boolean clearExistingRadios, boolean singleScan) {
        stopDiscoveryScanners();
        if (clearExistingRadios) {
            this.mRadioListKeeper.cleanup();
        }
        this.mIsScanRunning = true;
        notifyListenersOnScanStart();
        this.mRadioListKeeper.notifyListenersAboutExistingRadios();
        IDiscoveryScanner.IDiscoveryScannerListener discoveryScannerListener = new IDiscoveryScanner.IDiscoveryScannerListener() {
            private long numberOfAnswersFromScanners = 0;
            private boolean unifiedIsScanning = false;

            public void onScannerStarted(IDiscoveryScanner.ScanError error) {
                this.numberOfAnswersFromScanners++;
                this.unifiedIsScanning = (error == IDiscoveryScanner.ScanError.NO_ERROR) | this.unifiedIsScanning;
                if (this.numberOfAnswersFromScanners == ((long) UnifiedDiscoveryService.this.mScanners.size())) {
                    UnifiedDiscoveryService.this.mIsScanRunning = this.unifiedIsScanning;
                    if (!UnifiedDiscoveryService.this.mIsScanRunning && error != IDiscoveryScanner.ScanError.NO_ERROR) {
                        UnifiedDiscoveryService.this.notifyListenersOnScanError(error);
                    }
                }
            }
        };
        for (IDiscoveryScanner discoveryScanner : this.mScanners) {
            discoveryScanner.start(discoveryScannerListener, singleScan);
        }
        this.mScannedDevicesHandler.start();
    }

    /* access modifiers changed from: package-private */
    public synchronized void stopDiscoveryScanners() {
        this.mIsScanRunning = false;
        for (IDiscoveryScanner discoveryScanner : this.mScanners) {
            discoveryScanner.stop();
        }
        this.mScannedDevicesHandler.stop();
    }

    /* access modifiers changed from: package-private */
    public void notifyListenersOnScanError(IDiscoveryScanner.ScanError error) {
        for (IScanListener listener : this.mListeners) {
            listener.onScanError(error);
        }
    }

    private void notifyListenersOnScanStart() {
        for (IScanListener listener : this.mListeners) {
            listener.onScanStart();
        }
    }
}
