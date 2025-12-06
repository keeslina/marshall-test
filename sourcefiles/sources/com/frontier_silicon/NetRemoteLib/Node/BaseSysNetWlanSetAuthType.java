package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysNetWlanSetAuthType extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        OPEN,
        PSK,
        WPA,
        WPA2
    }

    public String getName() {
        return "netRemote.sys.net.wlan.setAuthType";
    }

    public long getAddress() {
        return 269509131;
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

    public BaseSysNetWlanSetAuthType(Long value) {
        super(value);
    }

    BaseSysNetWlanSetAuthType() {
    }

    public BaseSysNetWlanSetAuthType(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case OPEN:
                return 0L;
            case PSK:
                return 1L;
            case WPA:
                return 2L;
            case WPA2:
                return 3L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.OPEN;
            case 1:
                return Ord.PSK;
            case 2:
                return Ord.WPA;
            case 3:
                return Ord.WPA2;
            default:
                return null;
        }
    }
}
