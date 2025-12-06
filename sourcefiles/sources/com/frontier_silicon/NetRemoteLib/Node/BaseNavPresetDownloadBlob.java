package com.frontier_silicon.NetRemoteLib.Node;

import android.support.v4.media.session.PlaybackStateCompat;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseNavPresetDownloadBlob extends NodeC implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.C8, 4096));

    public String getName() {
        return "netRemote.nav.preset.download.blob";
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

    public BaseNavPresetDownloadBlob(String value) {
        super(PlaybackStateCompat.ACTION_SKIP_TO_QUEUE_ITEM, value);
    }

    BaseNavPresetDownloadBlob() {
    }
}
