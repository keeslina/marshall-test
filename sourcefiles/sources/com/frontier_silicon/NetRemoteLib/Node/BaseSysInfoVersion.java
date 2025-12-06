package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import org.xbill.DNS.WKSRecord;

public class BaseSysInfoVersion extends NodeC implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.C8, WKSRecord.Service.PWDGEN));

    public String getName() {
        return "netRemote.sys.info.version";
    }

    public long getAddress() {
        return 269488160;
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

    public BaseSysInfoVersion(String value) {
        super(129, value);
    }

    BaseSysInfoVersion() {
    }
}
