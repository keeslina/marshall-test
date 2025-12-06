package com.frontier_silicon.components.common;

import com.frontier_silicon.NetRemoteLib.Node.BaseNavContextFormItem;
import com.frontier_silicon.NetRemoteLib.Node.BaseNavContextFormOption;
import com.frontier_silicon.NetRemoteLib.Node.BaseNavContextList;
import com.frontier_silicon.NetRemoteLib.Node.BaseNavContextStatus;
import com.frontier_silicon.NetRemoteLib.Node.BaseNavFormItem;
import com.frontier_silicon.NetRemoteLib.Node.BaseNavFormOption;
import com.frontier_silicon.NetRemoteLib.Node.BaseNavList;
import com.frontier_silicon.NetRemoteLib.Node.BaseNavState;
import com.frontier_silicon.NetRemoteLib.Node.BaseNavStatus;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavActionContext;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavActionNavigate;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavContextFormItem;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavContextFormOption;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavContextList;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavContextNavigate;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavContextStatus;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavFormItem;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavFormOption;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavSearchTerm;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavState;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavStatus;
import com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.IGetNodeCallback;
import com.frontier_silicon.NetRemoteLib.Radio.NodeErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.nodeCommunication.NavListCallback;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import java.util.ArrayList;
import java.util.List;

public class RadioNavigationUtil {
    public static final Long INVALID_INT32_KEY = 4294967295L;
    private static final long MAX_WAIT_NAV_ROOT_RESET_TIME_MS = 30000;
    private static final String START_ITEM_IDX = "-1";
    private static ContextFormListCallback mContextFormListCallback;
    /* access modifiers changed from: private */
    public static boolean mContextFormListComplete = false;
    /* access modifiers changed from: private */
    public static ArrayList<UnifiedFormListItem> mContextFormListItems = null;
    private static ContextListCallback mContextListCallback;
    /* access modifiers changed from: private */
    public static boolean mContextListComplete = false;
    /* access modifiers changed from: private */
    public static ArrayList<BaseNavContextList.ListItem> mContextListItems = null;
    private static ContextOptionListCallback mContextOptionListCallback;
    /* access modifiers changed from: private */
    public static ArrayList<UnifiedFormOptionsListItem> mContextOptionListItems = null;
    private static RadioNavigationUtil mInstance;
    private static NavFormListCallback mNavFormListCallback;
    /* access modifiers changed from: private */
    public static ArrayList<UnifiedFormListItem> mNavFormListItems = null;
    private static NavOptionListCallback mNavOptionListCallback;
    /* access modifiers changed from: private */
    public static ArrayList<UnifiedFormOptionsListItem> mNavOptionListItems = null;
    private NavListCallback mNavListCallback;

    public interface IEnableRadioRequestStatusListener {
        void onEnableFinished(NodeNavStatus nodeNavStatus);
    }

    private RadioNavigationUtil() {
    }

    public static RadioNavigationUtil getInstance() {
        if (mInstance == null) {
            mInstance = new RadioNavigationUtil();
        }
        return mInstance;
    }

    public static NodeNavStatus resetNavigationToRootIfNeeded(Radio radio) {
        NodeNavStatus statusNode = (NodeNavStatus) radio.getNodeSyncGetter(NodeNavStatus.class, true).get();
        if (statusNode != null && (statusNode.getValueEnum() == BaseNavStatus.Ord.READY || statusNode.getValueEnum() == BaseNavStatus.Ord.READY_ROOT)) {
            return statusNode;
        }
        if (statusNode == null || statusNode.getValueEnum() != BaseNavStatus.Ord.WAITING) {
            return resetNavigationToRoot(radio);
        }
        return waitForNavStatusReady(radio);
    }

    public static NodeNavStatus resetNavigationToRoot(Radio radio) {
        radio.setNode((NodeInfo) new NodeNavState(BaseNavState.Ord.OFF), true);
        radio.setNode((NodeInfo) new NodeNavState(BaseNavState.Ord.ON), true);
        return waitForNavStatusReady(radio);
    }

