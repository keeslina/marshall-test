package com.frontier_silicon.NetRemoteLib.Node;

import com.apps_lib.multiroom.presets.PresetSubType;
import com.frontier_silicon.NetRemoteLib.Node.NodeDefs;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeListItem;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Node;

public class BaseNavList extends NodeList implements NodeInfo {
    private static NodeInfo.NodePrototype Prototype = null;

    public String getName() {
        return "netRemote.nav.list";
    }

    public long getAddress() {
        return 270557184;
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
            args.add(new NodeInfo.NodePrototype.Arg("name", NodeInfo.NodePrototype.Arg.ArgDataType.C8, 766));
            args.add(new NodeInfo.NodePrototype.Arg("type", NodeInfo.NodePrototype.Arg.ArgDataType.E8, 1));
            args.add(new NodeInfo.NodePrototype.Arg("subType", NodeInfo.NodePrototype.Arg.ArgDataType.E8, 1));
            args.add(new NodeInfo.NodePrototype.Arg("graphicUri", NodeInfo.NodePrototype.Arg.ArgDataType.C8, 766));
            args.add(new NodeInfo.NodePrototype.Arg(PresetSubType.SPOTIFY_ARTIST_SUBTYPE, NodeInfo.NodePrototype.Arg.ArgDataType.C8, 766));
            args.add(new NodeInfo.NodePrototype.Arg("contextMenu", NodeInfo.NodePrototype.Arg.ArgDataType.E8, 1));
            Prototype = new NodeInfo.NodePrototype((List<NodeInfo.NodePrototype.Arg>) args);
        }
        return Prototype;
    }

    BaseNavList() {
    }

    public static class ListItem extends NodeListItem {
        public ListItem(Node xml) throws NodeDefs.NodeParseErrorException {
            super(xml);
        }

        public String getName() {
            return super.getFieldByNameAsString(NodeListItem.Field.name);
        }

        public NodeListItem.FieldType getType() {
            return super.getEType();
        }

        public NodeListItem.FieldSubType getSubType() {
            return super.getSubType();
        }

        public String getGraphicUri() {
            return super.getFieldByNameAsString(NodeListItem.Field.graphicuri);
        }

        public String getArtist() {
            return super.getFieldByNameAsString(NodeListItem.Field.artist);
        }

        public NodeListItem.FieldContextMenu getContextMenu() {
            return super.getContextMenu();
        }

        public Long getKey() {
            return super.getFieldByNameAsLong(NodeListItem.Field.key);
        }
    }

    public BaseNavList(Node xml) throws NodeDefs.NodeParseErrorException {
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
