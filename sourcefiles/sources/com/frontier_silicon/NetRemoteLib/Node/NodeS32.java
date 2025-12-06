package com.frontier_silicon.NetRemoteLib.Node;

import org.xbill.DNS.TTL;

public abstract class NodeS32 extends NodeInteger {
    protected NodeS32(Long value) {
        super(value, TTL.MAX_VALUE, -2147483647L);
    }

    NodeS32() {
    }
}
