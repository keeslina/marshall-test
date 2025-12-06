package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseMultiroomDeviceClientStatus extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        CONNECTED,
        SYNCRONIZING,
        READY_TO_STREAM
    }

    public String getName() {
        return "netRemote.multiroom.device.clientStatus";
    }

    public long getAddress() {
        return 278004480;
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

    public BaseMultiroomDeviceClientStatus(Long value) {
        super(value);
    }

    BaseMultiroomDeviceClientStatus() {
    }

    public BaseMultiroomDeviceClientStatus(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case CONNECTED:
                return 0L;
            case SYNCRONIZING:
                return 1L;
            case READY_TO_STREAM:
                return 2L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.CONNECTED;
            case 1:
                return Ord.SYNCRONIZING;
            case 2:
                return Ord.READY_TO_STREAM;
            default:
                return null;
        }
    }
}
