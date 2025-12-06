package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysNetWlanSetEncType extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        NONE,
        WEP,
        TKIP,
        AES
    }

    public String getName() {
        return "netRemote.sys.net.wlan.setEncType";
    }

    public long getAddress() {
        return 269509130;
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

    public BaseSysNetWlanSetEncType(Long value) {
        super(value);
    }

    BaseSysNetWlanSetEncType() {
    }

    public BaseSysNetWlanSetEncType(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case NONE:
                return 0L;
            case WEP:
                return 1L;
            case TKIP:
                return 2L;
            case AES:
                return 3L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.NONE;
            case 1:
                return Ord.WEP;
            case 2:
                return Ord.TKIP;
            case 3:
                return Ord.AES;
            default:
                return null;
        }
    }
}
