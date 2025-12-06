package com.frontier_silicon.NetRemoteLib.Radio;

import android.os.Looper;
import com.frontier_silicon.NetRemoteLib.Discovery.DeviceRecord;
import com.frontier_silicon.NetRemoteLib.IRadioNotificationState;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysCapsValidModes;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysFactoryReset;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysPower;
import com.frontier_silicon.NetRemoteLib.Node.NodeC;
import com.frontier_silicon.NetRemoteLib.Node.NodeDefs;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeInteger;
import com.frontier_silicon.NetRemoteLib.Node.NodeList;
import com.frontier_silicon.NetRemoteLib.Node.NodeListItem;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysFactoryReset;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysMode;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysPower;
import com.frontier_silicon.NetRemoteLib.Node.NodeU;
import com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.NodeResponse;
import com.frontier_silicon.NetRemoteLib.Radio.TransportErrorDetail;
import com.frontier_silicon.NetRemoteLib.Radio.nodeCommunication.NodeSyncGetter;
import com.frontier_silicon.NetRemoteLib.Radio.nodeCommunication.NodeSyncSetter;
import com.frontier_silicon.NetRemoteLib.Radio.nodeCommunication.NodesSyncGetter;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.loggerlib.LogLevel;
import java.lang.reflect.InvocationTargetException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.CopyOnWriteArrayList;

public abstract class Radio implements Comparable {
    boolean HaveWorkingConnection = false;
    private final String MODE_DMR = "DMR";
    protected boolean mAllowRequestsForInvalidPIN = false;
    private List<IConnectionCallback> mConnectionListeners = new CopyOnWriteArrayList();
    protected DeviceRecord mDeviceRecord;
    /* access modifiers changed from: private */
    public NodeSysCapsValidModes.Mode mGetModeResult = null;
    protected boolean mInvalidPIN = false;
    private boolean mIsAvailable = false;
    private boolean mIsCheckingAvailability = false;
    NodeCacher mNodeCacher = new NodeCacher();
    /* access modifiers changed from: private */
    public List<INodeNotificationCallback> mNodeNotificationListeners = new CopyOnWriteArrayList();
    final List<Class> mNodesThatDoNotExist = new ArrayList();
    protected String mPIN = NetRemoteManager.RADIO_DEFAULT_PIN;
    boolean mSupportsMultipleGetSet = true;
    NodeSysCapsValidModes mValidModes = null;

    private interface IModesListRetrieverListener {
        void onValidModesListRetrieved(NodeSysCapsValidModes nodeSysCapsValidModes);
    }

    public interface IRadioModeAsListItemCallback {
        void getCurrentModeAsListItem(BaseSysCapsValidModes.ListItem listItem);
    }

    public interface IRadioModeCallback {
        void getCurrentMode(NodeSysCapsValidModes.Mode mode);
    }

    public abstract boolean addNotificationStateListener(IRadioNotificationState iRadioNotificationState);

    public abstract void applyDataFromDeviceRecord(DeviceRecord deviceRecord);

    /* access modifiers changed from: protected */
    public abstract void connectInternal(boolean z, IConnectionCallback iConnectionCallback);

    /* access modifiers changed from: protected */
    public abstract void disconnectInternal();

    public abstract String getDDXMLLocation();

    public abstract String getDetailDescription();

    public abstract String getFirmwareVersion();

    public abstract String getFriendlyName();

    public abstract URI getImageURL();

    public abstract String getIpAddress();

    public abstract boolean getIsMinuet();

    public abstract boolean getIsVenice();

    /* access modifiers changed from: protected */
    public abstract void getListNodeInternal(Class cls, boolean z, String str, int i, IGetNodeCallback iGetNodeCallback);

    public abstract String getModelName();

    public abstract String getModelNumber();

    public abstract String getMultiroomVersion();

    /* access modifiers changed from: protected */
    public abstract void getNodeInternal(Class cls, boolean z, IGetNodeCallback iGetNodeCallback);

    /* access modifiers changed from: protected */
    public abstract void getNodesMultipleInternal(Class[] clsArr, boolean z, IGetNodesCallback iGetNodesCallback);

    public abstract String getSN();

    public abstract String getSessionId();

    public abstract String getUDN();

    public abstract String getVendorID();

    public abstract boolean hasAVS();

    public abstract boolean hasGoogleCast();

    public abstract boolean isMultiroomCapable();

    public abstract boolean isSG();

    public abstract boolean isStereoCapable();

    public abstract void pause();

    public abstract boolean removeNotificationStateListener(IRadioNotificationState iRadioNotificationState);

    public abstract boolean requiresPIN();

    public abstract void resume();

    public abstract void setFriendlyName(String str);

    /* access modifiers changed from: protected */
    public abstract void setNodeInternal(NodeInfo nodeInfo, boolean z, ISetNodeCallback iSetNodeCallback);

    /* access modifiers changed from: protected */
    public abstract void setNodesMultipleInternal(NodeInfo[] nodeInfoArr, boolean z, ISetNodesCallback iSetNodesCallback);

