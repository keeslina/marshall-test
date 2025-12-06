package com.frontier_silicon.NetRemoteLib.Node;

public abstract class NodeC {
    protected long MaximumSize;
    protected String Value = "";

    public long getMaximumLength() {
        return this.MaximumSize;
    }

    protected NodeC(long size, String value) {
        this.MaximumSize = size;
        if (value != null) {
            this.Value = value;
        }
    }

    NodeC() {
    }

    public String getValue() {
        return this.Value;
    }

    public String toString() {
        return this.Value;
    }

    public boolean equals(NodeInfo otherNode) {
        if (otherNode instanceof NodeC) {
            return this.Value.equals(((NodeC) otherNode).Value);
        }
        return false;
    }
}
