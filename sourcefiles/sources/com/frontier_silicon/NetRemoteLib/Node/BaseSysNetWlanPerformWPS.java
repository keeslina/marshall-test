package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysNetWlanPerformWPS extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        WPS_IDLE,
        WPS_PBC,
        WPS_PIN
    }

    public String getName() {
        return "netRemote.sys.net.wlan.performWPS";
    }

    public long getAddress() {
        return 269509134;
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

    public BaseSysNetWlanPerformWPS(Long value) {
        super(value);
    }

    BaseSysNetWlanPerformWPS() {
    }

    public BaseSysNetWlanPerformWPS(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case WPS_IDLE:
                return 0L;
            case WPS_PBC:
                return 1L;
            case WPS_PIN:
                return 2L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.WPS_IDLE;
            case 1:
                return Ord.WPS_PBC;
            case 2:
                return Ord.WPS_PIN;
            default:
                return null;
        }
    }
}
