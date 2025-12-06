package com.frontier_silicon.NetRemoteLib.Radio.nodeCommunication;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Radio.IGetNodeCallback;
import com.frontier_silicon.NetRemoteLib.Radio.NodeErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;

public class NodeSyncGetter {
    public NodeErrorResponse mErrorResponse;
    private boolean mForceUncached;
    private Class mNodeClass;
    private Radio mRadio;
    NodeInfo mResult;

    public NodeSyncGetter(Radio radio, Class nodeClass, boolean forceUncached) {
        this.mRadio = radio;
        this.mNodeClass = nodeClass;
        this.mForceUncached = forceUncached;
    }

    public NodeInfo get() {
        if (this.mRadio == null) {
            FsLogger.log("getNodeInfo: radio is null", LogLevel.Error);
            dispose();
            return null;
        }
        this.mRadio.getNode(this.mNodeClass, true, this.mForceUncached, new IGetNodeCallback() {
            public void getNodeResult(NodeInfo node) {
                NodeSyncGetter.this.mResult = node;
                FsLogger.log("getNodeResult: " + node.getName() + " value= " + node.toString());
            }

            public void getNodeError(Class nodeType, NodeErrorResponse error) {
                NodeSyncGetter.this.mResult = null;
                NodeSyncGetter.this.mErrorResponse = error;
                FsLogger.log("getNodeError: " + nodeType.toString() + " err= " + error.toString(), LogLevel.Error);
            }
        });
        NodeInfo nodeInfo = this.mResult;
        dispose();
        return nodeInfo;
    }

    private void dispose() {
        this.mRadio = null;
        this.mNodeClass = null;
        this.mResult = null;
    }
}
