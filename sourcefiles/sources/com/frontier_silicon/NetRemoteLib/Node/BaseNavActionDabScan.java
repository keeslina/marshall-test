package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseNavActionDabScan extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        IDLE,
        SCAN
    }

    public String getName() {
        return "netRemote.nav.action.dabScan";
    }

    public long getAddress() {
        return 270573648;
    }

    public boolean IsCacheable() {
        return false;
    }

    public boolean IsNotifying() {
        return true;
    }

    public boolean IsReadOnly() {
        return false;
    }

    public NodeInfo.NodePrototype getPrototype() {
        return Prototype;
    }

    public BaseNavActionDabScan(Long value) {
        super(value);
    }

    BaseNavActionDabScan() {
    }

    public BaseNavActionDabScan(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case IDLE:
                return 0L;
            case SCAN:
                return 1L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.IDLE;
            case 1:
                return Ord.SCAN;
            default:
                return null;
        }
    }
}
