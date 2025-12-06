package com.frontier_silicon.NetRemoteLib.Node;

import java.lang.Enum;

public abstract class NodeE8<T extends Enum> extends NodeToken<T> {
    protected long Value = 0;

    protected NodeE8(Long value) {
        super(8);
        this.Value = value.longValue();
    }

    protected NodeE8(T ord) {
        super(8);
        this.Value = GetValueFromEnum(ord).longValue();
    }

    NodeE8() {
    }

    public Long getValue() {
        return Long.valueOf(this.Value);
    }

    public T getValueEnum() {
        return GetEnumFromValue(Long.valueOf(this.Value));
    }

    public String toString() {
        T value = getValueEnum();
        if (value == null) {
            return "<Unknown value>";
        }
        return "<" + value.toString() + ">";
    }

    public boolean equals(NodeInfo otherNode) {
        if (!(otherNode instanceof NodeE8) || this.Value != ((NodeE8) otherNode).Value) {
            return false;
        }
        return true;
    }
}
