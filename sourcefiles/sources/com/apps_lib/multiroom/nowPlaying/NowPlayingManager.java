package com.apps_lib.multiroom.nowPlaying;

import android.databinding.ObservableBoolean;
import android.graphics.Bitmap;
import com.frontier_silicon.NetRemoteLib.Node.BasePlayControl;
import com.frontier_silicon.NetRemoteLib.Node.BasePlayRepeat;
import com.frontier_silicon.NetRemoteLib.Node.BasePlayShuffle;
import com.frontier_silicon.NetRemoteLib.Node.NodeCastAppName;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomGroupState;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayCaps;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayControl;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayErrorStr;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayInfoAlbum;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayInfoArtist;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayInfoDuration;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayInfoName;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayInfoText;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayPosition;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayRepeat;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayShuffle;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayShuffleStatus;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayStatus;
import com.frontier_silicon.NetRemoteLib.Node.NodeSpotifyPlaylistName;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysMode;
import com.frontier_silicon.NetRemoteLib.Radio.INodeNotificationCallback;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.RadioNodeUtil;
import java.util.Map;
import org.greenrobot.eventbus.EventBus;

public class NowPlayingManager implements INodeNotificationCallback {
    private static NowPlayingManager mInstance;
    /* access modifiers changed from: private */
    public NowPlayingDataModel mNowPlayingDataModel = new NowPlayingDataModel();
    private Radio mRadio;

    private NowPlayingManager() {
    }

    public static NowPlayingManager getInstance() {
        if (mInstance == null) {
            mInstance = new NowPlayingManager();
        }
        return mInstance;
    }

    public void bindToRadio(Radio radio) {
        unbindFromPreviousRadio();
        if (radio != null) {
            this.mRadio = radio;
            this.mRadio.addNotificationListener(this);
            updateTrackInformation(true, false);
            updatePlaybackState(true);
        }
    }

    public NowPlayingDataModel getNowPlayingDataModel() {
        return this.mNowPlayingDataModel;
    }

    private void unbindFromPreviousRadio() {
        if (this.mRadio != null) {
            this.mRadio.removeNotificationListener(this);
        }
    }

    public void onNodeUpdated(NodeInfo node) {
        if ((node instanceof NodePlayInfoName) || (node instanceof NodePlayInfoText)) {
            updateTrackInformation(false, false);
        } else if ((node instanceof NodePlayStatus) || (node instanceof NodePlayRepeat) || (node instanceof NodePlayShuffle) || (node instanceof NodePlayShuffleStatus)) {
            updatePlaybackState(false);
        } else if (node instanceof NodeSysMode) {
            updateTrackInformation(false, false);
            updatePlaybackState(false);
            EventBus.getDefault().post(new ModeChangedEvent((NodeSysMode) node));
        } else if (node instanceof NodeMultiroomGroupState) {
            this.mNowPlayingDataModel.multiState.set(((NodeMultiroomGroupState) node).getValueEnum());
        }
    }

