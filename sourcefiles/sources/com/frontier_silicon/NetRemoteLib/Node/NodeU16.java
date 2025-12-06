package com.frontier_silicon.NetRemoteLib.Node;

public abstract class NodeU16 extends NodeInteger {
    protected NodeU16(Long value) {
        super(value, 65535, 0);
    }

    NodeU16() {
    }
}
