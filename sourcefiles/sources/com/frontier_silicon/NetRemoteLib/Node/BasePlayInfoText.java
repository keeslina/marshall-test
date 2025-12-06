package com.frontier_silicon.NetRemoteLib.Node;

import android.support.v4.view.InputDeviceCompat;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BasePlayInfoText extends NodeC implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.C8, InputDeviceCompat.SOURCE_KEYBOARD));

    public String getName() {
        return "netRemote.play.info.text";
    }

    public long getAddress() {
        return 271597600;
    }

    public boolean IsCacheable() {
        return true;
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

    public BasePlayInfoText(String value) {
        super(257, value);
    }

    BasePlayInfoText() {
    }
}
