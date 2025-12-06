package com.frontier_silicon.NetRemoteLib.Node;

public abstract class NodeS16 extends NodeInteger {
    protected NodeS16(Long value) {
        super(value, 32767, -32767);
    }

    NodeS16() {
    }
}
