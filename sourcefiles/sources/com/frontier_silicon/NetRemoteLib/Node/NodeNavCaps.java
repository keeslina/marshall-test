package com.frontier_silicon.NetRemoteLib.Node;

public class NodeNavCaps extends BaseNavCaps {

    public enum NodeNavCapability {
        NodeNavCapabilityNavigation,
        NodeNavCapabilityPresets
    }

    public NodeNavCaps(Long value) {
        super(value);
    }

    public boolean DoesSupport(NodeNavCapability navCapability) {
        return (getValue().longValue() & ((long) (1 << navCapability.ordinal()))) != 0;
    }
}
