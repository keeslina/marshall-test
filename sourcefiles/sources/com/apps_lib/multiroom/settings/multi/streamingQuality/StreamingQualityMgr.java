package com.apps_lib.multiroom.settings.multi.streamingQuality;

import android.os.AsyncTask;
import com.frontier_silicon.NetRemoteLib.Discovery.DeviceRecord;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomDeviceTransportOptimisation;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomDeviceTransportOptimisation;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.frontier_silicon.components.common.TaskHelper;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public class StreamingQualityMgr {
    private static StreamingQualityMgr INSTANCE = null;

    public interface IStreamingQualityChangeListener {
        void onStreamingQualityChanged(boolean z);
    }

    private StreamingQualityMgr() {
    }

    public static StreamingQualityMgr getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new StreamingQualityMgr();
        }
        return INSTANCE;
    }

    public boolean getGeneralOptimizationStatus(List<Radio> radios) {
        int optimisationOn = 0;
        int optimizationOff = 0;
        for (Radio radio : radios) {
            if (isTransportOptimizationEnabled(radio)) {
                optimisationOn++;
            } else {
                optimizationOff++;
            }
        }
        return optimizationOff <= optimisationOn;
    }

    public void changeStreamingQuality(Radio radio, IStreamingQualityChangeListener listener, boolean optimizationEnabled) {
        if (radio != null && listener != null) {
            List<Radio> radios = new ArrayList<>();
            radios.add(radio);
            TaskHelper.execute(new TransportOptimisationSetterTask(listener, radios, optimizationEnabled));
        }
    }

    public void changeStreamingQuality(List<Radio> radios, IStreamingQualityChangeListener listener, boolean optimizationEnabled) {
        if (radios != null && listener != null) {
            TaskHelper.execute(new TransportOptimisationSetterTask(listener, radios, optimizationEnabled));
        }
    }

    public boolean isTransportOptimizationEnabled(Radio radio) {
        DeviceRecord deviceRecord = radio.getDeviceRecord();
        return (deviceRecord == null || deviceRecord.transportOptimized == null || !deviceRecord.transportOptimized.booleanValue()) ? false : true;
    }

    private class TransportOptimisationSetterTask extends AsyncTask<Void, Void, Void> {
        /* access modifiers changed from: private */
        public CountDownLatch countDownLatch;
        /* access modifiers changed from: private */
        public boolean mOptimizationEnabled;
        private List<Radio> mRadios;
        private IStreamingQualityChangeListener mStreamingQualityChangeListener;
        /* access modifiers changed from: private */
        public volatile boolean mSuccess = true;

        TransportOptimisationSetterTask(IStreamingQualityChangeListener streamingQualityChangeListener, List<Radio> radios, boolean optimizationEnabled) {
            this.mStreamingQualityChangeListener = streamingQualityChangeListener;
            this.mRadios = radios;
            this.mOptimizationEnabled = optimizationEnabled;
            this.countDownLatch = new CountDownLatch(radios.size());
        }

        /* access modifiers changed from: protected */
        public Void doInBackground(Void... params) {
            for (final Radio radio : this.mRadios) {
                if (radio == null || radio.getDeviceRecord() == null || radio.getDeviceRecord().transportOptimized == null || radio.getDeviceRecord().transportOptimized.booleanValue() == this.mOptimizationEnabled) {
                    this.countDownLatch.countDown();
                } else {
                    RadioNodeUtil.setNodeToRadioAsync(radio, new NodeMultiroomDeviceTransportOptimisation(this.mOptimizationEnabled ? BaseMultiroomDeviceTransportOptimisation.Ord.ENABLED : BaseMultiroomDeviceTransportOptimisation.Ord.DISABLED), new RadioNodeUtil.INodeSetResultListener() {
                        public void onNodeSetResult(boolean success) {
                            if (success) {
                                radio.getDeviceRecord().transportOptimized = Boolean.valueOf(TransportOptimisationSetterTask.this.mOptimizationEnabled);
                            }
                            boolean unused = TransportOptimisationSetterTask.this.mSuccess = TransportOptimisationSetterTask.this.mSuccess & success;
                            TransportOptimisationSetterTask.this.countDownLatch.countDown();
                        }
                    });
                }
            }
            try {
                this.countDownLatch.await();
                return null;
            } catch (InterruptedException e) {
                ThrowableExtension.printStackTrace(e);
                return null;
            }
        }

        /* access modifiers changed from: protected */
        public void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            if (this.mStreamingQualityChangeListener != null) {
                this.mStreamingQualityChangeListener.onStreamingQualityChanged(this.mSuccess);
            }
        }
    }
}
