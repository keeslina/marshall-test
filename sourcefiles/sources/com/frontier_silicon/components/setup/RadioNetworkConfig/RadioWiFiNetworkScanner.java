package com.frontier_silicon.components.setup.RadioNetworkConfig;

import android.os.AsyncTask;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysNetWlanScan;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysNetWlanScanList;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeListItem;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetWlanRegion;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetWlanScan;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetWlanScanList;
import com.frontier_silicon.NetRemoteLib.Radio.INodeNotificationCallback;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.frontier_silicon.components.common.nodeCommunication.IListNodeListener;
import com.frontier_silicon.loggerlib.FsLogger;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.util.ArrayList;
import java.util.List;

public class RadioWiFiNetworkScanner {
    public static final int MAX_SECONDS_TO_SCAN = 30;
    public static final int MAX_SECONDS_TO_SCAN_AND_RETRIEVE = 34;
    List<BaseSysNetWlanScanList.ListItem> mAvailableNetworks = new ArrayList();
    private int mScanRetriesCount = 0;
    /* access modifiers changed from: private */
    public boolean mScanWiFiIdle = false;

    public synchronized List<BaseSysNetWlanScanList.ListItem> scanAvailableWiFiNetworks(Radio radio, long regionId, AsyncTask asyncTask) {
        List<BaseSysNetWlanScanList.ListItem> list;
        if (radio != null) {
            this.mScanWiFiIdle = false;
            this.mScanRetriesCount = 0;
            radio.addNotificationListener(new INodeNotificationCallback() {
                public void onNodeUpdated(NodeInfo node) {
                    if (node instanceof NodeSysNetWlanScan) {
                        NodeSysNetWlanScan scanNode = (NodeSysNetWlanScan) node;
                        FsLogger.log("NodeSysNetWlanScan notif callback: " + scanNode.getName() + " value= " + scanNode.toString());
                        boolean unused = RadioWiFiNetworkScanner.this.mScanWiFiIdle = true;
                    }
                }
            });
            radio.setNode((NodeInfo) new NodeSysNetWlanRegion(Long.valueOf(regionId)), true);
            RadioNodeUtil.waitDefaultMs();
            if (asyncTask.isCancelled()) {
                list = this.mAvailableNetworks;
            } else {
                radio.setNode((NodeInfo) new NodeSysNetWlanScan(BaseSysNetWlanScan.Ord.SCAN), true);
                while (!this.mScanWiFiIdle) {
                    try {
                        Thread.sleep(1000);
                        this.mScanRetriesCount++;
                        if (asyncTask.isCancelled()) {
                            list = this.mAvailableNetworks;
                            break;
                        } else if (this.mScanRetriesCount > 30) {
                            break;
                        }
                    } catch (InterruptedException e) {
                        ThrowableExtension.printStackTrace(e);
                    }
                }
                RadioNodeUtil.getListNodeItems(radio, NodeSysNetWlanScanList.class, true, new IListNodeListener<NodeListItem>() {
                    public void onListNodeResult(List resultList, boolean isListComplete) {
                        if (resultList != null) {
                            RadioWiFiNetworkScanner.this.mAvailableNetworks = resultList;
                        }
                    }
                });
            }
        }
        list = this.mAvailableNetworks;
        return list;
    }
}
