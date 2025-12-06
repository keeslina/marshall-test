package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseMultiroomDeviceTransportOptimisation extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        DISABLED,
        ENABLED
    }

    public String getName() {
        return "netRemote.multiroom.device.transportOptimisation";
    }

    public long getAddress() {
        return 278005248;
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

    public BaseMultiroomDeviceTransportOptimisation(Long value) {
        super(value);
    }

    BaseMultiroomDeviceTransportOptimisation() {
    }

    public BaseMultiroomDeviceTransportOptimisation(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case DISABLED:
                return 0L;
            case ENABLED:
                return 1L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.DISABLED;
            case 1:
                return Ord.ENABLED;
            default:
                return null;
        }
    }
}
