package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseNavAmazonMpSetRating extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        POSITIVE,
        NEGATIVE
    }

    public String getName() {
        return "netRemote.nav.amazonMpSetRating";
    }

    public long getAddress() {
        return 270626816;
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

    public BaseNavAmazonMpSetRating(Long value) {
        super(value);
    }

    BaseNavAmazonMpSetRating() {
    }

    public BaseNavAmazonMpSetRating(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case POSITIVE:
                return 0L;
            case NEGATIVE:
                return 1L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.POSITIVE;
            case 1:
                return Ord.NEGATIVE;
            default:
                return null;
        }
    }
}
