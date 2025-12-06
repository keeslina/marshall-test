package com.frontier_silicon.components.multiroom;

import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomClientMute0;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomClientMute1;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomClientMute2;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomClientMute3;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysAudioMute;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomClientMute0;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomClientMute1;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomClientMute2;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomClientMute3;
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
import java.util.Map;

public class MultiroomVolumeUtil {
    public static final int MASTER_VOLUME_ID = -1;
    private static final int MIN_TIME_BETWEEN_VOLUME_SET_MS = 100;
    public static final int SINGLE_DEVICE_VOLUME_ID = 255;
    private long mLastTimeVolumeSet = 0;
    private MultiroomGroupManager mMultiroomManager;
    private NetRemoteManager mNetRemoteManager;
    /* access modifiers changed from: private */
    public boolean mNewVolumeShouldBeSent = false;
    /* access modifiers changed from: private */
    public boolean mServerRequestInProgress = false;
    private long mVolSteps = 0;
    /* access modifiers changed from: private */
    public NodeInfo mVolumeNode;

    public MultiroomVolumeUtil(MultiroomGroupManager multiroomManager, NetRemoteManager netRemoteManager) {
        this.mMultiroomManager = multiroomManager;
        this.mNetRemoteManager = netRemoteManager;
    }

    public long updateVolumeSteps() {
        NodeSysCapsVolumeSteps volStepNode;
        Radio radio = this.mNetRemoteManager.getCurrentRadio();
        if (this.mNetRemoteManager.checkConnection(radio) && (volStepNode = (NodeSysCapsVolumeSteps) radio.getNodeSyncGetter(NodeSysCapsVolumeSteps.class).get()) != null) {
            this.mVolSteps = volStepNode.getValue().longValue();
        }
        return this.mVolSteps;
    }

    public long getVolumeSteps() {
        return this.mVolSteps;
    }

    private boolean canSetVolume(long clientId) {
        return System.currentTimeMillis() - this.mLastTimeVolumeSet > 100 || clientId == 255;
    }

    public void setVolumeInSteps(int volume, long clientId, boolean forceUpdate) {
        if (canSetVolume(clientId) || forceUpdate) {
            if (clientId == -1) {
                setVolumeForMaster(volume, false);
            } else if (clientId == 255) {
                setVolumeForServer(volume, false);
            } else {
                setVolumeForClient(volume, clientId, false);
            }
            this.mLastTimeVolumeSet = System.currentTimeMillis();
        }
    }

    public void setVolume(int volume, long clientId, boolean forceUpdate) {
        if (canSetVolume(clientId) || forceUpdate) {
            if (clientId == -1) {
                setVolumeForMaster(volume, true);
            } else if (clientId == 255) {
                setVolumeForServer(volume, true);
            } else {
                setVolumeForClient(volume, clientId, true);
            }
            this.mLastTimeVolumeSet = System.currentTimeMillis();
        }
    }

    private void setVolumeForServer(int volume, boolean inPercent) {
        if (inPercent) {
            volume = RadioNodeUtil.convertPercentVolumeToRadioVolume(volume, this.mVolSteps);
        }
        setVolumeForAll(new NodeSysAudioVolume(Long.valueOf((long) volume)));
    }

    private void setVolumeForClient(int volume, long clientId, boolean inPercent) {
        if (this.mNetRemoteManager.checkConnection(this.mNetRemoteManager.getCurrentRadio())) {
            if (inPercent) {
                volume = RadioNodeUtil.convertPercentVolumeToRadioVolume(volume, this.mVolSteps);
            }
            if (clientId == 0) {
                setVolumeForAll(new NodeMultiroomClientVolume0(Long.valueOf((long) volume)));
            }
            if (clientId == 1) {
                setVolumeForAll(new NodeMultiroomClientVolume1(Long.valueOf((long) volume)));
            }
            if (clientId == 2) {
                setVolumeForAll(new NodeMultiroomClientVolume2(Long.valueOf((long) volume)));
            }
            if (clientId == 3) {
                setVolumeForAll(new NodeMultiroomClientVolume3(Long.valueOf((long) volume)));
            }
        }
    }

    private void setVolumeForMaster(int volume, boolean inPercent) {
        if (inPercent) {
            volume = RadioNodeUtil.convertPercentVolumeToRadioVolume(volume, this.mVolSteps);
        }
        setVolumeForAll(new NodeMultiroomGroupMasterVolume(Long.valueOf((long) volume)));
    }

