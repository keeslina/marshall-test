package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseMultichannelSecondary0Status extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        SYNCHRONISING,
        READY,
        INVALID
    }

    public String getName() {
        return "netRemote.multichannel.secondary0.status";
    }

    public long getAddress() {
        return 282264064;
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

    public BaseMultichannelSecondary0Status(Long value) {
        super(value);
    }

    BaseMultichannelSecondary0Status() {
    }

    public BaseMultichannelSecondary0Status(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case SYNCHRONISING:
                return 0L;
            case READY:
                return 1L;
            case INVALID:
                return 2L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.SYNCHRONISING;
            case 1:
                return Ord.READY;
            case 2:
                return Ord.INVALID;
            default:
                return null;
        }
    }
}
