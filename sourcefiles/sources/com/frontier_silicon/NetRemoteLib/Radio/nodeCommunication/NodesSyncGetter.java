package com.frontier_silicon.NetRemoteLib.Radio.nodeCommunication;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Radio.IGetNodesCallback;
import com.frontier_silicon.NetRemoteLib.Radio.NodeErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.NodeResponse;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import java.util.HashMap;
import java.util.Map;

public class NodesSyncGetter {
    private boolean mForceUncached;
    Map<Class, NodeInfo> mGenericNodesMap = new HashMap();
    private Class[] mNodes;
    private Radio mRadio;
    public Map<Class, NodeErrorResponse> nodesErrorMap = new HashMap();

    public NodesSyncGetter(Radio radio, Class[] nodes, boolean forceUncached) {
        this.mRadio = radio;
        this.mNodes = nodes;
        this.mForceUncached = forceUncached;
    }

    public Map<Class, NodeInfo> get() {
        if (this.mRadio == null) {
            FsLogger.log("get: radio is null", LogLevel.Error);
            dispose();
            return null;
        }
        this.mRadio.getNodes(this.mNodes, true, this.mForceUncached, new IGetNodesCallback() {
            public void onResult(Map<Class, NodeResponse> nodeResponses) {
                for (Class key : nodeResponses.keySet()) {
                    NodeResponse response = nodeResponses.get(key);
                    if (response.mType == NodeResponse.NodeResponseType.NODE) {
                        NodesSyncGetter.this.mGenericNodesMap.put(key, response.mNodeInfo);
                    } else {
                        NodesSyncGetter.this.nodesErrorMap.put(key, response.mError);
                        FsLogger.log("GetNodesResult: Error " + key + " " + response.mError, LogLevel.Error);
                    }
                }
                for (NodeInfo node : NodesSyncGetter.this.mGenericNodesMap.values()) {
                    FsLogger.log("GetNodesResult: " + node.getName() + " value= " + node.toString());
                }
            }
        });
        Map<Class, NodeInfo> map = this.mGenericNodesMap;
        dispose();
        return map;
    }

    private void dispose() {
        this.mRadio = null;
        this.mNodes = null;
        this.mGenericNodesMap = null;
    }
}
