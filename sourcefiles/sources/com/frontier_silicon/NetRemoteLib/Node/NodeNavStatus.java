package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.BaseNavStatus;

public class NodeNavStatus extends BaseNavStatus {
    public NodeNavStatus(Long value) {
        super(value);
    }

    public NodeNavStatus(BaseNavStatus.Ord value) {
        super(value);
    }
}
