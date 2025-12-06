package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysNetWlanRegion extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        INVALID,
        USA,
        CANADA,
        EUROPE,
        SPAIN,
        FRANCE,
        JAPAN,
        AUSTRALIA,
        Reserved8
    }

    public String getName() {
        return "netRemote.sys.net.wlan.region";
    }

    public long getAddress() {
        return 269509123;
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

    public BaseSysNetWlanRegion(Long value) {
        super(value);
    }

    BaseSysNetWlanRegion() {
    }

    public BaseSysNetWlanRegion(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case INVALID:
                return 0L;
            case USA:
                return 1L;
            case CANADA:
                return 2L;
            case EUROPE:
                return 3L;
            case SPAIN:
                return 4L;
            case FRANCE:
                return 5L;
            case JAPAN:
                return 6L;
            case AUSTRALIA:
                return 7L;
            case Reserved8:
                return 8L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.INVALID;
            case 1:
                return Ord.USA;
            case 2:
                return Ord.CANADA;
            case 3:
                return Ord.EUROPE;
            case 4:
                return Ord.SPAIN;
            case 5:
                return Ord.FRANCE;
            case 6:
                return Ord.JAPAN;
            case 7:
                return Ord.AUSTRALIA;
            case 8:
                return Ord.Reserved8;
            default:
                return null;
        }
    }
}
