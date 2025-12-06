package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseMultichannelSystemAddsecondary extends NodeC implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.C8, 256));

    public String getName() {
        return "netRemote.multichannel.system.addsecondary";
    }

    public long getAddress() {
        return 282133248;
    }

    public boolean IsCacheable() {
        return false;
    }

    public boolean IsNotifying() {
        return false;
    }

    public boolean IsReadOnly() {
        return false;
    }

    public NodeInfo.NodePrototype getPrototype() {
        return Prototype;
    }

    public BaseMultichannelSystemAddsecondary(String value) {
        super(256, value);
    }

    BaseMultichannelSystemAddsecondary() {
    }
}
