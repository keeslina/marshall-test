package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeDefs;
import org.w3c.dom.Node;

public class NodeBluetoothConnectedDevices extends BaseBluetoothConnectedDevices {
    public NodeBluetoothConnectedDevices(Node value) throws NodeDefs.NodeParseErrorException {
        super(value);
    }
}
