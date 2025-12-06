package com.frontier_silicon.NetRemoteLib.Discovery.scanner;

import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.loggerlib.LogLevel;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import javax.jmdns.impl.constants.DNSConstants;
import org.apache.commons.io.IOUtils;

class SSDPSearcher implements Runnable {
    private static final int HEARTBEAT_FREQUENCY_SECONDS = 120;
    private static final int MX_INTERVAL_SECONDS = 5;
    private static final int SEARCH_PACKET_INTERVAL = 6;
    private static final String SSDP_ALL_MSEARCH_QUERY = "ssdp:all";
    private static final String UPNP_ROOT_SSDP_MSEARCH_QUERY = "upnp:rootdevice";
    private static final long WAIT_BETWEEN_VENDORID_MSEARCH_MS = 500;
    private boolean HasBeenAborted = false;
    private Thread WorkerThread = null;
    private final Object mLock = new Object();
    private String[] mSearchQueries = null;
    private SSDPScanner mSsdpScanner = null;
    private boolean mUseUpnpRootForSearch;

    /* access modifiers changed from: package-private */
    public void Abort() {
        synchronized (this.mLock) {
            this.HasBeenAborted = true;
            if (this.WorkerThread != null) {
                this.WorkerThread.interrupt();
            }
            this.mSsdpScanner = null;
        }
    }

    SSDPSearcher(SSDPScanner ssdpScanner, String[] searchQueries, boolean useUpnpRootForSearch) {
        this.mSsdpScanner = ssdpScanner;
        this.mSearchQueries = searchQueries;
        this.mUseUpnpRootForSearch = useUpnpRootForSearch;
        synchronized (this.mLock) {
            this.WorkerThread = new Thread(this, "SSDP Searcher");
            this.WorkerThread.start();
        }
    }

    public void run() {
        NetRemote.log(64, LogLevel.Info, "Start SSDP Searcher Thread");
        sendInitialSearchPackets();
        heartbeatSearchPackets();
        NetRemote.log(64, LogLevel.Info, "close SSDP Searcher Thread");
        synchronized (this.mLock) {
            this.WorkerThread = null;
        }
    }

    private void sendInitialSearchPackets() {
        sendMSEARCHBurst();
    }

    private void heartbeatSearchPackets() {
        while (!this.HasBeenAborted) {
            try {
                Thread.sleep(120000);
            } catch (InterruptedException e) {
            }
            if (!this.HasBeenAborted) {
                NetRemote.log(LogLevel.Info, "SSDP: Heartbeat search");
                sendMSEARCHBurst();
                try {
                    Thread.sleep(DNSConstants.CLOSE_TIMEOUT);
                } catch (InterruptedException e2) {
                }
                if (this.HasBeenAborted) {
                    return;
                }
            } else {
                return;
            }
        }
    }

    /* access modifiers changed from: package-private */
    public void sendMSEARCHBurst() {
        IssueSearch(SSDP_ALL_MSEARCH_QUERY);
        waitForResponses();
        if (!this.HasBeenAborted && this.mUseUpnpRootForSearch) {
            IssueSearch(UPNP_ROOT_SSDP_MSEARCH_QUERY);
            waitForResponses();
            if (this.HasBeenAborted) {
            }
        }
    }

    private void waitForResponses() {
        try {
            Thread.sleep(DNSConstants.SERVICE_INFO_TIMEOUT);
        } catch (InterruptedException e) {
        }
    }

    /* access modifiers changed from: package-private */
    public void IssueSearchForAllVendorIds() {
        String[] strArr = this.mSearchQueries;
        int length = strArr.length;
        int i = 0;
        while (i < length) {
            IssueSearch(strArr[i]);
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
            }
            if (!this.HasBeenAborted) {
                i++;
            } else {
                return;
            }
        }
    }

    /* access modifiers changed from: package-private */
    public void IssueSearch(String query) {
        String msg = ((((("" + "M-SEARCH * HTTP/1.1\r\n") + "ST: " + query + IOUtils.LINE_SEPARATOR_WINDOWS) + "MX: 5\r\n") + "MAN: \"ssdp:discover\"\r\n") + "HOST: 239.255.255.250:1900\r\n") + IOUtils.LINE_SEPARATOR_WINDOWS;
        synchronized (this.mLock) {
            if (this.mSsdpScanner != null) {
                synchronized (this.mSsdpScanner.AllSockets) {
                    for (DatagramSocket socket : this.mSsdpScanner.AllSockets.keySet()) {
                        InetAddress addr = this.mSsdpScanner.AllSockets.get(socket);
                        if (addr.toString().contains("239.255.255.250")) {
                            try {
                                socket.send(new DatagramPacket(msg.getBytes(), msg.length(), InetAddress.getByName("239.255.255.250"), 1900));
                                NetRemote.log(128, LogLevel.Info, "SSDP: Issued search packet on interface address " + addr.toString() + " with query " + query + ".");
                                NetRemote.log(128, LogLevel.Info, "SSDP Issued MSEARCH:\n" + msg);
                            } catch (Exception e) {
                                NetRemote.log(64, LogLevel.Error, "SSDP: Failed to TX search packet on interface address " + addr.toString() + ". " + e.getMessage());
                            }
                        }
                    }
                }
            }
        }
    }
}
