package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeDefs;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeListItem;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Node;

public class BaseSysNetWlanScanList extends NodeList implements NodeInfo {
    private static NodeInfo.NodePrototype Prototype = null;

    public String getName() {
        return "netRemote.sys.net.wlan.scanList";
    }

    public long getAddress() {
        return 269509125;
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
        if (Prototype == null) {
            ArrayList<NodeInfo.NodePrototype.Arg> args = new ArrayList<>();
            args.add(new NodeInfo.NodePrototype.Arg("key", NodeInfo.NodePrototype.Arg.ArgDataType.U32, 1));
            args.add(new NodeInfo.NodePrototype.Arg("ssid", NodeInfo.NodePrototype.Arg.ArgDataType.U8, 32));
            args.add(new NodeInfo.NodePrototype.Arg("privacy", NodeInfo.NodePrototype.Arg.ArgDataType.E8, 1));
            args.add(new NodeInfo.NodePrototype.Arg("wpsCapability", NodeInfo.NodePrototype.Arg.ArgDataType.E8, 1));
            args.add(new NodeInfo.NodePrototype.Arg("rssi", NodeInfo.NodePrototype.Arg.ArgDataType.U8, 1));
            Prototype = new NodeInfo.NodePrototype((List<NodeInfo.NodePrototype.Arg>) args);
        }
        return Prototype;
    }

    BaseSysNetWlanScanList() {
    }

    public static class ListItem extends NodeListItem {
        public ListItem(Node xml) throws NodeDefs.NodeParseErrorException {
            super(xml);
        }

        public String getSSID() {
            return super.getSSID();
        }

        public boolean getPrivacy() {
            return super.getPrivacy();
        }

        public boolean getWpsCapability() {
            return super.getWpsCapability();
        }

        public Long getRssi() {
            return super.getFieldByNameAsLong(NodeListItem.Field.rssi);
        }

        public Long getKey() {
            return super.getFieldByNameAsLong(NodeListItem.Field.key);
        }
    }

    public BaseSysNetWlanScanList(Node xml) throws NodeDefs.NodeParseErrorException {
        super(ListItem.class, xml);
    }

    public List<ListItem> getEntries() {
        List<ListItem> result = new ArrayList<>();
        for (NodeListItem item : this.Items) {
            result.add((ListItem) item);
        }
        return result;
    }

    public ListItem getItem(int location) {
        if (location < this.Items.size()) {
            return (ListItem) this.Items.get(location);
        }
        return null;
    }

    public ListItem getLastItem() {
        if (!this.Items.isEmpty()) {
            return getItem(this.Items.size() - 1);
        }
        return null;
    }
}
