package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysIsuControl extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        IDLE,
        UPDATE_FIRMWARE,
        CHECK_FOR_UPDATE
    }

    public String getName() {
        return "netRemote.sys.isu.control";
    }

    public long getAddress() {
        return 269517312;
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

    public BaseSysIsuControl(Long value) {
        super(value);
    }

    BaseSysIsuControl() {
    }

    public BaseSysIsuControl(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case IDLE:
                return 0L;
            case UPDATE_FIRMWARE:
                return 1L;
            case CHECK_FOR_UPDATE:
                return 2L;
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
                return Ord.UPDATE_FIRMWARE;
            case 2:
                return Ord.CHECK_FOR_UPDATE;
            default:
                return null;
        }
    }
}
