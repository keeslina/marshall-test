package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BasePlayShuffleStatus extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        OK,
        SHUFFLING,
        TOO_MANY_ITEMS,
        UNSUPPORTED
    }

    public String getName() {
        return "netRemote.play.shuffleStatus";
    }

    public long getAddress() {
        return 271646720;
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

    public BasePlayShuffleStatus(Long value) {
        super(value);
    }

    BasePlayShuffleStatus() {
    }

    public BasePlayShuffleStatus(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case OK:
                return 0L;
            case SHUFFLING:
                return 1L;
            case TOO_MANY_ITEMS:
                return 2L;
            case UNSUPPORTED:
                return 3L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.OK;
            case 1:
                return Ord.SHUFFLING;
            case 2:
                return Ord.TOO_MANY_ITEMS;
            case 3:
                return Ord.UNSUPPORTED;
            default:
                return null;
        }
    }
}
