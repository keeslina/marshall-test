package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysNetWlanPerformFCC extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        TEST_STOP,
        TEST_START
    }

    public String getName() {
        return "netRemote.sys.net.wlan.performFCC";
    }

    public long getAddress() {
        return 269509139;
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

    public BaseSysNetWlanPerformFCC(Long value) {
        super(value);
    }

    BaseSysNetWlanPerformFCC() {
    }

    public BaseSysNetWlanPerformFCC(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case TEST_STOP:
                return 0L;
            case TEST_START:
                return 1L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.TEST_STOP;
            case 1:
                return Ord.TEST_START;
            default:
                return null;
        }
    }
}
