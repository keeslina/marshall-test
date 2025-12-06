package com.zoundindustries.marshall.myHome;

import android.app.Activity;
import android.os.AsyncTask;
import android.support.v7.widget.RecyclerView;
import com.apps_lib.multiroom.myHome.HomeSpeakersBuilder;
import com.apps_lib.multiroom.myHome.SwitchSpeakerBetweenSoloMultiEvent;
import com.apps_lib.multiroom.myHome.speakers.SpeakerModel;
import com.apps_lib.multiroom.myHome.speakers.SpeakerType;
import com.apps_lib.multiroom.myHome.speakers.SpeakersMediator;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeMiscNvsData;
import com.frontier_silicon.NetRemoteLib.Radio.IGetNodeCallback;
import com.frontier_silicon.NetRemoteLib.Radio.NodeErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.multiroom.MultiroomGroupManager;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import com.zoundindustries.marshall.speakerImages.MarshallSpeakerTypeDecoder;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.json.JSONObject;

public class HomeSpeakersMediator extends SpeakersMediator {
    public static List<Radio> mNotConfiguredRadios = new ArrayList();
    public static String mSpeakerIP = null;
    /* access modifiers changed from: private */
    public IConnectToRadioListener mIRadioListUpdateListener = null;

    interface IConnectToRadioListener {
        void onConnectToRadioNeeded(SpeakerModel speakerModel);
    }

    /* access modifiers changed from: package-private */
    public void setCnnectToRadioListener(IConnectToRadioListener listener) {
        this.mIRadioListUpdateListener = listener;
    }

    public void init(Activity activity, RecyclerView recyclerView) {
        this.mAdapter = new HomeSpeakersAdapter(activity);
        this.mSpeakersBuilder = new HomeSpeakersBuilder();
        EventBus.getDefault().register(this);
        super.init(activity, recyclerView);
    }

    public void checkOnboardingForSpeakers() {
        checkOnboarding();
    }

    @Subscribe
    public void onSwapHomeSpeakerEvent(SwitchSpeakerBetweenSoloMultiEvent switchSpeakerBetweenSoloMultiEvent) {
        this.mAdapter.swapItems(this.mSpeakersBuilder.switchSpeakerBetweenSoloMultiAndReturnFakeList(switchSpeakerBetweenSoloMultiEvent.mSpeakerModel, switchSpeakerBetweenSoloMultiEvent.mIsChecked));
        checkOnboarding();
    }

    public void dispose() {
        super.dispose();
        EventBus.getDefault().unregister(this);
    }

    private void checkOnboarding() {
        if (this.mActivity != null) {
            new CheckOnBoardingTask(this.mSpeakersBuilder.buildHomeSpeakersFromMultiroomModels(MultiroomGroupManager.getInstance().getFlatGroupDeviceList(), this.mActivity.getApplicationContext())).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, new Void[0]);
        }
    }

    private class CheckOnBoardingTask extends AsyncTask<Void, Void, Void> {
        /* access modifiers changed from: private */
        public CountDownLatch mCountDownLatch;
        private List<SpeakerModel> mSpeakerModels;

        CheckOnBoardingTask(List<SpeakerModel> speakerModels) {
            HomeSpeakersMediator.mNotConfiguredRadios.clear();
            this.mSpeakerModels = new ArrayList(speakerModels);
            this.mCountDownLatch = new CountDownLatch(speakerModels.size());
        }

        /* access modifiers changed from: protected */
        public void onPreExecute() {
            super.onPreExecute();
        }

        /* access modifiers changed from: protected */
        public Void doInBackground(Void... params) {
            for (SpeakerModel speakerModel : this.mSpeakerModels) {
                if (speakerModel.deviceModel != null) {
                    final Radio radio = speakerModel.deviceModel.mRadio;
                    if (!MarshallSpeakerTypeDecoder.isMarshallSpeaker(radio.getModelName())) {
                        this.mCountDownLatch.countDown();
                    } else {
                        radio.getNode(NodeMiscNvsData.class, false, new IGetNodeCallback() {
                            public void getNodeResult(NodeInfo node) {
                                try {
                                    JSONObject jsonObject = new JSONObject(((NodeMiscNvsData) node).getValue());
                                    if (!jsonObject.has("s")) {
                                        HomeSpeakersMediator.mNotConfiguredRadios.add(radio);
                                    } else if (!jsonObject.getString("s").equals("1")) {
                                        HomeSpeakersMediator.mNotConfiguredRadios.add(radio);
                                    }
                                } catch (Exception e) {
                                    ThrowableExtension.printStackTrace(e);
                                    HomeSpeakersMediator.mNotConfiguredRadios.add(radio);
                                }
                                CheckOnBoardingTask.this.mCountDownLatch.countDown();
                            }

                            public void getNodeError(Class nodeType, NodeErrorResponse error) {
                                CheckOnBoardingTask.this.mCountDownLatch.countDown();
                            }
                        });
                    }
                } else {
                    this.mCountDownLatch.countDown();
                }
            }
            try {
                this.mCountDownLatch.await();
            } catch (Exception e) {
                ThrowableExtension.printStackTrace(e);
            }
            if (HomeSpeakersMediator.mSpeakerIP != null && HomeSpeakersMediator.mSpeakerIP.length() > 0) {
                Iterator<SpeakerModel> it = this.mSpeakerModels.iterator();
                while (true) {
                    if (!it.hasNext()) {
                        break;
                    }
                    SpeakerModel speakerModel2 = it.next();
                    if (speakerModel2.type == SpeakerType.Speaker && speakerModel2.deviceModel.mRadio.getIpAddress().equals(HomeSpeakersMediator.mSpeakerIP)) {
                        HomeSpeakersMediator.this.mIRadioListUpdateListener.onConnectToRadioNeeded(speakerModel2);
                        break;
                    }
                }
            }
            HomeSpeakersMediator.mSpeakerIP = null;
            return null;
        }

        /* access modifiers changed from: protected */
        public void onPostExecute(Void aVoid) {
        }
    }
}
