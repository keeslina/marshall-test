package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseNavPresetDownloadDownload extends NodeU32 implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.U32));

    public String getName() {
        return "netRemote.nav.preset.download.download";
    }

    public long getAddress() {
        return 271385601;
    }

    public boolean IsCacheable() {
        return false;
    }

    public boolean IsNotifying() {
        return false;
    }

    public boolean IsReadOnly() {
        return false;
    }

    public NodeInfo.NodePrototype getPrototype() {
        return Prototype;
    }

    public BaseNavPresetDownloadDownload(Long value) {
        super(value);
    }

    BaseNavPresetDownloadDownload() {
    }
}
