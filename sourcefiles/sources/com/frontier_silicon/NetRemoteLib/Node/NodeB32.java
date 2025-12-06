package com.frontier_silicon.NetRemoteLib.Node;

import java.lang.Enum;
import java.util.List;

public abstract class NodeB32<T extends Enum> extends NodeToken<T> {
    protected long Value;

    public abstract boolean AreUnknownBitsSet();

    public abstract List<T> getValuesEnum();

    protected NodeB32(Long value) {
        super(32);
        this.Value = 0;
        this.Value = value.longValue();
    }

    protected NodeB32(List<T> values) {
        super(32);
        this.Value = 0;
        this.Value = 0;
        for (T value : values) {
            this.Value |= GetValueFromEnum(value).longValue();
        }
    }

    public Long getValue() {
        return Long.valueOf(this.Value);
    }

    public boolean isSet(T bit) {
        return (this.Value & GetValueFromEnum(bit).longValue()) != 0;
    }

    public String toString() {
        String result = "";
        for (T item : getValuesEnum()) {
            if (result.length() > 0) {
                result = result + " | " + item.toString();
            } else {
                result = result + item.toString();
            }
        }
        if (AreUnknownBitsSet()) {
            if (result.length() > 0) {
                result = result + " + Unknown value(s)";
            } else {
                result = "Unknown value(s)";
            }
        }
        return "<" + result + ">";
    }

    public boolean equals(NodeInfo otherNode) {
        if (!(otherNode instanceof NodeB32) || this.Value != ((NodeB32) otherNode).Value) {
            return false;
        }
        return true;
    }
}