    /* access modifiers changed from: private */
    public void setVolumeForAll(NodeInfo volumeNode) {
        this.mVolumeNode = volumeNode;
        if (this.mServerRequestInProgress) {
            this.mNewVolumeShouldBeSent = true;
            return;
        }
        Radio radio = this.mNetRemoteManager.getCurrentRadio();
        if (this.mNetRemoteManager.checkConnection(radio)) {
            this.mServerRequestInProgress = true;
            RadioNodeUtil.setNodeToRadioAsync(radio, this.mVolumeNode, new RadioNodeUtil.INodeSetResultListener() {
                public void onNodeSetResult(boolean success) {
                    boolean unused = MultiroomVolumeUtil.this.mServerRequestInProgress = false;
                    if (MultiroomVolumeUtil.this.mNewVolumeShouldBeSent) {
                        boolean unused2 = MultiroomVolumeUtil.this.mNewVolumeShouldBeSent = false;
                        MultiroomVolumeUtil.this.setVolumeForAll(MultiroomVolumeUtil.this.mVolumeNode);
                    }
                }
            });
        }
    }

    public void setMute(boolean mute, long clientId) {
        if (clientId != -1) {
            if (clientId == 255) {
                setMuteForServer(mute);
            } else {
                setMuteForClient(mute, clientId);
            }
        }
    }

    private void setMuteForClient(boolean mute, long clientId) {
        long muteValue = 0;
        if (mute) {
            muteValue = 1;
        }
        Radio radio = this.mNetRemoteManager.getCurrentRadio();
        if (this.mNetRemoteManager.checkConnection(radio)) {
            if (clientId == 0) {
                radio.setNode((NodeInfo) new NodeMultiroomClientMute0(Long.valueOf(muteValue)), false);
            }
            if (clientId == 1) {
                radio.setNode((NodeInfo) new NodeMultiroomClientMute1(Long.valueOf(muteValue)), false);
            }
            if (clientId == 2) {
                radio.setNode((NodeInfo) new NodeMultiroomClientMute2(Long.valueOf(muteValue)), false);
            }
            if (clientId == 3) {
                radio.setNode((NodeInfo) new NodeMultiroomClientMute3(Long.valueOf(muteValue)), false);
            }
        }
    }

    private void setMuteForServer(boolean mute) {
        Radio radio = this.mNetRemoteManager.getCurrentRadio();
        if (this.mNetRemoteManager.checkConnection(radio)) {
            radio.setNode((NodeInfo) new NodeSysAudioMute(mute ? BaseSysAudioMute.Ord.MUTE : BaseSysAudioMute.Ord.NOT_MUTE), false);
        }
    }

    public int getVolumeInSteps(long clientId) {
        long volume;
        if (clientId == -1) {
            volume = getMasterVolume();
        } else if (clientId == 255) {
            volume = getServerVolume();
        } else {
            volume = getClientVolume(clientId);
        }
        return (int) volume;
    }

    public int getVolume(long clientId) {
        long volume;
        if (clientId == -1) {
            volume = getMasterVolume();
        } else if (clientId == 255) {
            volume = getServerVolume();
        } else {
            volume = getClientVolume(clientId);
        }
        return (int) ((long) RadioNodeUtil.convertValueToPercent(volume, this.mVolSteps));
    }

    private long getServerVolume() {
        long volume = 0;
        Radio radio = this.mNetRemoteManager.getCurrentRadio();
        if (!this.mNetRemoteManager.checkConnection(radio)) {
            return 0;
        }
        NodeSysAudioVolume volumeNode = (NodeSysAudioVolume) radio.getNodeSyncGetter(NodeSysAudioVolume.class).get();
        if (volumeNode != null) {
            volume = volumeNode.getValue().longValue();
        }
        return volume;
    }

