package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysClockLocalDate extends NodeC implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.C8, 11));

    public String getName() {
        return "netRemote.sys.clock.localDate";
    }

    public long getAddress() {
        return 269513216;
    }

    public boolean IsCacheable() {
        return false;
    }

    public boolean IsNotifying() {
        return true;
    }

    public boolean IsReadOnly() {
        return false;
    }

    public NodeInfo.NodePrototype getPrototype() {
        return Prototype;
    }

    public BaseSysClockLocalDate(String value) {
        super(11, value);
    }

    BaseSysClockLocalDate() {
    }
}
