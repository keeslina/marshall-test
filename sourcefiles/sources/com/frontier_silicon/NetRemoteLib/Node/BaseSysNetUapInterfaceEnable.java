package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysNetUapInterfaceEnable extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        INTERFACE_DISABLE,
        INTERFACE_ENABLE
    }

    public String getName() {
        return "netRemote.sys.net.uap.interfaceEnable";
    }

    public long getAddress() {
        return 269510145;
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

    public BaseSysNetUapInterfaceEnable(Long value) {
        super(value);
    }

    BaseSysNetUapInterfaceEnable() {
    }

    public BaseSysNetUapInterfaceEnable(Ord value) {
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
