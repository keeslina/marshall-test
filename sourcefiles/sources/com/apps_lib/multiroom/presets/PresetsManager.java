package com.apps_lib.multiroom.presets;

import android.app.Activity;
import android.os.AsyncTask;
import com.apps_lib.multiroom.presets.ir.IRPresetsProvider;
import com.apps_lib.multiroom.presets.spotify.SpotifyManager;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavActionSelectPreset;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavPresetCurrentPreset;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavPresetDelete;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavStatus;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayAddPreset;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayCaps;
import com.frontier_silicon.NetRemoteLib.Radio.IGetNodeCallback;
import com.frontier_silicon.NetRemoteLib.Radio.NodeErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.RadioNavigationUtil;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.frontier_silicon.components.common.TaskHelper;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import java.util.ArrayList;
import java.util.List;

public class PresetsManager {
    private static PresetsManager mInstance;
    private int mCurrentTabIndex = 0;
    /* access modifiers changed from: private */
    public int mNumberOfIRPresetsInMixedMode = 3;
    /* access modifiers changed from: private */
    public int mNumberOfSpotifyPresetsInMixedMode = 4;
    private PresetsDownloaderTask mPresetsDownloaderTask;
    private PresetsUploaderRunnable mPresetsUploaderRunnable;
    private Thread mUploadPresetsThread;
    public List<PresetItemModel> setupPresetItemModels = new ArrayList();
    public ESetupPresetsType setupPresetsType;

    private PresetsManager() {
    }

    public static PresetsManager getInstance() {
        if (mInstance == null) {
            mInstance = new PresetsManager();
        }
        return mInstance;
    }

    public void retrievePresetsForUpload(IPresetsRetrieverListener listener, Activity activity) {
        this.setupPresetItemModels.clear();
        if (this.setupPresetsType == ESetupPresetsType.Spotify || this.setupPresetsType == ESetupPresetsType.Mixed) {
            retrieveSpotifyPresetsForUpload(listener, activity);
        } else if (this.setupPresetsType == ESetupPresetsType.IR) {
            retrieveIRPresetsForUpload(listener, activity);
        }
    }

    private void retrieveSpotifyPresetsForUpload(final IPresetsRetrieverListener listener, final Activity activity) {
        SpotifyManager.getInstance().getSpotifyRecommendedPlaylistsAsync(new IPresetsRetrieverListener() {
            public void onPresetsRetrieved(List<PresetItemModel> presets) {
                if (PresetsManager.this.setupPresetsType == ESetupPresetsType.Spotify) {
                    PresetsManager.this.setupPresetItemModels = presets;
                    listener.onPresetsRetrieved(PresetsManager.this.setupPresetItemModels);
                } else if (PresetsManager.this.setupPresetsType == ESetupPresetsType.Mixed) {
                    if (presets.size() >= PresetsManager.this.mNumberOfSpotifyPresetsInMixedMode) {
                        for (int i = 0; i < PresetsManager.this.mNumberOfSpotifyPresetsInMixedMode; i++) {
                            PresetsManager.this.setupPresetItemModels.add(presets.get(i));
                        }
                    }
                    PresetsManager.this.retrieveIRPresetsForUpload(listener, activity);
                }
            }
        });
    }

    /* access modifiers changed from: private */
    public void retrieveIRPresetsForUpload(final IPresetsRetrieverListener listener, Activity activity) {
        IRPresetsProvider.getInstance().retrieveIRPresetListForUpload(new IPresetsRetrieverListener() {
            public void onPresetsRetrieved(List<PresetItemModel> presets) {
                if (PresetsManager.this.setupPresetsType == ESetupPresetsType.IR) {
                    PresetsManager.this.setupPresetItemModels = presets;
                } else if (PresetsManager.this.setupPresetsType == ESetupPresetsType.Mixed && presets.size() >= PresetsManager.this.mNumberOfIRPresetsInMixedMode) {
                    for (int i = 0; i < PresetsManager.this.mNumberOfIRPresetsInMixedMode; i++) {
                        PresetsManager.this.setupPresetItemModels.add(presets.get(i));
                        presets.get(i).presetIndex = PresetsManager.this.mNumberOfSpotifyPresetsInMixedMode + i;
                    }
                }
                listener.onPresetsRetrieved(PresetsManager.this.setupPresetItemModels);
            }
        }, activity);
    }

    public void uploadPresetToRadio(List<PresetItemModel> presetItemModelList, Radio radio, IPresetsUploadListener listener) {
        if (this.mUploadPresetsThread == null || !this.mUploadPresetsThread.isAlive() || this.mUploadPresetsThread.isInterrupted()) {
            this.mPresetsUploaderRunnable = new PresetsUploaderRunnable(presetItemModelList, radio, listener);
            this.mUploadPresetsThread = new Thread(this.mPresetsUploaderRunnable);
            this.mUploadPresetsThread.start();
            return;
        }
        this.mPresetsUploaderRunnable.setListener(listener);
    }

