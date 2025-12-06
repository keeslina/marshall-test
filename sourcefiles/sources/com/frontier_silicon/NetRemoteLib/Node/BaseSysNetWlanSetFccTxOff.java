package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysNetWlanSetFccTxOff extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        TX_ON,
        TX_OFF
    }

    public String getName() {
        return "netRemote.sys.net.wlan.setFccTxOff";
    }

    public long getAddress() {
        return 269509140;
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

    public BaseSysNetWlanSetFccTxOff(Long value) {
        super(value);
    }

    BaseSysNetWlanSetFccTxOff() {
    }

    public BaseSysNetWlanSetFccTxOff(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case TX_ON:
                return 0L;
            case TX_OFF:
                return 1L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.TX_ON;
            case 1:
                return Ord.TX_OFF;
            default:
                return null;
        }
    }
}
