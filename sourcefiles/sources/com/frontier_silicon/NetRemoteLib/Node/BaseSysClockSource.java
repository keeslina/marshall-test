package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysClockSource extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        MANUAL,
        DAB,
        FM,
        SNTP
    }

    public String getName() {
        return "netRemote.sys.clock.source";
    }

    public long getAddress() {
        return 269512960;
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

    public BaseSysClockSource(Long value) {
        super(value);
    }

    BaseSysClockSource() {
    }

    public BaseSysClockSource(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case MANUAL:
                return 0L;
            case DAB:
                return 1L;
            case FM:
                return 2L;
            case SNTP:
                return 4L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.MANUAL;
            case 1:
                return Ord.DAB;
            case 2:
                return Ord.FM;
            case 4:
                return Ord.SNTP;
            default:
                return null;
        }
    }
}
