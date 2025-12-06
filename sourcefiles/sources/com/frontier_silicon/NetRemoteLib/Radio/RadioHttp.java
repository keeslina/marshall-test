package com.frontier_silicon.NetRemoteLib.Radio;

import android.os.Looper;
import com.frontier_silicon.NetRemoteLib.Discovery.DeviceRecord;
import com.frontier_silicon.NetRemoteLib.IRadioNotificationState;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Node.NodeB32;
import com.frontier_silicon.NetRemoteLib.Node.NodeC;
import com.frontier_silicon.NetRemoteLib.Node.NodeDefs;
import com.frontier_silicon.NetRemoteLib.Node.NodeE8;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeS16;
import com.frontier_silicon.NetRemoteLib.Node.NodeS32;
import com.frontier_silicon.NetRemoteLib.Node.NodeS8;
import com.frontier_silicon.NetRemoteLib.Node.NodeU;
import com.frontier_silicon.NetRemoteLib.Node.NodeU16;
import com.frontier_silicon.NetRemoteLib.Node.NodeU32;
import com.frontier_silicon.NetRemoteLib.Node.NodeU8;
import com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.NodeResponse;
import com.frontier_silicon.NetRemoteLib.Radio.TransportErrorDetail;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class RadioHttp extends Radio {
    private static final Boolean DisableNotificationMonitor = false;
    private final int MAX_TIMEOUTS_BEFORE_CONNECTION_LOST = 5;
    private URI mApiBase = null;
    private String mDeviceInfoLocation;
    private String mFirmwareVersion = "";
    private String mFriendlyName = null;
    private boolean mHasAVS = false;
    private boolean mHasGoogleCast = false;
    private URI mImageURL = null;
    private boolean mIsMinuet = false;
    private boolean mIsMultiroomCapable = false;
    private boolean mIsSG = false;
    private boolean mIsStereoCapable = false;
    private boolean mIsVenice = false;
    private String mModelName = "";
    private String mModelNumber = "";
    private String mMultiroomVersion = "";
    private NotificationThreadWrapper mNotificationMonitor = null;
    private List<IRadioNotificationState> mNotificationState = new CopyOnWriteArrayList();
    private int mNumTimeouts = 0;
    private String mSN = "";
    private String mSessionId = null;
    private String mUDN = "";
    private String mVendorID = "";

    public RadioHttp(String serialNumber, String friendlyName, String apiBase) {
        initCriticalData(serialNumber, friendlyName, "", apiBase);
    }

    public RadioHttp(String serialNumber, String friendlyName, String udn, String apiBase) {
        initCriticalData(serialNumber, friendlyName, udn, apiBase);
    }

    public RadioHttp(DeviceRecord record) {
        applyDataFromDeviceRecord(record);
    }

    public void applyDataFromDeviceRecord(DeviceRecord record) {
        initCriticalData(record.serialNumber, record.friendlyName, record.UDN, record.fsApiLocation);
        this.mIsMultiroomCapable = record.isMultiroomCapable;
        this.mMultiroomVersion = record.multiroomVersion;
        this.mVendorID = record.vendorID;
        this.mModelName = record.modelName;
        this.mModelNumber = record.modelNumber;
        this.mImageURL = RadioHttpUtil.formImageUrl(this.mApiBase.getScheme() + "://" + this.mApiBase.getHost() + ":8080", record.imageURL);
        this.mDeviceInfoLocation = record.deviceInfoLocation;
        this.mDeviceRecord = record;
        this.mIsMinuet = record.isMinuet;
        this.mIsVenice = record.isVenice;
        this.mIsSG = record.isSG;
        this.mIsStereoCapable = record.isStereoCapable;
        this.mHasGoogleCast = record.hasGoogleCast;
        this.mFirmwareVersion = record.firmwareVersion;
        this.mHasAVS = record.hasAVS;
    }

    private void initCriticalData(String serialNumber, String friendlyName, String udn, String apiBase) {
        this.mSN = serialNumber;
        this.mFriendlyName = friendlyName;
        try {
            this.mApiBase = new URI(apiBase);
        } catch (URISyntaxException e) {
            ThrowableExtension.printStackTrace(e);
            NetRemote.log(LogLevel.Error, e.getMessage());
        }
        this.mUDN = udn;
    }

    /* access modifiers changed from: protected */
    public void connectInternal(boolean synchronous, final IConnectionCallback callback) {
        final String requestURL = RadioHttpUtil.formAccessUrl(this.mApiBase.toString(), this.mPIN, "CREATE_SESSION", (String) null);
        NetRemote.log(1, "Requesting new Session ID.");
        if (Looper.myLooper() != Looper.getMainLooper() || !synchronous) {
            NetRemote.log(LogLevel.Info, ">>> Requesting: " + requestURL + " synchronous: " + synchronous);
        } else {
            NetRemote.log(LogLevel.Error, ">>> MAIN THREAD Requesting: " + requestURL);
        }
        if (synchronous) {
            XmlSyncNodeResponse xmlSyncNodeResponse = new XmlSyncNodeRequest().doRequest(requestURL, true, this);
            if (xmlSyncNodeResponse.document != null) {
                onGetSessionResponse(xmlSyncNodeResponse.document, requestURL, callback);
            } else {
                onGetSessionIdError(xmlSyncNodeResponse.errorResponse, requestURL, callback);
            }
        } else {
            new XmlAsyncNodeRequest().enqueue(requestURL, true, this, new IXmlAsyncNodeResponse() {
                public void onResponse(Document document) {
                    RadioHttp.this.onGetSessionResponse(document, requestURL, callback);
                }

                public void onErrorResponse(ErrorResponse errorResponse) {
                    RadioHttp.this.onGetSessionIdError(errorResponse, requestURL, callback);
                }
            });
        }
    }

    /* access modifiers changed from: package-private */
    public void onGetSessionIdError(ErrorResponse errorResponse, String requestURL, IConnectionCallback callback) {
        ConnectionErrorResponse connectionErrorResponse = (ConnectionErrorResponse) errorResponse;
        NetRemote.log(LogLevel.Error, "Request error: " + connectionErrorResponse.getErrorCode() + " " + requestURL);
        callback.onConnectionError(this, connectionErrorResponse);
    }

    /* access modifiers changed from: package-private */
    public void onGetSessionResponse(Document response, String url, IConnectionCallback callback) {
        setDeviceIsAlive();
        this.mInvalidPIN = false;
        this.mNumTimeouts = 0;
        ErrorResponse.FSStatusCode status = RadioHttpUtil.getStatus(response, true);
        if (status == ErrorResponse.FSStatusCode.FS_OK) {
            NodeList nodes = response.getElementsByTagName("sessionId");
            if (nodes.getLength() == 1) {
                String id = nodes.item(0).getFirstChild().getNodeValue();
                this.mSessionId = id;
                NetRemote.log(1, "New Session ID of " + id);
                if (!DisableNotificationMonitor.booleanValue()) {
                    notificationMonitorStart();
                }
                NetRemote.log(1, "(RadioHTTP) Connected to radio at " + url);
                callback.onConnectionSuccess(this);
                return;
            }
            callback.onConnectionError(this, new ConnectionErrorResponse(false, ErrorResponse.ErrorCode.ParseError, (TransportErrorDetail) null));
            return;
        }
        callback.onConnectionError(this, new ConnectionErrorResponse(false, ErrorResponse.ErrorCode.Error, status, (TransportErrorDetail) null));
    }

    private void notificationMonitorStart() {
        if (this.mNotificationMonitor != null) {
            notificationMonitorStop();
        }
        this.mNotificationMonitor = new NotificationThreadWrapper(this);
    }

    private void notificationMonitorStop() {
        if (this.mNotificationMonitor != null) {
            this.mNotificationMonitor.Cancel();
            this.mNotificationMonitor = null;
        }
    }

    /* access modifiers changed from: protected */
    public void disconnectInternal() {
        notificationMonitorStop();
    }

    /* access modifiers changed from: protected */
    public void getNodeInternal(Class nodeType, boolean synchronous, IGetNodeCallback callback) {
        if (NodeDefs.IsListNode(nodeType).booleanValue()) {
            getListNodeInternal(nodeType, synchronous, "-1", 65536, callback);
            return;
        }
        String url = RadioHttpUtil.formAccessUrl(this.mApiBase.toString(), this.mPIN, "GET/" + NodeDefs.Instance().GetNodeName(nodeType), (String) null);
        if (isCheckingAvailability() || !isAvailable()) {
            url = null;
        }
        if (url == null) {
            callback.getNodeError(nodeType, new NodeErrorResponse(false, ErrorResponse.ErrorCode.Error, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null));
        } else {
            getNodeHelper(nodeType, synchronous, callback, url);
        }
    }

    /* access modifiers changed from: protected */
    public void getListNodeInternal(Class nodeType, boolean synchronous, String key, int maxItems, IGetNodeCallback callback) {
        NetRemote.assertTrue(Boolean.valueOf(com.frontier_silicon.NetRemoteLib.Node.NodeList.class.isAssignableFrom(nodeType)));
        String url = RadioHttpUtil.formAccessUrl(this.mApiBase.toString(), this.mPIN, "LIST_GET_NEXT/" + NodeDefs.Instance().GetNodeName(nodeType) + "/" + key, (String) null, "maxItems=" + maxItems);
        if (isCheckingAvailability() || !isAvailable()) {
            url = null;
        }
        if (url == null) {
            callback.getNodeError(nodeType, new NodeErrorResponse(false, ErrorResponse.ErrorCode.Error, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null));
        } else {
            getNodeHelper(nodeType, synchronous, callback, url);
        }
    }

    /* access modifiers changed from: protected */
    public void getNodesMultipleInternal(Class[] nodeTypes, boolean synchronous, IGetNodesCallback callback) {
        String nodesQueryParams = "";
        for (int i = 0; i < nodeTypes.length; i++) {
            nodesQueryParams = nodesQueryParams + "node=" + NodeDefs.Instance().GetNodeName(nodeTypes[i]) + "&";
        }
        String url = RadioHttpUtil.formAccessUrl(this.mApiBase.toString(), this.mPIN, "GET_MULTIPLE", (String) null, nodesQueryParams);
        if (isCheckingAvailability() || !isAvailable()) {
            url = null;
        }
        if (url == null) {
            callback.onResult(getAllNodeErrors(nodeTypes, new NodeErrorResponse(false, ErrorResponse.ErrorCode.Error, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null)));
        } else {
            getMultipleNodesHelper(nodeTypes, synchronous, callback, url);
        }
    }

    private void getMultipleNodesHelper(final Class[] nodeTypes, boolean synchronous, final IGetNodesCallback callback, final String requestURL) {
        if (!this.mInvalidPIN || this.mAllowRequestsForInvalidPIN) {
            if (Looper.myLooper() != Looper.getMainLooper() || !synchronous) {
                NetRemote.log(LogLevel.Info, ">>> Requesting: " + requestURL + " synchronous: " + synchronous);
            } else {
                NetRemote.log(LogLevel.Error, ">>> MAIN THREAD Requesting: " + requestURL + " synchronous: " + true);
            }
            if (synchronous) {
                XmlSyncNodeResponse xmlSyncNodeResponse = new XmlSyncNodeRequest().doRequest(requestURL, false, this);
                if (xmlSyncNodeResponse.document != null) {
                    onGetMultipleNodesInfoResponse(xmlSyncNodeResponse.document, nodeTypes, callback);
                } else {
                    onGetMultipleNodesInfoError(xmlSyncNodeResponse.errorResponse, callback, nodeTypes, requestURL);
                }
            } else {
                new XmlAsyncNodeRequest().enqueue(requestURL, false, this, new IXmlAsyncNodeResponse() {
                    public void onResponse(Document document) {
                        RadioHttp.this.onGetMultipleNodesInfoResponse(document, nodeTypes, callback);
                    }

                    public void onErrorResponse(ErrorResponse errorResponse) {
                        RadioHttp.this.onGetMultipleNodesInfoError(errorResponse, callback, nodeTypes, requestURL);
                    }
                });
            }
        } else {
            notifyInvalidPINError(nodeTypes, callback, requestURL);
        }
    }

    private Map<Class, NodeResponse> getAllNodeErrors(Class[] nodeTypes, NodeErrorResponse error) {
        HashMap<Class, NodeResponse> errorResponses = new HashMap<>();
        for (Class nodeClass : nodeTypes) {
            NodeResponse nodeResponse = new NodeResponse();
            nodeResponse.mType = NodeResponse.NodeResponseType.ERROR;
            nodeResponse.mError = error;
            errorResponses.put(nodeClass, nodeResponse);
        }
        return errorResponses;
    }

    /* access modifiers changed from: package-private */
    public void onGetMultipleNodesInfoResponse(Document response, Class[] nodeTypes, IGetNodesCallback callback) {
        setDeviceIsAlive();
        this.mInvalidPIN = false;
        this.mNumTimeouts = 0;
        Map<Class, NodeResponse> nodeResponses = new HashMap<>();
        NodeList nodes = response.getElementsByTagName("fsapiResponse");
        if (nodes.getLength() > 0) {
            for (int i = 0; i < nodes.getLength(); i++) {
                addNodeResponses(nodeTypes, nodeResponses, nodes.item(i));
            }
        } else {
            NetRemote.log(LogLevel.Error, "getNodesMultipleInternal Error no node response!");
            nodeResponses = null;
        }
        if (nodeResponses != null) {
            callback.onResult(nodeResponses);
        } else {
            callback.onResult(getAllNodeErrors(nodeTypes, new NodeErrorResponse(false, ErrorResponse.ErrorCode.ParseError, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null)));
        }
    }

    private void addNodeResponses(Class[] nodeTypes, Map<Class, NodeResponse> nodeResponses, Node xmlNode) {
        Node value = RadioHttpUtil.getNodeValueFromXML(xmlNode);
        String responseNodeName = RadioHttpUtil.getNodeNameFromXML(xmlNode);
        ErrorResponse.FSStatusCode status = RadioHttpUtil.getStatusCodeFromXML(xmlNode);
        if (status == ErrorResponse.FSStatusCode.FS_OK) {
            Class nodeTypeClass = RadioHttpUtil.getNodeTypeClass(nodeTypes, responseNodeName);
            if (nodeTypeClass != null && value != null) {
                NodeResponse nodeResponse = new NodeResponse();
                nodeResponse.mType = NodeResponse.NodeResponseType.NODE;
                nodeResponse.mNodeInfo = NodeDefs.GetNodeFromXml(nodeTypeClass, value);
                nodeResponses.put(nodeTypeClass, nodeResponse);
                return;
            }
            return;
        }
        NetRemote.log(LogLevel.Error, "getNodesMultipleInternal Error " + responseNodeName + " status: " + status);
        Class nodeTypeClass2 = RadioHttpUtil.getNodeTypeClass(nodeTypes, responseNodeName);
        if (nodeTypeClass2 != null) {
            nodeResponses.put(nodeTypeClass2, getNodeResponseError(status));
        }
    }

    private NodeResponse getNodeResponseError(ErrorResponse.FSStatusCode status) {
        NodeResponse nodeResponse = new NodeResponse();
        nodeResponse.mType = NodeResponse.NodeResponseType.ERROR;
        nodeResponse.mError = new NodeErrorResponse(false, ErrorResponse.ErrorCode.FS_Error, status, (TransportErrorDetail) null);
        return nodeResponse;
    }

    /* access modifiers changed from: package-private */
    public void onGetMultipleNodesInfoError(ErrorResponse errorResponse, IGetNodesCallback callback, Class[] nodeTypes, String requestURL) {
        NetRemote.log(LogLevel.Error, "Request error: " + errorResponse + " " + requestURL);
        callback.onResult(getAllNodeErrors(nodeTypes, (NodeErrorResponse) errorResponse));
    }

    private void getNodeHelper(final Class nodeType, boolean synchronous, final IGetNodeCallback callback, final String requestURL) {
        if (!this.mInvalidPIN || this.mAllowRequestsForInvalidPIN) {
            if (Looper.myLooper() != Looper.getMainLooper() || !synchronous) {
                NetRemote.log(LogLevel.Info, ">>> Requesting: " + requestURL + " synchronous: " + synchronous);
            } else {
                NetRemote.log(LogLevel.Error, ">>> MAIN THREAD Requesting: " + requestURL + " synchronous: " + true);
            }
            if (synchronous) {
                XmlSyncNodeResponse xmlSyncNodeResponse = new XmlSyncNodeRequest().doRequest(requestURL, false, this);
                if (xmlSyncNodeResponse.document != null) {
                    onGetNodeInfoResponse(xmlSyncNodeResponse.document, nodeType, callback);
                } else {
                    callback.getNodeError(nodeType, (NodeErrorResponse) xmlSyncNodeResponse.errorResponse);
                }
            } else {
                new XmlAsyncNodeRequest().enqueue(requestURL, false, this, new IXmlAsyncNodeResponse() {
                    public void onResponse(Document document) {
                        RadioHttp.this.onGetNodeInfoResponse(document, nodeType, callback);
                    }

                    public void onErrorResponse(ErrorResponse errorResponse) {
                        RadioHttp.this.onGetNodeInfoError(errorResponse, callback, nodeType, requestURL);
                    }
                });
            }
        } else {
            notifyInvalidPINError(nodeType, callback, requestURL);
        }
    }

    /* access modifiers changed from: package-private */
    public TransportErrorDetail getTimeoutTransportError() {
        TransportErrorDetail errorDetail = new TransportErrorDetail(TransportErrorDetail.ErrorCode.ConnectionError, false);
        this.mNumTimeouts++;
        if (this.mNumTimeouts >= 5) {
            errorDetail.UnderlyingConnectionFatallyErrored = true;
        }
        return errorDetail;
    }

    private void notifyInvalidPINError(Class nodeType, IGetNodeCallback callback, String requestURL) {
        callback.getNodeError(nodeType, getErrorResponseInvalidPIN(requestURL));
    }

    private void notifyInvalidPINError(Class[] nodeTypes, IGetNodesCallback callback, String requestURL) {
        callback.onResult(getAllNodeErrors(nodeTypes, getErrorResponseInvalidPIN(requestURL)));
    }

    private NodeErrorResponse getErrorResponseInvalidPIN(String requestURL) {
        NetRemote.log(LogLevel.Warning, "Request ignored: " + requestURL + " because of invalid mPIN");
        TransportErrorDetail errorDetail = new TransportErrorDetail(TransportErrorDetail.ErrorCode.PinError, false);
        errorDetail.UnderlyingConnectionFatallyErrored = true;
        return new NodeErrorResponse(false, ErrorResponse.ErrorCode.NetworkProblem, (ErrorResponse.FSStatusCode) null, errorDetail);
    }

    /* access modifiers changed from: package-private */
    public void onGetNodeInfoError(ErrorResponse errorResponse, IGetNodeCallback callback, Class nodeType, String requestURL) {
        NetRemote.log(LogLevel.Error, "Request error: " + errorResponse + " " + requestURL);
        callback.getNodeError(nodeType, (NodeErrorResponse) errorResponse);
    }

    /* access modifiers changed from: package-private */
    public void onGetNodeInfoResponse(Document response, Class nodeType, IGetNodeCallback callback) {
        setDeviceIsAlive();
        this.mInvalidPIN = false;
        this.mNumTimeouts = 0;
        ErrorResponse.FSStatusCode status = RadioHttpUtil.getStatus(response, true);
        if (status == ErrorResponse.FSStatusCode.FS_OK) {
            NodeInfo result = null;
            if (NodeDefs.IsListNode(nodeType).booleanValue()) {
                Node firstNode = response.getFirstChild();
                if (firstNode != null && firstNode.getNodeName().equals("fsapiResponse")) {
                    result = NodeDefs.GetNodeFromXml(nodeType, firstNode);
                }
            } else {
                NodeList nodes = response.getElementsByTagName("value");
                if (nodes.getLength() >= 1) {
                    result = NodeDefs.GetNodeFromXml(nodeType, nodes.item(0));
                }
            }
            if (result != null) {
                callback.getNodeResult(result);
            } else {
                callback.getNodeError(nodeType, new NodeErrorResponse(false, ErrorResponse.ErrorCode.ParseError, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null));
            }
        } else {
            callback.getNodeError(nodeType, new NodeErrorResponse(false, ErrorResponse.ErrorCode.FS_Error, status, (TransportErrorDetail) null));
        }
    }

    /* access modifiers changed from: protected */
    public void setNodeInternal(NodeInfo node, boolean synchronous, ISetNodeCallback callback) {
        Object encode;
        if (node instanceof NodeU8) {
            encode = ((NodeU8) node).getValue();
        } else if (node instanceof NodeU16) {
            encode = ((NodeU16) node).getValue();
        } else if (node instanceof NodeU32) {
            encode = ((NodeU32) node).getValue();
        } else if (node instanceof NodeS8) {
            encode = ((NodeS8) node).getValue();
        } else if (node instanceof NodeS16) {
            encode = ((NodeS16) node).getValue();
        } else if (node instanceof NodeS32) {
            encode = ((NodeS32) node).getValue();
        } else if (node instanceof NodeE8) {
            encode = ((NodeE8) node).getValue();
        } else if (node instanceof NodeB32) {
            encode = ((NodeB32) node).getValue();
        } else if (node instanceof NodeC) {
            encode = URLEncoder.encode(((NodeC) node).getValue());
        } else if (node instanceof NodeU) {
            encode = URLEncoder.encode(((NodeU) node).getValue());
        } else {
            callback.setNodeError(node, new NodeErrorResponse(false, ErrorResponse.ErrorCode.UnsupportedOperation, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null));
            return;
        }
        setNodeHelper(node, synchronous, callback, RadioHttpUtil.formAccessUrl(this.mApiBase.toString(), this.mPIN, "SET/" + NodeDefs.Instance().GetNodeName(node.getClass()), (String) null, "value=" + encode.toString()));
    }

    private void setNodeHelper(final NodeInfo node, boolean synchronous, final ISetNodeCallback callback, final String requestURL) {
        if (!this.mInvalidPIN || this.mAllowRequestsForInvalidPIN) {
            if (Looper.myLooper() != Looper.getMainLooper() || !synchronous) {
                NetRemote.log(LogLevel.Info, ">>> Requesting: " + requestURL + " synchronous: " + synchronous);
            } else {
                NetRemote.log(LogLevel.Error, ">>> MAIN THREAD Requesting: " + requestURL + " synchronous: " + true);
            }
            if (synchronous) {
                XmlSyncNodeResponse xmlSyncNodeResponse = new XmlSyncNodeRequest().doRequest(requestURL, false, this);
                if (xmlSyncNodeResponse.document != null) {
                    onSetNodeInfoResponse(xmlSyncNodeResponse.document, node, callback);
                } else {
                    onSetNodeInfoError(xmlSyncNodeResponse.errorResponse, callback, node, requestURL);
                }
            } else {
                new XmlAsyncNodeRequest().enqueue(requestURL, false, this, new IXmlAsyncNodeResponse() {
                    public void onResponse(Document document) {
                        RadioHttp.this.onSetNodeInfoResponse(document, node, callback);
                    }

                    public void onErrorResponse(ErrorResponse errorResponse) {
                        RadioHttp.this.onSetNodeInfoError(errorResponse, callback, node, requestURL);
                    }
                });
            }
        } else {
            notifyInvalidPINError(node, callback, requestURL);
        }
    }

    private void notifyInvalidPINError(NodeInfo node, ISetNodeCallback callback, String requestURL) {
        callback.setNodeError(node, getErrorResponseInvalidPIN(requestURL));
    }

    /* access modifiers changed from: package-private */
    public void onSetNodeInfoError(ErrorResponse error, ISetNodeCallback callback, NodeInfo node, String requestURL) {
        NetRemote.log(LogLevel.Error, "Request error: " + error + " " + requestURL);
        callback.setNodeError(node, (NodeErrorResponse) error);
    }

    /* access modifiers changed from: package-private */
    public void onSetNodeInfoResponse(Document response, NodeInfo node, ISetNodeCallback callback) {
        setDeviceIsAlive();
        this.mInvalidPIN = false;
        this.mNumTimeouts = 0;
        ErrorResponse.FSStatusCode status = RadioHttpUtil.getStatus(response, true);
        if (status == ErrorResponse.FSStatusCode.FS_OK) {
            callback.setNodeSuccess(node);
        } else {
            callback.setNodeError(node, new NodeErrorResponse(false, ErrorResponse.ErrorCode.FS_Error, status, (TransportErrorDetail) null));
        }
    }

    /* access modifiers changed from: protected */
    public void setNodesMultipleInternal(NodeInfo[] nodes, boolean synchronous, ISetNodesCallback callback) {
        setMultipleNodesHelper(nodes, synchronous, callback, getSetMultipleUri(nodes, callback));
    }

    private void setMultipleNodesHelper(final NodeInfo[] nodes, boolean synchronous, final ISetNodesCallback callback, final String requestURL) {
        if (!this.mInvalidPIN || this.mAllowRequestsForInvalidPIN) {
            if (Looper.myLooper() != Looper.getMainLooper() || !synchronous) {
                NetRemote.log(LogLevel.Info, ">>> Requesting: " + requestURL + " synchronous: " + synchronous);
            } else {
                NetRemote.log(LogLevel.Error, ">>> MAIN THREAD Requesting: " + requestURL + " synchronous: " + true);
            }
            if (synchronous) {
                XmlSyncNodeResponse xmlSyncNodeResponse = new XmlSyncNodeRequest().doRequest(requestURL, false, this);
                if (xmlSyncNodeResponse.document != null) {
                    onSetMultipleNodesInfoResponse(xmlSyncNodeResponse.document, nodes, callback);
                } else {
                    onSetMultipleNodesInfoError(xmlSyncNodeResponse.errorResponse, callback, nodes, requestURL);
                }
            } else {
                new XmlAsyncNodeRequest().enqueue(requestURL, false, this, new IXmlAsyncNodeResponse() {
                    public void onResponse(Document document) {
                        RadioHttp.this.onSetMultipleNodesInfoResponse(document, nodes, callback);
                    }

                    public void onErrorResponse(ErrorResponse errorResponse) {
                        RadioHttp.this.onSetMultipleNodesInfoError(errorResponse, callback, nodes, requestURL);
                    }
                });
            }
        } else {
            notifyInvalidPINError(nodes, callback, requestURL);
        }
    }

    private void notifyInvalidPINError(NodeInfo[] nodes, ISetNodesCallback callback, String requestURL) {
        callback.onResult(getAllNodeErrors(nodes, getErrorResponseInvalidPIN(requestURL)));
    }

    /* access modifiers changed from: package-private */
    public void onSetMultipleNodesInfoResponse(Document response, NodeInfo[] nodes, ISetNodesCallback callback) {
        setDeviceIsAlive();
        this.mInvalidPIN = false;
        this.mNumTimeouts = 0;
        Map<Class, NodeResponse> nodeResponseMap = new HashMap<>();
        NodeList nodesXML = response.getElementsByTagName("fsapiResponse");
        if (nodesXML.getLength() > 0) {
            for (int i = 0; i < nodesXML.getLength(); i++) {
                addNodeResponses(nodes, nodesXML.item(i), nodeResponseMap);
            }
        } else {
            nodeResponseMap = null;
        }
        if (nodeResponseMap != null) {
            callback.onResult(nodeResponseMap);
        } else {
            callback.onResult(getAllNodeErrors(nodes, RadioHttpUtil.getNodeDoesNotExistError()));
        }
    }

    private void addNodeResponses(NodeInfo[] nodes, Node nodeResponseXML, Map<Class, NodeResponse> nodeResponseMap) {
        String responseNodeName = RadioHttpUtil.getNodeNameFromXML(nodeResponseXML);
        ErrorResponse.FSStatusCode status = RadioHttpUtil.getStatusCodeFromXML(nodeResponseXML);
        NodeInfo node = RadioHttpUtil.getNodeInfo(nodes, responseNodeName);
        if (node == null) {
            return;
        }
        if (status == ErrorResponse.FSStatusCode.FS_OK) {
            NodeResponse nodeResponse = new NodeResponse();
            nodeResponse.mType = NodeResponse.NodeResponseType.NODE;
            nodeResponse.mNodeInfo = node;
            nodeResponseMap.put(node.getClass(), nodeResponse);
            return;
        }
        NetRemote.log(LogLevel.Error, "setNodesMultipleInternal Error " + responseNodeName + " status: " + status);
        nodeResponseMap.put(node.getClass(), getNodeResponseError(status));
    }

    /* access modifiers changed from: package-private */
    public void onSetMultipleNodesInfoError(ErrorResponse errorResponse, ISetNodesCallback callback, NodeInfo[] nodes, String requestURL) {
        NetRemote.log(LogLevel.Error, "Request error: " + errorResponse + " " + requestURL);
        callback.onResult(getAllNodeErrors(nodes, (NodeErrorResponse) errorResponse));
    }

    private String getSetMultipleUri(NodeInfo[] nodes, ISetNodesCallback callback) {
        Object encode;
        String nodesQueryParams = "";
        for (NodeInfo node : nodes) {
            if (node instanceof NodeU8) {
                encode = ((NodeU8) node).getValue();
            } else if (node instanceof NodeU16) {
                encode = ((NodeU16) node).getValue();
            } else if (node instanceof NodeU32) {
                encode = ((NodeU32) node).getValue();
            } else if (node instanceof NodeS8) {
                encode = ((NodeS8) node).getValue();
            } else if (node instanceof NodeS16) {
                encode = ((NodeS16) node).getValue();
            } else if (node instanceof NodeS32) {
                encode = ((NodeS32) node).getValue();
            } else if (node instanceof NodeE8) {
                encode = ((NodeE8) node).getValue();
            } else if (node instanceof NodeB32) {
                encode = ((NodeB32) node).getValue();
            } else if (node instanceof NodeC) {
                encode = URLEncoder.encode(((NodeC) node).getValue());
            } else if (node instanceof NodeU) {
                encode = URLEncoder.encode(((NodeU) node).getValue());
            } else {
                callback.onResult(getAllNodeErrors(nodes, new NodeErrorResponse(false, ErrorResponse.ErrorCode.UnsupportedOperation, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null)));
                return null;
            }
            nodesQueryParams = nodesQueryParams + "node=" + NodeDefs.Instance().GetNodeName(node.getClass()) + "&value=" + encode.toString() + "&";
        }
        return RadioHttpUtil.formAccessUrl(this.mApiBase.toString(), this.mPIN, "SET_MULTIPLE", (String) null, nodesQueryParams);
    }

    public String getFriendlyName() {
        if (this.mFriendlyName != null) {
            return this.mFriendlyName;
        }
        return "WiFi radio";
    }

    public void setFriendlyName(String newName) {
        this.mFriendlyName = newName;
    }

    public String getDetailDescription() {
        return "Radio at " + this.mApiBase.getHost();
    }

    public String getIpAddress() {
        return this.mApiBase.getHost();
    }

    public String getDDXMLLocation() {
        return this.mDeviceInfoLocation;
    }

    public void setDDXMLLocation(String ddxmlLocation) {
        this.mDeviceInfoLocation = ddxmlLocation;
    }

    public String getSN() {
        return this.mSN;
    }

    public String getUDN() {
        return this.mUDN;
    }

    public boolean isMultiroomCapable() {
        return this.mIsMultiroomCapable;
    }

    public String getMultiroomVersion() {
        return this.mMultiroomVersion;
    }

    public boolean isSG() {
        return this.mIsSG;
    }

    public boolean isStereoCapable() {
        return this.mIsStereoCapable;
    }

    public boolean hasGoogleCast() {
        return this.mHasGoogleCast;
    }

    public String getModelName() {
        return this.mModelName;
    }

    public String getModelNumber() {
        return this.mModelNumber;
    }

    public URI getImageURL() {
        return this.mImageURL;
    }

    public String getFirmwareVersion() {
        return this.mFirmwareVersion;
    }

    public boolean hasAVS() {
        return this.mHasAVS;
    }

    public boolean requiresPIN() {
        return true;
    }

    public void pause() {
        if (this.mNotificationMonitor != null) {
            this.mNotificationMonitor.Pause();
            for (IRadioNotificationState item : this.mNotificationState) {
                item.onChange(true);
            }
        }
    }

    public void resume() {
        if (this.mNotificationMonitor != null) {
            this.mNotificationMonitor.Resume();
            for (IRadioNotificationState item : this.mNotificationState) {
                item.onChange(false);
            }
        }
    }

    public boolean addNotificationStateListener(IRadioNotificationState listener) {
        return !this.mNotificationState.contains(listener) && this.mNotificationState.add(listener);
    }

    public boolean removeNotificationStateListener(IRadioNotificationState listener) {
        return this.mNotificationState.remove(listener);
    }

    public String getSessionId() {
        return this.mSessionId;
    }

    public String getVendorID() {
        return this.mVendorID;
    }

    public String getApiBase() {
        return this.mApiBase.toString();
    }

    public int compareTo(Object another) {
        return compareToImpl((Radio) another);
    }

    public boolean getIsMinuet() {
        return this.mIsMinuet;
    }

    public boolean getIsVenice() {
        return this.mIsVenice;
    }
}
