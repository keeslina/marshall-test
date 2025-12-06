package com.zoundindustries.marshall.source;

import android.view.View;
import com.apps_lib.multiroom.connection.ConnectionManager;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;

public class RCASourceViewModel extends SourceViewModelBase {
    private IActiveStatusProvider mActiveStatusProvider;

    public RCASourceViewModel(IActiveStatusProvider activeStatusProvider) {
        super(NodeSysCapsValidModes.Mode.RCA);
        this.mActiveStatusProvider = activeStatusProvider;
    }

    public Radio getActionableRadio() {
        return ConnectionManager.getInstance().getSelectedRadio();
    }

    public void onActivateClicked(View view) {
        if (this.mActiveStatusProvider.isActive()) {
            super.onActivateClicked(view);
        }
    }
}
