package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysInfoRadioId extends NodeC implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.C8, 18));

    public String getName() {
        return "netRemote.sys.info.radioId";
    }

    public long getAddress() {
        return 269488176;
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

    public BaseSysInfoRadioId(String value) {
        super(18, value);
    }

    BaseSysInfoRadioId() {
    }
}
