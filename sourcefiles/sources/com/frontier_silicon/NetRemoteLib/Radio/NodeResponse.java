package com.frontier_silicon.NetRemoteLib.Radio;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class NodeResponse {
    public NodeErrorResponse mError;
    public NodeInfo mNodeInfo;
    public NodeResponseType mType;

    public enum NodeResponseType {
        NODE,
        ERROR
    }
}
