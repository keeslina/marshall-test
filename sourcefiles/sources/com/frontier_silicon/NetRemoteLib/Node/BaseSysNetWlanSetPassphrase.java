package com.frontier_silicon.NetRemoteLib.Node;

import android.support.v4.view.InputDeviceCompat;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;

public class BaseSysNetWlanSetPassphrase extends NodeC implements NodeInfo {
    private static final NodeInfo.NodePrototype Prototype = new NodeInfo.NodePrototype(new NodeInfo.NodePrototype.Arg(NodeInfo.NodePrototype.Arg.ArgDataType.C8, InputDeviceCompat.SOURCE_KEYBOARD));

    public String getName() {
        return "netRemote.sys.net.wlan.setPassphrase";
    }

    public long getAddress() {
        return 269509126;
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

    public BaseSysNetWlanSetPassphrase(String value) {
        super(257, value);
    }

    BaseSysNetWlanSetPassphrase() {
    }
}
