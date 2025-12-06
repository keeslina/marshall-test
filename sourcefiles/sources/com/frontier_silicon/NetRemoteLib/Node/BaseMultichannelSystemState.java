package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseMultichannelSystemState extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        INDEPENDENT,
        PRIMARY,
        SECONDARY
    }

    public String getName() {
        return "netRemote.multichannel.system.state";
    }

    public long getAddress() {
        return 282133760;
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

    public BaseMultichannelSystemState(Long value) {
        super(value);
    }

    BaseMultichannelSystemState() {
    }

    public BaseMultichannelSystemState(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case INDEPENDENT:
                return 0L;
            case PRIMARY:
                return 1L;
            case SECONDARY:
                return 2L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.INDEPENDENT;
            case 1:
                return Ord.PRIMARY;
            case 2:
                return Ord.SECONDARY;
            default:
                return null;
        }
    }
}
