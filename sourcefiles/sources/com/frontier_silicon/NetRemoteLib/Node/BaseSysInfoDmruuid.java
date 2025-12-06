package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import org.xbill.DNS.WKSRecord;

public class BaseSysInfoDmruuid extends NodeC implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.C8, WKSRecord.Service.PWDGEN));

    public String getName() {
        return "netRemote.sys.info.dmruuid";
    }

    public long getAddress() {
        return 269488224;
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

    public BaseSysInfoDmruuid(String value) {
        super(129, value);
    }

    BaseSysInfoDmruuid() {
    }
}
