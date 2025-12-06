package com.frontier_silicon.NetRemoteLib.Radio;

import java.util.Map;

public interface ISetNodesCallback {
    void onResult(Map<Class, NodeResponse> map);
}
