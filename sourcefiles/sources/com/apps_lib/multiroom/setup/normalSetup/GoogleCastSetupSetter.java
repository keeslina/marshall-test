package com.apps_lib.multiroom.setup.normalSetup;

import com.frontier_silicon.NetRemoteLib.Node.BaseCastTos;
import com.frontier_silicon.NetRemoteLib.Node.BaseCastUsageReport;
import com.frontier_silicon.NetRemoteLib.Node.NodeCastTos;
import com.frontier_silicon.NetRemoteLib.Node.NodeCastUsageReport;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;

class GoogleCastSetupSetter {
    private Radio mRadio;

    GoogleCastSetupSetter(Radio radio) {
        this.mRadio = radio;
    }

    /* access modifiers changed from: package-private */
    public boolean setCastAcceptance() {
        if (this.mRadio == null) {
            return false;
        }
        NodeCastTos nodeCastTosStatus = (NodeCastTos) this.mRadio.getNodeSyncGetter(NodeCastTos.class).get();
        if (!(nodeCastTosStatus == null || nodeCastTosStatus.getValueEnum() == BaseCastTos.Ord.ACTIVE)) {
            this.mRadio.setNode((NodeInfo) new NodeCastTos(BaseCastTos.Ord.ACTIVE), true);
        }
        NodeCastUsageReport nodeCastUsageReport = (NodeCastUsageReport) this.mRadio.getNodeSyncGetter(NodeCastUsageReport.class).get();
        if (nodeCastUsageReport == null || nodeCastUsageReport.getValueEnum() == BaseCastUsageReport.Ord.ACTIVE) {
            return true;
        }
        this.mRadio.setNode((NodeInfo) new NodeCastUsageReport(BaseCastUsageReport.Ord.ACTIVE), true);
        return true;
    }
}