    private void updateTrackInformation(final boolean sync, boolean forceUncached) {
        RadioNodeUtil.getNodesFromRadio(this.mRadio, new Class[]{NodePlayInfoName.class, NodePlayInfoText.class, NodePlayInfoArtist.class, NodePlayInfoAlbum.class, NodePlayErrorStr.class, NodePlayInfoDuration.class, NodeCastAppName.class, NodeSpotifyPlaylistName.class}, sync, forceUncached, new RadioNodeUtil.INodesResultListener() {
            public void onNodesResult(Map<Class, NodeInfo> nodes) {
                NodePlayInfoName infoNameNode = (NodePlayInfoName) nodes.get(NodePlayInfoName.class);
                if (infoNameNode != null) {
                    NowPlayingManager.this.mNowPlayingDataModel.playInfoName.set(infoNameNode.getValue().trim());
                }
                NodePlayInfoText infoTextNode = (NodePlayInfoText) nodes.get(NodePlayInfoText.class);
                if (infoTextNode != null) {
                    NowPlayingManager.this.mNowPlayingDataModel.playInfoText.set(infoTextNode.getValue());
                }
                NodePlayInfoArtist infoArtistNode = (NodePlayInfoArtist) nodes.get(NodePlayInfoArtist.class);
                if (infoArtistNode != null) {
                    NowPlayingManager.this.mNowPlayingDataModel.artist.set(infoArtistNode.getValue());
                }
                NodePlayInfoAlbum infoAlbumNode = (NodePlayInfoAlbum) nodes.get(NodePlayInfoAlbum.class);
                if (infoAlbumNode != null) {
                    NowPlayingManager.this.mNowPlayingDataModel.album.set(infoAlbumNode.getValue());
                }
                NodePlayErrorStr errorStrNode = (NodePlayErrorStr) nodes.get(NodePlayErrorStr.class);
                if (errorStrNode != null) {
                    NowPlayingManager.this.mNowPlayingDataModel.playError.set(errorStrNode.getValue());
                }
                NodePlayInfoDuration durationNode = (NodePlayInfoDuration) nodes.get(NodePlayInfoDuration.class);
                if (durationNode != null) {
                    NowPlayingManager.this.mNowPlayingDataModel.duration.set(durationNode.getValue().longValue());
                }
                NodeCastAppName castAppNameNode = (NodeCastAppName) nodes.get(NodeCastAppName.class);
                if (castAppNameNode != null) {
                    NowPlayingManager.this.mNowPlayingDataModel.castingApp.set(castAppNameNode.getValue());
                }
                NodeSpotifyPlaylistName spotifyPlaylistNameNode = (NodeSpotifyPlaylistName) nodes.get(NodeSpotifyPlaylistName.class);
                if (spotifyPlaylistNameNode != null) {
                    NowPlayingManager.this.mNowPlayingDataModel.spotifyPlaylistName.set(spotifyPlaylistNameNode.getValue());
                }
                if (sync) {
                    NowPlayingManager.this.mNowPlayingDataModel.setAlbumCover((Bitmap) null);
                }
            }
        });
        if (sync) {
            NodeSysCapsValidModes.Mode currentMode = this.mRadio.getModeSync();
            resetArtworkIfNeeded(currentMode);
            this.mNowPlayingDataModel.currentMode.set(currentMode);
            return;
        }
        this.mRadio.getMode(new Radio.IRadioModeCallback() {
            public void getCurrentMode(NodeSysCapsValidModes.Mode currentMode) {
                NowPlayingManager.this.resetArtworkIfNeeded(currentMode);
                NowPlayingManager.this.mNowPlayingDataModel.currentMode.set(currentMode);
            }
        });
    }

    /* access modifiers changed from: private */
    public void resetArtworkIfNeeded(NodeSysCapsValidModes.Mode currentMode) {
        if (currentMode != this.mNowPlayingDataModel.currentMode.get()) {
            this.mNowPlayingDataModel.mAlbumCoverBitmap = null;
        }
    }

    private void updatePlaybackState(boolean sync) {
        RadioNodeUtil.getNodesFromRadio(this.mRadio, new Class[]{NodePlayCaps.class, NodePlayStatus.class, NodePlayPosition.class, NodePlayRepeat.class, NodePlayShuffle.class, NodePlayShuffleStatus.class, NodePlayInfoDuration.class}, sync, false, new RadioNodeUtil.INodesResultListener() {
            public void onNodesResult(Map<Class, NodeInfo> nodes) {
                boolean z;
                boolean z2 = true;
                NowPlayingManager.this.mNowPlayingDataModel.playCaps.set((NodePlayCaps) nodes.get(NodePlayCaps.class));
                NowPlayingManager.this.mNowPlayingDataModel.playStatus.set((NodePlayStatus) nodes.get(NodePlayStatus.class));
                NowPlayingManager.this.updatePlayPositionInternal((NodePlayPosition) nodes.get(NodePlayPosition.class));
                NodePlayRepeat nodePlayRepeat = (NodePlayRepeat) nodes.get(NodePlayRepeat.class);
                ObservableBoolean observableBoolean = NowPlayingManager.this.mNowPlayingDataModel.isRepeat;
                if (nodePlayRepeat == null || nodePlayRepeat.getValueEnum() != BasePlayRepeat.Ord.ON) {
                    z = false;
                } else {
                    z = true;
                }
                observableBoolean.set(z);
                NodePlayShuffle nodePlayShuffle = (NodePlayShuffle) nodes.get(NodePlayShuffle.class);
                ObservableBoolean observableBoolean2 = NowPlayingManager.this.mNowPlayingDataModel.isShuffle;
                if (nodePlayShuffle == null || nodePlayShuffle.getValueEnum() != BasePlayShuffle.Ord.ON) {
                    z2 = false;
                }
                observableBoolean2.set(z2);
                NowPlayingManager.this.mNowPlayingDataModel.playShuffleStatus.set((NodePlayShuffleStatus) nodes.get(NodePlayShuffleStatus.class));
            }
        });
    }

