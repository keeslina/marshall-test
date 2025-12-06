package com.frontier_silicon.NetRemoteLib.Radio;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public interface IGetNodeCallback {
    void getNodeError(Class cls, NodeErrorResponse nodeErrorResponse);

    void getNodeResult(NodeInfo nodeInfo);
}
