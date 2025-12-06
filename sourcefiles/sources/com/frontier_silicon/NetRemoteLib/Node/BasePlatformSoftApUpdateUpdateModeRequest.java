package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BasePlatformSoftApUpdateUpdateModeRequest extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        IDLE,
        START
    }

    public String getName() {
        return "netRemote.platform.softApUpdate.updateModeRequest";
    }

    public long getAddress() {
        return 273744384;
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

    public BasePlatformSoftApUpdateUpdateModeRequest(Long value) {
        super(value);
    }

    BasePlatformSoftApUpdateUpdateModeRequest() {
    }

    public BasePlatformSoftApUpdateUpdateModeRequest(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case IDLE:
                return 0L;
            case START:
                return 1L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.IDLE;
            case 1:
                return Ord.START;
            default:
                return null;
        }
    }
}
