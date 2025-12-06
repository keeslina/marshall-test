package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.Node.NodeDefs;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Node;

public abstract class NodeList {
    protected List<NodeListItem> Items = new ArrayList();
    protected boolean isEndOfList = false;

    public abstract Object getLastItem();

    protected NodeList(Class listItemType, Node value) throws NodeDefs.NodeParseErrorException {
        org.w3c.dom.NodeList items = value.getChildNodes();
        for (int loop = 0; loop < items.getLength(); loop++) {
            Node item = items.item(loop);
            String name = item.getNodeName();
            if (name.equals("item")) {
                try {
                    this.Items.add((NodeListItem) listItemType.getConstructor(new Class[]{Node.class}).newInstance(new Object[]{item}));
                } catch (Exception | IllegalAccessException | IllegalArgumentException | InstantiationException | NoSuchMethodException | SecurityException | InvocationTargetException e) {
                    throw new NodeDefs.NodeParseErrorException();
                }
            } else if (name.equals("listend")) {
                this.isEndOfList = true;
            }
        }
    }

    NodeList() {
    }

    public int Size() {
        return this.Items.size();
    }

    public boolean IsEndOfList() {
        return this.isEndOfList;
    }

    public void ClearEndOfList() {
        this.isEndOfList = false;
    }

    public boolean equals(NodeInfo otherNode) {
        return false;
    }

    public List<NodeListItem> getItems() {
        return this.Items;
    }
}
