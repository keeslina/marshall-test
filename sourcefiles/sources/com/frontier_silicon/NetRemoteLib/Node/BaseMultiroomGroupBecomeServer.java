package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseMultiroomGroupBecomeServer extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        NO_GROUP,
        CLIENT,
        SERVER
    }

    public String getName() {
        return "netRemote.multiroom.group.becomeServer";
    }

    public long getAddress() {
        return 277940992;
    }

    public boolean IsCacheable() {
        return false;
    }

    public boolean IsNotifying() {
        return true;
    }

    public boolean IsReadOnly() {
        return false;
    }

    public NodeInfo.NodePrototype getPrototype() {
        return Prototype;
    }

    public BaseMultiroomGroupBecomeServer(Long value) {
        super(value);
    }

    BaseMultiroomGroupBecomeServer() {
    }

    public BaseMultiroomGroupBecomeServer(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case NO_GROUP:
                return 0L;
            case CLIENT:
                return 1L;
            case SERVER:
                return 2L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.NO_GROUP;
            case 1:
                return Ord.CLIENT;
            case 2:
                return Ord.SERVER;
            default:
                return null;
        }
    }
}