    private long getClientVolume(long clientId) {
        NodeMultiroomClientVolume3 volNode;
        NodeMultiroomClientVolume2 volNode2;
        NodeMultiroomClientVolume1 volNode3;
        NodeMultiroomClientVolume0 volNode4;
        long volume = 0;
        Radio radio = this.mNetRemoteManager.getCurrentRadio();
        if (!this.mNetRemoteManager.checkConnection(radio)) {
            return 0;
        }
        if (clientId == 0 && (volNode4 = (NodeMultiroomClientVolume0) radio.getNodeSyncGetter(NodeMultiroomClientVolume0.class).get()) != null) {
            volume = volNode4.getValue().longValue();
        }
        if (clientId == 1 && (volNode3 = (NodeMultiroomClientVolume1) radio.getNodeSyncGetter(NodeMultiroomClientVolume1.class).get()) != null) {
            volume = volNode3.getValue().longValue();
        }
        if (clientId == 2 && (volNode2 = (NodeMultiroomClientVolume2) radio.getNodeSyncGetter(NodeMultiroomClientVolume2.class).get()) != null) {
            volume = volNode2.getValue().longValue();
        }
        if (clientId == 3 && (volNode = (NodeMultiroomClientVolume3) radio.getNodeSyncGetter(NodeMultiroomClientVolume3.class).get()) != null) {
            volume = volNode.getValue().longValue();
        }
        return volume;
    }

    private long getMasterVolume() {
        long volume = 0;
        Radio radio = this.mNetRemoteManager.getCurrentRadio();
        if (!this.mNetRemoteManager.checkConnection(radio)) {
            return 0;
        }
        NodeMultiroomGroupMasterVolume volNode = (NodeMultiroomGroupMasterVolume) radio.getNodeSyncGetter(NodeMultiroomGroupMasterVolume.class).get();
        if (volNode != null) {
            volume = volNode.getValue().longValue();
        }
        return volume;
    }

    public boolean getMute(long clientId) {
        if (clientId == -1) {
            return getMasterMute();
        }
        if (clientId == 255) {
            return getServerMute();
        }
        return getClientMute(clientId);
    }

    /* JADX WARNING: Code restructure failed: missing block: B:2:0x000f, code lost:
        r1 = (com.frontier_silicon.NetRemoteLib.Node.NodeSysAudioMute) r2.getNodeSyncGetter(com.frontier_silicon.NetRemoteLib.Node.NodeSysAudioMute.class).get();
     */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    private boolean getServerMute() {
        /*
            r8 = this;
            r0 = 0
            com.frontier_silicon.components.NetRemoteManager r3 = r8.mNetRemoteManager
            com.frontier_silicon.NetRemoteLib.Radio.Radio r2 = r3.getCurrentRadio()
            com.frontier_silicon.components.NetRemoteManager r3 = r8.mNetRemoteManager
            boolean r3 = r3.checkConnection(r2)
            if (r3 == 0) goto L_0x0031
            java.lang.Class<com.frontier_silicon.NetRemoteLib.Node.NodeSysAudioMute> r3 = com.frontier_silicon.NetRemoteLib.Node.NodeSysAudioMute.class
            com.frontier_silicon.NetRemoteLib.Radio.nodeCommunication.NodeSyncGetter r3 = r2.getNodeSyncGetter(r3)
            com.frontier_silicon.NetRemoteLib.Node.NodeInfo r1 = r3.get()
            com.frontier_silicon.NetRemoteLib.Node.NodeSysAudioMute r1 = (com.frontier_silicon.NetRemoteLib.Node.NodeSysAudioMute) r1
            if (r1 == 0) goto L_0x0031
            java.lang.Long r3 = r1.getValue()
            long r4 = r3.longValue()
            com.frontier_silicon.NetRemoteLib.Node.BaseSysAudioMute$Ord r3 = com.frontier_silicon.NetRemoteLib.Node.BaseSysAudioMute.Ord.MUTE
            int r3 = r3.ordinal()
            long r6 = (long) r3
            int r3 = (r4 > r6 ? 1 : (r4 == r6 ? 0 : -1))
            if (r3 != 0) goto L_0x0032
            r0 = 1
        L_0x0031:
            return r0
        L_0x0032:
            r0 = 0
            goto L_0x0031
        */
        throw new UnsupportedOperationException("Method not decompiled: com.frontier_silicon.components.multiroom.MultiroomVolumeUtil.getServerMute():boolean");
    }

