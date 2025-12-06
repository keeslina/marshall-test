package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysIsuState extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        IDLE,
        CHECK_IN_PROGRESS,
        UPDATE_AVAILABLE,
        UPDATE_NOT_AVAILABLE,
        CHECK_FAILED
    }

    public String getName() {
        return "netRemote.sys.isu.state";
    }

    public long getAddress() {
        return 269517056;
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

    public BaseSysIsuState(Long value) {
        super(value);
    }

    BaseSysIsuState() {
    }

    public BaseSysIsuState(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case IDLE:
                return 0L;
            case CHECK_IN_PROGRESS:
                return 1L;
            case UPDATE_AVAILABLE:
                return 2L;
            case UPDATE_NOT_AVAILABLE:
                return 3L;
            case CHECK_FAILED:
                return 4L;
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
                return Ord.CHECK_IN_PROGRESS;
            case 2:
                return Ord.UPDATE_AVAILABLE;
            case 3:
                return Ord.UPDATE_NOT_AVAILABLE;
            case 4:
                return Ord.CHECK_FAILED;
            default:
                return null;
        }
    }
}
