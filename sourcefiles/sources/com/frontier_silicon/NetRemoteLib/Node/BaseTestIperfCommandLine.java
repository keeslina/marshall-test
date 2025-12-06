package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseTestIperfCommandLine extends NodeC implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.C8, 256));

    public String getName() {
        return "netRemote.test.iperf.commandLine";
    }

    public long getAddress() {
        return 275841280;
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

    public BaseTestIperfCommandLine(String value) {
        super(256, value);
    }

    BaseTestIperfCommandLine() {
    }
}
