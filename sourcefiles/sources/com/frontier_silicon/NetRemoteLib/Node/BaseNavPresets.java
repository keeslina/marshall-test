package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeDefs;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeListItem;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Node;

public class BaseNavPresets extends NodeList implements NodeInfo {
    private static NodeInfo.NodePrototype Prototype = null;

    public String getName() {
        return "netRemote.nav.presets";
    }

    public long getAddress() {
        return 270561280;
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
            args.add(new NodeInfo.NodePrototype.Arg("name", NodeInfo.NodePrototype.Arg.ArgDataType.C8, 65));
            args.add(new NodeInfo.NodePrototype.Arg("type", NodeInfo.NodePrototype.Arg.ArgDataType.C8, 32));
            args.add(new NodeInfo.NodePrototype.Arg("uniqid", NodeInfo.NodePrototype.Arg.ArgDataType.C8, 32));
            args.add(new NodeInfo.NodePrototype.Arg("blob", NodeInfo.NodePrototype.Arg.ArgDataType.C8, 2064));
            args.add(new NodeInfo.NodePrototype.Arg("artworkUrl", NodeInfo.NodePrototype.Arg.ArgDataType.C8, 512));
            Prototype = new NodeInfo.NodePrototype((List<NodeInfo.NodePrototype.Arg>) args);
        }
        return Prototype;
    }

    BaseNavPresets() {
    }

    public static class ListItem extends NodeListItem {
        public ListItem(Node xml) throws NodeDefs.NodeParseErrorException {
            super(xml);
        }

        public String getName() {
            return super.getFieldByNameAsString(NodeListItem.Field.name);
        }

        public String getType() {
            return super.getFieldByNameAsString(NodeListItem.Field.type);
        }

        public String getUniqueId() {
            return super.getFieldByNameAsString(NodeListItem.Field.uniqid);
        }

        public String getBlob() {
            return super.getFieldByNameAsString(NodeListItem.Field.blob);
        }

        public String getPlaylistUrl() {
            return super.getFieldByNameAsString(NodeListItem.Field.playlisturl);
        }

        public String getArtworkUrl() {
            return super.getFieldByNameAsString(NodeListItem.Field.artworkurl);
        }

        public Long getKey() {
            return super.getFieldByNameAsLong(NodeListItem.Field.key);
        }
    }

    public BaseNavPresets(Node xml) throws NodeDefs.NodeParseErrorException {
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
