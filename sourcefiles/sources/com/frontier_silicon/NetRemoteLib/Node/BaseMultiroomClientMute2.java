package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseMultiroomClientMute2 extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        NOT_MUTE,
        MUTE
    }

    public String getName() {
        return "netRemote.multiroom.client.mute2";
    }

    public long getAddress() {
        return 278137600;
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

    public BaseMultiroomClientMute2(Long value) {
        super(value);
    }

    BaseMultiroomClientMute2() {
    }

    public BaseMultiroomClientMute2(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case NOT_MUTE:
                return 0L;
            case MUTE:
                return 1L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.NOT_MUTE;
            case 1:
                return Ord.MUTE;
            default:
                return null;
        }
    }
}
