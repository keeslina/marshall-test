package com.apps_lib.multiroom.volume;

import android.databinding.ObservableBoolean;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysAudioMute;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomClientVolume0;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomClientVolume1;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomClientVolume2;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomClientVolume3;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomGroupMasterVolume;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysAudioMute;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysAudioVolume;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsVolumeSteps;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.frontier_silicon.components.multiroom.MultiroomDeviceModel;
import com.frontier_silicon.components.multiroom.MultiroomGroupManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

public class VolumesManager {
    public static final float MUTED_OPACITY = 0.3f;
    public static final float UNMUTED_OPACITY = 0.9f;
    private static VolumesManager mInstance;
    private final int VOLUME_CHECK_PERIOD = 700;
    public ObservableBoolean allSpeakersMuted = new ObservableBoolean(false);
    private int mLastValueSent;
    private final Object mLock = new Object();
    /* access modifiers changed from: private */
    public boolean mNewVolumeShouldBeSent = false;
    /* access modifiers changed from: private */
    public boolean mServerRequestInProgress = false;
    private Timer mTimer;
    private UpdateVolumesTimerTask mTimerTask;
    private Map<String, VolumeModel> mVolumeModelsMap = new HashMap();
    /* access modifiers changed from: private */
    public NodeInfo mVolumeNode;
    public String masterUdn;
    public VolumeModel masterVolumeModel = new VolumeModel();

    public static VolumesManager getInstance() {
        if (mInstance == null) {
            mInstance = new VolumesManager();
        }
        return mInstance;
    }

    public VolumeModel getVolumeModel(String udn) {
        synchronized (this.mLock) {
            if (!this.mVolumeModelsMap.containsKey(udn)) {
                this.mVolumeModelsMap.put(udn, new VolumeModel());
            }
            updateAllSpeakersMuted();
        }
        return this.mVolumeModelsMap.get(udn);
    }

    public void startVolumeTimer() {
        stopVolumeTimer();
        this.mTimerTask = new UpdateVolumesTimerTask();
        this.mTimer = new Timer();
        this.mTimer.schedule(this.mTimerTask, 400, 700);
    }

    public void stopVolumeTimer() {
        if (this.mTimer != null) {
            this.mTimer.cancel();
            this.mTimer.purge();
            this.mTimer = null;
        }
        if (this.mTimerTask != null) {
            this.mTimerTask.cancel();
            this.mTimerTask.dispose();
            this.mTimerTask = null;
        }
    }

    public void setMasterVolumeValueToRadio(Radio radio, int value) {
        if (radio != null) {
            setVolumeForAll(radio, new NodeMultiroomGroupMasterVolume(Long.valueOf((long) value)));
            for (String udn : getUDNsOfGroup()) {
                VolumeModel volumeModel = this.mVolumeModelsMap.get(udn);
                if (volumeModel != null && volumeModel.muted.get()) {
                    RadioNodeUtil.setNodeToRadioAsync(NetRemoteManager.getInstance().getRadio(udn), new NodeSysAudioMute(BaseSysAudioMute.Ord.NOT_MUTE), (RadioNodeUtil.INodeSetResultListener) null);
                }
            }
        }
    }

    public void setVolumeValueToRadio(Radio radio, int value) {
        if (radio != null) {
            setVolumeForAll(radio, new NodeSysAudioVolume(Long.valueOf((long) value)));
            VolumeModel volumeModel = this.mVolumeModelsMap.get(radio.getUDN());
            if (volumeModel != null && volumeModel.muted.get()) {
                radio.setNode((NodeInfo) new NodeSysAudioMute(BaseSysAudioMute.Ord.NOT_MUTE), false);
            }
        }
    }

