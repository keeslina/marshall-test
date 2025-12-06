package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysRsaStatus extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        GENERATION_IN_PROGRESS,
        KEY_AVAILABLE
    }

    public String getName() {
        return "netRemote.sys.rsa.status";
    }

    public long getAddress() {
        return 269525248;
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

    public BaseSysRsaStatus(Long value) {
        super(value);
    }

    BaseSysRsaStatus() {
    }

    public BaseSysRsaStatus(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case GENERATION_IN_PROGRESS:
                return 0L;
            case KEY_AVAILABLE:
                return 1L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.GENERATION_IN_PROGRESS;
            case 1:
                return Ord.KEY_AVAILABLE;
            default:
                return null;
        }
    }
}
