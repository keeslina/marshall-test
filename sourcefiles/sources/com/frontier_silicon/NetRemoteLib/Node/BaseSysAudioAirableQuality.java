package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysAudioAirableQuality extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        LOW,
        NORMAL,
        HIGH
    }

    public String getName() {
        return "netRemote.sys.audio.airableQuality";
    }

    public long getAddress() {
        return 269506048;
    }

    public boolean IsCacheable() {
        return true;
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

    public BaseSysAudioAirableQuality(Long value) {
        super(value);
    }

    BaseSysAudioAirableQuality() {
    }

    public BaseSysAudioAirableQuality(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case LOW:
                return 0L;
            case NORMAL:
                return 1L;
            case HIGH:
                return 2L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.LOW;
            case 1:
                return Ord.NORMAL;
            case 2:
                return Ord.HIGH;
            default:
                return null;
        }
    }
}
