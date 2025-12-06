package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeDefs;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeListItem;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Node;

public class BaseSysCapsValidModes extends NodeList implements NodeInfo {
    private static NodeInfo.NodePrototype Prototype = null;

    public String getName() {
        return "netRemote.sys.caps.validModes";
    }

    public long getAddress() {
        return 269492480;
    }

    public boolean IsCacheable() {
        return true;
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
            args.add(new NodeInfo.NodePrototype.Arg("id", NodeInfo.NodePrototype.Arg.ArgDataType.C8, 8));
            args.add(new NodeInfo.NodePrototype.Arg("selectable", NodeInfo.NodePrototype.Arg.ArgDataType.E8, 1));
            args.add(new NodeInfo.NodePrototype.Arg("label", NodeInfo.NodePrototype.Arg.ArgDataType.C8, 32));
            args.add(new NodeInfo.NodePrototype.Arg("streamable", NodeInfo.NodePrototype.Arg.ArgDataType.E8, 1));
            args.add(new NodeInfo.NodePrototype.Arg("modeType", NodeInfo.NodePrototype.Arg.ArgDataType.E8, 1));
            Prototype = new NodeInfo.NodePrototype((List<NodeInfo.NodePrototype.Arg>) args);
        }
        return Prototype;
    }

    BaseSysCapsValidModes() {
    }

    public static class ListItem extends NodeListItem {
        public ListItem(Node xml) throws NodeDefs.NodeParseErrorException {
            super(xml);
        }

        public String getId() {
            return super.getFieldByNameAsString(NodeListItem.Field.id);
        }

        public boolean getSelectable() {
            return super.getSelectable();
        }

        public String getLabel() {
            return super.getFieldByNameAsString(NodeListItem.Field.label);
        }

        public boolean getStreamable() {
            return super.getStreamable();
        }

        public NodeListItem.ModeType getModeType() {
            return super.getModeType();
        }

        public Long getKey() {
            return super.getFieldByNameAsLong(NodeListItem.Field.key);
        }

        public void setSelectable() {
            super.setSelectable();
        }

        public void setLabel(String newLabel) {
            if (this.Value.containsKey(NodeListItem.Field.label)) {
                this.Value.put(NodeListItem.Field.label, newLabel);
            }
        }
    }

    public BaseSysCapsValidModes(Node xml) throws NodeDefs.NodeParseErrorException {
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
