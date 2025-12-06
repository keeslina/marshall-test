package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseNavStatus extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        WAITING,
        READY,
        FAIL,
        FATAL_ERR,
        READY_ROOT
    }

    public String getName() {
        return "netRemote.nav.status";
    }

    public long getAddress() {
        return 270544896;
    }

    public boolean IsCacheable() {
        return false;
    }

    public boolean IsNotifying() {
        return true;
    }

    public boolean IsReadOnly() {
        return true;
    }

    public NodeInfo.NodePrototype getPrototype() {
        return Prototype;
    }

    public BaseNavStatus(Long value) {
        super(value);
    }

    BaseNavStatus() {
    }

    public BaseNavStatus(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case WAITING:
                return 0L;
            case READY:
                return 1L;
            case FAIL:
                return 2L;
            case FATAL_ERR:
                return 3L;
            case READY_ROOT:
                return 4L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.WAITING;
            case 1:
                return Ord.READY;
            case 2:
                return Ord.FAIL;
            case 3:
                return Ord.FATAL_ERR;
            case 4:
                return Ord.READY_ROOT;
            default:
                return null;
        }
    }
}
