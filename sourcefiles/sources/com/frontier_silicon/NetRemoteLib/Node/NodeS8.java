package com.frontier_silicon.NetRemoteLib.Node;

public abstract class NodeS8 extends NodeInteger {
    protected NodeS8(Long value) {
        super(value, 127, -127);
    }

    NodeS8() {
    }
}