    public void setVolumeForAll(final Radio radio, NodeInfo volumeNode) {
        this.mVolumeNode = volumeNode;
        if (this.mServerRequestInProgress) {
            this.mNewVolumeShouldBeSent = true;
            return;
        }
        this.mServerRequestInProgress = true;
        RadioNodeUtil.setNodeToRadioAsync(radio, this.mVolumeNode, new RadioNodeUtil.INodeSetResultListener() {
            public void onNodeSetResult(boolean success) {
                boolean unused = VolumesManager.this.mServerRequestInProgress = false;
                if (VolumesManager.this.mNewVolumeShouldBeSent) {
                    boolean unused2 = VolumesManager.this.mNewVolumeShouldBeSent = false;
                    VolumesManager.this.setVolumeForAll(radio, VolumesManager.this.mVolumeNode);
                }
            }
        });
    }

    public void setMuteToRadio(Radio radio, boolean mute) {
        if (radio != null) {
            radio.setNode((NodeInfo) new NodeSysAudioMute(mute ? BaseSysAudioMute.Ord.MUTE : BaseSysAudioMute.Ord.NOT_MUTE), false);
        }
    }

    /* access modifiers changed from: private */
    public void setVolumeValueInternal(String udn, int value) {
        getVolumeModel(udn).value.set(value);
    }

    /* access modifiers changed from: private */
    public void setMuteValueInternal(String udn, boolean muted) {
        VolumeModel volumeModel = getVolumeModel(udn);
        if (volumeModel.muted.get() != muted) {
            volumeModel.muted.set(muted);
            updateMasterMute();
            updateAllSpeakersMuted();
        }
    }

    private void updateAllSpeakersMuted() {
        boolean isMuted = this.masterVolumeModel.muted.get();
        for (String udn : getAllUdnsOfRegisteredVolumes()) {
            isMuted &= this.mVolumeModelsMap.get(udn).muted.get();
        }
        this.allSpeakersMuted.set(isMuted);
    }

    private void updateMasterMute() {
        boolean isMuted = true;
        Iterator<String> it = getUDNsOfGroup().iterator();
        while (true) {
            if (it.hasNext()) {
                VolumeModel volumeModel = this.mVolumeModelsMap.get(it.next());
                if (volumeModel != null && !volumeModel.muted.get()) {
                    isMuted = false;
                    break;
                }
            } else {
                break;
            }
        }
        this.masterVolumeModel.muted.set(isMuted);
    }

    private List<String> getUDNsOfGroup() {
        List<String> udns = new ArrayList<>();
        MultiroomDeviceModel serverDeviceModel = MultiroomGroupManager.getInstance().getDeviceByUdn(this.masterUdn);
        if (serverDeviceModel != null) {
            for (MultiroomDeviceModel deviceModel : MultiroomGroupManager.getInstance().getAllDevicesForGroupId(serverDeviceModel.mGroupId)) {
                udns.add(deviceModel.mRadio.getUDN());
            }
        }
        return udns;
    }

    public void toggleMuteAll(boolean checked) {
        if (this.allSpeakersMuted.get() != checked) {
            for (String udn : getAllUdnsOfRegisteredVolumes()) {
                setMuteToRadio(NetRemoteManager.getInstance().getRadio(udn), checked);
            }
        }
    }

    public class UpdateVolumesTimerTask extends TimerTask {
        private boolean isCanceled = false;

        public UpdateVolumesTimerTask() {
        }

        public void run() {
            if (!this.isCanceled) {
                VolumesManager.this.updateVolumes();
            }
        }

        public void dispose() {
            this.isCanceled = true;
        }
    }

    /* access modifiers changed from: private */
    public void updateVolumes() {
        updateMasterVolume();
        updateSpeakerVolumes();
    }

    private void updateSpeakerVolumes() {
        for (String udn : getAllUdnsOfRegisteredVolumes()) {
            Radio radio = NetRemoteManager.getInstance().getRadio(udn);
            if (radio == null) {
                this.mVolumeModelsMap.remove(udn);
            } else {
                updateVolumeForRadioAsync(radio);
            }
        }
    }

