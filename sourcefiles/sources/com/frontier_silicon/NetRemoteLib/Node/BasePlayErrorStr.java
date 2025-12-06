package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BasePlayErrorStr extends NodeC implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.C8, 128));

    public String getName() {
        return "netRemote.play.errorStr";
    }

    public long getAddress() {
        return 271593472;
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

    public BasePlayErrorStr(String value) {
        super(128, value);
    }

    BasePlayErrorStr() {
    }
}
