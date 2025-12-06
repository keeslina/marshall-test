package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSpotifyLoggedInState extends NodeE8<Ord> implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.E8));

    public enum Ord {
        NOT_LOGGED_IN,
        LOGGED_IN
    }

    public String getName() {
        return "netRemote.spotify.loggedInState";
    }

    public long getAddress() {
        return 274755584;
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

    public BaseSpotifyLoggedInState(Long value) {
        super(value);
    }

    BaseSpotifyLoggedInState() {
    }

    public BaseSpotifyLoggedInState(Ord value) {
        super(value);
    }

    /* access modifiers changed from: protected */
    public Long GetValueFromEnum(Ord e) {
        switch (e) {
            case NOT_LOGGED_IN:
                return 0L;
            case LOGGED_IN:
                return 1L;
            default:
                return null;
        }
    }

    /* access modifiers changed from: protected */
    public Ord GetEnumFromValue(Long value) {
        switch (value.intValue()) {
            case 0:
                return Ord.NOT_LOGGED_IN;
            case 1:
                return Ord.LOGGED_IN;
            default:
                return null;
        }
    }
}