    private boolean getClientMute(long clientId) {
        NodeMultiroomClientMute3 muteNode;
        NodeMultiroomClientMute2 muteNode2;
        NodeMultiroomClientMute1 muteNode3;
        NodeMultiroomClientMute0 muteNode4;
        boolean mute = false;
        Radio radio = this.mNetRemoteManager.getCurrentRadio();
        if (!this.mNetRemoteManager.checkConnection(radio)) {
            return false;
        }
        if (clientId == 0 && (muteNode4 = (NodeMultiroomClientMute0) radio.getNodeSyncGetter(NodeMultiroomClientMute0.class).get()) != null) {
            mute = muteNode4.getValue().longValue() == ((long) BaseMultiroomClientMute0.Ord.MUTE.ordinal());
        }
        if (clientId == 1 && (muteNode3 = (NodeMultiroomClientMute1) radio.getNodeSyncGetter(NodeMultiroomClientMute1.class).get()) != null) {
            if (muteNode3.getValue().longValue() == ((long) BaseMultiroomClientMute1.Ord.MUTE.ordinal())) {
                mute = true;
            } else {
                mute = false;
            }
        }
        if (clientId == 2 && (muteNode2 = (NodeMultiroomClientMute2) radio.getNodeSyncGetter(NodeMultiroomClientMute2.class).get()) != null) {
            if (muteNode2.getValue().longValue() == ((long) BaseMultiroomClientMute2.Ord.MUTE.ordinal())) {
                mute = true;
            } else {
                mute = false;
            }
        }
        if (clientId == 3 && (muteNode = (NodeMultiroomClientMute3) radio.getNodeSyncGetter(NodeMultiroomClientMute3.class).get()) != null) {
            if (muteNode.getValue().longValue() == ((long) BaseMultiroomClientMute3.Ord.MUTE.ordinal())) {
                mute = true;
            } else {
                mute = false;
            }
        }
        return mute;
    }

    private boolean getMasterMute() {
        boolean mute = getServerMute();
        int maxClients = (int) this.mMultiroomManager.getMaxNumClients();
        for (int clientId = 0; clientId < maxClients; clientId++) {
            if (this.mMultiroomManager.findClient((long) clientId) != null) {
                mute = mute && getClientMute((long) clientId);
            }
        }
        return mute;
    }

    private boolean getMasterMuteMultiple() {
        boolean mute = false;
        Radio radio = this.mNetRemoteManager.getCurrentRadio();
        if (!this.mNetRemoteManager.checkConnection(radio)) {
            return false;
        }
        Map<Class, NodeInfo> muteNodes = radio.getNodesSyncGetter(new Class[]{NodeSysAudioMute.class, NodeMultiroomClientMute0.class, NodeMultiroomClientMute1.class, NodeMultiroomClientMute2.class, NodeMultiroomClientMute3.class}).get();
        if (muteNodes == null) {
            return false;
        }
        NodeSysAudioMute serverMute = (NodeSysAudioMute) muteNodes.get(NodeSysAudioMute.class);
        NodeMultiroomClientMute0 client0Mute = (NodeMultiroomClientMute0) muteNodes.get(NodeMultiroomClientMute0.class);
        NodeMultiroomClientMute1 client1Mute = (NodeMultiroomClientMute1) muteNodes.get(NodeMultiroomClientMute1.class);
        NodeMultiroomClientMute2 client2Mute = (NodeMultiroomClientMute2) muteNodes.get(NodeMultiroomClientMute2.class);
        NodeMultiroomClientMute3 client3Mute = (NodeMultiroomClientMute3) muteNodes.get(NodeMultiroomClientMute3.class);
        if (serverMute != null) {
            if (serverMute.getValue().longValue() == ((long) BaseSysAudioMute.Ord.MUTE.ordinal())) {
                mute = true;
            } else {
                mute = false;
            }
        }
        if (client0Mute != null) {
            if (!mute || client0Mute.getValue().longValue() != ((long) BaseMultiroomClientMute0.Ord.MUTE.ordinal())) {
                mute = false;
            } else {
                mute = true;
            }
        }
        if (client1Mute != null) {
            if (!mute || client1Mute.getValue().longValue() != ((long) BaseMultiroomClientMute1.Ord.MUTE.ordinal())) {
                mute = false;
            } else {
                mute = true;
            }
        }
        if (client2Mute != null) {
            if (!mute || client2Mute.getValue().longValue() != ((long) BaseMultiroomClientMute2.Ord.MUTE.ordinal())) {
                mute = false;
            } else {
                mute = true;
            }
        }
        if (client3Mute == null) {
            return mute;
        }
        if (!mute || client3Mute.getValue().longValue() != ((long) BaseMultiroomClientMute3.Ord.MUTE.ordinal())) {
            return false;
        }
        return true;
    }
}