    private List<String> getAllUdnsOfRegisteredVolumes() {
        List<String> udns;
        synchronized (this.mLock) {
            udns = new ArrayList<>(this.mVolumeModelsMap.keySet());
        }
        return udns;
    }

    private void updateVolumeForRadioAsync(Radio radio) {
        final String udn = radio.getUDN();
        RadioNodeUtil.getNodesFromRadioAsync(radio, new Class[]{NodeSysAudioVolume.class, NodeSysAudioMute.class}, false, new RadioNodeUtil.INodesResultListener() {
            public void onNodesResult(Map<Class, NodeInfo> nodes) {
                NodeSysAudioVolume volumeNode = (NodeSysAudioVolume) nodes.get(NodeSysAudioVolume.class);
                if (volumeNode != null && !VolumesManager.this.mServerRequestInProgress) {
                    VolumesManager.this.setVolumeValueInternal(udn, volumeNode.getValue().intValue());
                }
                NodeSysAudioMute muteNode = (NodeSysAudioMute) nodes.get(NodeSysAudioMute.class);
                if (muteNode != null) {
                    VolumesManager.this.setMuteValueInternal(udn, muteNode.getValueEnum() == BaseSysAudioMute.Ord.MUTE);
                }
            }
        });
    }

    private void getMultiroomClinetsVolume(Radio radio) {
        if (radio != null && NetRemoteManager.getInstance().checkConnection(radio)) {
            Map<Class, NodeInfo> volumeNodes = radio.getNodesSyncGetter(new Class[]{NodeMultiroomClientVolume0.class, NodeMultiroomClientVolume1.class, NodeMultiroomClientVolume2.class, NodeMultiroomClientVolume3.class}).get();
            NodeMultiroomClientVolume0 volume0 = (NodeMultiroomClientVolume0) volumeNodes.get(NodeMultiroomClientVolume0.class);
            NodeMultiroomClientVolume1 volume1 = (NodeMultiroomClientVolume1) volumeNodes.get(NodeMultiroomClientVolume1.class);
            NodeMultiroomClientVolume2 volume2 = (NodeMultiroomClientVolume2) volumeNodes.get(NodeMultiroomClientVolume2.class);
            NodeMultiroomClientVolume3 volume3 = (NodeMultiroomClientVolume3) volumeNodes.get(NodeMultiroomClientVolume3.class);
            if (volume0 != null) {
                volume0.getValue().intValue();
            }
            if (volume1 != null) {
                volume1.getValue().intValue();
            }
            if (volume2 != null) {
                volume2.getValue().intValue();
            }
            if (volume3 != null) {
                volume3.getValue().intValue();
            }
        }
    }

    private void updateMasterVolume() {
        Radio serverRadio = NetRemoteManager.getInstance().getRadio(this.masterUdn);
        if (serverRadio != null) {
            RadioNodeUtil.getNodeFromRadioAsync(serverRadio, NodeMultiroomGroupMasterVolume.class, new RadioNodeUtil.INodeResultListener() {
                public void onNodeResult(NodeInfo node) {
                    if (node != null) {
                        VolumesManager.this.masterVolumeModel.value.set(((NodeMultiroomGroupMasterVolume) node).getValue().intValue());
                    }
                }
            });
        }
    }

    public void retrieveVolumeSteps(MultiroomDeviceModel deviceModel, final VolumeModel volumeModel) {
        if (deviceModel != null && deviceModel.mRadio != null && volumeModel != null && !volumeModel.stepsRetrieved) {
            RadioNodeUtil.getNodeFromRadioAsync(deviceModel.mRadio, NodeSysCapsVolumeSteps.class, new RadioNodeUtil.INodeResultListener() {
                public void onNodeResult(NodeInfo node) {
                    if (node != null) {
                        volumeModel.stepsRetrieved = true;
                        volumeModel.steps.set(((NodeSysCapsVolumeSteps) node).getValue().intValue());
                    }
                }
            });
        }
    }
}
