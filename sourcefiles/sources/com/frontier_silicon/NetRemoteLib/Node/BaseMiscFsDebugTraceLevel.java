package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseMiscFsDebugTraceLevel extends NodeU8 implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.U8));

    public String getName() {
        return "netRemote.misc.fsDebug.traceLevel";
    }

    public long getAddress() {
        return 272761344;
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

    public BaseMiscFsDebugTraceLevel(Long value) {
        super(value);
    }

    BaseMiscFsDebugTraceLevel() {
    }
}
