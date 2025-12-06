package com.frontier_silicon.NetRemoteLib.Node;

public abstract class NodeU32 extends NodeInteger {
    protected NodeU32(Long value) {
        super(value, 4294967295L, 0);
    }

    NodeU32() {
    }
}
