package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BasePlayServiceIdsEcc extends NodeU8 implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.U8));

    public String getName() {
        return "netRemote.play.serviceIds.ecc";
    }

    public long getAddress() {
        return 271642640;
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

    public BasePlayServiceIdsEcc(Long value) {
        super(value);
    }

    BasePlayServiceIdsEcc() {
    }
}
