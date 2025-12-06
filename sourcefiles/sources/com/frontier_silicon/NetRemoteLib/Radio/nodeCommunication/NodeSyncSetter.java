package com.frontier_silicon.NetRemoteLib.Radio.nodeCommunication;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Radio.ISetNodeCallback;
import com.frontier_silicon.NetRemoteLib.Radio.NodeErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;

public class NodeSyncSetter {
    public NodeErrorResponse mErrorResponse;
    private NodeInfo mNodeInfo;
    private Radio mRadio;
    public boolean mResult;

    public NodeSyncSetter(Radio radio, NodeInfo nodeInfo) {
        this.mRadio = radio;
        this.mNodeInfo = nodeInfo;
    }

    public boolean set() {
        if (this.mRadio == null) {
            dispose();
            this.mResult = false;
            return false;
        }
        this.mRadio.setNode(this.mNodeInfo, true, new ISetNodeCallback() {
            public void setNodeSuccess(NodeInfo node) {
                FsLogger.log("setNodeSuccess: " + node.getName() + " value= " + node.toString());
                NodeSyncSetter.this.mResult = true;
            }

            public void setNodeError(NodeInfo node, NodeErrorResponse error) {
                FsLogger.log("setNodeError: " + node.getName() + " err= " + error.toString(), LogLevel.Error);
                NodeSyncSetter.this.mResult = false;
                NodeSyncSetter.this.mErrorResponse = error;
            }
        });
        dispose();
        return this.mResult;
    }

    private void dispose() {
        this.mRadio = null;
        this.mNodeInfo = null;
    }
}
