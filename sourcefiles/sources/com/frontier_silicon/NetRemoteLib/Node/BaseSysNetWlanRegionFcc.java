package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysNetWlanRegionFcc extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        NOT_ACTIVE,
        ACTIVE
    }

    public String getName() {
        return "netRemote.sys.net.wlan.regionFcc";
    }

    public long getAddress() {
        return 269509141;
    }

    public boolean IsCacheable() {
        return false;
    }

    public boolean IsNotifying() {
        return false;
    }

    public boolean IsReadOnly() {
        return true;
    }

    public NodeInfo.NodePrototype getPrototype() {
        return Prototype;
    }

    public BaseSysNetWlanRegionFcc(Long value) {
        super(value);
    }

    BaseSysNetWlanRegionFcc() {
    }

    public BaseSysNetWlanRegionFcc(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case NOT_ACTIVE:
                return 0L;
            case ACTIVE:
                return 1L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.NOT_ACTIVE;
            case 1:
                return Ord.ACTIVE;
            default:
                return null;
        }
    }
}
