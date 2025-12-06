package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BasePlayStatus extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        IDLE,
        BUFFERING,
        PLAYING,
        PAUSED,
        REBUFFERING,
        ERROR,
        STOPPED,
        ERROR_POPUP
    }

    public String getName() {
        return "netRemote.play.status";
    }

    public long getAddress() {
        return 271585280;
    }

    public boolean IsCacheable() {
        return true;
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

    public BasePlayStatus(Long value) {
        super(value);
    }

    BasePlayStatus() {
    }

    public BasePlayStatus(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case IDLE:
                return 0L;
            case BUFFERING:
                return 1L;
            case PLAYING:
                return 2L;
            case PAUSED:
                return 3L;
            case REBUFFERING:
                return 4L;
            case ERROR:
                return 5L;
            case STOPPED:
                return 6L;
            case ERROR_POPUP:
                return 7L;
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
                return Ord.BUFFERING;
            case 2:
                return Ord.PLAYING;
            case 3:
                return Ord.PAUSED;
            case 4:
                return Ord.REBUFFERING;
            case 5:
                return Ord.ERROR;
            case 6:
                return Ord.STOPPED;
            case 7:
                return Ord.ERROR_POPUP;
            default:
                return null;
        }
    }
}