    public static NodeNavStatus waitForNavStatusReady(Radio radio) {
        int currentNumberOfTimeouts = 0;
        NodeNavStatus statusNode = (NodeNavStatus) radio.getNodeSyncGetter(NodeNavStatus.class, true).get();
        int count = 0;
        int waitTimeMs = FsComponentsConfig.MILLISECONDS_TO_WAIT_BEFORE_NAV_STATUS_CHECK;
        int maxWaitCount = (int) (MAX_WAIT_NAV_ROOT_RESET_TIME_MS / ((long) waitTimeMs));
        while (true) {
            if (((statusNode != null || currentNumberOfTimeouts >= 2) && (statusNode == null || statusNode.getValueEnum() != BaseNavStatus.Ord.WAITING)) || count >= maxWaitCount) {
                return statusNode;
            }
            if (statusNode == null) {
                currentNumberOfTimeouts++;
            }
            statusNode = (NodeNavStatus) radio.getNodeSyncGetter(NodeNavStatus.class, true).get();
            RadioNodeUtil.waitMs(waitTimeMs);
            count++;
        }
        return statusNode;
    }

    public static void enableNavigationAsync(final Radio radio, final IEnableRadioRequestStatusListener listener) {
        new Thread(new Runnable() {
            public void run() {
                listener.onEnableFinished(RadioNavigationUtil.enableNavigation(radio));
            }
        }).start();
    }

    public static NodeNavStatus enableNavigation(Radio radio) {
        NodeNavStatus statusNode = (NodeNavStatus) radio.getNodeSyncGetter(NodeNavStatus.class, true).get();
        if (statusNode != null && (statusNode.getValueEnum() == BaseNavStatus.Ord.READY || statusNode.getValueEnum() == BaseNavStatus.Ord.READY_ROOT)) {
            return statusNode;
        }
        if (statusNode != null && statusNode.getValueEnum() == BaseNavStatus.Ord.WAITING) {
            return waitForNavStatusReady(radio);
        }
        radio.setNode((NodeInfo) new NodeNavState(BaseNavState.Ord.ON), true);
        return waitForNavStatusReady(radio);
    }

    public boolean navigateUp(Radio radio) {
        disposeNavListRequest();
        boolean result = radio.getNodeSyncSetter(new NodeNavActionNavigate(INVALID_INT32_KEY)).set();
        waitForNavStatusReady(radio);
        return result;
    }

    public boolean navigateNavItem(Radio radio, long keyId) {
        disposeNavListRequest();
        boolean result = radio.getNodeSyncSetter(new NodeNavActionNavigate(Long.valueOf(keyId))).set();
        waitForNavStatusReady(radio);
        return result;
    }

    private void disposeNavListRequest() {
        if (this.mNavListCallback != null) {
            this.mNavListCallback.dispose();
        }
    }

    public static synchronized ArrayList<UnifiedFormOptionsListItem> getNavOptionList(Radio radio) {
        ArrayList<UnifiedFormOptionsListItem> arrayList;
        synchronized (RadioNavigationUtil.class) {
            mNavOptionListItems = new ArrayList<>();
            if (radio != null) {
                mNavOptionListCallback = new NavOptionListCallback();
                radio.getListNode(NodeNavFormOption.class, "" + -1, -1, true, mNavOptionListCallback);
            }
            mNavOptionListCallback = null;
            arrayList = mNavOptionListItems;
        }
        return arrayList;
    }

    private static class NavOptionListCallback implements IGetNodeCallback {
        private boolean mIsDisposed = false;
        private Object mLock = new Object();

        public void getNodeResult(NodeInfo node) {
            synchronized (this.mLock) {
                if (!this.mIsDisposed) {
                    if (RadioNavigationUtil.mNavOptionListItems == null) {
                        ArrayList unused = RadioNavigationUtil.mNavOptionListItems = new ArrayList();
                    }
                    if (node != null) {
                        for (BaseNavFormOption.ListItem item : ((NodeNavFormOption) node).getEntries()) {
                            RadioNavigationUtil.mNavOptionListItems.add(new UnifiedFormOptionsListItem(item));
                            FsLogger.log(">> NavForm: " + item.getName() + " key " + item.getKey(), LogLevel.Warning);
                        }
                    }
                }
            }
        }

