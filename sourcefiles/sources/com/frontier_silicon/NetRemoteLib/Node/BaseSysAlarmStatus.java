package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysAlarmStatus extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        IDLE,
        ALARMING,
        SNOOZING
    }

    public String getName() {
        return "netRemote.sys.alarm.status";
    }

    public long getAddress() {
        return 269529344;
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

    public BaseSysAlarmStatus(Long value) {
        super(value);
    }

    BaseSysAlarmStatus() {
    }

    public BaseSysAlarmStatus(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case IDLE:
                return 0L;
            case ALARMING:
                return 1L;
            case SNOOZING:
                return 2L;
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
                return Ord.ALARMING;
            case 2:
                return Ord.SNOOZING;
            default:
                return null;
        }
    }
}
