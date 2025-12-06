package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysAudioEqPreset extends NodeU8 implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.U8));

    public String getName() {
        return "netRemote.sys.audio.eqPreset";
    }

    public long getAddress() {
        return 269505280;
    }

    public boolean IsCacheable() {
        return true;
    }

    public boolean IsNotifying() {
        return true;
    }

    public boolean IsReadOnly() {
        return false;
    }

    public NodeInfo.NodePrototype getPrototype() {
        return Prototype;
    }

    public BaseSysAudioEqPreset(Long value) {
        super(value);
    }

    BaseSysAudioEqPreset() {
    }
}
