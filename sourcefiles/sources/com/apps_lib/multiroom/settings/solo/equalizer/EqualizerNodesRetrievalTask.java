package com.apps_lib.multiroom.settings.solo.equalizer;

import android.app.Activity;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysCapsEqBands;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysAudioEqCustomParam0;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysAudioEqCustomParam1;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsEqBands;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.BaseShowProgressDialogTask;
import com.frontier_silicon.components.common.DialogsHolder;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.frontier_silicon.components.common.nodeCommunication.IListNodeListener;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EqualizerNodesRetrievalTask extends BaseShowProgressDialogTask<Boolean> {
    List<BaseSysCapsEqBands.ListItem> mEqBands;
    private IEqualizerNodesListener mListener;
    Map<Class, NodeInfo> mNodesMap = new HashMap();
    private Radio mRadio;

    public EqualizerNodesRetrievalTask(Radio radio, Activity activity, IEqualizerNodesListener listener) {
        this.mRadio = radio;
        this.mContext = activity;
        this.mListener = listener;
        this.mDialogKey = "equalizer_retriever_dialog";
    }

    /* access modifiers changed from: protected */
    public void onPreExecute() {
        if (this.mContext != null && !DialogsHolder.isShowingOrActivityIsFinishing(this.mDialogKey, (Activity) this.mContext)) {
            initTimeoutTimer();
        }
    }

    /* access modifiers changed from: protected */
    public Boolean doInBackground(Integer... integers) {
        if (this.mRadio == null) {
            return false;
        }
        this.mNodesMap = this.mRadio.getNodesSyncGetter(new Class[]{NodeSysAudioEqCustomParam0.class, NodeSysAudioEqCustomParam1.class}).get();
        if (this.mRadio == null) {
            return false;
        }
        RadioNodeUtil.getListNodeItems(this.mRadio, NodeSysCapsEqBands.class, true, new IListNodeListener() {
            public void onListNodeResult(List resultList, boolean isListComplete) {
                EqualizerNodesRetrievalTask.this.mEqBands = resultList;
            }
        });
        return true;
    }

    /* access modifiers changed from: protected */
    public void onPostExecute(Boolean result) {
        if (this.mListener != null) {
            this.mListener.onEqualizerNodesRetrieved(this.mNodesMap, this.mEqBands);
            this.mListener = null;
        }
        this.mRadio = null;
        this.mNodesMap = null;
        this.mEqBands = null;
        super.onPostExecute(result);
        dispose();
    }
}
