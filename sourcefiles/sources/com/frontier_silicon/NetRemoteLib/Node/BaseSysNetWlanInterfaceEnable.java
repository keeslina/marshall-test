package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysNetWlanInterfaceEnable extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        INTERFACE_DISABLE,
        INTERFACE_ENABLE
    }

    public String getName() {
        return "netRemote.sys.net.wlan.interfaceEnable";
    }

    public long getAddress() {
        return 269509121;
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

    public BaseSysNetWlanInterfaceEnable(Long value) {
        super(value);
    }

    BaseSysNetWlanInterfaceEnable() {
    }

    public BaseSysNetWlanInterfaceEnable(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case INTERFACE_DISABLE:
                return 0L;
            case INTERFACE_ENABLE:
                return 1L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.INTERFACE_DISABLE;
            case 1:
                return Ord.INTERFACE_ENABLE;
            default:
                return null;
        }
    }
}
