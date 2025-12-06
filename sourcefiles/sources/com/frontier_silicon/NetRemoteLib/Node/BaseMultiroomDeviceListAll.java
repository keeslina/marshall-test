package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeDefs;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeListItem;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Node;

public class BaseMultiroomDeviceListAll extends NodeList implements NodeInfo {
    private static NodeInfo.NodePrototype Prototype = null;

    public String getName() {
        return "netRemote.multiroom.device.listAll";
    }

    public long getAddress() {
        return 278004224;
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
            args.add(new NodeInfo.NodePrototype.Arg("UDN", NodeInfo.NodePrototype.Arg.ArgDataType.C8, 256));
            args.add(new NodeInfo.NodePrototype.Arg("FriendlyName", NodeInfo.NodePrototype.Arg.ArgDataType.C8, 256));
            args.add(new NodeInfo.NodePrototype.Arg("IPAddress", NodeInfo.NodePrototype.Arg.ArgDataType.C8, 16));
            args.add(new NodeInfo.NodePrototype.Arg("AudioSyncVersion", NodeInfo.NodePrototype.Arg.ArgDataType.C8, 11));
            args.add(new NodeInfo.NodePrototype.Arg("GroupId", NodeInfo.NodePrototype.Arg.ArgDataType.C8, 37));
            args.add(new NodeInfo.NodePrototype.Arg("GroupName", NodeInfo.NodePrototype.Arg.ArgDataType.C8, 256));
            args.add(new NodeInfo.NodePrototype.Arg("GroupRole", NodeInfo.NodePrototype.Arg.ArgDataType.E8, 1));
            args.add(new NodeInfo.NodePrototype.Arg("ClientNumber", NodeInfo.NodePrototype.Arg.ArgDataType.U8, 1));
            args.add(new NodeInfo.NodePrototype.Arg("SystemId", NodeInfo.NodePrototype.Arg.ArgDataType.C8, 37));
            args.add(new NodeInfo.NodePrototype.Arg("SystemRole", NodeInfo.NodePrototype.Arg.ArgDataType.E8, 1));
            args.add(new NodeInfo.NodePrototype.Arg("SystemName", NodeInfo.NodePrototype.Arg.ArgDataType.C8, 256));
            Prototype = new NodeInfo.NodePrototype((List<NodeInfo.NodePrototype.Arg>) args);
        }
        return Prototype;
    }

    BaseMultiroomDeviceListAll() {
    }

    public static class ListItem extends NodeListItem {
        public ListItem(Node xml) throws NodeDefs.NodeParseErrorException {
            super(xml);
        }

        public String getUDN() {
            return super.getFieldByNameAsString(NodeListItem.Field.udn);
        }

        public String getFriendlyName() {
            return super.getFieldByNameAsString(NodeListItem.Field.friendlyname);
        }

        public String getIPAddress() {
            return super.getFieldByNameAsString(NodeListItem.Field.ipaddress);
        }

        public String getAudioSyncVersion() {
            return super.getFieldByNameAsString(NodeListItem.Field.audiosyncversion);
        }

        public String getGroupId() {
            return super.getFieldByNameAsString(NodeListItem.Field.groupid);
        }

        public String getGroupName() {
            return super.getFieldByNameAsString(NodeListItem.Field.groupname);
        }

        public NodeListItem.FieldGroupRole getGroupRole() {
            return super.getGroupRole();
        }

        public Long getClientNumber() {
            return super.getFieldByNameAsLong(NodeListItem.Field.clientnumber);
        }

        public String getSystemId() {
            return super.getFieldByNameAsString(NodeListItem.Field.systemid);
        }

        public NodeListItem.SystemRole getSystemRole() {
            return super.getSystemRole();
        }

        public String getSystemName() {
            return super.getFieldByNameAsString(NodeListItem.Field.systemname);
        }

        public Long getKey() {
            return super.getFieldByNameAsLong(NodeListItem.Field.key);
        }
    }

    public BaseMultiroomDeviceListAll(Node xml) throws NodeDefs.NodeParseErrorException {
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
