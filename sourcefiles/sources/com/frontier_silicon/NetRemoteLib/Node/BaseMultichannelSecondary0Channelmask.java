package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseMultichannelSecondary0Channelmask extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        NONE,
        LEFT,
        RIGHT,
        STEREO
    }

    public String getName() {
        return "netRemote.multichannel.secondary0.channelmask";
    }

    public long getAddress() {
        return 282263808;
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

    public BaseMultichannelSecondary0Channelmask(Long value) {
        super(value);
    }

    BaseMultichannelSecondary0Channelmask() {
    }

    public BaseMultichannelSecondary0Channelmask(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case NONE:
                return 0L;
            case LEFT:
                return 1L;
            case RIGHT:
                return 2L;
            case STEREO:
                return 3L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.NONE;
            case 1:
                return Ord.LEFT;
            case 2:
                return Ord.RIGHT;
            case 3:
                return Ord.STEREO;
            default:
                return null;
        }
    }
}
