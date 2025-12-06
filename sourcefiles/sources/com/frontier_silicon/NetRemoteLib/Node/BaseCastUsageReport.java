package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseCastUsageReport extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        INACTIVE,
        ACTIVE
    }

    public String getName() {
        return "netRemote.cast.usageReport";
    }

    public long getAddress() {
        return 281026560;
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

    public BaseCastUsageReport(Long value) {
        super(value);
    }

    BaseCastUsageReport() {
    }

    public BaseCastUsageReport(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case INACTIVE:
                return 0L;
            case ACTIVE:
                return 1L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.INACTIVE;
            case 1:
                return Ord.ACTIVE;
            default:
                return null;
        }
    }
}
