package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import org.xbill.DNS.WKSRecord;

public class BaseSpotifyPlaylistName extends NodeC implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.C8, WKSRecord.Service.PWDGEN));

    public String getName() {
        return "netRemote.spotify.playlist.name";
    }

    public long getAddress() {
        return 274759696;
    }

    public boolean IsCacheable() {
        return false;
    }

    public boolean IsNotifying() {
        return true;
    }

    public boolean IsReadOnly() {
        return true;
    }

    public NodeInfo.NodePrototype getPrototype() {
        return Prototype;
    }

    public BaseSpotifyPlaylistName(String value) {
        super(129, value);
    }

    BaseSpotifyPlaylistName() {
    }
}
