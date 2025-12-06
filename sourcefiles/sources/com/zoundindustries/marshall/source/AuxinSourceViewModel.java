package com.zoundindustries.marshall.source;

import android.view.View;
import com.apps_lib.multiroom.connection.ConnectionManager;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;

public class AuxinSourceViewModel extends SourceViewModelBase {
    private IActiveStatusProvider mActiveStatusProvider;

    public AuxinSourceViewModel(IActiveStatusProvider activeStatusProvider) {
        super(NodeSysCapsValidModes.Mode.AuxIn);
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
