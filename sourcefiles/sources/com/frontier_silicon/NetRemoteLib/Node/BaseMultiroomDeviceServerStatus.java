package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseMultiroomDeviceServerStatus extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        STREAM_STARTING,
        STREAM_PRESENTABLE,
        STREAM_UNPRESENTABLE
    }

    public String getName() {
        return "netRemote.multiroom.device.serverStatus";
    }

    public long getAddress() {
        return 278004736;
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

    public BaseMultiroomDeviceServerStatus(Long value) {
        super(value);
    }

    BaseMultiroomDeviceServerStatus() {
    }

    public BaseMultiroomDeviceServerStatus(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case STREAM_STARTING:
                return 0L;
            case STREAM_PRESENTABLE:
                return 1L;
            case STREAM_UNPRESENTABLE:
                return 2L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.STREAM_STARTING;
            case 1:
                return Ord.STREAM_PRESENTABLE;
            case 2:
                return Ord.STREAM_UNPRESENTABLE;
            default:
                return null;
        }
    }
}