    public void getNode(final Class nodeType, boolean synchronous, boolean forceUncached, final IGetNodeCallback callback) {
        NodeInfo cachedEntry;
        if (NodeList.class.isAssignableFrom(nodeType)) {
            NetRemote.log(2, LogLevel.Warning, "Attempting to read list node " + nodeType.toString() + " with getNode method. Use getListNode and fetch your items in batches of 1-20 items.");
        }
        if (!forceUncached && (cachedEntry = this.mNodeCacher.GetCacheEntry(nodeType)) != null && (!cachedEntry.IsNotifying() || isConnectionOk())) {
            NetRemote.log(2, "getNode(" + nodeType.toString() + ") called, and value returned from cache. Value = " + cachedEntry.toString());
            callback.getNodeResult(cachedEntry);
        } else if (!isNodeSupported(nodeType)) {
            NetRemote.log(2, "getNode(" + nodeType.toString() + ") called, but value returned FS_NODE_DOES_NOT_EXIST from cache");
            callback.getNodeError(nodeType, RadioHttpUtil.getNodeDoesNotExistError());
        } else {
            final boolean isOnMainThread = NetRemote.getMainThreadExecutor().isOnMainThread();
            getNodeInternal(nodeType, synchronous, new IGetNodeCallback() {
                public void getNodeResult(final NodeInfo node) {
                    if (node.IsCacheable() || node.IsNotifying()) {
                        NetRemote.log(2, "getNode(" + nodeType.toString() + ") called, value fetched successfully, and cache updated. Value = " + node.toString());
                        Radio.this.mNodeCacher.updateCacheEntry(node);
                    } else {
                        NetRemote.log(2, "getNode(" + nodeType.toString() + ") called, value fetched successfully (cache NOT updated). Value = " + node.toString());
                    }
                    NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                        public void run() {
                            callback.getNodeResult(node);
                        }
                    }, isOnMainThread);
                }

                public void getNodeError(final Class nodeType, final NodeErrorResponse error) {
                    if (error == null || error.getFSStatus() == null) {
                        NetRemote.log(2, LogLevel.Error, "getNode(" + nodeType.toString() + ") called but error occured.");
                        NetRemote.log(2, LogLevel.Error, "  error = " + error.toString());
                    }
                    Radio.this.processNodeErrorToSeeIfNodeDoesntExist(nodeType, error);
                    NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                        public void run() {
                            callback.getNodeError(nodeType, error);
                        }
                    }, isOnMainThread);
                    if (error.isUnderlyingConnectionFatallyErrored()) {
                        Radio.this.handleLostConnection(error);
                    }
                }
            });
        }
    }

    public void getNode(Class nodeType, boolean synchronous, IGetNodeCallback callback) {
        getNode(nodeType, synchronous, false, callback);
    }

    public void getNode(Class nodeType, IGetNodeCallback callback) {
        getNode(nodeType, false, false, callback);
    }

    public NodeSyncGetter getNodeSyncGetter(Class nodeType, boolean forceUncached) {
        return new NodeSyncGetter(this, nodeType, forceUncached);
    }

    public NodeSyncGetter getNodeSyncGetter(Class nodeClass) {
        return getNodeSyncGetter(nodeClass, false);
    }

    /* access modifiers changed from: private */
    public void getNodesSequential(Class[] nodeTypesToRequest, Map<Class, NodeResponse> nodeCachedResponses, boolean synchronous, IGetNodesCallback callback) {
        final Class[] clsArr = nodeTypesToRequest;
        final Map<Class, NodeResponse> map = nodeCachedResponses;
        final boolean z = synchronous;
        final IGetNodesCallback iGetNodesCallback = callback;
        new IGetNodeCallback() {
            private final boolean mForceCallbackOnMainThread = NetRemote.getMainThreadExecutor().isOnMainThread();
            Map<Class, NodeResponse> mNodeResults = new HashMap();
            private Queue<Class> mNodeTypes = new LinkedList();

            {
                Collections.addAll(this.mNodeTypes, clsArr);
                this.mNodeResults.putAll(map);
                getNextNode();
            }

            private void getNextNode() {
                Class nodeType = this.mNodeTypes.poll();
                if (nodeType != null) {
                    Radio.this.getNode(nodeType, z, this);
                } else {
                    NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                        public void run() {
                            iGetNodesCallback.onResult(AnonymousClass1GetNodesSequentialHelper.this.mNodeResults);
                        }
                    }, this.mForceCallbackOnMainThread);
                }
            }

            public void getNodeResult(NodeInfo node) {
                if (this.mNodeResults.containsKey(node.getClass())) {
                    NetRemote.log(LogLevel.Error, "getNodes() called with same node type specified more than once (which can't be returned in a map).");
                } else {
                    NodeResponse nodeResponse = new NodeResponse();
                    nodeResponse.mType = NodeResponse.NodeResponseType.NODE;
                    nodeResponse.mNodeInfo = node;
                    this.mNodeResults.put(node.getClass(), nodeResponse);
                }
                getNextNode();
            }

            public void getNodeError(Class nodeType, NodeErrorResponse error) {
                NetRemote.log(LogLevel.Error, "getNodes() " + nodeType + " " + error);
                NodeResponse nodeResponse = new NodeResponse();
                nodeResponse.mType = NodeResponse.NodeResponseType.ERROR;
                nodeResponse.mError = error;
                this.mNodeResults.put(nodeType, nodeResponse);
                getNextNode();
            }
        };
    }

    public NodesSyncGetter getNodesSyncGetter(Class[] nodeTypes, boolean forceUncached) {
        return new NodesSyncGetter(this, nodeTypes, forceUncached);
    }

    public NodesSyncGetter getNodesSyncGetter(Class[] nodeTypes) {
        return getNodesSyncGetter(nodeTypes, false);
    }

    public void getNodes(Class[] nodeTypes, boolean synchronous, IGetNodesCallback callback) {
        getNodes(nodeTypes, synchronous, false, callback);
    }

    public void getNodes(Class[] nodeTypes, IGetNodesCallback callback) {
        getNodes(nodeTypes, false, false, callback);
    }

    public void getNodes(Class[] nodeTypes, boolean synchronous, boolean forceUncached, IGetNodesCallback callback) {
        final boolean forceCallbackOnMainThread = NetRemote.getMainThreadExecutor().isOnMainThread();
        List<Class> nodeTypesToRequest = new ArrayList<>();
        final Map<Class, NodeResponse> nodeCachedResponses = new HashMap<>();
        for (Class nodeType : nodeTypes) {
            NodeInfo cachedEntry = this.mNodeCacher.GetCacheEntry(nodeType);
            if (cachedEntry != null && !forceUncached && (!cachedEntry.IsNotifying() || isConnectionOk())) {
                NetRemote.log(LogLevel.Info, "getNodes(" + nodeType.toString() + ") called, and value returned from cache. Value = " + cachedEntry.toString());
                NodeResponse cachedResponse = new NodeResponse();
                cachedResponse.mType = NodeResponse.NodeResponseType.NODE;
                cachedResponse.mNodeInfo = cachedEntry;
                nodeCachedResponses.put(nodeType, cachedResponse);
            } else if (!isNodeSupported(nodeType)) {
                NetRemote.log(2, "getNodes(" + nodeType.toString() + ") called, but value returned FS_NODE_DOES_NOT_EXIST from cache");
                NodeResponse doesNotExistResponse = new NodeResponse();
                doesNotExistResponse.mType = NodeResponse.NodeResponseType.ERROR;
                doesNotExistResponse.mError = RadioHttpUtil.getNodeDoesNotExistError();
                nodeCachedResponses.put(nodeType, doesNotExistResponse);
            } else {
                nodeTypesToRequest.add(nodeType);
            }
        }
        if (nodeTypesToRequest.size() == 0) {
            final IGetNodesCallback iGetNodesCallback = callback;
            NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                public void run() {
                    iGetNodesCallback.onResult(nodeCachedResponses);
                }
            }, forceCallbackOnMainThread);
            return;
        }
        final Class[] nodeTypesLeft = (Class[]) nodeTypesToRequest.toArray(new Class[nodeTypesToRequest.size()]);
        if (this.mSupportsMultipleGetSet) {
            final IGetNodesCallback iGetNodesCallback2 = callback;
            final boolean z = synchronous;
            getNodesMultipleInternal(nodeTypesLeft, synchronous, new IGetNodesCallback() {
                public void onResult(final Map<Class, NodeResponse> nodeResponses) {
                    Radio.this.debugPrintAllErrors(nodeResponses);
                    if (Radio.this.checkMultipleGetSetSupported(nodeResponses)) {
                        Radio.this.updateNodeCache(nodeResponses);
                        nodeResponses.putAll(nodeCachedResponses);
                        NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                            public void run() {
                                iGetNodesCallback2.onResult(nodeResponses);
                            }
                        }, forceCallbackOnMainThread);
                        ErrorResponse fatalError = Radio.this.getFatalErrors(nodeResponses);
                        if (fatalError != null) {
                            Radio.this.handleLostConnection(fatalError);
                            return;
                        }
                        return;
                    }
                    NetRemote.log(LogLevel.Error, "getNodes multiple not supported! Using old method.");
                    Radio.this.mSupportsMultipleGetSet = false;
                    Radio.this.getNodesSequential(nodeTypesLeft, nodeCachedResponses, z, iGetNodesCallback2);
                }
            });
            return;
        }
        NetRemote.log(LogLevel.Error, "getNodes multiple not supported! Using old method.");
        getNodesSequential(nodeTypesLeft, nodeCachedResponses, synchronous, callback);
    }

    public void getNodesMultiple(Class[] nodeTypes, boolean synchronous, final IGetNodesCallback callback) {
        final boolean forceCallbackOnMainThread = NetRemote.getMainThreadExecutor().isOnMainThread();
        getNodesMultipleInternal(nodeTypes, synchronous, new IGetNodesCallback() {
            public void onResult(final Map<Class, NodeResponse> nodeResponses) {
                Radio.this.debugPrintAllErrors(nodeResponses);
                NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                    public void run() {
                        callback.onResult(nodeResponses);
                    }
                }, forceCallbackOnMainThread);
            }
        });
    }

    /* access modifiers changed from: package-private */
    public void debugPrintAllErrors(Map<Class, NodeResponse> nodeResponses) {
        for (Class key : nodeResponses.keySet()) {
            NodeResponse nodeResponse = nodeResponses.get(key);
            if (nodeResponse.mType == NodeResponse.NodeResponseType.ERROR && nodeResponse.mError.isUnderlyingConnectionFatallyErrored()) {
                if (nodeResponse.mError == null || nodeResponse.mError.getFSStatus() == null) {
                    NetRemote.log(2, LogLevel.Error, "getNodesMultiple(" + key.toString() + ") called but error occured.");
                    NetRemote.log(2, LogLevel.Error, "  error = " + nodeResponse.mError.toString());
                }
            }
        }
    }

    /* access modifiers changed from: package-private */
    public ErrorResponse getFatalErrors(Map<Class, NodeResponse> nodeResponses) {
        for (NodeResponse nodeResponse : nodeResponses.values()) {
            if (nodeResponse.mType == NodeResponse.NodeResponseType.ERROR && nodeResponse.mError.isUnderlyingConnectionFatallyErrored()) {
                return nodeResponse.mError;
            }
        }
        return null;
    }

    /* access modifiers changed from: package-private */
    public boolean checkMultipleGetSetSupported(Map<Class, NodeResponse> nodeResponses) {
        for (NodeResponse nodeResponse : nodeResponses.values()) {
            if (nodeResponse.mType == NodeResponse.NodeResponseType.ERROR && nodeResponse.mError.Transport != null && nodeResponse.mError.Transport.Error == TransportErrorDetail.ErrorCode.InvalidSession) {
                return false;
            }
        }
        return true;
    }

    /* access modifiers changed from: package-private */
    public void setNodesSequential(NodeInfo[] nodes, boolean synchronous, ISetNodesCallback callback) {
        new ISetNodeCallback(nodes, synchronous, callback) {
            private final boolean mForceCallbackOnMainThread;
            /* access modifiers changed from: private */
            public Map<Class, NodeResponse> mNodeResults = new HashMap();
            private Queue<NodeInfo> mNodes = new LinkedList();
            final /* synthetic */ ISetNodesCallback val$callback;
            final /* synthetic */ boolean val$synchronous;

            {
                this.val$synchronous = r4;
                this.val$callback = r5;
                Collections.addAll(this.mNodes, nodes);
                this.mForceCallbackOnMainThread = NetRemote.getMainThreadExecutor().isOnMainThread();
                setNextNode();
            }

            private void setNextNode() {
                NodeInfo node = this.mNodes.poll();
                if (node != null) {
                    Radio.this.setNode(node, this.val$synchronous, this);
                } else {
                    NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                        public void run() {
                            AnonymousClass1SetNodesSequentialHelper.this.val$callback.onResult(AnonymousClass1SetNodesSequentialHelper.this.mNodeResults);
                        }
                    }, this.mForceCallbackOnMainThread);
                }
            }

            public void setNodeSuccess(NodeInfo node) {
                if (this.mNodeResults.containsKey(node.getClass())) {
                    NetRemote.log(LogLevel.Error, "setNodes() called with same node type specified more than once (which can't be returned in a map).");
                } else {
                    NodeResponse nodeResponse = new NodeResponse();
                    nodeResponse.mType = NodeResponse.NodeResponseType.NODE;
                    nodeResponse.mNodeInfo = node;
                    this.mNodeResults.put(node.getClass(), nodeResponse);
                }
                setNextNode();
            }

            public void setNodeError(NodeInfo node, NodeErrorResponse error) {
                NetRemote.log(LogLevel.Error, "setNodes() " + node.getClass() + " " + error);
                NodeResponse nodeResponse = new NodeResponse();
                nodeResponse.mType = NodeResponse.NodeResponseType.ERROR;
                nodeResponse.mError = error;
                this.mNodeResults.put(node.getClass(), nodeResponse);
                setNextNode();
            }
        };
    }

    /* access modifiers changed from: protected */
    public Map<Class, NodeResponse> getAllNodeErrors(NodeInfo[] nodes, NodeErrorResponse error) {
        HashMap<Class, NodeResponse> errorResponses = new HashMap<>();
        for (NodeInfo node : nodes) {
            NodeResponse nodeResponse = new NodeResponse();
            nodeResponse.mType = NodeResponse.NodeResponseType.ERROR;
            nodeResponse.mError = error;
            errorResponses.put(node.getClass(), nodeResponse);
        }
        return errorResponses;
    }

    public void setNodes(NodeInfo[] nodes, boolean synchronous, ISetNodesCallback callback) {
        if (this.mSupportsMultipleGetSet) {
            final boolean forceCallbackOnMainThread = NetRemote.getMainThreadExecutor().isOnMainThread();
            for (NodeInfo node : nodes) {
                if (node.IsReadOnly()) {
                    NetRemote.log(2, LogLevel.Error, "SetNodesMultiple(" + node.getClass().toString() + ") called but node is read-only.");
                    callback.onResult(getAllNodeErrors(nodes, new NodeErrorResponse(false, ErrorResponse.ErrorCode.NodeIsReadOnly, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null)));
                }
                if (node instanceof NodeInteger) {
                    NodeInteger ni = (NodeInteger) node;
                    if (ni.getValue().longValue() > ni.getMaxPossibleValue() || ni.getValue().longValue() < ni.getMinPossibleValue()) {
                        NetRemote.log(2, LogLevel.Error, "SetNodesMultiple(" + node.getClass().toString() + ") called but data is not valid.");
                        callback.onResult(getAllNodeErrors(nodes, new NodeErrorResponse(false, ErrorResponse.ErrorCode.InvalidValue, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null)));
                    }
                } else if (node instanceof NodeC) {
                    NodeC nc = (NodeC) node;
                    if (((long) nc.getValue().length()) > nc.getMaximumLength()) {
                        NetRemote.log(2, LogLevel.Error, "SetNodesMultiple(" + node.getClass().toString() + ") called but data is not valid.");
                        callback.onResult(getAllNodeErrors(nodes, new NodeErrorResponse(false, ErrorResponse.ErrorCode.InvalidValue, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null)));
                    }
                } else if (node instanceof NodeU) {
                    NodeU nu = (NodeU) node;
                    if (((long) nu.getValue().length()) > nu.getMaximumLength()) {
                        NetRemote.log(2, LogLevel.Error, "SetNodesMultiple(" + node.getClass().toString() + ") called but data is not valid.");
                        callback.onResult(getAllNodeErrors(nodes, new NodeErrorResponse(false, ErrorResponse.ErrorCode.InvalidValue, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null)));
                    }
                }
                try {
                    if (node.getClass().getMethod("getValueEnum", new Class[0]) != null && node.getClass().getMethod("getValueEnum", new Class[0]).invoke(node, new Object[0]) == null) {
                        NetRemote.log(2, LogLevel.Error, "SetNodesMultiple(" + node.getClass().toString() + ") called but data is not valid.");
                        callback.onResult(getAllNodeErrors(nodes, new NodeErrorResponse(false, ErrorResponse.ErrorCode.InvalidValue, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null)));
                    }
                } catch (IllegalAccessException | IllegalArgumentException | NoSuchMethodException | SecurityException | InvocationTargetException e) {
                }
            }
            Class[] nodeTypes = new Class[nodes.length];
            for (int i = 0; i < nodes.length; i++) {
                nodeTypes[i] = nodes.getClass();
            }
            final ISetNodesCallback iSetNodesCallback = callback;
            final NodeInfo[] nodeInfoArr = nodes;
            final boolean z = synchronous;
            setNodesMultipleInternal(nodes, synchronous, new ISetNodesCallback() {
                public void onResult(final Map<Class, NodeResponse> nodeResponses) {
                    Radio.this.debugPrintAllErrors(nodeResponses);
                    if (Radio.this.checkMultipleGetSetSupported(nodeResponses)) {
                        Radio.this.updateNodeCache(nodeResponses);
                        NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                            public void run() {
                                iSetNodesCallback.onResult(nodeResponses);
                            }
                        }, forceCallbackOnMainThread);
                        ErrorResponse fatalError = Radio.this.getFatalErrors(nodeResponses);
                        if (fatalError != null) {
                            Radio.this.handleLostConnection(fatalError);
                            return;
                        }
                        return;
                    }
                    NetRemote.log(LogLevel.Error, "setNodes multiple not supported! Using old method.");
                    Radio.this.mSupportsMultipleGetSet = false;
                    Radio.this.setNodesSequential(nodeInfoArr, z, iSetNodesCallback);
                }
            });
            return;
        }
        NetRemote.log(LogLevel.Error, "setNodes multiple not supported! Using old method.");
        setNodesSequential(nodes, synchronous, callback);
    }

    public void setNodes(NodeInfo[] nodes, boolean synchronous) {
        setNodes(nodes, synchronous, new ISetNodesCallback() {
            public void onResult(Map<Class, NodeResponse> map) {
            }
        });
    }

    /* access modifiers changed from: package-private */
    public void updateNodeCache(Map<Class, NodeResponse> nodeResponses) {
        for (Map.Entry<Class, NodeResponse> pair : nodeResponses.entrySet()) {
            NodeResponse nodeResponse = pair.getValue();
            if (nodeResponse.mType != NodeResponse.NodeResponseType.NODE) {
                processNodeErrorToSeeIfNodeDoesntExist(pair.getKey(), nodeResponse.mError);
            } else if (nodeResponse.mNodeInfo.IsCacheable() || nodeResponse.mNodeInfo.IsNotifying()) {
                NetRemote.log(2, "setNodes(" + nodeResponse.mNodeInfo.getClass().toString() + ") called, written successfully, and cache updated. Value = " + nodeResponse.mNodeInfo.toString());
                this.mNodeCacher.updateCacheEntry(nodeResponse.mNodeInfo);
            } else {
                NetRemote.log(2, "setNodes(" + nodeResponse.mNodeInfo.getClass().toString() + ") called, written successfully (cache NOT updated). Value = " + nodeResponse.mNodeInfo.toString());
            }
        }
    }

    public void getListNode(Class nodeType, String startKey, int maxItems, boolean synchronous, boolean forceUncached, IGetNodeCallback callback) {
        NodeInfo cachedEntry;
        final boolean forceCallbackOnMainThread = NetRemote.getMainThreadExecutor().isOnMainThread();
        if (!forceUncached && (cachedEntry = this.mNodeCacher.GetListNodesCacheEntry(this.mNodeCacher.GetListNodeCacheKey(nodeType, startKey, maxItems))) != null && (!cachedEntry.IsNotifying() || isConnectionOk())) {
            NetRemote.log(2, "getListNode(" + nodeType.toString() + ") called, and value returned from cache. Value = " + cachedEntry.toString());
            callback.getNodeResult(cachedEntry);
        } else if (!isNodeSupported(nodeType)) {
            NetRemote.log(2, "getListNode(" + nodeType.toString() + ") called, but value returned from cache is does_not_exist");
            callback.getNodeError(nodeType, RadioHttpUtil.getNodeDoesNotExistError());
        } else {
            final Class cls = nodeType;
            final String str = startKey;
            final int i = maxItems;
            final IGetNodeCallback iGetNodeCallback = callback;
            getListNodeInternal(nodeType, synchronous, startKey, maxItems, new IGetNodeCallback() {
                public void getNodeResult(final NodeInfo node) {
                    if (node instanceof NodeSysCapsValidModes) {
                        for (BaseSysCapsValidModes.ListItem modeItem : ((NodeSysCapsValidModes) node).getEntries()) {
                            if (modeItem.getId().equalsIgnoreCase("DMR")) {
                                modeItem.setSelectable();
                            }
                        }
                    }
                    if (node.IsCacheable()) {
                        NetRemote.log(2, "getListNode(" + cls.toString() + ") called, value fetched successfully, and cache updated. Value = " + node.toString());
                        Radio.this.mNodeCacher.updateListNodesCacheEntry(Radio.this.mNodeCacher.GetListNodeCacheKey(cls, str, i), node);
                    } else {
                        NetRemote.log(2, "getListNode(" + cls.toString() + ") called, value fetched successfully (cache NOT updated). Value = " + node.toString());
                    }
                    NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                        public void run() {
                            iGetNodeCallback.getNodeResult(node);
                        }
                    }, forceCallbackOnMainThread);
                }

                public void getNodeError(final Class nodeType, final NodeErrorResponse error) {
                    if (error == null || error.getFSStatus() == null) {
                        NetRemote.log(2, LogLevel.Error, "getListNode(" + nodeType.toString() + ") called but error occured.");
                        NetRemote.log(2, LogLevel.Error, "  error = " + error.toString());
                    }
                    Radio.this.processNodeErrorToSeeIfNodeDoesntExist(nodeType, error);
                    NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                        public void run() {
                            iGetNodeCallback.getNodeError(nodeType, error);
                        }
                    }, forceCallbackOnMainThread);
                    if (error.isUnderlyingConnectionFatallyErrored()) {
                        Radio.this.handleLostConnection(error);
                    }
                }
            });
        }
    }

    public void getListNode(Class nodeType, String startKey, int maxItems, boolean synchronous, IGetNodeCallback callback) {
        getListNode(nodeType, startKey, maxItems, synchronous, false, callback);
    }

    public void getListNode(Class nodeType, IGetNodeCallback callback) {
        getListNode(nodeType, "-1", 65536, false, false, callback);
    }

    public void getListNode(Class nodeType, int maxItems, IGetNodeCallback callback) {
        getListNode(nodeType, "-1", maxItems, false, false, callback);
    }

    public void getListNode(Class nodeType, boolean synchronous, IGetNodeCallback callback) {
        getListNode(nodeType, "-1", 65536, synchronous, false, callback);
    }

    public void getListNodeNext(NodeList node, int maxItems, boolean synchronous, IGetNodeCallback callback) {
        if (node.IsEndOfList()) {
            NetRemote.log(2, LogLevel.Error, "getListNodeNext(" + node.getClass().toString() + ") called but at end of list.");
            callback.getNodeError(node.getClass(), new NodeErrorResponse(false, ErrorResponse.ErrorCode.EndOfList, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null));
        }
        String key = "-1";
        NodeListItem lastEntry = (NodeListItem) node.getLastItem();
        if (lastEntry != null) {
            key = lastEntry.getKey().toString();
        }
        getListNode(node.getClass(), key, maxItems, synchronous, false, callback);
    }

    public void getListNodeNext(NodeList node, int maxItems, IGetNodeCallback callback) {
        getListNodeNext(node, maxItems, false, callback);
    }

    public void setNode(NodeInfo node, boolean synchronous, final ISetNodeCallback callback) {
        final boolean forceCallbackOnMainThread = NetRemote.getMainThreadExecutor().isOnMainThread();
        if (node.IsReadOnly()) {
            NetRemote.log(2, LogLevel.Error, "setNode(" + node.getClass().toString() + ") called but node is read-only.");
            callback.setNodeError(node, new NodeErrorResponse(false, ErrorResponse.ErrorCode.NodeIsReadOnly, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null));
        }
        if (node instanceof NodeInteger) {
            NodeInteger ni = (NodeInteger) node;
            if (ni.getValue().longValue() > ni.getMaxPossibleValue() || ni.getValue().longValue() < ni.getMinPossibleValue()) {
                NetRemote.log(2, LogLevel.Error, "setNode(" + node.getClass().toString() + ") called but data is not valid.");
                callback.setNodeError(node, new NodeErrorResponse(false, ErrorResponse.ErrorCode.InvalidValue, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null));
            }
        } else if (node instanceof NodeC) {
            NodeC nc = (NodeC) node;
            if (((long) nc.getValue().length()) > nc.getMaximumLength()) {
                NetRemote.log(2, LogLevel.Error, "setNode(" + node.getClass().toString() + ") called but data is not valid.");
                callback.setNodeError(node, new NodeErrorResponse(false, ErrorResponse.ErrorCode.InvalidValue, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null));
            }
        } else if (node instanceof NodeU) {
            NodeU nu = (NodeU) node;
            if (((long) nu.getValue().length()) > nu.getMaximumLength()) {
                NetRemote.log(2, LogLevel.Error, "setNode(" + node.getClass().toString() + ") called but data is not valid.");
                callback.setNodeError(node, new NodeErrorResponse(false, ErrorResponse.ErrorCode.InvalidValue, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null));
            }
        }
        try {
            if (node.getClass().getMethod("getValueEnum", new Class[0]) != null && node.getClass().getMethod("getValueEnum", new Class[0]).invoke(node, new Object[0]) == null) {
                NetRemote.log(2, LogLevel.Error, "setNode(" + node.getClass().toString() + ") called but data is not valid.");
                callback.setNodeError(node, new NodeErrorResponse(false, ErrorResponse.ErrorCode.InvalidValue, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null));
            }
        } catch (IllegalAccessException | IllegalArgumentException | NoSuchMethodException | SecurityException | InvocationTargetException e) {
        }
        setNodeInternal(node, synchronous, new ISetNodeCallback() {
            public void setNodeSuccess(final NodeInfo node) {
                if (node.IsCacheable() || node.IsNotifying()) {
                    NetRemote.log(2, "setNode(" + node.getClass().toString() + ") called, written successfully, and cache updated. Value = " + node.toString());
                    Radio.this.mNodeCacher.updateCacheEntry(node);
                } else {
                    NetRemote.log(2, "setNode(" + node.getClass().toString() + ") called, written successfully (cache NOT updated). Value = " + node.toString());
                }
                NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                    public void run() {
                        callback.setNodeSuccess(node);
                    }
                }, forceCallbackOnMainThread);
            }

            public void setNodeError(final NodeInfo node, final NodeErrorResponse error) {
                if (error == null || error.getFSStatus() == null) {
                    NetRemote.log(2, LogLevel.Error, "setNode(" + node.getClass().toString() + ") called but error occured.");
                    NetRemote.log(2, LogLevel.Error, "  error = " + error.toString());
                }
                Radio.this.processNodeErrorToSeeIfNodeDoesntExist(node.getClass(), error);
                NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                    public void run() {
                        callback.setNodeError(node, error);
                    }
                }, forceCallbackOnMainThread);
                if (error.isUnderlyingConnectionFatallyErrored()) {
                    NetRemote.log(2, LogLevel.Error, " error isUnderlyingConnectionFatallyErrored " + error.toString() + " when setting node " + node.getClass().toString());
                    Radio.this.handleLostConnection(error);
                    return;
                }
                NetRemote.log(2, LogLevel.Error, " error isNotUnderlyingConnectionFatallyErrored " + error.toString() + " when setting node " + node.getClass().toString());
            }
        });
    }

    public void setNode(NodeInfo node, ISetNodeCallback callback) {
        setNode(node, false, callback);
    }

    public void setNode(NodeInfo node, boolean synchronous) {
        setNode(node, synchronous, new ISetNodeCallback() {
            public void setNodeSuccess(NodeInfo node) {
            }

            public void setNodeError(NodeInfo node, NodeErrorResponse error) {
            }
        });
    }

    public NodeSyncSetter getNodeSyncSetter(NodeInfo node) {
        return new NodeSyncSetter(this, node);
    }

    public void addNotificationListener(INodeNotificationCallback listener) {
        this.mNodeNotificationListeners.add(listener);
    }

    public void removeNotificationListener(INodeNotificationCallback listener) {
        if (!this.mNodeNotificationListeners.remove(listener)) {
            NetRemote.log(LogLevel.Error, "Attempt to deregister unregistered callback " + listener);
        }
    }

    private void clearNotificationListeners() {
        this.mNodeNotificationListeners.clear();
    }

    public void setMode(NodeSysCapsValidModes.Mode mode, boolean synchronous) {
        setMode(mode, synchronous, new ISetNodeCallback() {
            public void setNodeSuccess(NodeInfo node) {
            }

            public void setNodeError(NodeInfo node, NodeErrorResponse error) {
            }
        });
    }

    public void setMode(final NodeSysCapsValidModes.Mode mode, final boolean synchronous, final ISetNodeCallback callback) {
        if (this.mValidModes != null) {
            setModeInternal(mode, synchronous, callback);
        } else {
            getValidModesListAsync(new IModesListRetrieverListener() {
                public void onValidModesListRetrieved(NodeSysCapsValidModes validModesNode) {
                    if (validModesNode != null) {
                        Radio.this.setModeInternal(mode, synchronous, callback);
                        return;
                    }
                    NetRemote.log(LogLevel.Error, "SetMode() called but cannot run because mValidModes is null.");
                    if (callback != null) {
                        callback.setNodeError(new NodeSysMode(0L), new NodeErrorResponse(false, ErrorResponse.ErrorCode.Error, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null));
                    }
                }
            });
        }
    }

    /* access modifiers changed from: private */
    public void setModeInternal(NodeSysCapsValidModes.Mode mode, boolean synchronous, ISetNodeCallback callback) {
        NodeSysMode setMode = this.mValidModes.GetNodeForSettingMode(mode);
        if (setMode != null) {
            setNode(setMode, synchronous, callback);
            return;
        }
        NetRemote.log(LogLevel.Error, "SetMode() called but cannot run because we didn't know about the requested mode.");
        if (callback != null) {
            callback.setNodeError(new NodeSysMode(0L), new NodeErrorResponse(false, ErrorResponse.ErrorCode.Error, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null));
        }
    }

    public void getMode(final IRadioModeCallback callback) {
        getNode(NodeSysMode.class, false, new IGetNodeCallback() {
            public void getNodeResult(final NodeInfo node) {
                if (Radio.this.mValidModes != null) {
                    callback.getCurrentMode(Radio.this.mValidModes.GetModeAsEnum((NodeSysMode) node));
                } else {
                    Radio.this.getValidModesListAsync(new IModesListRetrieverListener() {
                        public void onValidModesListRetrieved(NodeSysCapsValidModes validModesNode) {
                            if (node == null || Radio.this.mValidModes == null) {
                                callback.getCurrentMode(NodeSysCapsValidModes.Mode.UnknownMode);
                            } else {
                                callback.getCurrentMode(Radio.this.mValidModes.GetModeAsEnum((NodeSysMode) node));
                            }
                        }
                    });
                }
            }

            public void getNodeError(Class nodeType, NodeErrorResponse error) {
                callback.getCurrentMode(NodeSysCapsValidModes.Mode.UnknownMode);
            }
        });
    }

    public NodeSysCapsValidModes.Mode getModeSync() {
        this.mGetModeResult = null;
        getNode(NodeSysMode.class, true, new IGetNodeCallback() {
            public void getNodeResult(NodeInfo node) {
                if (Radio.this.mValidModes != null) {
                    NodeSysCapsValidModes.Mode unused = Radio.this.mGetModeResult = Radio.this.mValidModes.GetModeAsEnum((NodeSysMode) node);
                } else {
                    Radio.this.getValidModesListAsync((IModesListRetrieverListener) null);
                }
            }

            public void getNodeError(Class nodeType, NodeErrorResponse error) {
            }
        });
        return this.mGetModeResult;
    }

    public void getModeAsListItemSync(IRadioModeAsListItemCallback callback) {
        getModeListItemSync(callback, true);
    }

    public void getModeAsListItemAsync(IRadioModeAsListItemCallback callback) {
        getModeListItem(callback, false);
    }

    private void getModeListItemSync(final IRadioModeAsListItemCallback callback, boolean synchronous) {
        getNode(NodeSysMode.class, synchronous, new IGetNodeCallback() {
            public void getNodeResult(final NodeInfo node) {
                if (Radio.this.mValidModes != null) {
                    callback.getCurrentModeAsListItem((BaseSysCapsValidModes.ListItem) Radio.this.mValidModes.GetModeAsListItem((NodeSysMode) node));
                } else {
                    Radio.this.getValidModesListSync(new IModesListRetrieverListener() {
                        public void onValidModesListRetrieved(NodeSysCapsValidModes validModesNode) {
                            if (validModesNode != null) {
                                callback.getCurrentModeAsListItem((BaseSysCapsValidModes.ListItem) Radio.this.mValidModes.GetModeAsListItem((NodeSysMode) node));
                            } else {
                                callback.getCurrentModeAsListItem((BaseSysCapsValidModes.ListItem) null);
                            }
                        }
                    });
                }
            }

            public void getNodeError(Class nodeType, NodeErrorResponse error) {
                callback.getCurrentModeAsListItem((BaseSysCapsValidModes.ListItem) null);
            }
        });
    }

    private void getModeListItem(final IRadioModeAsListItemCallback callback, boolean synchronous) {
        getNode(NodeSysMode.class, synchronous, new IGetNodeCallback() {
            public void getNodeResult(final NodeInfo node) {
                if (Radio.this.mValidModes != null) {
                    callback.getCurrentModeAsListItem((BaseSysCapsValidModes.ListItem) Radio.this.mValidModes.GetModeAsListItem((NodeSysMode) node));
                } else {
                    Radio.this.getValidModesListAsync(new IModesListRetrieverListener() {
                        public void onValidModesListRetrieved(NodeSysCapsValidModes validModesNode) {
                            if (validModesNode != null) {
                                callback.getCurrentModeAsListItem((BaseSysCapsValidModes.ListItem) Radio.this.mValidModes.GetModeAsListItem((NodeSysMode) node));
                            } else {
                                callback.getCurrentModeAsListItem((BaseSysCapsValidModes.ListItem) null);
                            }
                        }
                    });
                }
            }

            public void getNodeError(Class nodeType, NodeErrorResponse error) {
                callback.getCurrentModeAsListItem((BaseSysCapsValidModes.ListItem) null);
            }
        });
    }

    public NodeSysCapsValidModes getValidModes() {
        if (this.mValidModes == null) {
            getValidModesListSync(new IModesListRetrieverListener() {
                public void onValidModesListRetrieved(NodeSysCapsValidModes validModesNode) {
                    Radio.this.mValidModes = validModesNode;
                }
            });
        }
        return this.mValidModes;
    }

    /* access modifiers changed from: private */
    public void getValidModesListSync(final IModesListRetrieverListener listener) {
        if (this.mValidModes == null) {
            getListNode(NodeSysCapsValidModes.class, true, (IGetNodeCallback) new IGetNodeCallback() {
                public void getNodeResult(NodeInfo node) {
                    Radio.this.mValidModes = (NodeSysCapsValidModes) node;
                    if (listener != null) {
                        listener.onValidModesListRetrieved(Radio.this.mValidModes);
                    }
                }

                public void getNodeError(Class nodeType, NodeErrorResponse error) {
                    Radio.this.mValidModes = null;
                    if (listener != null) {
                        listener.onValidModesListRetrieved((NodeSysCapsValidModes) null);
                    }
                }
            });
        }
    }

    /* access modifiers changed from: private */
    public void getValidModesListAsync(final IModesListRetrieverListener listener) {
        if (this.mValidModes == null) {
            getListNode(NodeSysCapsValidModes.class, false, (IGetNodeCallback) new IGetNodeCallback() {
                public void getNodeResult(NodeInfo node) {
                    Radio.this.mValidModes = (NodeSysCapsValidModes) node;
                    if (listener != null) {
                        listener.onValidModesListRetrieved(Radio.this.mValidModes);
                    }
                }

                public void getNodeError(Class nodeType, NodeErrorResponse error) {
                    Radio.this.mValidModes = null;
                    if (listener != null) {
                        listener.onValidModesListRetrieved((NodeSysCapsValidModes) null);
                    }
                }
            });
        }
    }

    public boolean isInStandby() {
        NodeSysPower power = (NodeSysPower) this.mNodeCacher.GetCacheEntry(NodeSysPower.class);
        if (power == null) {
            return false;
        }
        if (power.getValueEnum() == BaseSysPower.Ord.OFF) {
            return true;
        }
        return false;
    }

    public void clearNodeCache(Class[] nodeTypes) {
        this.mNodeCacher.ClearNodeCache(nodeTypes);
    }

    public void connect(final boolean synchronous, final IConnectionCallback callback) {
        this.mConnectionListeners.add(callback);
        if (this.HaveWorkingConnection) {
            callback.onConnectionSuccess(this);
            return;
        }
        final boolean isOnMainThread = Looper.myLooper() == Looper.getMainLooper();
        connectInternal(synchronous, new IConnectionCallback() {
            public void onConnectionSuccess(Radio radio) {
                Radio.this.setIsAvailable(true);
                new GatherInitialData(radio, synchronous, isOnMainThread, callback).Begin();
            }

            public void onConnectionError(final Radio radio, final ConnectionErrorResponse error) {
                Radio.this.close();
                NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                    public void run() {
                        callback.onConnectionError(radio, error);
                    }
                }, isOnMainThread);
            }

            public void onDisconnected(final Radio radio, final ConnectionErrorResponse error) {
                Radio.this.close();
                NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                    public void run() {
                        callback.onDisconnected(radio, error);
                    }
                }, isOnMainThread);
            }
        });
    }

    public void connect(IConnectionCallback callback) {
        connect(false, callback);
    }

    public boolean isConnectionOk() {
        return this.HaveWorkingConnection;
    }

    /* access modifiers changed from: protected */
    public void handleLostConnection(ErrorResponse error) {
        ConnectionErrorResponse connectionError;
        this.HaveWorkingConnection = false;
        NetRemote.log(2, LogLevel.Error, "  Radio -  handleLostConnection");
        if (error == null) {
            connectionError = new ConnectionErrorResponse(false, ErrorResponse.ErrorCode.Error, (TransportErrorDetail) null);
        } else if (error instanceof ConnectionErrorResponse) {
            connectionError = (ConnectionErrorResponse) error;
        } else {
            connectionError = new ConnectionErrorResponse(false, error.Error, error.FSStatus, error.getTransportDetail());
        }
        if (!(error == null || error.getTransportDetail() == null)) {
            NetRemote.log(2, LogLevel.Error, "  Radio -  handleLostConnection - we have: " + error.getTransportDetail().getErrorCode().name());
        }
        notifyConnectionListenersOnDisconnected(connectionError);
        close();
    }

    private void notifyConnectionListenersOnDisconnected(ConnectionErrorResponse error) {
        for (IConnectionCallback callback : this.mConnectionListeners) {
            callback.onDisconnected(this, error);
        }
    }

    public void close() {
        disconnectInternal();
        this.mNodeCacher.ClearNodeCache();
        clearConnectionListeners();
        clearNotificationListeners();
        this.HaveWorkingConnection = false;
    }

    private void clearConnectionListeners() {
        this.mConnectionListeners.clear();
    }

    /* access modifiers changed from: package-private */
    public void updateNodeCache(NodeInfo node) {
        NetRemote.log(8, "Notification received for node: " + node.getName() + " = " + node.toString());
        this.mNodeCacher.updateCacheEntry(node);
    }

    /* access modifiers changed from: package-private */
    public void notifyOnNodeUpdated(final NodeInfo node) {
        NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
            public void run() {
                for (INodeNotificationCallback callback : Radio.this.mNodeNotificationListeners) {
                    callback.onNodeUpdated(node);
                }
            }
        }, true);
    }

    public boolean isNodeSupported(Class nodeType) {
        boolean z;
        synchronized (this.mNodesThatDoNotExist) {
            z = !this.mNodesThatDoNotExist.contains(nodeType) || NodeDefs.Instance().NodeThatNotExistShouldBeIgnored(nodeType);
        }
        return z;
    }

    /* access modifiers changed from: package-private */
    public void processNodeErrorToSeeIfNodeDoesntExist(Class nodeType, NodeErrorResponse error) {
        Class nodeType2 = NodeDefs.Instance().GetNodeTypeFromBaseType(nodeType);
        if (nodeType2 != null && error != null && !error.Success && error.FSStatus == ErrorResponse.FSStatusCode.FS_NODE_DOES_NOT_EXIST) {
            synchronized (this.mNodesThatDoNotExist) {
                if (!this.mNodesThatDoNotExist.contains(nodeType2)) {
                    this.mNodesThatDoNotExist.add(nodeType2);
                }
            }
        }
    }

    public String toString() {
        return getFriendlyName();
    }

    public boolean equals(Object other) {
        if (other == null || !(other instanceof Radio) || !((Radio) other).getSN().equals(getSN())) {
            return false;
        }
        return true;
    }

    public boolean areContentsTheSame(Radio newRadio) {
        if (equals(newRadio) && getFriendlyName().equals(newRadio.getFriendlyName()) && getIpAddress().equals(newRadio.getIpAddress())) {
            return true;
        }
        return false;
    }

    /* access modifiers changed from: protected */
    public int compareToImpl(Radio anotherRadio) {
        return getFriendlyName().compareToIgnoreCase(anotherRadio.getFriendlyName());
    }

    public void factoryReset(final ISetNodeCallback listener) {
        setNode((NodeInfo) new NodeSysFactoryReset(BaseSysFactoryReset.Ord.RESET), (ISetNodeCallback) new ISetNodeCallback() {
            public void setNodeSuccess(NodeInfo node) {
                Radio.this.handleLostConnection((ErrorResponse) null);
                if (listener != null) {
                    listener.setNodeSuccess(node);
                }
            }

            public void setNodeError(NodeInfo node, NodeErrorResponse error) {
                if (listener != null) {
                    listener.setNodeError(node, error);
                }
            }
        });
    }

    public boolean isAvailable() {
        return this.mIsAvailable;
    }

    public void setIsAvailable(boolean isAvailable) {
        this.mIsAvailable = isAvailable;
    }

    public boolean isCheckingAvailability() {
        return this.mIsCheckingAvailability;
    }

    public void setIsCheckingAvailability(boolean isChecking) {
        this.mIsCheckingAvailability = isChecking;
    }

    public boolean isMissing() {
        return !isAvailable() && !isCheckingAvailability();
    }

    public void setDeviceIsAlive() {
        if (this.mDeviceRecord != null) {
            this.mDeviceRecord.refreshTimeStamp();
        }
        setIsAvailable(true);
    }

    public void storeDeviceRecord(DeviceRecord deviceRecord) {
        this.mDeviceRecord = deviceRecord;
    }

    public DeviceRecord getDeviceRecord() {
        return this.mDeviceRecord;
    }

    public String getPIN() {
        return this.mPIN;
    }

    public void setPIN(String pin) {
        this.mPIN = pin;
        this.mInvalidPIN = false;
    }

    /* access modifiers changed from: protected */
    public void setInvalidPIN(boolean invalidPIN) {
        this.mInvalidPIN = invalidPIN;
    }

    public void allowRequestsForInvalidPIN(boolean allowRequests) {
        this.mAllowRequestsForInvalidPIN = allowRequests;
    }
}
