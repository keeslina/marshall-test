package com.frontier_silicon.NetRemoteLib.Node;

import android.support.v4.view.InputDeviceCompat;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BasePlayInfoGraphicUri extends NodeC implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.C8, InputDeviceCompat.SOURCE_KEYBOARD));

    public String getName() {
        return "netRemote.play.info.graphicUri";
    }

    public long getAddress() {
        return 271597664;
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

    public BasePlayInfoGraphicUri(String value) {
        super(257, value);
    }

    BasePlayInfoGraphicUri() {
    }
}
