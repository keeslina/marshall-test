package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseNavPresetDownloadArtworkUrl extends NodeC implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.C8, 512));

    public String getName() {
        return "netRemote.nav.preset.download.artworkUrl";
    }

    public long getAddress() {
        return 271385605;
    }

    public boolean IsCacheable() {
        return false;
    }

    public boolean IsNotifying() {
        return false;
    }

    public boolean IsReadOnly() {
        return true;
    }

    public NodeInfo.NodePrototype getPrototype() {
        return Prototype;
    }

    public BaseNavPresetDownloadArtworkUrl(String value) {
        super(512, value);
    }

    BaseNavPresetDownloadArtworkUrl() {
    }
}
