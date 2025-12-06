package com.frontier_silicon.NetRemoteLib.Radio;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public interface ISetNodeCallback {
    void setNodeError(NodeInfo nodeInfo, NodeErrorResponse nodeErrorResponse);

    void setNodeSuccess(NodeInfo nodeInfo);
}
