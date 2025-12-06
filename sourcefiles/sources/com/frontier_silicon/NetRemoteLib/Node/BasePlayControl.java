package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BasePlayControl extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        STOP,
        PLAY,
        PAUSE,
        NEXT,
        PREVIOUS
    }

    public String getName() {
        return "netRemote.play.control";
    }

    public long getAddress() {
        return 271601664;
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

    public BasePlayControl(Long value) {
        super(value);
    }

    BasePlayControl() {
    }

    public BasePlayControl(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case STOP:
                return 0L;
            case PLAY:
                return 1L;
            case PAUSE:
                return 2L;
            case NEXT:
                return 3L;
            case PREVIOUS:
                return 4L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.STOP;
            case 1:
                return Ord.PLAY;
            case 2:
                return Ord.PAUSE;
            case 3:
                return Ord.NEXT;
            case 4:
                return Ord.PREVIOUS;
            default:
                return null;
        }
    }
}
