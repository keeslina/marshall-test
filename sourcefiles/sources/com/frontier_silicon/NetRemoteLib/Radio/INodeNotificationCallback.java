package com.frontier_silicon.NetRemoteLib.Radio;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public interface INodeNotificationCallback {
    void onNodeUpdated(NodeInfo nodeInfo);
}