    /* access modifiers changed from: private */
    public void updatePlayPositionInternal(NodePlayPosition nodePlayPosition) {
        if (nodePlayPosition == null) {
            this.mNowPlayingDataModel.playPosition.set(-1);
        } else if (this.mNowPlayingDataModel.isPlaying() || this.mNowPlayingDataModel.isPaused()) {
            this.mNowPlayingDataModel.playPosition.set(nodePlayPosition.getValue().longValue());
        }
    }

    public void updatePlayPositionAsync() {
        RadioNodeUtil.getNodeFromRadioAsync(this.mRadio, NodePlayPosition.class, new RadioNodeUtil.INodeResultListener() {
            public void onNodeResult(NodeInfo node) {
                NowPlayingManager.this.updatePlayPositionInternal((NodePlayPosition) node);
            }
        });
    }

    public void updatePlayPosition() {
        updatePlayPositionInternal((NodePlayPosition) this.mRadio.getNodeSyncGetter(NodePlayPosition.class).get());
    }

    public void play() {
        BasePlayControl.Ord playOrd;
        if (this.mNowPlayingDataModel.currentMode.get() == NodeSysCapsValidModes.Mode.IR) {
            playOrd = BasePlayControl.Ord.STOP;
        } else {
            playOrd = BasePlayControl.Ord.PLAY;
        }
        this.mRadio.setNode((NodeInfo) new NodePlayControl(playOrd), false);
    }

    public void pause() {
        if (this.mNowPlayingDataModel.currentMode.get() != NodeSysCapsValidModes.Mode.IR || !this.mNowPlayingDataModel.isStopAvailable()) {
            pauseImpl();
        } else {
            stop();
        }
    }

    private void pauseImpl() {
        this.mRadio.setNode((NodeInfo) new NodePlayControl(BasePlayControl.Ord.PAUSE), false);
    }

    public void stop() {
        this.mRadio.setNode((NodeInfo) new NodePlayControl(BasePlayControl.Ord.STOP), false);
    }

    public void next() {
        this.mRadio.setNode((NodeInfo) new NodePlayControl(BasePlayControl.Ord.NEXT), false);
    }

    public void previous() {
        this.mRadio.setNode((NodeInfo) new NodePlayControl(BasePlayControl.Ord.PREVIOUS), false);
    }

    public void setRepeat(boolean enable) {
        if (enable != this.mNowPlayingDataModel.isRepeat.get()) {
            this.mNowPlayingDataModel.isRepeat.set(enable);
            this.mRadio.setNode((NodeInfo) new NodePlayRepeat(enable ? BasePlayRepeat.Ord.ON : BasePlayRepeat.Ord.OFF), false);
        }
    }

    public void setShuffle(boolean enable) {
        if (enable != this.mNowPlayingDataModel.isShuffle.get()) {
            this.mNowPlayingDataModel.isShuffle.set(enable);
            this.mRadio.setNode((NodeInfo) new NodePlayShuffle(enable ? BasePlayShuffle.Ord.ON : BasePlayShuffle.Ord.OFF), false);
        }
    }

    public void seek(long seekPosition) {
        this.mRadio.setNode((NodeInfo) new NodePlayPosition(Long.valueOf(seekPosition)), false);
    }
}
