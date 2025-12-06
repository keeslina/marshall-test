package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysCfgIrAutoPlayFlag extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        AUTOPLAY_ON,
        AUTOPLAY_OFF
    }

    public String getName() {
        return "netRemote.sys.cfg.irAutoPlayFlag";
    }

    public long getAddress() {
        return 269533440;
    }

    public boolean IsCacheable() {
        return true;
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

    public BaseSysCfgIrAutoPlayFlag(Long value) {
        super(value);
    }

    BaseSysCfgIrAutoPlayFlag() {
    }

    public BaseSysCfgIrAutoPlayFlag(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case AUTOPLAY_ON:
                return 0L;
            case AUTOPLAY_OFF:
                return 1L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.AUTOPLAY_ON;
            case 1:
                return Ord.AUTOPLAY_OFF;
            default:
                return null;
        }
    }
}
