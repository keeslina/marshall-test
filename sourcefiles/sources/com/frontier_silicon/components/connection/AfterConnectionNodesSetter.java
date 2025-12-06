package com.frontier_silicon.components.connection;

import com.frontier_silicon.NetRemoteLib.Node.BaseCastTos;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomDeviceTransportOptimisation;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysCfgIrAutoPlayFlag;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysNetKeepConnected;
import com.frontier_silicon.NetRemoteLib.Node.NodeCastTos;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomDeviceTransportOptimisation;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCfgIrAutoPlayFlag;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetKeepConnected;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.CommonPreferences;
import com.frontier_silicon.components.multiroom.MultiroomDeviceModel;
import com.frontier_silicon.components.multiroom.MultiroomGroupManager;
import java.util.List;

public class AfterConnectionNodesSetter {
    public static void setTransportOptimisationToAllClientsSync(Radio radio) {
        Boolean isTransportOptimised;
        MultiroomGroupManager multiroomGroupManager = MultiroomGroupManager.getInstance();
        MultiroomDeviceModel serverDeviceModel = multiroomGroupManager.getDeviceByUdn(radio.getUDN());
        if (serverDeviceModel != null && serverDeviceModel.mRadio != null && serverDeviceModel.isServer() && (isTransportOptimised = isTransportOptimisedSync(serverDeviceModel.mRadio)) != null) {
            List<MultiroomDeviceModel> multiroomItems = multiroomGroupManager.getDeviceModelsFromCurrentGroup();
            for (int i = 0; i < multiroomItems.size(); i++) {
                MultiroomDeviceModel multiroomDeviceModel = multiroomItems.get(i);
                if (!multiroomDeviceModel.isServer()) {
                    setTransportOptimisationSync(multiroomDeviceModel.mRadio, isTransportOptimised);
                }
            }
        }
    }

    public static Boolean isTransportOptimisedSync(Radio radio) {
        NodeMultiroomDeviceTransportOptimisation nodeOptimisation;
        if (radio == null || (nodeOptimisation = (NodeMultiroomDeviceTransportOptimisation) radio.getNodeSyncGetter(NodeMultiroomDeviceTransportOptimisation.class).get()) == null) {
            return null;
        }
        return Boolean.valueOf(nodeOptimisation.getValueEnum() == BaseMultiroomDeviceTransportOptimisation.Ord.ENABLED);
    }

    public static void setTransportOptimisationSync(Radio radio, Boolean networkOptimisation) {
        if (radio != null) {
            radio.setNode((NodeInfo) new NodeMultiroomDeviceTransportOptimisation(networkOptimisation.booleanValue() ? BaseMultiroomDeviceTransportOptimisation.Ord.ENABLED : BaseMultiroomDeviceTransportOptimisation.Ord.DISABLED), true);
        }
    }

    public static void setCastAcceptanceToServerAndClientsSync(Radio radio, String groupId) {
        if (radio != null) {
            MultiroomGroupManager multiroomGroupManager = MultiroomGroupManager.getInstance();
            if (multiroomGroupManager.isUngroupedDevicesGroup(groupId)) {
                setCastAcceptanceNodeSync(radio);
                return;
            }
            for (MultiroomDeviceModel multiroomDeviceModel : multiroomGroupManager.getAllDevicesForGroupId(groupId)) {
                setCastAcceptanceNodeSync(multiroomDeviceModel.mRadio);
            }
        }
    }

    public static void setCastAcceptanceNodeSync(Radio radio) {
        NodeCastTos nodeCastTosStatus;
        if (radio != null && (nodeCastTosStatus = (NodeCastTos) radio.getNodeSyncGetter(NodeCastTos.class).get()) != null) {
            if (!(nodeCastTosStatus.getValueEnum() == BaseCastTos.Ord.ACTIVE)) {
                boolean castAcceptance = CommonPreferences.getInstance().getCastTosAcceptance();
                if ((nodeCastTosStatus.getValueEnum() == BaseCastTos.Ord.UNSET || nodeCastTosStatus.getValueEnum() == BaseCastTos.Ord.INACTIVE) && castAcceptance) {
                    radio.setNode((NodeInfo) new NodeCastTos(BaseCastTos.Ord.ACTIVE), true);
                }
            }
        }
    }

    public static void enableNodesAfterConnection(Radio radio) {
        if (radio != null) {
            radio.setNode((NodeInfo) new NodeSysCfgIrAutoPlayFlag(BaseSysCfgIrAutoPlayFlag.Ord.AUTOPLAY_ON), false);
            radio.setNode((NodeInfo) new NodeSysNetKeepConnected(BaseSysNetKeepConnected.Ord.YES), false);
        }
    }
}