        public void getNodeError(Class nodeType, NodeErrorResponse error) {
            FsLogger.log("NavListCallback: getNodeError " + error, LogLevel.Error);
            ErrorResponse.FSStatusCode code = error.getFSStatus();
            if (code != ErrorResponse.FSStatusCode.FS_LIST_END) {
                if (!this.mIsDisposed) {
                    ArrayList unused = RadioNavigationUtil.mNavOptionListItems = null;
                } else {
                    return;
                }
            }
            if (code == ErrorResponse.FSStatusCode.FS_NODE_BLOCKED) {
            }
        }

        public void dispose() {
            synchronized (this.mLock) {
                this.mIsDisposed = true;
            }
        }
    }

    public static synchronized ArrayList<UnifiedFormListItem> getNavFormList(Radio radio) {
        ArrayList<UnifiedFormListItem> arrayList;
        synchronized (RadioNavigationUtil.class) {
            mNavFormListItems = new ArrayList<>();
            if (radio != null) {
                mNavFormListCallback = new NavFormListCallback();
                radio.getListNode(NodeNavFormItem.class, "" + -1, -1, true, mNavFormListCallback);
            }
            arrayList = mNavFormListItems;
        }
        return arrayList;
    }

    private static class NavFormListCallback implements IGetNodeCallback {
        private boolean mIsDisposed = false;
        private Object mLock = new Object();

        public void getNodeResult(NodeInfo node) {
            synchronized (this.mLock) {
                if (!this.mIsDisposed) {
                    if (RadioNavigationUtil.mNavFormListItems == null) {
                        ArrayList unused = RadioNavigationUtil.mNavFormListItems = new ArrayList();
                    }
                    if (node != null) {
                        for (BaseNavFormItem.ListItem item : ((NodeNavFormItem) node).getEntries()) {
                            RadioNavigationUtil.mNavFormListItems.add(new UnifiedFormListItem(item));
                            FsLogger.log(">> NavForm: " + item.getLabel() + " key " + item.getKey(), LogLevel.Warning);
                        }
                    }
                }
            }
        }

        public void getNodeError(Class nodeType, NodeErrorResponse error) {
            FsLogger.log("NavListCallback: getNodeError " + error, LogLevel.Error);
            if (error.getFSStatus() != ErrorResponse.FSStatusCode.FS_LIST_END && !this.mIsDisposed) {
                ArrayList unused = RadioNavigationUtil.mNavFormListItems = null;
            }
        }

        public void dispose() {
            synchronized (this.mLock) {
                this.mIsDisposed = true;
            }
        }
    }

    public synchronized List<BaseNavList.ListItem> getNavList(Radio radio, String startKey, boolean firstPageOnly) {
        List<BaseNavList.ListItem> navListItems;
        navListItems = new ArrayList<>();
        if (radio != null) {
            this.mNavListCallback = new NavListCallback(radio, startKey, firstPageOnly);
            navListItems = this.mNavListCallback.getNavList();
            this.mNavListCallback.dispose();
        }
        this.mNavListCallback = null;
        return navListItems;
    }

    public static void searchNavItem(Radio radio, String searchString, long keyId) {
        if (radio == null) {
            FsLogger.log("Radio was null in searchNavItem");
            return;
        }
        radio.setNodes(new NodeInfo[]{new NodeNavSearchTerm(searchString), new NodeNavActionNavigate(Long.valueOf(keyId))}, true);
        waitForNavStatusReady(radio);
    }

    /* access modifiers changed from: private */
    public static void waitForContextStatusReady(Radio radio) {
        NodeNavContextStatus statusNode = (NodeNavContextStatus) radio.getNodeSyncGetter(NodeNavContextStatus.class, true).get();
        int count = 0;
        int waitTimeMs = FsComponentsConfig.MILLISECONDS_TO_WAIT_BEFORE_NAV_STATUS_CHECK;
        int maxWaitCount = (int) (MAX_WAIT_NAV_ROOT_RESET_TIME_MS / ((long) waitTimeMs));
        while (statusNode != null && statusNode.getValueEnum() == BaseNavContextStatus.Ord.WAITING && count < maxWaitCount) {
            statusNode = (NodeNavContextStatus) radio.getNodeSyncGetter(NodeNavContextStatus.class, true).get();
            RadioNodeUtil.waitMs(waitTimeMs);
            count++;
        }
    }

