package com.frontier_silicon.NetRemoteLib.Node;

import java.lang.Enum;
import java.util.ArrayList;
import java.util.List;

/* compiled from: BaseClasses */
abstract class NodeToken<T extends Enum> {
    protected long ValueWidth = 0;

    /* access modifiers changed from: protected */
    public abstract T GetEnumFromValue(Long l);

    /* access modifiers changed from: protected */
    public abstract Long GetValueFromEnum(T t);

    protected NodeToken(long width) {
        this.ValueWidth = width;
    }

    NodeToken() {
    }

    /* access modifiers changed from: protected */
    public List<T> getEnumListFromNumericValue(T[] values, Long numericValue) {
        List<T> result = new ArrayList<>();
        for (T bit : values) {
            Long bitValue = GetValueFromEnum(bit);
            if ((numericValue.longValue() & bitValue.longValue()) != 0) {
                result.add(bit);
                numericValue = Long.valueOf(numericValue.longValue() & (bitValue.longValue() ^ -1));
                if (numericValue.longValue() == 0) {
                    break;
                }
            }
        }
        return result;
    }

    /* access modifiers changed from: protected */
    public boolean areAnyUnknownBitsSet(T[] values, long numericValue) {
        for (T value : values) {
            numericValue &= GetValueFromEnum(value).longValue() ^ -1;
        }
        if (numericValue != 0) {
            return true;
        }
        return false;
    }
}
