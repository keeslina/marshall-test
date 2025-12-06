package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysCapsExtStaticDelayMax extends NodeU32 implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.U32));

    public String getName() {
        return "netRemote.sys.caps.extStaticDelayMax";
    }

    public long getAddress() {
        return 269494272;
    }

    public boolean IsCacheable() {
        return true;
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

    public BaseSysCapsExtStaticDelayMax(Long value) {
        super(value);
    }

    BaseSysCapsExtStaticDelayMax() {
    }
}
