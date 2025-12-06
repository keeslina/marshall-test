package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseMultiroomGroupStreamable extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        FALSE,
        TRUE
    }

    public String getName() {
        return "netRemote.multiroom.group.streamable";
    }

    public long getAddress() {
        return 277940480;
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

    public BaseMultiroomGroupStreamable(Long value) {
        super(value);
    }

    BaseMultiroomGroupStreamable() {
    }

    public BaseMultiroomGroupStreamable(Ord value) {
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
