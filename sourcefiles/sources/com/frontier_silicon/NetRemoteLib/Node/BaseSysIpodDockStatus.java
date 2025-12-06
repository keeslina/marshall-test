package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysIpodDockStatus extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        NOT_DOCKED,
        DOCKED_STILL_CONNECTING,
        DOCKED_ONLINE_READY,
        DOCKED_UNSUPPORTED_IPOD,
        DOCKED_UNKNOWN_DEVICE
    }

    public String getName() {
        return "netRemote.sys.ipod.dockStatus";
    }

    public long getAddress() {
        return 270467328;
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

    public BaseSysIpodDockStatus(Long value) {
        super(value);
    }

    BaseSysIpodDockStatus() {
    }

    public BaseSysIpodDockStatus(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case NOT_DOCKED:
                return 0L;
            case DOCKED_STILL_CONNECTING:
                return 1L;
            case DOCKED_ONLINE_READY:
                return 2L;
            case DOCKED_UNSUPPORTED_IPOD:
                return 3L;
            case DOCKED_UNKNOWN_DEVICE:
                return 4L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.NOT_DOCKED;
            case 1:
                return Ord.DOCKED_STILL_CONNECTING;
            case 2:
                return Ord.DOCKED_ONLINE_READY;
            case 3:
                return Ord.DOCKED_UNSUPPORTED_IPOD;
            case 4:
                return Ord.DOCKED_UNKNOWN_DEVICE;
            default:
                return null;
        }
    }
}
