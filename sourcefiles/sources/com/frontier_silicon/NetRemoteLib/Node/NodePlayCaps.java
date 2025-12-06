package com.frontier_silicon.NetRemoteLib.Node;

public class NodePlayCaps extends BasePlayCaps {

    public enum Operation {
        Pause,
        Stop,
        SkipNext,
        SkipPrevious,
        FastForward,
        Rewind,
        Shuffle,
        Repeat,
        Seek,
        ApplyFeedback,
        Scrobbling,
        AddPreset
    }

    public NodePlayCaps(Long value) {
        super(value);
    }

    public boolean DoesSupport(Operation op) {
        return (getValue().longValue() & ((long) (1 << op.ordinal()))) != 0;
    }
}
