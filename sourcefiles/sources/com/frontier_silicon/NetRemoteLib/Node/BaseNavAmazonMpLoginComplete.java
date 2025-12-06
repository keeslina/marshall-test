package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseNavAmazonMpLoginComplete extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        FALSE,
        TRUE
    }

    public String getName() {
        return "netRemote.nav.amazonMpLoginComplete";
    }

    public long getAddress() {
        return 270618624;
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

    public BaseNavAmazonMpLoginComplete(Long value) {
        super(value);
    }

    BaseNavAmazonMpLoginComplete() {
    }

    public BaseNavAmazonMpLoginComplete(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case FALSE:
                return 0L;
            case TRUE:
                return 1L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.FALSE;
            case 1:
                return Ord.TRUE;
            default:
                return null;
        }
    }
}
