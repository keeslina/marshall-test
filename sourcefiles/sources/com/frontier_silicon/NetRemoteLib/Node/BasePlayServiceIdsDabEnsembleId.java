package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BasePlayServiceIdsDabEnsembleId extends NodeU16 implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.U16));

    public String getName() {
        return "netRemote.play.serviceIds.dabEnsembleId";
    }

    public long getAddress() {
        return 271642672;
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

    public BasePlayServiceIdsDabEnsembleId(Long value) {
        super(value);
    }

    BasePlayServiceIdsDabEnsembleId() {
    }
}
