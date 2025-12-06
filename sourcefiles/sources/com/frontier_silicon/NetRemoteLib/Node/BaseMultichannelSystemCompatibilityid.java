package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseMultichannelSystemCompatibilityid extends NodeC implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.C8, 256));

    public String getName() {
        return "netRemote.multichannel.system.compatibilityid";
    }

    public long getAddress() {
        return 282134272;
    }

    public boolean IsCacheable() {
        return false;
    }

    public boolean IsNotifying() {
        return false;
    }

    public boolean IsReadOnly() {
        return true;
    }

    public NodeInfo.NodePrototype getPrototype() {
        return Prototype;
    }

    public BaseMultichannelSystemCompatibilityid(String value) {
        super(256, value);
    }

    BaseMultichannelSystemCompatibilityid() {
    }
}
