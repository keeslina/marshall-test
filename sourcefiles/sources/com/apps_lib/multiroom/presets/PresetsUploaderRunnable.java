package com.apps_lib.multiroom.presets;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavPresetUploadArtworkUrl;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavPresetUploadBlob;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavPresetUploadName;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavPresetUploadType;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavPresetUploadUpload;
import com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.ISetNodesCallback;
import com.frontier_silicon.NetRemoteLib.Radio.NodeResponse;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.RadioNavigationUtil;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import java.util.List;
import java.util.Map;

class PresetsUploaderRunnable implements Runnable {
    /* access modifiers changed from: private */
    public boolean mCurrentPreset = true;
    /* access modifiers changed from: private */
    public IPresetsUploadListener mListener;
    /* access modifiers changed from: private */
    public List<PresetItemModel> mPresetItemModels;
    /* access modifiers changed from: private */
    public boolean mPreviousPreset = true;
    private Radio mRadio;
    /* access modifiers changed from: private */
    public boolean mSetNodeSuccess;

    PresetsUploaderRunnable(List<PresetItemModel> presetItemModelList, Radio radio, IPresetsUploadListener listener) {
        this.mPresetItemModels = presetItemModelList;
        this.mRadio = radio;
        this.mListener = listener;
    }

    public synchronized void setListener(IPresetsUploadListener listener) {
        this.mListener = listener;
    }

    public void run() {
        int size = this.mPresetItemModels.size();
        for (int i = 0; i < size; i++) {
            if (this.mRadio != null) {
                RadioNavigationUtil.resetNavigationToRootIfNeeded(this.mRadio);
                if (this.mPresetItemModels != null) {
                    notifyAndUploadPreset(this.mPresetItemModels.get(i), i);
                }
            } else if (this.mListener != null) {
                this.mListener.onComplete(this.mPresetItemModels, false);
                disposeAll();
            }
        }
        if (this.mListener != null) {
            this.mListener.onComplete(this.mPresetItemModels, true);
            disposeAll();
        }
    }

    private void notifyAndUploadPreset(PresetItemModel presetItemModel, int position) {
        synchronized (this) {
            if (this.mListener != null) {
                this.mListener.onUploadingPreset(presetItemModel, position);
            }
        }
        setNodesInfo(this.mRadio, new NodeInfo[]{new NodeNavPresetUploadBlob(presetItemModel.blob), new NodeNavPresetUploadName(presetItemModel.presetName.get()), new NodeNavPresetUploadType(presetItemModel.presetType.get()), new NodeNavPresetUploadArtworkUrl(presetItemModel.artworkUrl.get()), new NodeNavPresetUploadUpload(Long.valueOf((long) position))}, true);
    }

    public void setNodesInfo(Radio radio, NodeInfo[] nodes, boolean blocking) {
        this.mSetNodeSuccess = false;
        try {
            radio.setNodes(nodes, blocking, new ISetNodesCallback() {
                public void onResult(Map<Class, NodeResponse> nodeResponses) {
                    boolean unused = PresetsUploaderRunnable.this.mSetNodeSuccess = true;
                    for (NodeResponse nodeResp : nodeResponses.values()) {
                        if (nodeResp.mType == NodeResponse.NodeResponseType.NODE) {
                            FsLogger.log("SetNodesSuccess: " + nodeResp.mNodeInfo.getName() + " value= " + nodeResp.mNodeInfo.toString());
                        } else if (nodeResp.mError.getErrorCode() == ErrorResponse.ErrorCode.NetworkProblem || nodeResp.mError.getErrorCode() == ErrorResponse.ErrorCode.Error || nodeResp.mError.getErrorCode() == ErrorResponse.ErrorCode.NetworkTimeout) {
                            FsLogger.log("SetNodesError: " + nodeResp.mError.toString(), LogLevel.Error);
                            boolean unused2 = PresetsUploaderRunnable.this.mSetNodeSuccess = false;
                        }
                    }
                    boolean unused3 = PresetsUploaderRunnable.this.mCurrentPreset = PresetsUploaderRunnable.this.mSetNodeSuccess;
                    if (!PresetsUploaderRunnable.this.mPreviousPreset && !PresetsUploaderRunnable.this.mCurrentPreset && PresetsUploaderRunnable.this.mListener != null) {
                        PresetsUploaderRunnable.this.mListener.onComplete(PresetsUploaderRunnable.this.mPresetItemModels, false);
                        PresetsUploaderRunnable.this.disposeAll();
                    }
                    boolean unused4 = PresetsUploaderRunnable.this.mPreviousPreset = PresetsUploaderRunnable.this.mCurrentPreset;
                }
            });
        } catch (NullPointerException e) {
            FsLogger.log("setNodesInfo: " + e, LogLevel.Error);
        }
    }

    /* access modifiers changed from: private */
    public void disposeAll() {
        this.mListener = null;
        this.mRadio = null;
        this.mPresetItemModels = null;
    }
}
