package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeDefs;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeListItem;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Node;

public class BaseSysAlarmConfig extends NodeList implements NodeInfo {
    private static NodeInfo.NodePrototype Prototype = null;

    public String getName() {
        return "netRemote.sys.alarm.config";
    }

    public long getAddress() {
        return 269530880;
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
        if (Prototype == null) {
            ArrayList<NodeInfo.NodePrototype.Arg> args = new ArrayList<>();
            args.add(new NodeInfo.NodePrototype.Arg("key", NodeInfo.NodePrototype.Arg.ArgDataType.U32, 1));
            args.add(new NodeInfo.NodePrototype.Arg("on", NodeInfo.NodePrototype.Arg.ArgDataType.E8, 1));
            args.add(new NodeInfo.NodePrototype.Arg("time", NodeInfo.NodePrototype.Arg.ArgDataType.C8, 7));
            args.add(new NodeInfo.NodePrototype.Arg("duration", NodeInfo.NodePrototype.Arg.ArgDataType.U8, 1));
            args.add(new NodeInfo.NodePrototype.Arg("source", NodeInfo.NodePrototype.Arg.ArgDataType.E8, 1));
            args.add(new NodeInfo.NodePrototype.Arg("preset", NodeInfo.NodePrototype.Arg.ArgDataType.U8, 1));
            args.add(new NodeInfo.NodePrototype.Arg("repeat", NodeInfo.NodePrototype.Arg.ArgDataType.E8, 1));
            args.add(new NodeInfo.NodePrototype.Arg("date", NodeInfo.NodePrototype.Arg.ArgDataType.C8, 9));
            args.add(new NodeInfo.NodePrototype.Arg("volume", NodeInfo.NodePrototype.Arg.ArgDataType.U8, 1));
            Prototype = new NodeInfo.NodePrototype((List<NodeInfo.NodePrototype.Arg>) args);
        }
        return Prototype;
    }

    BaseSysAlarmConfig() {
    }

    public static class ListItem extends NodeListItem {
        public ListItem(Node xml) throws NodeDefs.NodeParseErrorException {
            super(xml);
        }

        public boolean getOn() {
            return super.getOn();
        }

        public String getTime() {
            return super.getFieldByNameAsString(NodeListItem.Field.time);
        }

        public Long getDuration() {
            return super.getFieldByNameAsLong(NodeListItem.Field.duration);
        }

        public NodeListItem.AlarmSource getAlarmSource() {
            return super.getAlarmSource();
        }

        public Long getPreset() {
            return super.getFieldByNameAsLong(NodeListItem.Field.preset);
        }

        public NodeListItem.FieldRepeat getRepeat() {
            return super.getRepeat();
        }

        public String getDate() {
            return super.getFieldByNameAsString(NodeListItem.Field.date);
        }

        public Long getVolume() {
            return super.getFieldByNameAsLong(NodeListItem.Field.volume);
        }

        public Long getKey() {
            return super.getFieldByNameAsLong(NodeListItem.Field.key);
        }
    }

    public BaseSysAlarmConfig(Node xml) throws NodeDefs.NodeParseErrorException {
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
