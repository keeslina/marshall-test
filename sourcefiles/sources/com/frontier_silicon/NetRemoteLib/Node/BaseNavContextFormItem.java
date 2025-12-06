package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeDefs;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeListItem;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Node;

public class BaseNavContextFormItem extends NodeList implements NodeInfo {
    private static NodeInfo.NodePrototype Prototype = null;

    public String getName() {
        return "netRemote.nav.context.form.item";
    }

    public long getAddress() {
        return 270599937;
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
            args.add(new NodeInfo.NodePrototype.Arg("formItemType", NodeInfo.NodePrototype.Arg.ArgDataType.E8, 1));
            args.add(new NodeInfo.NodePrototype.Arg("id", NodeInfo.NodePrototype.Arg.ArgDataType.C8, 32));
            args.add(new NodeInfo.NodePrototype.Arg("label", NodeInfo.NodePrototype.Arg.ArgDataType.C8, 32));
            args.add(new NodeInfo.NodePrototype.Arg("description", NodeInfo.NodePrototype.Arg.ArgDataType.C8, 256));
            args.add(new NodeInfo.NodePrototype.Arg("optionsCount", NodeInfo.NodePrototype.Arg.ArgDataType.U16, 1));
            Prototype = new NodeInfo.NodePrototype((List<NodeInfo.NodePrototype.Arg>) args);
        }
        return Prototype;
    }

    BaseNavContextFormItem() {
    }

    public static class ListItem extends NodeListItem {
        public ListItem(Node xml) throws NodeDefs.NodeParseErrorException {
            super(xml);
        }

        public NodeListItem.FormItemType getFormItemType() {
            return super.getFormItemType();
        }

        public String getId() {
            return super.getFieldByNameAsString(NodeListItem.Field.id);
        }

        public String getLabel() {
            return super.getFieldByNameAsString(NodeListItem.Field.label);
        }

        public String getDescription() {
            return super.getFieldByNameAsString(NodeListItem.Field.description);
        }

        public Long getOptionsCount() {
            return super.getFieldByNameAsLong(NodeListItem.Field.optionscount);
        }

        public Long getKey() {
            return super.getFieldByNameAsLong(NodeListItem.Field.key);
        }
    }

    public BaseNavContextFormItem(Node xml) throws NodeDefs.NodeParseErrorException {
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
