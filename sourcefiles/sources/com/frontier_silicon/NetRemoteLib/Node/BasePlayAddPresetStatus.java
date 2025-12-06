package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BasePlayAddPresetStatus extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        PRESET_STORRED,
        PRESET_NOT_STORRED
    }

    public String getName() {
        return "netRemote.play.addPresetStatus";
    }

    public long getAddress() {
        return 271650816;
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

    public BasePlayAddPresetStatus(Long value) {
        super(value);
    }

    BasePlayAddPresetStatus() {
    }

    public BasePlayAddPresetStatus(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case PRESET_STORRED:
                return 0L;
            case PRESET_NOT_STORRED:
                return 1L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.PRESET_STORRED;
            case 1:
                return Ord.PRESET_NOT_STORRED;
            default:
                return null;
        }
    }
}