    public void getPresetsFromRadio(List<PresetItemModel> presetItemModelList, Radio radio, IPresetsUpdateListener listener) {
        if (this.mPresetsDownloaderTask == null || this.mPresetsDownloaderTask.getStatus() == AsyncTask.Status.FINISHED || this.mPresetsDownloaderTask.getRadio() != radio) {
            this.mPresetsDownloaderTask = new PresetsDownloaderTask(presetItemModelList, radio, listener);
            TaskHelper.execute(this.mPresetsDownloaderTask);
            return;
        }
        this.mPresetsDownloaderTask.setListener(listener);
    }

    public void getIndexOfCurrentlyPlayingPreset(Radio radio, boolean sync, final RadioNodeUtil.INodeResultListener listener) {
        if (radio != null) {
            radio.getNode(NodeNavPresetCurrentPreset.class, sync, false, new IGetNodeCallback() {
                public void getNodeResult(NodeInfo node) {
                    listener.onNodeResult(node);
                }

                public void getNodeError(Class nodeType, NodeErrorResponse error) {
                    listener.onNodeResult((NodeInfo) null);
                }
            });
            return;
        }
        FsLogger.log("Selected radio was null when trying to retrieve the currently playing preset index", LogLevel.Error);
        if (listener != null) {
            listener.onNodeResult((NodeInfo) null);
        }
    }

    public void selectPresetAsync(final int presetIndex, final Radio radio, final RadioNodeUtil.INodeSetResultListener listener) {
        if (radio != null) {
            RadioNavigationUtil.enableNavigationAsync(radio, new RadioNavigationUtil.IEnableRadioRequestStatusListener() {
                public void onEnableFinished(NodeNavStatus nodeNavStatus) {
                    RadioNodeUtil.setNodeToRadioAsync(radio, new NodeNavActionSelectPreset(Long.valueOf((long) presetIndex)), listener);
                }
            });
        } else {
            respondToSetNodeListenerWithFalse(listener);
        }
    }

    public void deletePreset(int presetIndex, Radio radio, RadioNodeUtil.INodeSetResultListener listener) {
        if (radio != null) {
            RadioNodeUtil.setNodeToRadioAsync(radio, new NodeNavPresetDelete(Long.valueOf((long) presetIndex)), listener);
        } else {
            respondToSetNodeListenerWithFalse(listener);
        }
    }

    public void addCurrentlyPlayingSourceToPreset(final int presetIndex, final Radio radio, final RadioNodeUtil.INodeSetResultListener listener) {
        if (radio != null) {
            checkIfCurrentModeIsAllowingAddToPreset(radio, new IAddToPresetSupportedListener() {
                public void onAddToListenerSupported(boolean isSupported) {
                    if (isSupported) {
                        RadioNodeUtil.setNodeToRadioAsync(radio, new NodePlayAddPreset(Long.valueOf((long) presetIndex)), new RadioNodeUtil.INodeSetResultListener() {
                            public void onNodeSetResult(boolean success) {
                                if (!success) {
                                    PresetsManager.this.respondToSetNodeListenerWithFalse(listener);
                                }
                            }
                        });
                    } else {
                        PresetsManager.this.respondToSetNodeListenerWithFalse(listener);
                    }
                }
            });
        } else {
            respondToSetNodeListenerWithFalse(listener);
        }
    }

    private void checkIfCurrentModeIsAllowingAddToPreset(Radio radio, final IAddToPresetSupportedListener listener) {
        if (radio != null) {
            RadioNodeUtil.getNodeFromRadioAsync(radio, NodePlayCaps.class, new RadioNodeUtil.INodeResultListener() {
                public void onNodeResult(NodeInfo node) {
                    NodePlayCaps playCaps = (NodePlayCaps) node;
                    boolean addPresetsSupported = playCaps != null && playCaps.DoesSupport(NodePlayCaps.Operation.AddPreset);
                    if (listener != null) {
                        listener.onAddToListenerSupported(addPresetsSupported);
                    }
                }
            });
        } else if (listener != null) {
            listener.onAddToListenerSupported(false);
        }
    }

    /* access modifiers changed from: private */
    public void respondToSetNodeListenerWithFalse(RadioNodeUtil.INodeSetResultListener listener) {
        if (listener != null) {
            listener.onNodeSetResult(false);
        }
    }

    public int getCurrentTabIndex() {
        return this.mCurrentTabIndex;
    }

    public void setCurrentTabIndex(int mCurrentPresetIndex) {
        this.mCurrentTabIndex = mCurrentPresetIndex;
    }
}
