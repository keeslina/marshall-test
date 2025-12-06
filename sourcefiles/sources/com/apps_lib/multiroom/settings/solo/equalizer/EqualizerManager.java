package com.apps_lib.multiroom.settings.solo.equalizer;

import android.app.Activity;
import com.apps_lib.multiroom.settings.solo.speaker.IRetrieveTaskListener;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysCapsEqBands;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysAudioEqCustomParam0;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysAudioEqCustomParam1;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.TaskHelper;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

public class EqualizerManager {
    private static EqualizerManager mInstance;
    public int bassValueForSeekbar;
    /* access modifiers changed from: private */
    public Activity mActivity;
    /* access modifiers changed from: private */
    public Radio mRadio;
    private Timer mTimer;
    public long max;
    public long middle;
    public long min;
    public int minStep;
    public int trebleValueForSeekbar;

    public interface IEqualiserListener {
        void onBassUpdated(long j);

        void onTrebleUpdated(long j);
    }

    private EqualizerManager() {
    }

    public static EqualizerManager getInstance() {
        if (mInstance == null) {
            mInstance = new EqualizerManager();
        }
        return mInstance;
    }

    public void init(Radio radio, Activity activity) {
        this.mRadio = radio;
        this.mActivity = activity;
    }

    public void startEqualizerTask(final IRetrieveTaskListener listener) {
        TaskHelper.execute(new EqualizerNodesRetrievalTask(this.mRadio, this.mActivity, new IEqualizerNodesListener() {
            public void onEqualizerNodesRetrieved(Map<Class, NodeInfo> nodesMap, List<BaseSysCapsEqBands.ListItem> eqBands) {
                if (listener != null) {
                    EqualizerManager.this.updateSteps(eqBands);
                    EqualizerManager.this.updateProgress(nodesMap);
                    listener.onFinish();
                }
            }
        }));
    }

    public void startEqValueChecking(final IEqualiserListener listener) {
        this.mTimer = new Timer();
        this.mTimer.schedule(new TimerTask() {
            public void run() {
                TaskHelper.execute(new EqualizerNodesRetrievalTask(EqualizerManager.this.mRadio, EqualizerManager.this.mActivity, new IEqualizerNodesListener() {
                    public void onEqualizerNodesRetrieved(Map<Class, NodeInfo> nodesMap, List<BaseSysCapsEqBands.ListItem> eqBands) {
                        if (listener != null) {
                            EqualizerManager.this.updateSteps(eqBands);
                            EqualizerManager.this.updateProgress(nodesMap);
                            listener.onBassUpdated((long) EqualizerManager.this.bassValueForSeekbar);
                            listener.onTrebleUpdated((long) EqualizerManager.this.trebleValueForSeekbar);
                        }
                    }
                }));
            }
        }, 0, 600);
    }

    public void stopEqValueChecking() {
        if (this.mTimer != null) {
            this.mTimer.cancel();
            this.mTimer = null;
        }
    }

    /* access modifiers changed from: private */
    public void updateSteps(List<BaseSysCapsEqBands.ListItem> eqBands) {
        if (eqBands != null && eqBands.size() != 0) {
            BaseSysCapsEqBands.ListItem listItem = eqBands.get(0);
            this.min = listItem.getMin().longValue();
            this.max = listItem.getMax().longValue();
            this.middle = (long) Math.round((float) ((this.min + this.max) / 2));
            this.minStep = (int) this.min;
        }
    }

    /* access modifiers changed from: private */
    public void updateProgress(Map<Class, NodeInfo> nodesMap) {
        NodeSysAudioEqCustomParam0 bassNode = (NodeSysAudioEqCustomParam0) nodesMap.get(NodeSysAudioEqCustomParam0.class);
        NodeSysAudioEqCustomParam1 trebleNode = (NodeSysAudioEqCustomParam1) nodesMap.get(NodeSysAudioEqCustomParam1.class);
        if (bassNode != null) {
            this.bassValueForSeekbar = transformNodeValueToSeekBarValue(bassNode.getValue());
        }
        if (trebleNode != null) {
            this.trebleValueForSeekbar = transformNodeValueToSeekBarValue(trebleNode.getValue());
        }
    }

    private int transformNodeValueToSeekBarValue(Long value) {
        return value.intValue() - this.minStep;
    }
}
