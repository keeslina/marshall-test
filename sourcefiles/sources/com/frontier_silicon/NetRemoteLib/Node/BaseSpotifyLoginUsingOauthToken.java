package com.frontier_silicon.NetRemoteLib.Node;

import android.support.v4.media.session.PlaybackStateCompat;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSpotifyLoginUsingOauthToken extends NodeC implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.C8, 2048));

    public String getName() {
        return "netRemote.spotify.loginUsingOauthToken";
    }

    public long getAddress() {
        return 274751488;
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

    public BaseSpotifyLoginUsingOauthToken(String value) {
        super(PlaybackStateCompat.ACTION_PLAY_FROM_SEARCH, value);
    }

    BaseSpotifyLoginUsingOauthToken() {
    }
}
