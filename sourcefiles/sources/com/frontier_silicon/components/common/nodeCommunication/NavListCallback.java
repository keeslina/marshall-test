package com.frontier_silicon.components.common.nodeCommunication;

import com.frontier_silicon.NetRemoteLib.Node.BaseNavList;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavList;
import com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.IGetNodeCallback;
import com.frontier_silicon.NetRemoteLib.Radio.NodeErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.FsComponentsConfig;
import com.frontier_silicon.components.common.RadioNavigationUtil;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import java.util.ArrayList;
import java.util.List;

public class NavListCallback implements IGetNodeCallback {
    private static final int MAX_NAV_STACK_DEPTH = 20;
    private int mCurrentStackDepth = 0;
    private boolean mFirstPageOnly = false;
    private boolean mIsDisposed = false;
    private Object mLock = new Object();
    private NodeNavList mNavLastListNode;
    private boolean mNavListComplete = false;
    private List<BaseNavList.ListItem> mNavListItems = new ArrayList();
    private Radio mRadio;
    private String mStartKey;

    public NavListCallback(Radio radio, String startKey, boolean firstPageOnly) {
        this.mRadio = radio;
        this.mStartKey = startKey;
        this.mFirstPageOnly = firstPageOnly;
    }

    public List<BaseNavList.ListItem> getNavList() {
        Radio radio;
        this.mRadio.getListNode(NodeNavList.class, this.mStartKey, FsComponentsConfig.MAX_NAV_LIST_ITEMS, true, this);
        while (!this.mFirstPageOnly && !this.mNavListComplete) {
            synchronized (this.mLock) {
                radio = this.mRadio;
            }
            if (radio == null) {
                return this.mNavListItems;
            }
            RadioNavigationUtil.waitForNavStatusReady(radio);
            radio.getListNodeNext(this.mNavLastListNode, FsComponentsConfig.MAX_NAV_LIST_ITEMS, true, this);
        }
        return this.mNavListItems;
    }

    /* JADX WARNING: Code restructure failed: missing block: B:31:?, code lost:
        return;
     */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public void getNodeResult(com.frontier_silicon.NetRemoteLib.Node.NodeInfo r4) {
        /*
            r3 = this;
            java.lang.Object r1 = r3.mLock
            monitor-enter(r1)
            boolean r0 = r3.mIsDisposed     // Catch:{ all -> 0x004f }
            if (r0 == 0) goto L_0x0009
            monitor-exit(r1)     // Catch:{ all -> 0x004f }
        L_0x0008:
            return
        L_0x0009:
            com.frontier_silicon.NetRemoteLib.Node.NodeNavList r4 = (com.frontier_silicon.NetRemoteLib.Node.NodeNavList) r4     // Catch:{ all -> 0x004f }
            r3.mNavLastListNode = r4     // Catch:{ all -> 0x004f }
            com.frontier_silicon.NetRemoteLib.Node.NodeNavList r0 = r3.mNavLastListNode     // Catch:{ all -> 0x004f }
            r3.addItemsFromNodeList(r0)     // Catch:{ all -> 0x004f }
            int r0 = r3.mCurrentStackDepth     // Catch:{ all -> 0x004f }
            int r0 = r0 + 1
            r3.mCurrentStackDepth = r0     // Catch:{ all -> 0x004f }
            com.frontier_silicon.NetRemoteLib.Node.NodeNavList r0 = r3.mNavLastListNode     // Catch:{ all -> 0x004f }
            if (r0 == 0) goto L_0x0036
            com.frontier_silicon.NetRemoteLib.Node.NodeNavList r0 = r3.mNavLastListNode     // Catch:{ all -> 0x004f }
            boolean r0 = r0.IsEndOfList()     // Catch:{ all -> 0x004f }
            if (r0 != 0) goto L_0x0036
            com.frontier_silicon.NetRemoteLib.Node.NodeNavList r0 = r3.mNavLastListNode     // Catch:{ all -> 0x004f }
            int r0 = r0.Size()     // Catch:{ all -> 0x004f }
            if (r0 == 0) goto L_0x0036
            int r0 = r3.mCurrentStackDepth     // Catch:{ all -> 0x004f }
            r2 = 20
            if (r0 >= r2) goto L_0x0036
            boolean r0 = r3.mFirstPageOnly     // Catch:{ all -> 0x004f }
            if (r0 == 0) goto L_0x004d
        L_0x0036:
            com.frontier_silicon.NetRemoteLib.Node.NodeNavList r0 = r3.mNavLastListNode     // Catch:{ all -> 0x004f }
            if (r0 == 0) goto L_0x004a
            com.frontier_silicon.NetRemoteLib.Node.NodeNavList r0 = r3.mNavLastListNode     // Catch:{ all -> 0x004f }
            boolean r0 = r0.IsEndOfList()     // Catch:{ all -> 0x004f }
            if (r0 != 0) goto L_0x004a
            com.frontier_silicon.NetRemoteLib.Node.NodeNavList r0 = r3.mNavLastListNode     // Catch:{ all -> 0x004f }
            int r0 = r0.Size()     // Catch:{ all -> 0x004f }
            if (r0 != 0) goto L_0x0052
        L_0x004a:
            r0 = 1
        L_0x004b:
            r3.mNavListComplete = r0     // Catch:{ all -> 0x004f }
        L_0x004d:
            monitor-exit(r1)     // Catch:{ all -> 0x004f }
            goto L_0x0008
        L_0x004f:
            r0 = move-exception
            monitor-exit(r1)     // Catch:{ all -> 0x004f }
            throw r0
        L_0x0052:
            r0 = 0
            goto L_0x004b
        */
        throw new UnsupportedOperationException("Method not decompiled: com.frontier_silicon.components.common.nodeCommunication.NavListCallback.getNodeResult(com.frontier_silicon.NetRemoteLib.Node.NodeInfo):void");
    }

    private void addItemsFromNodeList(NodeNavList nodeNavList) {
        if (nodeNavList != null) {
            for (BaseNavList.ListItem item : nodeNavList.getEntries()) {
                this.mNavListItems.add(item);
                FsLogger.log(">> NAV: " + item.getName() + " key " + item.getKey(), LogLevel.Warning);
            }
        }
    }

    public void getNodeError(Class nodeType, NodeErrorResponse error) {
        FsLogger.log("NavListCallback: getNodeError " + error, LogLevel.Error);
        if (error.getFSStatus() != ErrorResponse.FSStatusCode.FS_LIST_END) {
            if (!this.mIsDisposed) {
                this.mNavListItems = null;
            } else {
                return;
            }
        }
        this.mNavListComplete = true;
    }

    public void dispose() {
        synchronized (this.mLock) {
            this.mRadio = null;
            this.mIsDisposed = true;
        }
    }
}
