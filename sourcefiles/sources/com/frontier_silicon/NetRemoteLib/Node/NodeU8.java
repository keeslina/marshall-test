package com.frontier_silicon.NetRemoteLib.Node;

public abstract class NodeU8 extends NodeInteger {
    protected NodeU8(Long value) {
        super(value, 255, 0);
    }

    NodeU8() {
    }
}
