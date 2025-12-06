package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysAudioEqCustomParam2 extends NodeS16 implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.S16));

    public String getName() {
        return "netRemote.sys.audio.eqCustom.param2";
    }

    public long getAddress() {
        return 269505539;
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

    public BaseSysAudioEqCustomParam2(Long value) {
        super(value);
    }

    BaseSysAudioEqCustomParam2() {
    }
}
