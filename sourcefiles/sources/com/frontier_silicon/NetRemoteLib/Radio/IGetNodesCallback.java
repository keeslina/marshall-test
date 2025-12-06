package com.frontier_silicon.NetRemoteLib.Radio;

import java.util.Map;

public interface IGetNodesCallback {
    void onResult(Map<Class, NodeResponse> map);
}
