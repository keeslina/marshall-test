package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysNetWlanSetFccTestTxDataPattern extends NodeU32 implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.U32));

    public String getName() {
        return "netRemote.sys.net.wlan.setFccTestTxDataPattern";
    }

    public long getAddress() {
        return 269509137;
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

    public BaseSysNetWlanSetFccTestTxDataPattern(Long value) {
        super(value);
    }

    BaseSysNetWlanSetFccTestTxDataPattern() {
    }
}