    public boolean navigateContextUp(Radio radio) {
        disposeNavListRequest();
        boolean result = radio.getNodeSyncSetter(new NodeNavContextNavigate(INVALID_INT32_KEY)).set();
        waitForContextStatusReady(radio);
        return result;
    }

    public boolean navigateContextItem(Radio radio, long keyId) {
        disposeNavListRequest();
        boolean result = radio.getNodeSyncSetter(new NodeNavContextNavigate(Long.valueOf(keyId))).set();
        waitForContextStatusReady(radio);
        return result;
    }

    public boolean activateContextItem(Radio radio, long keyId) {
        disposeNavListRequest();
        boolean result = radio.getNodeSyncSetter(new NodeNavActionContext(Long.valueOf(keyId))).set();
        waitForContextStatusReady(radio);
        return result;
    }

    public static synchronized ArrayList<UnifiedFormListItem> getContextFormList(Radio radio) {
        ArrayList<UnifiedFormListItem> arrayList;
        synchronized (RadioNavigationUtil.class) {
            mContextFormListItems = new ArrayList<>();
            if (radio != null) {
                mContextFormListCallback = new ContextFormListCallback();
                radio.getListNode(NodeNavContextFormItem.class, "" + -1, -1, true, mContextFormListCallback);
            }
            mContextFormListCallback = null;
            arrayList = mContextFormListItems;
        }
        return arrayList;
    }

    private static class ContextFormListCallback implements IGetNodeCallback {
        private boolean mIsDisposed = false;
        private Object mLock = new Object();

        public void getNodeResult(NodeInfo node) {
            synchronized (this.mLock) {
                if (!this.mIsDisposed) {
                    if (RadioNavigationUtil.mContextFormListItems == null) {
                        ArrayList unused = RadioNavigationUtil.mContextFormListItems = new ArrayList();
                    }
                    if (node != null) {
                        for (BaseNavContextFormItem.ListItem item : ((NodeNavContextFormItem) node).getEntries()) {
                            RadioNavigationUtil.mContextFormListItems.add(new UnifiedFormListItem(item));
                            FsLogger.log(">> NavForm: " + item.getLabel() + " key " + item.getKey(), LogLevel.Warning);
                        }
                    }
                }
            }
        }

        public void getNodeError(Class nodeType, NodeErrorResponse error) {
            FsLogger.log("NavListCallback: getNodeError " + error, LogLevel.Error);
            ErrorResponse.FSStatusCode code = error.getFSStatus();
            if (code != ErrorResponse.FSStatusCode.FS_LIST_END) {
                if (!this.mIsDisposed) {
                    ArrayList unused = RadioNavigationUtil.mContextFormListItems = null;
                } else {
                    return;
                }
            }
            if (code == ErrorResponse.FSStatusCode.FS_NODE_BLOCKED) {
                boolean unused2 = RadioNavigationUtil.mContextFormListComplete = false;
            }
        }

        public void dispose() {
            synchronized (this.mLock) {
                this.mIsDisposed = true;
            }
        }
    }

    public static synchronized ArrayList<BaseNavContextList.ListItem> getContextList(Radio radio, String startKey, boolean firstPageOnly) {
        ArrayList<BaseNavContextList.ListItem> arrayList;
        synchronized (RadioNavigationUtil.class) {
            mContextListItems = new ArrayList<>();
            mContextListComplete = false;
            if (radio != null) {
                mContextListCallback = new ContextListCallback(radio, firstPageOnly);
                radio.getListNode(NodeNavContextList.class, startKey, FsComponentsConfig.MAX_NAV_LIST_ITEMS, true, mContextListCallback);
            }
            arrayList = mContextListItems;
        }
        return arrayList;
    }

    private static class ContextListCallback implements IGetNodeCallback {
        private static final int MAX_NAV_STACK_DEPTH = 20;
        private int mCurrentStackDepth = 0;
        private boolean mFirstPageOnly = false;
        private boolean mIsDisposed = false;
        private Object mLock = new Object();
        private Radio mRadio;

