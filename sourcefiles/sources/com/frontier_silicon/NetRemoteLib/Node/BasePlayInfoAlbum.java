package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import org.xbill.DNS.WKSRecord;

public class BasePlayInfoAlbum extends NodeC implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.C8, WKSRecord.Service.PWDGEN));

    public String getName() {
        return "netRemote.play.info.album";
    }

    public long getAddress() {
        return 271597648;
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

    public BasePlayInfoAlbum(String value) {
        super(129, value);
    }

    BasePlayInfoAlbum() {
    }
}
