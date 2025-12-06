package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysNetWlanWpsPinRead extends NodeC implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.C8, 9));

    public String getName() {
        return "netRemote.sys.net.wlan.wpsPinRead";
    }

    public long getAddress() {
        return 269509133;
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

    public BaseSysNetWlanWpsPinRead(String value) {
        super(9, value);
    }

    BaseSysNetWlanWpsPinRead() {
    }
}
