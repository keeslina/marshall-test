package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysNetWlanConnectedSSID extends NodeU implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.U8, 32));

    public String getName() {
        return "netRemote.sys.net.wlan.connectedSSID";
    }

    public long getAddress() {
        return 269509128;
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

    public BaseSysNetWlanConnectedSSID(String value) {
        super(32, value);
    }

    BaseSysNetWlanConnectedSSID() {
    }
}
