package com.apps_lib.multiroom.browse_ir.events;

import com.apps_lib.multiroom.browse_ir.model.EIRNavigationResult;

public class NavigationResultEvent {
    public EIRNavigationResult result;

    public NavigationResultEvent(EIRNavigationResult result2) {
        this.result = result2;
    }
}
