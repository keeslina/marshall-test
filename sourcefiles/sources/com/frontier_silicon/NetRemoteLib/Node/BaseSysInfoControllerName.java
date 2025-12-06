package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import org.xbill.DNS.WKSRecord;

public class BaseSysInfoControllerName extends NodeC implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.C8, WKSRecord.Service.PWDGEN));

    public String getName() {
        return "netRemote.sys.info.controllerName";
    }

    public long getAddress() {
        return 269488208;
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

    public BaseSysInfoControllerName(String value) {
        super(129, value);
    }

    BaseSysInfoControllerName() {
    }
}
