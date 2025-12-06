package com.frontier_silicon.components.common;

import com.frontier_silicon.NetRemoteLib.Node.BaseNavContextFormItem;
import com.frontier_silicon.NetRemoteLib.Node.BaseNavFormItem;
import com.frontier_silicon.NetRemoteLib.Node.NodeListItem;

public class UnifiedFormListItem {
    private String description;
    private String id;
    private NodeListItem.FormItemType itemType;
    private long key;
    private String label;
    private long optionsCnt;

    public UnifiedFormListItem(BaseNavFormItem.ListItem listItm) {
        this.itemType = listItm.getFormItemType();
        this.id = listItm.getId();
        this.label = listItm.getLabel();
        this.description = listItm.getDescription();
        this.optionsCnt = listItm.getOptionsCount().longValue();
        this.key = listItm.getKey().longValue();
    }

    public UnifiedFormListItem(BaseNavContextFormItem.ListItem listItm) {
        this.itemType = listItm.getFormItemType();
        this.id = listItm.getId();
        this.label = listItm.getLabel();
        this.description = listItm.getDescription();
        this.optionsCnt = listItm.getOptionsCount().longValue();
        this.key = listItm.getKey().longValue();
    }

    public NodeListItem.FormItemType getFormItemType() {
        return this.itemType;
    }

    public String getId() {
        return this.id;
    }

    public String getLabel() {
        return this.label;
    }

    public String getDescription() {
        return this.description;
    }

    public Long getOptionsCount() {
        return Long.valueOf(this.optionsCnt);
    }

    public Long getKey() {
        return Long.valueOf(this.key);
    }
}
