package com.apps_lib.multiroom.browse_ir.model;

import com.frontier_silicon.NetRemoteLib.Node.BaseNavList;
import com.frontier_silicon.NetRemoteLib.Node.NodeListItem;

public class BrowseIRItemModel {
    private BaseNavList.ListItem mNavListItem = null;

    public BrowseIRItemModel(BaseNavList.ListItem navListItem) {
        this.mNavListItem = navListItem;
    }

    public String getName() {
        if (this.mNavListItem != null) {
            return this.mNavListItem.getName();
        }
        return "";
    }

    public Long getKey() {
        if (this.mNavListItem != null) {
            return this.mNavListItem.getKey();
        }
        return -1L;
    }

    public boolean isDirectory() {
        return this.mNavListItem != null && this.mNavListItem.getType() == NodeListItem.FieldType.Directory;
    }

    public boolean isPlayable() {
        return this.mNavListItem != null && this.mNavListItem.getType() == NodeListItem.FieldType.PlayableItem;
    }

    public boolean isSearch() {
        return this.mNavListItem != null && this.mNavListItem.getType() == NodeListItem.FieldType.SearchDirectory;
    }
}
