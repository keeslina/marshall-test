package com.apps_lib.multiroom.myHome;

import android.content.Context;
import com.apps_lib.multiroom.R;
import com.frontier_silicon.NetRemoteLib.Node.BasePlayStatus;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysPower;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavPresetCurrentPreset;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayStatus;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysPower;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.frontier_silicon.components.multiroom.MultiroomDeviceModel;
import com.frontier_silicon.components.multiroom.MultiroomGroupManager;
import java.util.Map;

public class HomeSpeakerPlayInformationProvider {

    public interface IHomeSpeakerPlayInformationListener {
        void onPlayInfoRetrieved(HomeSpeakerPlayModel homeSpeakerPlayModel);
    }

    public static void retrieveSpeakerPlayingInfo(MultiroomDeviceModel deviceModel, Context context, IHomeSpeakerPlayInformationListener listener) {
        final HomeSpeakerPlayModel playModel = new HomeSpeakerPlayModel();
        final Radio serverRadio = MultiroomGroupManager.getInstance().getServerOrUngroupedRadio(deviceModel);
        if (serverRadio == null) {
            listener.onPlayInfoRetrieved(playModel);
            return;
        }
        final IHomeSpeakerPlayInformationListener iHomeSpeakerPlayInformationListener = listener;
        final MultiroomDeviceModel multiroomDeviceModel = deviceModel;
        final Context context2 = context;
        RadioNodeUtil.getNodesFromRadioAsync(serverRadio, new Class[]{NodePlayStatus.class, NodeNavPresetCurrentPreset.class, NodeSysPower.class}, false, new RadioNodeUtil.INodesResultListener() {
            public void onNodesResult(Map<Class, NodeInfo> nodes) {
                NodePlayStatus nodePlayStatus = (NodePlayStatus) nodes.get(NodePlayStatus.class);
                NodeSysPower nodeSysPower = (NodeSysPower) nodes.get(NodeSysPower.class);
                if (nodePlayStatus == null || nodeSysPower == null || !HomeSpeakerPlayInformationProvider.isPlayingOrRelated(nodePlayStatus) || nodeSysPower.getValueEnum() == BaseSysPower.Ord.OFF) {
                    iHomeSpeakerPlayInformationListener.onPlayInfoRetrieved(playModel);
                    return;
                }
                playModel.isPlaying = true;
                HomeSpeakerPlayInformationProvider.retrievePlayInformation(multiroomDeviceModel, context2, serverRadio, playModel, nodes, iHomeSpeakerPlayInformationListener);
            }
        });
    }

    /* access modifiers changed from: private */
    public static void retrievePlayInformation(MultiroomDeviceModel deviceModel, final Context context, Radio serverRadio, final HomeSpeakerPlayModel playModel, Map<Class, NodeInfo> nodes, final IHomeSpeakerPlayInformationListener listener) {
        if (serverRadio.equals(deviceModel.mRadio)) {
            playModel.isPlayingAndServer = true;
            NodeNavPresetCurrentPreset nodeNavPresetCurrentPreset = (NodeNavPresetCurrentPreset) nodes.get(NodeNavPresetCurrentPreset.class);
            if (nodeNavPresetCurrentPreset == null || nodeNavPresetCurrentPreset.getValue().intValue() == -1) {
                serverRadio.getMode(new Radio.IRadioModeCallback() {
                    public void getCurrentMode(NodeSysCapsValidModes.Mode currentMode) {
                        if (currentMode == NodeSysCapsValidModes.Mode.Cast) {
                            HomeSpeakerPlayInformationProvider.retriveCastInformation(playModel, context, listener);
                            return;
                        }
                        if (currentMode == NodeSysCapsValidModes.Mode.Standby || currentMode == NodeSysCapsValidModes.Mode.Audsync || currentMode == NodeSysCapsValidModes.Mode.UnknownMode || currentMode == NodeSysCapsValidModes.Mode.None) {
                            playModel.playingInformation = null;
                        } else {
                            playModel.playingInformation = HomeSpeakerPlayInformationProvider.getModeForUEApp(context, currentMode);
                        }
                        listener.onPlayInfoRetrieved(playModel);
                    }
                });
                return;
            }
            playModel.playingInformation = context.getString(R.string.playing_preset_number, new Object[]{Integer.valueOf(nodeNavPresetCurrentPreset.getValue().intValue() + 1)});
            listener.onPlayInfoRetrieved(playModel);
            return;
        }
        playModel.playingInformation = context.getString(R.string.playing_from_radio_name, new Object[]{serverRadio.getFriendlyName()});
        listener.onPlayInfoRetrieved(playModel);
    }

    /* access modifiers changed from: private */
    public static String getModeForUEApp(Context context, NodeSysCapsValidModes.Mode mode) {
        switch (mode) {
            case AuxIn:
                return context.getString(R.string.carousel_aux_caps);
            default:
                return mode.toString();
        }
    }

    /* access modifiers changed from: private */
    public static void retriveCastInformation(HomeSpeakerPlayModel playModel, Context context, IHomeSpeakerPlayInformationListener listener) {
        playModel.playingInformation = context.getString(R.string.playing_chromecast_built_in);
        playModel.isPlayingCast = true;
        listener.onPlayInfoRetrieved(playModel);
    }

    /* access modifiers changed from: private */
    public static boolean isPlayingOrRelated(NodePlayStatus nodePlayStatus) {
        return nodePlayStatus.getValueEnum() == BasePlayStatus.Ord.PLAYING || nodePlayStatus.getValueEnum() == BasePlayStatus.Ord.BUFFERING || nodePlayStatus.getValueEnum() == BasePlayStatus.Ord.REBUFFERING;
    }
}
