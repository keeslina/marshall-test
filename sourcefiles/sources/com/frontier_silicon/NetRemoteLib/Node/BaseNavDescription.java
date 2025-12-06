package com.frontier_silicon.NetRemoteLib.Node;

import android.support.v4.app.FragmentTransaction;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseNavDescription extends NodeC implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.C8, FragmentTransaction.TRANSIT_FRAGMENT_OPEN));

    public String getName() {
        return "netRemote.nav.description";
    }

    public long getAddress() {
        return 270602240;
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

    public BaseNavDescription(String value) {
        super(4097, value);
    }

    BaseNavDescription() {
    }
}
