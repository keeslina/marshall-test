package com.frontier_silicon.NetRemoteLib.Node;

public class NodeInteger {
    private long Max;
    private long Min;
    protected long Value = 0;

    public long getMaxPossibleValue() {
        return this.Max;
    }

    public long getMinPossibleValue() {
        return this.Min;
    }

    protected NodeInteger(Long value, long max, long min) {
        this.Max = max;
        this.Min = min;
        this.Value = value.longValue();
    }

    NodeInteger() {
    }

    public Long getValue() {
        return Long.valueOf(this.Value);
    }

    public String toString() {
        return Long.valueOf(this.Value).toString();
    }

    public boolean equals(NodeInfo otherNode) {
        if (!(otherNode instanceof NodeInteger) || this.Value != ((NodeInteger) otherNode).Value) {
            return false;
        }
        return true;
    }
}
