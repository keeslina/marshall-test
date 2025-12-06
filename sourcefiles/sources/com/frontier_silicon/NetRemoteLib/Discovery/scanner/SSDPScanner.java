package com.frontier_silicon.NetRemoteLib.Discovery.scanner;

import android.text.TextUtils;
import com.frontier_silicon.NetRemoteLib.Discovery.DeviceRecord;
import com.frontier_silicon.NetRemoteLib.Discovery.scanner.IDiscoveryScanner;
import com.frontier_silicon.NetRemoteLib.EventHelper;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class SSDPScanner implements IDiscoveryScanner {
    static final String BROADCAST_ADDRESS = "239.255.255.250";
    private static final String M_SEARCH_PACKET_IGNORE = "M-SEARCH";
    static final int PORT = 1900;
    static final int PORT_BROADCAST = 1900;
    private static final int RECV_MESSAGE_BUFSIZE = 1024;
    final List<InetAddress> AllInterfaceAddresses = new ArrayList();
    final List<Listener> AllListeners = new ArrayList();
    final Map<String, DeviceRecord> AllScanDeviceRecords = new HashMap(20);
    final Map<DatagramSocket, InetAddress> AllSockets = new HashMap();
    EventHelper<Long, IScanDeviceAvailabilityListener> Callbacks = null;
    SSDPSearcher CurrentSearcher = null;
    long EventIndex = 0;
    private String RequiredServiceTemplate = (this.RequiredServiceTemplatePrefix + "%s" + this.RequiredServiceTemplateSuffix);
    private String RequiredServiceTemplatePrefix = "urn:schemas-frontier-silicon-com:";
    private String RequiredServiceTemplateSuffix = ":fsapi:1";
    final Map<String, DeviceRecord> ScanDeviceRecordsByIP = new HashMap(20);
    /* access modifiers changed from: private */
    public String[] SearchQueries;
    private String[] VENDOR_IDS = {"undok"};
    /* access modifiers changed from: private */
    public ThreadPoolExecutor mFsapiRetrieverFromUpnpRootThreadPoolExecutor;
    private ThreadPoolExecutor mScanStarterThreadPoolExecutor;
    /* access modifiers changed from: private */
    public boolean mUseUpnpRootForSearch = true;

    public SSDPScanner() {
        initSearchQueries();
        initThreadPool();
    }

    private void initThreadPool() {
        this.mScanStarterThreadPoolExecutor = new ThreadPoolExecutor(0, 1, 1, TimeUnit.SECONDS, new LinkedBlockingQueue(50), new RejectedExecutionHandler() {
            public void rejectedExecution(Runnable runnable, ThreadPoolExecutor threadPoolExecutor) {
                NetRemote.log(64, LogLevel.Error, "SSDPScanner mScanStarterThreadPoolExecutor: thread execution was rejected");
            }
        });
        this.mFsapiRetrieverFromUpnpRootThreadPoolExecutor = new ThreadPoolExecutor(0, 1, 1, TimeUnit.SECONDS, new LinkedBlockingQueue(50), new RejectedExecutionHandler() {
            public void rejectedExecution(Runnable runnable, ThreadPoolExecutor threadPoolExecutor) {
                NetRemote.log(64, LogLevel.Error, "SSDPScanner mFsapiRetrieverFromUpnpRootThreadPoolExecutor: thread execution was rejected");
            }
        });
    }

    private void initSearchQueries() {
        this.SearchQueries = new String[this.VENDOR_IDS.length];
        for (int i = 0; i < this.VENDOR_IDS.length; i++) {
            String vendorId = this.VENDOR_IDS[i];
            this.SearchQueries[i] = String.format(this.RequiredServiceTemplate, new Object[]{vendorId});
        }
    }

    public void setEventHelper(EventHelper<Long, IScanDeviceAvailabilityListener> eventHelper, long index) {
        this.Callbacks = eventHelper;
        this.EventIndex = index;
    }

    public void unregisterDeviceAvailabilityCallback(IScanDeviceAvailabilityListener callback) {
        this.Callbacks.deregisterCallback(Long.valueOf(this.EventIndex), callback);
    }

    public void registerDeviceAvailabilityCallback(boolean callbackOnMainThread, IScanDeviceAvailabilityListener callback) {
        this.Callbacks.registerCallback(Long.valueOf(this.EventIndex), callbackOnMainThread, callback);
    }

    public void start(IDiscoveryScanner.IDiscoveryScannerListener callback, boolean singleScan) {
        NetRemote.log(64, LogLevel.Info, "SSDP: start");
        PauseHelper();
        this.mScanStarterThreadPoolExecutor.submit(new StartSSDPRunnable(callback));
    }

    public void setUseUpnpRootDeviceQueryInSsdp(boolean useUpnpRoot) {
        this.mUseUpnpRootForSearch = useUpnpRoot;
    }

    public void onPingResult(DeviceRecord deviceRecord, boolean pingOk) {
        if (!pingOk && deviceRecord != null) {
            this.AllScanDeviceRecords.remove(deviceRecord.ID);
            this.ScanDeviceRecordsByIP.remove(deviceRecord.IP);
        }
    }

    private class StartSSDPRunnable implements Runnable {
        private IDiscoveryScanner.IDiscoveryScannerListener mCallback;

        StartSSDPRunnable(IDiscoveryScanner.IDiscoveryScannerListener callback) {
            this.mCallback = callback;
        }

        /*  JADX ERROR: IndexOutOfBoundsException in pass: RegionMakerVisitor
            java.lang.IndexOutOfBoundsException: Index: 0, Size: 0
            	at java.util.ArrayList.rangeCheck(ArrayList.java:659)
            	at java.util.ArrayList.get(ArrayList.java:435)
            	at jadx.core.dex.nodes.InsnNode.getArg(InsnNode.java:101)
            	at jadx.core.dex.visitors.regions.RegionMaker.traverseMonitorExits(RegionMaker.java:611)
            	at jadx.core.dex.visitors.regions.RegionMaker.traverseMonitorExits(RegionMaker.java:619)
            	at jadx.core.dex.visitors.regions.RegionMaker.traverseMonitorExits(RegionMaker.java:619)
            	at jadx.core.dex.visitors.regions.RegionMaker.traverseMonitorExits(RegionMaker.java:619)
            	at jadx.core.dex.visitors.regions.RegionMaker.traverseMonitorExits(RegionMaker.java:619)
            	at jadx.core.dex.visitors.regions.RegionMaker.traverseMonitorExits(RegionMaker.java:619)
            	at jadx.core.dex.visitors.regions.RegionMaker.traverseMonitorExits(RegionMaker.java:619)
            	at jadx.core.dex.visitors.regions.RegionMaker.traverseMonitorExits(RegionMaker.java:619)
            	at jadx.core.dex.visitors.regions.RegionMaker.processMonitorEnter(RegionMaker.java:561)
            	at jadx.core.dex.visitors.regions.RegionMaker.traverse(RegionMaker.java:133)
            	at jadx.core.dex.visitors.regions.RegionMaker.makeRegion(RegionMaker.java:86)
            	at jadx.core.dex.visitors.regions.RegionMaker.processExcHandler(RegionMaker.java:1043)
            	at jadx.core.dex.visitors.regions.RegionMaker.processTryCatchBlocks(RegionMaker.java:975)
            	at jadx.core.dex.visitors.regions.RegionMakerVisitor.visit(RegionMakerVisitor.java:52)
            */
        public void run() {
            /*
                r21 = this;
                r13 = 64
                com.frontier_silicon.loggerlib.LogLevel r14 = com.frontier_silicon.loggerlib.LogLevel.Info
                java.lang.String r15 = "Start SSDP"
                com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r13, (com.frontier_silicon.loggerlib.LogLevel) r14, (java.lang.String) r15)
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner r13 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner.this
                java.util.List<java.net.InetAddress> r14 = r13.AllInterfaceAddresses
                monitor-enter(r14)
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner r13 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner.this     // Catch:{ all -> 0x01ba }
                java.util.List<java.net.InetAddress> r13 = r13.AllInterfaceAddresses     // Catch:{ all -> 0x01ba }
                r13.clear()     // Catch:{ all -> 0x01ba }
                java.util.Enumeration r10 = java.net.NetworkInterface.getNetworkInterfaces()     // Catch:{ Exception -> 0x006d }
            L_0x001d:
                boolean r13 = r10.hasMoreElements()     // Catch:{ Exception -> 0x006d }
                if (r13 == 0) goto L_0x00ab
                java.lang.Object r9 = r10.nextElement()     // Catch:{ Exception -> 0x006d }
                java.net.NetworkInterface r9 = (java.net.NetworkInterface) r9     // Catch:{ Exception -> 0x006d }
                java.util.Enumeration r3 = r9.getInetAddresses()     // Catch:{ Exception -> 0x006d }
            L_0x002d:
                boolean r13 = r3.hasMoreElements()     // Catch:{ Exception -> 0x006d }
                if (r13 == 0) goto L_0x001d
                java.lang.Object r2 = r3.nextElement()     // Catch:{ Exception -> 0x006d }
                java.net.InetAddress r2 = (java.net.InetAddress) r2     // Catch:{ Exception -> 0x006d }
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner r13 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner.this     // Catch:{ Exception -> 0x006d }
                boolean r13 = r13.isAddressValid(r2)     // Catch:{ Exception -> 0x006d }
                if (r13 == 0) goto L_0x002d
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner r13 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner.this     // Catch:{ Exception -> 0x006d }
                java.util.List<java.net.InetAddress> r13 = r13.AllInterfaceAddresses     // Catch:{ Exception -> 0x006d }
                r13.add(r2)     // Catch:{ Exception -> 0x006d }
                r13 = 64
                com.frontier_silicon.loggerlib.LogLevel r15 = com.frontier_silicon.loggerlib.LogLevel.Info     // Catch:{ Exception -> 0x006d }
                java.lang.StringBuilder r16 = new java.lang.StringBuilder     // Catch:{ Exception -> 0x006d }
                r16.<init>()     // Catch:{ Exception -> 0x006d }
                java.lang.String r17 = "SSDP: Found interface address: "
                java.lang.StringBuilder r16 = r16.append(r17)     // Catch:{ Exception -> 0x006d }
                java.lang.String r17 = r2.toString()     // Catch:{ Exception -> 0x006d }
                java.lang.StringBuilder r16 = r16.append(r17)     // Catch:{ Exception -> 0x006d }
                java.lang.String r16 = r16.toString()     // Catch:{ Exception -> 0x006d }
                r0 = r16
                com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r13, (com.frontier_silicon.loggerlib.LogLevel) r15, (java.lang.String) r0)     // Catch:{ Exception -> 0x006d }
                goto L_0x002d
            L_0x006d:
                r7 = move-exception
                r13 = 64
                com.frontier_silicon.loggerlib.LogLevel r15 = com.frontier_silicon.loggerlib.LogLevel.Error     // Catch:{ all -> 0x01ba }
                java.lang.StringBuilder r16 = new java.lang.StringBuilder     // Catch:{ all -> 0x01ba }
                r16.<init>()     // Catch:{ all -> 0x01ba }
                java.lang.String r17 = "SSDP: Could not enumerate interfaces - "
                java.lang.StringBuilder r16 = r16.append(r17)     // Catch:{ all -> 0x01ba }
                java.lang.String r17 = r7.toString()     // Catch:{ all -> 0x01ba }
                java.lang.StringBuilder r16 = r16.append(r17)     // Catch:{ all -> 0x01ba }
                java.lang.String r16 = r16.toString()     // Catch:{ all -> 0x01ba }
                r0 = r16
                com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r13, (com.frontier_silicon.loggerlib.LogLevel) r15, (java.lang.String) r0)     // Catch:{ all -> 0x01ba }
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner r13 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner.this     // Catch:{ all -> 0x01ba }
                r13.PauseHelper()     // Catch:{ all -> 0x01ba }
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.IDiscoveryScanner$IDiscoveryScannerListener r13 = r0.mCallback     // Catch:{ all -> 0x01ba }
                if (r13 == 0) goto L_0x00ab
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.IDiscoveryScanner$IDiscoveryScannerListener r13 = r0.mCallback     // Catch:{ all -> 0x01ba }
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.IDiscoveryScanner$ScanError r15 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.IDiscoveryScanner.ScanError.NETWORK_ERROR     // Catch:{ all -> 0x01ba }
                r13.onScannerStarted(r15)     // Catch:{ all -> 0x01ba }
                r13 = 0
                r0 = r21
                r0.mCallback = r13     // Catch:{ all -> 0x01ba }
                monitor-exit(r14)     // Catch:{ all -> 0x01ba }
            L_0x00aa:
                return
            L_0x00ab:
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner r13 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner.this     // Catch:{ all -> 0x01ba }
                java.util.List<com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner$Listener> r15 = r13.AllListeners     // Catch:{ all -> 0x01ba }
                monitor-enter(r15)     // Catch:{ all -> 0x01ba }
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner r13 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner.this     // Catch:{ all -> 0x02a2 }
                java.util.Map<java.net.DatagramSocket, java.net.InetAddress> r0 = r13.AllSockets     // Catch:{ all -> 0x02a2 }
                r16 = r0
                monitor-enter(r16)     // Catch:{ all -> 0x02a2 }
                r5 = 0
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner r13 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner.this     // Catch:{ all -> 0x029f }
                java.util.List<java.net.InetAddress> r13 = r13.AllInterfaceAddresses     // Catch:{ all -> 0x029f }
                java.util.Iterator r13 = r13.iterator()     // Catch:{ all -> 0x029f }
                r6 = r5
            L_0x00c7:
                boolean r17 = r13.hasNext()     // Catch:{ all -> 0x02aa }
                if (r17 == 0) goto L_0x01bd
                java.lang.Object r2 = r13.next()     // Catch:{ all -> 0x02aa }
                java.net.InetAddress r2 = (java.net.InetAddress) r2     // Catch:{ all -> 0x02aa }
                java.nio.channels.DatagramChannel r4 = java.nio.channels.DatagramChannel.open()     // Catch:{ Exception -> 0x015c }
                java.net.DatagramSocket r12 = r4.socket()     // Catch:{ Exception -> 0x015c }
                r17 = 1
                r0 = r17
                r12.setReuseAddress(r0)     // Catch:{ Exception -> 0x015c }
                java.net.InetSocketAddress r11 = new java.net.InetSocketAddress     // Catch:{ Exception -> 0x015c }
                r17 = 1900(0x76c, float:2.662E-42)
                r0 = r17
                r11.<init>(r2, r0)     // Catch:{ Exception -> 0x015c }
                r12.bind(r11)     // Catch:{ Exception -> 0x015c }
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner$Listener r8 = new com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner$Listener     // Catch:{ Exception -> 0x015c }
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner r0 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner.this     // Catch:{ Exception -> 0x015c }
                r17 = r0
                int r5 = r6 + 1
                r0 = r17
                r8.<init>(r6, r12)     // Catch:{ Exception -> 0x02af }
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner r0 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner.this     // Catch:{ Exception -> 0x02af }
                r17 = r0
                r0 = r17
                java.util.List<com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner$Listener> r0 = r0.AllListeners     // Catch:{ Exception -> 0x02af }
                r17 = r0
                r0 = r17
                r0.add(r8)     // Catch:{ Exception -> 0x02af }
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner r0 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner.this     // Catch:{ Exception -> 0x02af }
                r17 = r0
                r0 = r17
                java.util.Map<java.net.DatagramSocket, java.net.InetAddress> r0 = r0.AllSockets     // Catch:{ Exception -> 0x02af }
                r17 = r0
                r0 = r17
                r0.put(r12, r2)     // Catch:{ Exception -> 0x02af }
                r17 = 64
                java.lang.StringBuilder r18 = new java.lang.StringBuilder     // Catch:{ Exception -> 0x02af }
                r18.<init>()     // Catch:{ Exception -> 0x02af }
                java.lang.String r19 = "SSDP "
                java.lang.StringBuilder r18 = r18.append(r19)     // Catch:{ Exception -> 0x02af }
                int r19 = r5 + -1
                java.lang.StringBuilder r18 = r18.append(r19)     // Catch:{ Exception -> 0x02af }
                java.lang.String r19 = " : Socket opened for "
                java.lang.StringBuilder r18 = r18.append(r19)     // Catch:{ Exception -> 0x02af }
                r0 = r18
                java.lang.StringBuilder r18 = r0.append(r2)     // Catch:{ Exception -> 0x02af }
                java.lang.String r19 = ":"
                java.lang.StringBuilder r18 = r18.append(r19)     // Catch:{ Exception -> 0x02af }
                int r19 = r12.getLocalPort()     // Catch:{ Exception -> 0x02af }
                java.lang.StringBuilder r18 = r18.append(r19)     // Catch:{ Exception -> 0x02af }
                java.lang.String r19 = "."
                java.lang.StringBuilder r18 = r18.append(r19)     // Catch:{ Exception -> 0x02af }
                java.lang.String r18 = r18.toString()     // Catch:{ Exception -> 0x02af }
                com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r17, (java.lang.String) r18)     // Catch:{ Exception -> 0x02af }
            L_0x0159:
                r6 = r5
                goto L_0x00c7
            L_0x015c:
                r7 = move-exception
                r5 = r6
            L_0x015e:
                r17 = 64
                com.frontier_silicon.loggerlib.LogLevel r18 = com.frontier_silicon.loggerlib.LogLevel.Error     // Catch:{ all -> 0x029f }
                java.lang.StringBuilder r19 = new java.lang.StringBuilder     // Catch:{ all -> 0x029f }
                r19.<init>()     // Catch:{ all -> 0x029f }
                java.lang.String r20 = "SSDP: Could not create listening socket for "
                java.lang.StringBuilder r19 = r19.append(r20)     // Catch:{ all -> 0x029f }
                r0 = r19
                java.lang.StringBuilder r19 = r0.append(r2)     // Catch:{ all -> 0x029f }
                java.lang.String r20 = ":"
                java.lang.StringBuilder r19 = r19.append(r20)     // Catch:{ all -> 0x029f }
                r20 = 1900(0x76c, float:2.662E-42)
                java.lang.StringBuilder r19 = r19.append(r20)     // Catch:{ all -> 0x029f }
                java.lang.String r20 = " - "
                java.lang.StringBuilder r19 = r19.append(r20)     // Catch:{ all -> 0x029f }
                java.lang.String r20 = r7.toString()     // Catch:{ all -> 0x029f }
                java.lang.StringBuilder r19 = r19.append(r20)     // Catch:{ all -> 0x029f }
                java.lang.String r19 = r19.toString()     // Catch:{ all -> 0x029f }
                com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r17, (com.frontier_silicon.loggerlib.LogLevel) r18, (java.lang.String) r19)     // Catch:{ all -> 0x029f }
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner r0 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner.this     // Catch:{ all -> 0x029f }
                r17 = r0
                r17.PauseHelper()     // Catch:{ all -> 0x029f }
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.IDiscoveryScanner$IDiscoveryScannerListener r0 = r0.mCallback     // Catch:{ all -> 0x029f }
                r17 = r0
                if (r17 == 0) goto L_0x0159
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.IDiscoveryScanner$IDiscoveryScannerListener r13 = r0.mCallback     // Catch:{ all -> 0x029f }
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.IDiscoveryScanner$ScanError r17 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.IDiscoveryScanner.ScanError.NETWORK_ERROR     // Catch:{ all -> 0x029f }
                r0 = r17
                r13.onScannerStarted(r0)     // Catch:{ all -> 0x029f }
                r13 = 0
                r0 = r21
                r0.mCallback = r13     // Catch:{ all -> 0x029f }
                monitor-exit(r16)     // Catch:{ all -> 0x029f }
                monitor-exit(r15)     // Catch:{ all -> 0x02a2 }
                monitor-exit(r14)     // Catch:{ all -> 0x01ba }
                goto L_0x00aa
            L_0x01ba:
                r13 = move-exception
                monitor-exit(r14)     // Catch:{ all -> 0x01ba }
                throw r13
            L_0x01bd:
                java.net.MulticastSocket r12 = new java.net.MulticastSocket     // Catch:{ IOException -> 0x027a }
                r13 = 1900(0x76c, float:2.662E-42)
                r12.<init>(r13)     // Catch:{ IOException -> 0x027a }
                java.lang.String r13 = "239.255.255.250"
                java.net.InetAddress r13 = java.net.InetAddress.getByName(r13)     // Catch:{ IOException -> 0x027a }
                r12.joinGroup(r13)     // Catch:{ IOException -> 0x027a }
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner$Listener r8 = new com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner$Listener     // Catch:{ IOException -> 0x027a }
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner r13 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner.this     // Catch:{ IOException -> 0x027a }
                int r5 = r6 + 1
                r8.<init>(r6, r12)     // Catch:{ IOException -> 0x02ad }
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner r13 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner.this     // Catch:{ IOException -> 0x02ad }
                java.util.List<com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner$Listener> r13 = r13.AllListeners     // Catch:{ IOException -> 0x02ad }
                r13.add(r8)     // Catch:{ IOException -> 0x02ad }
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner r13 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner.this     // Catch:{ IOException -> 0x02ad }
                java.util.Map<java.net.DatagramSocket, java.net.InetAddress> r13 = r13.AllSockets     // Catch:{ IOException -> 0x02ad }
                java.lang.String r17 = "239.255.255.250"
                java.net.InetAddress r17 = java.net.InetAddress.getByName(r17)     // Catch:{ IOException -> 0x02ad }
                r0 = r17
                r13.put(r12, r0)     // Catch:{ IOException -> 0x02ad }
                r13 = 64
                java.lang.StringBuilder r17 = new java.lang.StringBuilder     // Catch:{ IOException -> 0x02ad }
                r17.<init>()     // Catch:{ IOException -> 0x02ad }
                java.lang.String r18 = "SSDP "
                java.lang.StringBuilder r17 = r17.append(r18)     // Catch:{ IOException -> 0x02ad }
                int r18 = r5 + -1
                java.lang.StringBuilder r17 = r17.append(r18)     // Catch:{ IOException -> 0x02ad }
                java.lang.String r18 = " : MulticastSocket opened for "
                java.lang.StringBuilder r17 = r17.append(r18)     // Catch:{ IOException -> 0x02ad }
                java.lang.String r18 = "239.255.255.250"
                java.lang.StringBuilder r17 = r17.append(r18)     // Catch:{ IOException -> 0x02ad }
                java.lang.String r18 = ":"
                java.lang.StringBuilder r17 = r17.append(r18)     // Catch:{ IOException -> 0x02ad }
                r18 = 1900(0x76c, float:2.662E-42)
                java.lang.StringBuilder r17 = r17.append(r18)     // Catch:{ IOException -> 0x02ad }
                java.lang.String r17 = r17.toString()     // Catch:{ IOException -> 0x02ad }
                r0 = r17
                com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r13, (java.lang.String) r0)     // Catch:{ IOException -> 0x02ad }
            L_0x0226:
                monitor-exit(r16)     // Catch:{ all -> 0x029f }
                monitor-exit(r15)     // Catch:{ all -> 0x02a2 }
                monitor-exit(r14)     // Catch:{ all -> 0x01ba }
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner r14 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner.this
                monitor-enter(r14)
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner r13 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner.this     // Catch:{ all -> 0x02a7 }
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPSearcher r13 = r13.CurrentSearcher     // Catch:{ all -> 0x02a7 }
                if (r13 != 0) goto L_0x02a5
                r13 = 1
            L_0x0237:
                java.lang.Boolean r13 = java.lang.Boolean.valueOf(r13)     // Catch:{ all -> 0x02a7 }
                com.frontier_silicon.NetRemoteLib.NetRemote.assertTrue(r13)     // Catch:{ all -> 0x02a7 }
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner r13 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner.this     // Catch:{ all -> 0x02a7 }
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPSearcher r15 = new com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPSearcher     // Catch:{ all -> 0x02a7 }
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner r0 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner.this     // Catch:{ all -> 0x02a7 }
                r16 = r0
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner r0 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner.this     // Catch:{ all -> 0x02a7 }
                r17 = r0
                java.lang.String[] r17 = r17.SearchQueries     // Catch:{ all -> 0x02a7 }
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner r0 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner.this     // Catch:{ all -> 0x02a7 }
                r18 = r0
                boolean r18 = r18.mUseUpnpRootForSearch     // Catch:{ all -> 0x02a7 }
                r15.<init>(r16, r17, r18)     // Catch:{ all -> 0x02a7 }
                r13.CurrentSearcher = r15     // Catch:{ all -> 0x02a7 }
                monitor-exit(r14)     // Catch:{ all -> 0x02a7 }
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.IDiscoveryScanner$IDiscoveryScannerListener r13 = r0.mCallback
                if (r13 == 0) goto L_0x00aa
                r0 = r21
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.IDiscoveryScanner$IDiscoveryScannerListener r13 = r0.mCallback
                com.frontier_silicon.NetRemoteLib.Discovery.scanner.IDiscoveryScanner$ScanError r14 = com.frontier_silicon.NetRemoteLib.Discovery.scanner.IDiscoveryScanner.ScanError.NO_ERROR
                r13.onScannerStarted(r14)
                r13 = 0
                r0 = r21
                r0.mCallback = r13
                goto L_0x00aa
            L_0x027a:
                r7 = move-exception
                r5 = r6
            L_0x027c:
                r13 = 64
                com.frontier_silicon.loggerlib.LogLevel r17 = com.frontier_silicon.loggerlib.LogLevel.Error     // Catch:{ all -> 0x029f }
                java.lang.StringBuilder r18 = new java.lang.StringBuilder     // Catch:{ all -> 0x029f }
                r18.<init>()     // Catch:{ all -> 0x029f }
                java.lang.String r19 = "SSDP: Could not create multicast socket "
                java.lang.StringBuilder r18 = r18.append(r19)     // Catch:{ all -> 0x029f }
                java.lang.String r19 = r7.toString()     // Catch:{ all -> 0x029f }
                java.lang.StringBuilder r18 = r18.append(r19)     // Catch:{ all -> 0x029f }
                java.lang.String r18 = r18.toString()     // Catch:{ all -> 0x029f }
                r0 = r17
                r1 = r18
                com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r13, (com.frontier_silicon.loggerlib.LogLevel) r0, (java.lang.String) r1)     // Catch:{ all -> 0x029f }
                goto L_0x0226
            L_0x029f:
                r13 = move-exception
            L_0x02a0:
                monitor-exit(r16)     // Catch:{ all -> 0x029f }
                throw r13     // Catch:{ all -> 0x02a2 }
            L_0x02a2:
                r13 = move-exception
                monitor-exit(r15)     // Catch:{ all -> 0x02a2 }
                throw r13     // Catch:{ all -> 0x01ba }
            L_0x02a5:
                r13 = 0
                goto L_0x0237
            L_0x02a7:
                r13 = move-exception
                monitor-exit(r14)     // Catch:{ all -> 0x02a7 }
                throw r13
            L_0x02aa:
                r13 = move-exception
                r5 = r6
                goto L_0x02a0
            L_0x02ad:
                r7 = move-exception
                goto L_0x027c
            L_0x02af:
                r7 = move-exception
                goto L_0x015e
            */
            throw new UnsupportedOperationException("Method not decompiled: com.frontier_silicon.NetRemoteLib.Discovery.scanner.SSDPScanner.StartSSDPRunnable.run():void");
        }
    }

    private class PauseSSDPRunnable implements Runnable {
        PauseSSDPRunnable() {
        }

        public void run() {
            NetRemote.log(64, LogLevel.Info, "pause SSDP");
            synchronized (SSDPScanner.this.AllInterfaceAddresses) {
                synchronized (SSDPScanner.this.AllListeners) {
                    synchronized (SSDPScanner.this.AllSockets) {
                        synchronized (SSDPScanner.this) {
                            if (SSDPScanner.this.CurrentSearcher != null) {
                                SSDPScanner.this.CurrentSearcher.Abort();
                                SSDPScanner.this.CurrentSearcher = null;
                            }
                        }
                        for (DatagramSocket socket : SSDPScanner.this.AllSockets.keySet()) {
                            if (!socket.isClosed()) {
                                try {
                                    NetRemote.log(64, "SSDP: Socket for " + socket.getLocalAddress() + ":" + socket.getLocalPort() + " closing.");
                                } catch (Exception e) {
                                    ThrowableExtension.printStackTrace(e);
                                }
                                socket.close();
                            }
                        }
                        for (Listener listener : SSDPScanner.this.AllListeners) {
                            listener.Abort();
                        }
                        SSDPScanner.this.AllListeners.clear();
                        SSDPScanner.this.AllInterfaceAddresses.clear();
                        SSDPScanner.this.AllSockets.clear();
                    }
                }
            }
            SSDPScanner.this.clearAllDeviceRecords();
        }
    }

    /* access modifiers changed from: package-private */
    public boolean isAddressValid(InetAddress iNetAddress) {
        if ((iNetAddress instanceof Inet4Address) && !iNetAddress.getHostAddress().contentEquals("127.0.0.1")) {
            return true;
        }
        return false;
    }

    public boolean IsSearching() {
        return this.CurrentSearcher != null;
    }

    /* access modifiers changed from: package-private */
    public boolean stCorrespondsWithOneSearchedVendorIds(String st) {
        if (TextUtils.isEmpty(st)) {
            return false;
        }
        for (String searchQuery : this.SearchQueries) {
            if (st.equals(searchQuery)) {
                return true;
            }
        }
        return false;
    }

    public void stop() {
        NetRemote.log(64, LogLevel.Info, "SSDP: pause()");
        PauseHelper();
    }

    /* access modifiers changed from: package-private */
    public void PauseHelper() {
        this.mScanStarterThreadPoolExecutor.submit(new PauseSSDPRunnable());
    }

    /* access modifiers changed from: package-private */
    public void clearAllDeviceRecords() {
        synchronized (this.AllScanDeviceRecords) {
            this.AllScanDeviceRecords.clear();
            this.ScanDeviceRecordsByIP.clear();
        }
    }

    public void close() {
        this.Callbacks.clearAllCallbacks();
        PauseHelper();
        clearAllDeviceRecords();
    }

    private class Listener implements Runnable {
        private static final String COLON_DIVIDER = ":";
        private static final String HTTP_HEADER_KEY = "HTTP";
        private static final String LOCATION_KEY = "LOCATION";
        private static final String MINUS_DIVIDER = "-";
        private static final String NEWLINE_DIVIDER = "\n";
        private static final String NOTIFY_PACKET_KEY = "NOTIFY";
        private static final String NTS_KEY = "NTS";
        private static final String NT_KEY = "NT";
        private static final String OK_HEADER_VALUE = " OK";
        private static final String ROOTDEVICE_TOKEN = "rootdevice";
        private static final String SPEAKER_NAME_KEY = "SPEAKER-NAME";
        private static final String SSDP_ALIVE_TOKEN = "ssdp:alive";
        private static final String SSDP_BYEBYE_TOKEN = "ssdp:byebye";
        private static final String ST_KEY = "ST";
        private static final String UPNP_TOKEN = "upnp";
        private static final String USN_KEY = "USN";
        private static final String UUID_TOKEN = "uuid";
        private boolean HasBeenAborted = false;
        private Long InstanceNumber;
        private DatagramSocket Socket;
        private Thread WorkerThread;

        public void Abort() {
            this.HasBeenAborted = true;
            this.WorkerThread.interrupt();
            this.Socket.close();
        }

        public Listener(int instanceCount, DatagramSocket socket) {
            this.InstanceNumber = Long.valueOf((long) instanceCount);
            this.Socket = socket;
            this.WorkerThread = new Thread(this, "SSDP Listener #" + this.InstanceNumber.toString());
            this.WorkerThread.start();
            NetRemote.log(64, LogLevel.Info, "SSDP(" + this.InstanceNumber + "): Listener created.");
        }

        public void run() {
            NetRemote.log(64, LogLevel.Info, "SSDP(" + this.InstanceNumber + "): Listener Starting");
            byte[] recvBuf = new byte[1024];
            DatagramPacket pack = new DatagramPacket(recvBuf, recvBuf.length);
            while (!this.HasBeenAborted) {
                try {
                    this.Socket.receive(pack);
                    if (this.HasBeenAborted) {
                        break;
                    }
                    NetRemote.log(128, LogLevel.Info, "SSDP(" + this.InstanceNumber + "): Received search response from " + pack.getAddress().toString() + ".");
                    if (pack.getLength() > 0) {
                        String packetData = new String(pack.getData(), 0, pack.getLength());
                        if (!packetData.startsWith(SSDPScanner.M_SEARCH_PACKET_IGNORE)) {
                            NetRemote.log(128, LogLevel.Info, "SSDP(" + this.InstanceNumber + "): " + packetData);
                            String[] lines = packetData.split("\n");
                            Map<String, String> tokens = Tokenize(lines, true);
                            if (lines.length < 1) {
                                NetRemote.log(64, LogLevel.Warning, "SSDP(" + this.InstanceNumber + "): Packet was empty.");
                            } else {
                                String http = lines[0];
                                if (http.startsWith(HTTP_HEADER_KEY) && http.endsWith(OK_HEADER_VALUE)) {
                                    NetRemote.log(128, LogLevel.Info, "SSDP(" + this.InstanceNumber + ") Search REPLY ST:" + tokens.get(ST_KEY));
                                    NetRemote.log(128, LogLevel.Info, "SSDP(" + this.InstanceNumber + ") parsing search packet");
                                    parseSearchPacket(tokens);
                                } else if (http.startsWith(NOTIFY_PACKET_KEY)) {
                                    NetRemote.log(128, LogLevel.Info, "SSDP(" + this.InstanceNumber + ") parsing notify packet");
                                    parseNotifyPacket(packetData, http, tokens);
                                } else {
                                    NetRemote.log(128, LogLevel.Warning, "SSDP(" + this.InstanceNumber + "): HTTP status was not OK: " + http);
                                }
                            }
                        } else {
                            NetRemote.log(128, LogLevel.Info, "SSDP(" + this.InstanceNumber + "): Packet is MSEARCH");
                            NetRemote.log(128, LogLevel.Info, "SSDP(" + this.InstanceNumber + "): " + packetData);
                        }
                    } else {
                        NetRemote.log(64, LogLevel.Warning, "SSDP(" + this.InstanceNumber + "): Packet was zero length.");
                    }
                } catch (Exception e) {
                    NetRemote.log(64, (e.toString().contains("Socket closed") || e.toString().contains("Socket is closed")) ? LogLevel.Warning : LogLevel.Error, "SSDP(" + this.InstanceNumber + "): Aborting listener: receive failed - " + e.toString());
                }
            }
            NetRemote.log(64, LogLevel.Info, "SSDP(" + this.InstanceNumber + "): Listener Ending.");
            if (this.Socket.isClosed()) {
                NetRemote.log(64, LogLevel.Info, "SSDP(" + this.InstanceNumber + "): No need to close socket, it was done for us.");
            } else {
                try {
                    NetRemote.log(64, LogLevel.Info, "SSDP(" + this.InstanceNumber + "): Listener is having to close socket for " + this.Socket.getLocalAddress() + COLON_DIVIDER + this.Socket.getLocalPort() + ".");
                } catch (Exception e2) {
                    ThrowableExtension.printStackTrace(e2);
                }
                this.Socket.close();
            }
            this.Socket = null;
        }

        private String getIDFromUSN(String usn) {
            if (TextUtils.isEmpty(usn)) {
                return "";
            }
            String[] usnTokens = usn.split(COLON_DIVIDER);
            if (usnTokens.length < 2 || !usnTokens[0].equalsIgnoreCase(UUID_TOKEN)) {
                return "";
            }
            String uuid = usnTokens[1];
            if (TextUtils.isEmpty(uuid)) {
                return "";
            }
            String[] uuidParts = uuid.split(MINUS_DIVIDER);
            return uuidParts[uuidParts.length - 1].toUpperCase();
        }

        private void parseNotifyPacket(String packetData, String firstLine, Map<String, String> tokens) {
            String notificationType;
            if (firstLine.startsWith(NOTIFY_PACKET_KEY) && (notificationType = tokens.get(NTS_KEY)) != null) {
                if (notificationType.equalsIgnoreCase(SSDP_BYEBYE_TOKEN)) {
                    if (SSDPScanner.this.stCorrespondsWithOneSearchedVendorIds(tokens.get(NT_KEY))) {
                        NetRemote.log(64, LogLevel.Info, "SSDP: Notify BYE BYE: " + tokens.get(USN_KEY));
                        handleByeBye(tokens);
                    }
                } else if (notificationType.equalsIgnoreCase(SSDP_ALIVE_TOKEN)) {
                    NetRemote.log(64, LogLevel.Info, "SSDP: Notify ALIVE: " + tokens.get(USN_KEY));
                    tokens.put(ST_KEY, tokens.get(NT_KEY));
                    parseSearchPacket(tokens);
                }
            }
        }

        private boolean parseSearchPacket(Map<String, String> tokens) {
            String st = tokens.get(ST_KEY);
            String location = tokens.get(LOCATION_KEY);
            String id = getIDFromUSN(tokens.get(USN_KEY));
            if (st == null) {
                NetRemote.log(64, LogLevel.Warning, "SSDP(" + this.InstanceNumber + "): Packet did not contain ST field.");
                return false;
            } else if (location == null) {
                NetRemote.log(64, LogLevel.Warning, "SSDP(" + this.InstanceNumber + "): Packet did not contain LOCATION field.");
                return false;
            } else {
                try {
                    URI locationUri = new URI(location);
                    synchronized (SSDPScanner.this.AllScanDeviceRecords) {
                        DeviceRecord record = SSDPScanner.this.AllScanDeviceRecords.get(id);
                        if (record == null) {
                            record = SSDPScanner.this.ScanDeviceRecordsByIP.get(locationUri.getHost());
                        }
                        if (record == null) {
                            record = new DeviceRecord();
                        }
                        record.IP = locationUri.getHost();
                        synchronized (record) {
                            String[] stTokens = st.split(COLON_DIVIDER);
                            if (stTokens.length == 2 && stTokens[0].equalsIgnoreCase(UPNP_TOKEN) && stTokens[1].equalsIgnoreCase(ROOTDEVICE_TOKEN)) {
                                record.ID = id;
                                if (location.endsWith("dd.xml")) {
                                    record.deviceInfoLocation = location;
                                } else if (location.endsWith("/device") && TextUtils.isEmpty(record.fsApiLocation)) {
                                    SSDPScanner.this.mFsapiRetrieverFromUpnpRootThreadPoolExecutor.submit(new FsapiLocationRetrieverRunnable(location, record, new IFsapiLocationRetrieverListener() {
                                        public void onFsapiLocationRetrieved(DeviceRecord record) {
                                            Listener.this.callDeviceAvailableIfNeeded(record);
                                        }
                                    }));
                                }
                            } else if (SSDPScanner.this.stCorrespondsWithOneSearchedVendorIds(st)) {
                                record.ID = id;
                                record.vendorID = SSDPScanner.this.extractVendorID(st);
                                try {
                                    record.fsApiLocation = new URI("http://" + new URI(location).getAuthority() + "/fsapi").toString();
                                } catch (URISyntaxException e) {
                                    ThrowableExtension.printStackTrace(e);
                                }
                                if (SSDP_ALIVE_TOKEN.equalsIgnoreCase(tokens.get(NTS_KEY))) {
                                    record.invalidated = true;
                                }
                                if (record.deviceInfoLocation == null && locationUri.getPort() == 80) {
                                    record.deviceInfoLocation = getDefaultDDXMLLocation(location);
                                }
                            } else {
                                NetRemote.log(128, LogLevel.Warning, "SSDP(" + this.InstanceNumber + "): returning because the packet is not compatible");
                                return false;
                            }
                            callDeviceAvailableIfNeeded(record);
                            SSDPScanner.this.AllScanDeviceRecords.put(id, record);
                            SSDPScanner.this.ScanDeviceRecordsByIP.put(record.IP, record);
                            NetRemote.log(128, LogLevel.Warning, "SSDP(" + this.InstanceNumber + "): Now have " + SSDPScanner.this.AllScanDeviceRecords.size() + " device records.");
                            return true;
                        }
                    }
                } catch (URISyntaxException e2) {
                    ThrowableExtension.printStackTrace(e2);
                    NetRemote.log(64, LogLevel.Error, "SSDP(" + this.InstanceNumber + "): Packet did not contain valid LOCATION: " + location);
                    return false;
                }
            }
        }

        /* access modifiers changed from: package-private */
        public void callDeviceAvailableIfNeeded(DeviceRecord record) {
            if (!record.isReadyToLookupName() || !record.invalidated) {
                NetRemote.log(128, LogLevel.Info, "SSDP(" + this.InstanceNumber + "): Record ID: " + record.ID + ", with IP: " + record.IP + " not passed to upper layer");
                return;
            }
            final DeviceRecord finalRecord = record;
            SSDPScanner.this.Callbacks.callCallbacks(Long.valueOf(SSDPScanner.this.EventIndex), new EventHelper.CallCallbackCodeFragment() {
                public void run(Object callbackObject, Object tag) {
                    ((IScanDeviceAvailabilityListener) callbackObject).onScanDeviceAvailable(finalRecord);
                }
            });
            record.invalidated = false;
            NetRemote.log(128, LogLevel.Info, "SSDP(" + this.InstanceNumber + "): Record ID: " + record.ID + ", with IP: " + record.IP + " passed to upper layer");
        }

        /* access modifiers changed from: package-private */
        public void handleByeBye(Map<String, String> tokens) {
            final DeviceRecord record;
            String id = getIDFromUSN(tokens.get(USN_KEY));
            synchronized (SSDPScanner.this.AllScanDeviceRecords) {
                record = SSDPScanner.this.AllScanDeviceRecords.get(id);
                if (record != null) {
                    SSDPScanner.this.AllScanDeviceRecords.remove(record.ID);
                    SSDPScanner.this.ScanDeviceRecordsByIP.remove(record.IP);
                }
            }
            if (record != null) {
                SSDPScanner.this.Callbacks.callCallbacks(Long.valueOf(SSDPScanner.this.EventIndex), new EventHelper.CallCallbackCodeFragment() {
                    public void run(Object callbackObject, Object tag) {
                        ((IScanDeviceAvailabilityListener) callbackObject).onScanDeviceDisappeared(record);
                    }
                });
                NetRemote.log(64, LogLevel.Info, "SSDP Device disapperead with BYE BYE " + record.ID);
            }
        }

        private String getDefaultDDXMLLocation(String deviceLocation) {
            try {
                return new URI("http://" + new URI(deviceLocation).getHost() + ":8080/dd.xml").toString();
            } catch (URISyntaxException e) {
                ThrowableExtension.printStackTrace(e);
                return null;
            }
        }

        private Map<String, String> Tokenize(String[] lines, boolean sanitise) {
            String key;
            Map<String, String> result = new HashMap<>();
            for (int i = 0; i < lines.length; i++) {
                String tidy = lines[i].trim();
                lines[i] = tidy;
                if (tidy.length() > 0) {
                    int colonPos = tidy.indexOf(COLON_DIVIDER);
                    String value = "";
                    if (colonPos < 1) {
                        key = tidy;
                    } else {
                        key = tidy.substring(0, colonPos);
                        value = tidy.substring(colonPos + 1);
                    }
                    if (sanitise) {
                        key = key.trim();
                        value = value.trim();
                    }
                    if (!result.containsKey(key)) {
                        result.put(key, value);
                    }
                }
            }
            return result;
        }
    }

    /* access modifiers changed from: package-private */
    public String extractVendorID(String st) {
        if (TextUtils.isEmpty(st) || !st.startsWith(this.RequiredServiceTemplatePrefix) || !st.endsWith(this.RequiredServiceTemplateSuffix)) {
            return "";
        }
        return st.substring(this.RequiredServiceTemplatePrefix.length(), st.indexOf(this.RequiredServiceTemplateSuffix));
    }

    public void setVendorIDList(String[] vendorIDs) {
        this.VENDOR_IDS = vendorIDs;
        initSearchQueries();
    }

    public void clean() {
        clearAllDeviceRecords();
    }

    public boolean speakerIsHandledByScanner(String ipAddress) {
        return this.ScanDeviceRecordsByIP.get(ipAddress) != null;
    }
}
