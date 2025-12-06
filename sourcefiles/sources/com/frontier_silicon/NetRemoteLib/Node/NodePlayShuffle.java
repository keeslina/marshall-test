package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.BasePlayShuffle;

public class NodePlayShuffle extends BasePlayShuffle {
    public NodePlayShuffle(Long value) {
        super(value);
    }

    public NodePlayShuffle(BasePlayShuffle.Ord value) {
        super(value);
    }

    public NodePlayShuffle getToggledValue() {
        if (getValueEnum() == BasePlayShuffle.Ord.ON) {
            return new NodePlayShuffle(BasePlayShuffle.Ord.OFF);
        }
        return new NodePlayShuffle(BasePlayShuffle.Ord.ON);
    }
}
