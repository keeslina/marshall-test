package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.BaseSysClockSource;

public class NodeSysClockSource extends BaseSysClockSource {
    public NodeSysClockSource(Long value) {
        super(value);
    }

    public NodeSysClockSource(BaseSysClockSource.Ord value) {
        super(value);
    }
}