        public ContextListCallback(Radio radio, boolean firstPageOnly) {
            this.mRadio = radio;
            this.mFirstPageOnly = firstPageOnly;
        }

        /* JADX WARNING: Code restructure failed: missing block: B:35:?, code lost:
            return;
         */
        /* Code decompiled incorrectly, please refer to instructions dump. */
        public void getNodeResult(com.frontier_silicon.NetRemoteLib.Node.NodeInfo r7) {
            /*
                r6 = this;
                r2 = 1
                java.lang.Object r3 = r6.mLock
                monitor-enter(r3)
                boolean r4 = r6.mIsDisposed     // Catch:{ all -> 0x0050 }
                if (r4 == 0) goto L_0x000a
                monitor-exit(r3)     // Catch:{ all -> 0x0050 }
            L_0x0009:
                return
            L_0x000a:
                java.util.ArrayList r4 = com.frontier_silicon.components.common.RadioNavigationUtil.mContextListItems     // Catch:{ all -> 0x0050 }
                if (r4 != 0) goto L_0x0018
                java.util.ArrayList r4 = new java.util.ArrayList     // Catch:{ all -> 0x0050 }
                r4.<init>()     // Catch:{ all -> 0x0050 }
                java.util.ArrayList unused = com.frontier_silicon.components.common.RadioNavigationUtil.mContextListItems = r4     // Catch:{ all -> 0x0050 }
            L_0x0018:
                r0 = r7
                com.frontier_silicon.NetRemoteLib.Node.NodeNavContextList r0 = (com.frontier_silicon.NetRemoteLib.Node.NodeNavContextList) r0     // Catch:{ all -> 0x0050 }
                r1 = r0
                r6.addItemsFromNodeList(r7)     // Catch:{ all -> 0x0050 }
                int r4 = r6.mCurrentStackDepth     // Catch:{ all -> 0x0050 }
                int r4 = r4 + 1
                r6.mCurrentStackDepth = r4     // Catch:{ all -> 0x0050 }
                if (r1 == 0) goto L_0x003d
                boolean r4 = r1.IsEndOfList()     // Catch:{ all -> 0x0050 }
                if (r4 != 0) goto L_0x003d
                int r4 = r1.Size()     // Catch:{ all -> 0x0050 }
                if (r4 == 0) goto L_0x003d
                int r4 = r6.mCurrentStackDepth     // Catch:{ all -> 0x0050 }
                r5 = 20
                if (r4 >= r5) goto L_0x003d
                boolean r4 = r6.mFirstPageOnly     // Catch:{ all -> 0x0050 }
                if (r4 == 0) goto L_0x0055
            L_0x003d:
                if (r1 == 0) goto L_0x004b
                boolean r4 = r1.IsEndOfList()     // Catch:{ all -> 0x0050 }
                if (r4 != 0) goto L_0x004b
                int r4 = r1.Size()     // Catch:{ all -> 0x0050 }
                if (r4 != 0) goto L_0x0053
            L_0x004b:
                boolean unused = com.frontier_silicon.components.common.RadioNavigationUtil.mContextListComplete = r2     // Catch:{ all -> 0x0050 }
            L_0x004e:
                monitor-exit(r3)     // Catch:{ all -> 0x0050 }
                goto L_0x0009
            L_0x0050:
                r2 = move-exception
                monitor-exit(r3)     // Catch:{ all -> 0x0050 }
                throw r2
            L_0x0053:
                r2 = 0
                goto L_0x004b
            L_0x0055:
                java.lang.String r2 = "== NAV GET NEXT SET =="
                com.frontier_silicon.loggerlib.LogLevel r4 = com.frontier_silicon.loggerlib.LogLevel.Error     // Catch:{ all -> 0x0050 }
                com.frontier_silicon.loggerlib.FsLogger.log(r2, r4)     // Catch:{ all -> 0x0050 }
                com.frontier_silicon.NetRemoteLib.Radio.Radio r2 = r6.mRadio     // Catch:{ all -> 0x0050 }
                com.frontier_silicon.components.common.RadioNavigationUtil.waitForContextStatusReady(r2)     // Catch:{ all -> 0x0050 }
                com.frontier_silicon.NetRemoteLib.Radio.Radio r2 = r6.mRadio     // Catch:{ all -> 0x0050 }
                int r4 = com.frontier_silicon.components.common.FsComponentsConfig.MAX_NAV_LIST_ITEMS     // Catch:{ all -> 0x0050 }
                r5 = 1
                r2.getListNodeNext(r1, r4, r5, r6)     // Catch:{ all -> 0x0050 }
                goto L_0x004e
            */
            throw new UnsupportedOperationException("Method not decompiled: com.frontier_silicon.components.common.RadioNavigationUtil.ContextListCallback.getNodeResult(com.frontier_silicon.NetRemoteLib.Node.NodeInfo):void");
        }

