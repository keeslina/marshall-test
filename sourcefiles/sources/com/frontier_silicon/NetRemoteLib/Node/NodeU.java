package com.frontier_silicon.NetRemoteLib.Node;

public abstract class NodeU {
    protected long MaximumSize;
    protected String Value = "";

    public long getMaximumLength() {
        return this.MaximumSize;
    }

    protected NodeU(long size, String value) {
        this.MaximumSize = size;
        if (value != null) {
            this.Value = value;
        }
    }

    NodeU() {
    }

    public String getValue() {
        return this.Value;
    }

    public String toString() {
        return this.Value;
    }

    public boolean equals(NodeInfo otherNode) {
        if (otherNode instanceof NodeU) {
            return this.Value.equals(((NodeC) otherNode).Value);
        }
        return false;
    }
}
