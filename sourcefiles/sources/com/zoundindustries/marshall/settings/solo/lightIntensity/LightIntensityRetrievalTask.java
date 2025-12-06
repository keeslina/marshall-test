package com.zoundindustries.marshall.settings.solo.lightIntensity;

import android.app.Activity;
import com.apps_lib.multiroom.settings.solo.speaker.IRetrieveTaskListener;
import com.frontier_silicon.NetRemoteLib.Node.NodePlatformOEMLedIntensity;
import com.frontier_silicon.NetRemoteLib.Node.NodePlatformOEMLedIntensitySteps;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.BaseShowProgressDialogTask;
import com.frontier_silicon.components.common.DialogsHolder;

public class LightIntensityRetrievalTask extends BaseShowProgressDialogTask<Boolean> {
    NodePlatformOEMLedIntensity ledIntensity;
    NodePlatformOEMLedIntensitySteps ledIntensitySteps;
    private IRetrieveTaskListener mListener;
    private Radio mRadio;

    public LightIntensityRetrievalTask(Radio radio, Activity activity, IRetrieveTaskListener listener) {
        this.mRadio = radio;
        this.mListener = listener;
        this.mContext = activity;
        this.mDialogKey = "light_intensity_retriever";
    }

    /* access modifiers changed from: protected */
    public void onPreExecute() {
        if (this.mContext != null && !DialogsHolder.isShowingOrActivityIsFinishing(this.mDialogKey, (Activity) this.mContext)) {
            initTimeoutTimer();
        }
    }

    /* access modifiers changed from: protected */
    public Boolean doInBackground(Integer... params) {
        if (this.mRadio == null) {
            return false;
        }
        this.ledIntensity = (NodePlatformOEMLedIntensity) this.mRadio.getNodeSyncGetter(NodePlatformOEMLedIntensity.class).get();
        this.ledIntensitySteps = (NodePlatformOEMLedIntensitySteps) this.mRadio.getNodeSyncGetter(NodePlatformOEMLedIntensitySteps.class).get();
        if (this.ledIntensity == null || this.ledIntensitySteps == null) {
            return true;
        }
        return true;
    }

    /* access modifiers changed from: protected */
    public void onPostExecute(Boolean result) {
        LightIntensityModel lightIntensityModel = LightIntensityManager.getInstance().getLightIntensityModel();
        if (!(this.mListener == null || this.ledIntensity == null || this.ledIntensitySteps == null)) {
            lightIntensityModel.lightIntensity.set(this.ledIntensity.getValue().intValue());
            lightIntensityModel.lightIntensitySteps.set(this.ledIntensitySteps.getValue().intValue());
            this.mListener.onFinish();
        }
        super.onPostExecute(result);
        this.ledIntensitySteps = null;
        this.ledIntensity = null;
        dispose();
    }
}
