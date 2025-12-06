package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseMultiroomSinglegroupState extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        SINGLE,
        MULTIROOM
    }

    public String getName() {
        return "netRemote.multiroom.singlegroup.state";
    }

    public long getAddress() {
        return 278200576;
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

    public BaseMultiroomSinglegroupState(Long value) {
        super(value);
    }

    BaseMultiroomSinglegroupState() {
    }

    public BaseMultiroomSinglegroupState(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case SINGLE:
                return 0L;
            case MULTIROOM:
                return 1L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.SINGLE;
            case 1:
                return Ord.MULTIROOM;
            default:
                return null;
        }
    }
}