        private void addItemsFromNodeList(NodeInfo node) {
            if (node != null) {
                for (BaseNavContextList.ListItem item : ((NodeNavContextList) node).getEntries()) {
                    RadioNavigationUtil.mContextListItems.add(item);
                    FsLogger.log(">> NAV: " + item.getName() + " key " + item.getKey(), LogLevel.Warning);
                }
            }
        }

        public void getNodeError(Class nodeType, NodeErrorResponse error) {
            FsLogger.log("NavListCallback: getNodeError " + error, LogLevel.Error);
            ErrorResponse.FSStatusCode code = error.getFSStatus();
            if (code != ErrorResponse.FSStatusCode.FS_LIST_END) {
                if (!this.mIsDisposed) {
                    ArrayList unused = RadioNavigationUtil.mContextListItems = null;
                } else {
                    return;
                }
            }
            boolean unused2 = RadioNavigationUtil.mContextListComplete = true;
            if (code == ErrorResponse.FSStatusCode.FS_NODE_BLOCKED) {
                boolean unused3 = RadioNavigationUtil.mContextListComplete = false;
            }
        }

        public void dispose() {
            synchronized (this.mLock) {
                this.mRadio = null;
                this.mIsDisposed = true;
            }
        }
    }

    public static boolean isContextListComplete() {
        return mContextListComplete;
    }

    public static synchronized ArrayList<UnifiedFormOptionsListItem> getContextOptionList(Radio radio) {
        ArrayList<UnifiedFormOptionsListItem> arrayList;
        synchronized (RadioNavigationUtil.class) {
            mContextOptionListItems = new ArrayList<>();
            if (radio != null) {
                mContextOptionListCallback = new ContextOptionListCallback();
                radio.getListNode(NodeNavContextFormOption.class, "" + -1, -1, true, mContextOptionListCallback);
            }
            mContextOptionListCallback = null;
            arrayList = mContextOptionListItems;
        }
        return arrayList;
    }

    private static class ContextOptionListCallback implements IGetNodeCallback {
        private boolean mIsDisposed = false;
        private Object mLock = new Object();

        public void getNodeResult(NodeInfo node) {
            synchronized (this.mLock) {
                if (!this.mIsDisposed) {
                    if (RadioNavigationUtil.mContextOptionListItems == null) {
                        ArrayList unused = RadioNavigationUtil.mContextOptionListItems = new ArrayList();
                    }
                    if (node != null) {
                        for (BaseNavContextFormOption.ListItem item : ((NodeNavContextFormOption) node).getEntries()) {
                            RadioNavigationUtil.mContextOptionListItems.add(new UnifiedFormOptionsListItem(item));
                            FsLogger.log(">> NavForm: " + item.getName() + " key " + item.getKey(), LogLevel.Warning);
                        }
                    }
                }
            }
        }

        public void getNodeError(Class nodeType, NodeErrorResponse error) {
            FsLogger.log("NavListCallback: getNodeError " + error, LogLevel.Error);
            ErrorResponse.FSStatusCode code = error.getFSStatus();
            if (code != ErrorResponse.FSStatusCode.FS_LIST_END) {
                if (!this.mIsDisposed) {
                    ArrayList unused = RadioNavigationUtil.mContextOptionListItems = null;
                } else {
                    return;
                }
            }
            if (code == ErrorResponse.FSStatusCode.FS_NODE_BLOCKED) {
            }
        }

        public void dispose() {
            synchronized (this.mLock) {
                this.mIsDisposed = true;
            }
        }
    }
}
