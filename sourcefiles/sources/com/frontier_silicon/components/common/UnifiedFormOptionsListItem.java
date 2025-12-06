package com.frontier_silicon.components.common;

import com.frontier_silicon.NetRemoteLib.Node.BaseNavContextFormOption;
import com.frontier_silicon.NetRemoteLib.Node.BaseNavFormOption;

public class UnifiedFormOptionsListItem {
    private Long key;
    private String name;

    public UnifiedFormOptionsListItem(BaseNavFormOption.ListItem listItm) {
        this.name = listItm.getName();
        this.key = listItm.getKey();
    }

    public UnifiedFormOptionsListItem(BaseNavContextFormOption.ListItem listItm) {
        this.name = listItm.getName();
        this.key = listItm.getKey();
    }

    public String getName() {
        return this.name;
    }

    public Long getKey() {
        return this.key;
    }
}
