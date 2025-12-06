package com.zoundindustries.marshall.settings.solo.lightIntensity;

import android.app.Activity;
import com.apps_lib.multiroom.settings.solo.speaker.IRetrieveTaskListener;
import com.frontier_silicon.NetRemoteLib.Node.NodePlatformOEMLedIntensity;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.frontier_silicon.components.common.TaskHelper;

public class LightIntensityManager {
    private static final int STEPS_NUMBER = 13;
    private static LightIntensityManager mInstance = new LightIntensityManager();
    private int lastKnownStepsValue;
    private LightIntensityModel lightIntensityModel = new LightIntensityModel();
    private Activity mActivity;
    private Radio mRadio;

    private LightIntensityManager() {
    }

    public static LightIntensityManager getInstance() {
        return mInstance;
    }

    public void init(Activity activity, Radio radio) {
        this.mActivity = activity;
        this.mRadio = radio;
    }

    public LightIntensityModel getLightIntensityModel() {
        return this.lightIntensityModel;
    }

    public void startLightIntensityTask(IRetrieveTaskListener listener) {
        TaskHelper.execute(new LightIntensityRetrievalTask(this.mRadio, this.mActivity, listener));
    }

    public int transformValueToSteps(int value) {
        return value / (this.lightIntensityModel.lightIntensitySteps.get() / 13);
    }

    public void transformStepsToValueAndSetLedIntensity(int steps) {
        this.lastKnownStepsValue = transformValueToSteps(this.lightIntensityModel.lightIntensity.get());
        if (this.lastKnownStepsValue != steps) {
            setLedIntensity(transformStepstoValue(steps));
            this.lightIntensityModel.lightIntensity.set((int) transformStepstoValue(steps));
        }
    }

    public void setLedIntensity(long value) {
        NodePlatformOEMLedIntensity nodePlatformOEMLedIntensity = new NodePlatformOEMLedIntensity(Long.valueOf(value));
        if (this.mRadio != null) {
            RadioNodeUtil.setNodeToRadioAsync(this.mRadio, nodePlatformOEMLedIntensity, (RadioNodeUtil.INodeSetResultListener) null);
        }
    }

    public long transformStepstoValue(int steps) {
        return Math.round(((double) steps) * (((double) this.lightIntensityModel.lightIntensitySteps.get()) / 13.0d));
    }

    public int getStepsNumber() {
        return 13;
    }
}
