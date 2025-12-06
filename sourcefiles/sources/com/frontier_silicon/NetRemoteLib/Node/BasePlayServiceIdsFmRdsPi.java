package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BasePlayServiceIdsFmRdsPi extends NodeU16 implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.U16));

    public String getName() {
        return "netRemote.play.serviceIds.fmRdsPi";
    }

    public long getAddress() {
        return 271642656;
    }

    public boolean IsCacheable() {
        return true;
    }

    public boolean IsNotifying() {
        return true;
    }

    public boolean IsReadOnly() {
        return true;
    }

    public NodeInfo.NodePrototype getPrototype() {
        return Prototype;
    }

    public BasePlayServiceIdsFmRdsPi(Long value) {
        super(value);
    }

    BasePlayServiceIdsFmRdsPi() {
    }
}
