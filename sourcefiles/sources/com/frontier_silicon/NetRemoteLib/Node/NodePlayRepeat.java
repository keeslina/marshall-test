package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.BasePlayRepeat;

public class NodePlayRepeat extends BasePlayRepeat {
    public NodePlayRepeat(Long value) {
        super(value);
    }

    public NodePlayRepeat(BasePlayRepeat.Ord value) {
        super(value);
    }

    public NodePlayRepeat getToggledValue() {
        if (getValueEnum() == BasePlayRepeat.Ord.ON) {
            return new NodePlayRepeat(BasePlayRepeat.Ord.OFF);
        }
        return new NodePlayRepeat(BasePlayRepeat.Ord.ON);
    }
}
