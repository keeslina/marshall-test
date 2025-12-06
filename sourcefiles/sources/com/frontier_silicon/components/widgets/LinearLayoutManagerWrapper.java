package com.frontier_silicon.components.widgets;

import android.content.Context;
import android.support.v7.widget.LinearLayoutManager;

public class LinearLayoutManagerWrapper extends LinearLayoutManager {
    public LinearLayoutManagerWrapper(Context context) {
        super(context);
    }

    public boolean supportsPredictiveItemAnimations() {
        return false;
    }
}
