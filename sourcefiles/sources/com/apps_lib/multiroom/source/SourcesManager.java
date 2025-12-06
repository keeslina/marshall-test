package com.apps_lib.multiroom.source;

import android.databinding.ObservableInt;
import android.text.TextUtils;
import com.apps_lib.multiroom.connection.ConnectionManager;
import com.apps_lib.multiroom.connection.IPresetDownloaderAtConnection;
import com.apps_lib.multiroom.nowPlaying.NowPlayingDataModel;
import com.apps_lib.multiroom.nowPlaying.NowPlayingManager;
import com.apps_lib.multiroom.presets.IPresetsUpdateListener;
import com.apps_lib.multiroom.presets.PresetItemModel;
import com.apps_lib.multiroom.presets.PresetTypeNames;
import com.apps_lib.multiroom.presets.PresetsManager;
import com.apps_lib.multiroom.presets.spotify.SpotifyManager;
import com.frontier_silicon.NetRemoteLib.Node.BasePlayAddPresetStatus;
import com.frontier_silicon.NetRemoteLib.Node.BaseSpotifyLoggedInState;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavPresetCurrentPreset;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavPresetListversion;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavStatus;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayAddPresetStatus;
import com.frontier_silicon.NetRemoteLib.Node.NodeSpotifyLoggedInState;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes;
import com.frontier_silicon.NetRemoteLib.Radio.IGetNodeCallback;
import com.frontier_silicon.NetRemoteLib.Radio.INodeNotificationCallback;
import com.frontier_silicon.NetRemoteLib.Radio.NodeErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.RadioNavigationUtil;
import com.frontier_silicon.components.common.RadioNodeUtil;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class SourcesManager implements INodeNotificationCallback {
    private static SourcesManager mInstance;
    /* access modifiers changed from: private */
    public NodeSysCapsValidModes mAvailableModes = null;
    /* access modifiers changed from: private */
    public ISourcesListener mListener;
    /* access modifiers changed from: private */
    public IPresetDownloaderAtConnection mPresetDownloaderListener;
    public List<PresetItemModel> mPresetItemModels = new ArrayList();
    private IPresetStatus mPresetStatusListener;
    /* access modifiers changed from: private */
    public Radio mRadio;

    public static SourcesManager getInstance() {
        if (mInstance == null) {
            mInstance = new SourcesManager();
        }
        return mInstance;
    }

    private SourcesManager() {
        addEmptyPresets();
    }

    private void addEmptyPresets() {
        for (int i = 0; i < 7; i++) {
            this.mPresetItemModels.add(new PresetItemModel());
        }
    }

    public void bindToRadio(IPresetDownloaderAtConnection listener) {
        this.mPresetDownloaderListener = listener;
        unbindFromPreviousRadio();
        Radio radio = ConnectionManager.getInstance().getSelectedRadio();
        if (radio != null) {
            this.mRadio = radio;
            activateNotificationSystem();
            updateListOfPresets();
            updateCurrentlyPlayingPreset(true);
            getAvailableModes(true);
        }
    }

    /* access modifiers changed from: private */
    public void getAvailableModes(final boolean firstTime) {
        this.mRadio.getListNode(NodeSysCapsValidModes.class, true, (IGetNodeCallback) new IGetNodeCallback() {
            public void getNodeResult(NodeInfo node) {
                NodeSysCapsValidModes unused = SourcesManager.this.mAvailableModes = (NodeSysCapsValidModes) node;
            }

            public void getNodeError(Class nodeType, NodeErrorResponse error) {
                if (firstTime) {
                    SourcesManager.this.getAvailableModes(false);
                }
            }
        });
    }

    public void setListener(ISourcesListener listener) {
        this.mListener = listener;
    }

    public PresetItemModel getPresetAtPosition(int position) {
        if (position < this.mPresetItemModels.size()) {
            return this.mPresetItemModels.get(position);
        }
        return null;
    }

    public void selectPresetAsync(int index, RadioNodeUtil.INodeSetResultListener listener) {
        PresetsManager.getInstance().selectPresetAsync(index, this.mRadio, listener);
    }

    private void unbindFromPreviousRadio() {
        deactivateNotificationSystem();
        clearPresets();
    }

    private void clearPresets() {
        for (int i = 0; i < this.mPresetItemModels.size(); i++) {
            clearPresetModel(this.mPresetItemModels.get(i));
        }
    }

    private void clearPresetModel(PresetItemModel presetItemModel) {
        presetItemModel.presetName.set("");
        presetItemModel.presetType.set("");
        presetItemModel.presetSubType.set(null);
        presetItemModel.artworkUrl.set("");
        presetItemModel.blob = "";
        presetItemModel.playlistUrl = "";
    }

    private void activateNotificationSystem() {
        if (this.mRadio.isConnectionOk()) {
            this.mRadio.addNotificationListener(this);
        }
    }

    private void deactivateNotificationSystem() {
        if (this.mRadio != null) {
            this.mRadio.removeNotificationListener(this);
        }
    }

    public void onNodeUpdated(NodeInfo node) {
        if (node instanceof NodePlayAddPresetStatus) {
            updateListOfPresets();
            handleAddPresetStatus((NodePlayAddPresetStatus) node);
        } else if (node instanceof NodeNavPresetListversion) {
            updateListOfPresets();
            updateCurrentlyPlayingPreset(false);
        } else if (node instanceof NodeNavPresetCurrentPreset) {
            updateCurrentlyPlayingPreset(false);
        }
    }

    private void updateCurrentlyPlayingPreset(boolean sync) {
        PresetsManager.getInstance().getIndexOfCurrentlyPlayingPreset(ConnectionManager.getInstance().getSelectedRadio(), sync, new RadioNodeUtil.INodeResultListener() {
            public void onNodeResult(NodeInfo node) {
                NowPlayingDataModel dataModel = NowPlayingManager.getInstance().getNowPlayingDataModel();
                if (node == null) {
                    dataModel.indexOfCurrentlyPlayingPreset.set(-1);
                    return;
                }
                int presetIndex = ((NodeNavPresetCurrentPreset) node).getValue().intValue();
                ObservableInt observableInt = dataModel.indexOfCurrentlyPlayingPreset;
                if (presetIndex < 0) {
                    presetIndex = -1;
                }
                observableInt.set(presetIndex);
            }
        });
    }

    private void handleAddPresetStatus(NodePlayAddPresetStatus node) {
        if (node != null && this.mPresetStatusListener != null) {
            if (((BasePlayAddPresetStatus.Ord) node.getValueEnum()).ordinal() == 1) {
                this.mPresetStatusListener.onPresetResponse(false);
            } else {
                this.mPresetStatusListener.onPresetResponse(true);
            }
        }
    }

    public void setPresetStatusListener(IPresetStatus presetStatusListener) {
        this.mPresetStatusListener = presetStatusListener;
    }

    public void updateListOfPresets() {
        PresetsManager.getInstance().getPresetsFromRadio(this.mPresetItemModels, this.mRadio, new IPresetsUpdateListener() {
            public void onComplete(boolean result) {
                if (result) {
                    SourcesManager.this.checkIfSpotifyAccountIsNeededButMissing();
                    if (SourcesManager.this.mPresetDownloaderListener != null) {
                        SourcesManager.this.mPresetDownloaderListener.onPresetDownloaderFinished();
                    }
                }
            }
        });
    }

    /* access modifiers changed from: private */
    public void checkIfSpotifyAccountIsNeededButMissing() {
        boolean spotifyPresetIsStored = false;
        Iterator<PresetItemModel> it = this.mPresetItemModels.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            PresetItemModel presetItemModel = it.next();
            if (!TextUtils.isEmpty(presetItemModel.presetType.get()) && PresetTypeNames.Spotify.contentEquals(presetItemModel.presetType.get())) {
                spotifyPresetIsStored = true;
                break;
            }
        }
        if (spotifyPresetIsStored && this.mListener != null && this.mRadio != null) {
            RadioNodeUtil.getNodeFromRadioAsync(this.mRadio, NodeSpotifyLoggedInState.class, new RadioNodeUtil.INodeResultListener() {
                public void onNodeResult(NodeInfo node) {
                    NodeSpotifyLoggedInState loggedInStateNode = (NodeSpotifyLoggedInState) node;
                    if (loggedInStateNode != null && loggedInStateNode.getValueEnum() != BaseSpotifyLoggedInState.Ord.LOGGED_IN && !SpotifyManager.getInstance().getSpotifyAuthenticator().isSpotifyLinked() && SourcesManager.this.mRadio != null) {
                        SpotifyManager.getInstance().sendAccessTokenToRadioIfNeededAsync(SourcesManager.this.mRadio, new RadioNodeUtil.INodeSetResultListener() {
                            public void onNodeSetResult(boolean success) {
                            }
                        });
                        if (SourcesManager.this.mListener != null) {
                            SourcesManager.this.mListener.spotifyAccountNeeded();
                        }
                    }
                }
            });
        }
    }

    public void deletePresetAtPositionAsync(final int presetIndex) {
        RadioNavigationUtil.enableNavigationAsync(this.mRadio, new RadioNavigationUtil.IEnableRadioRequestStatusListener() {
            public void onEnableFinished(NodeNavStatus nodeNavStatus) {
                PresetsManager.getInstance().deletePreset(presetIndex, SourcesManager.this.mRadio, new RadioNodeUtil.INodeSetResultListener() {
                    public void onNodeSetResult(boolean success) {
                    }
                });
            }
        });
    }

    public void deletePresetAtPositionAsyncWithListener(final int presetIndex, final RadioNodeUtil.INodeSetResultListener listener) {
        RadioNavigationUtil.enableNavigationAsync(this.mRadio, new RadioNavigationUtil.IEnableRadioRequestStatusListener() {
            public void onEnableFinished(NodeNavStatus nodeNavStatus) {
                PresetsManager.getInstance().deletePreset(presetIndex, SourcesManager.this.mRadio, new RadioNodeUtil.INodeSetResultListener() {
                    public void onNodeSetResult(boolean success) {
                        listener.onNodeSetResult(success);
                    }
                });
            }
        });
    }

    public void addCurrentlyPlayingSourceToPreset(int presetIndex, final RadioNodeUtil.INodeSetResultListener listener) {
        this.mPresetItemModels.get(presetIndex).isCurrentPresetReplaced = true;
        PresetsManager.getInstance().addCurrentlyPlayingSourceToPreset(presetIndex, this.mRadio, new RadioNodeUtil.INodeSetResultListener() {
            public void onNodeSetResult(boolean success) {
                if (listener != null) {
                    listener.onNodeSetResult(success);
                }
            }
        });
    }

    public NodeSysCapsValidModes getSpeakerModes() {
        return this.mAvailableModes;
    }
}
