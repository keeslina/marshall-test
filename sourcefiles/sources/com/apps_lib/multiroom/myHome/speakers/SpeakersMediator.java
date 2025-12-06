package com.apps_lib.multiroom.myHome.speakers;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.os.AsyncTask;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import com.apps_lib.multiroom.persistence.PersistenceMgr;
import com.apps_lib.multiroom.setup.update.CheckForUpdateRunnable;
import com.apps_lib.multiroom.setup.update.ICheckForUpdateListener;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.multiroom.IMultiroomGroupingListener;
import com.frontier_silicon.components.multiroom.MultiroomGroupManager;
import com.frontier_silicon.loggerlib.FsLogger;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public class SpeakersMediator implements IMultiroomGroupingListener {
    protected Activity mActivity;
    protected SpeakersAdapter mAdapter;
    /* access modifiers changed from: private */
    public CheckTheListOfSpeakersForUpdateTask mCheckRunnable = null;
    protected RecyclerView mRecyclerView;
    protected SpeakersBuilder mSpeakersBuilder;

    private interface IUpdateCheckingFinishedListener {
        void onCheckFinished(List<SpeakerModel> list);
    }

    public void init(Activity activity, RecyclerView recyclerView) {
        this.mActivity = activity;
        this.mRecyclerView = recyclerView;
        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(this.mActivity.getApplicationContext());
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(this.mAdapter);
        this.mAdapter.notifyDataSetChanged();
    }

    public void attachToDiscovery() {
        FsLogger.log("Speakers Mediator: attach to discovery");
        detachFromDiscovery();
        MultiroomGroupManager.getInstance().addListener(this);
        updateListOfHomeSpeakers();
    }

    public void detachFromDiscovery() {
        MultiroomGroupManager.getInstance().removeListener(this);
    }

    public void onGroupingUpdate() {
        FsLogger.log("Speakers Mediator grouping update");
        if (this.mActivity != null && !this.mActivity.isFinishing()) {
            this.mActivity.runOnUiThread(new Runnable() {
                public void run() {
                    SpeakersMediator.this.updateListOfHomeSpeakers();
                }
            });
        }
    }

    /* access modifiers changed from: protected */
    public void updateListOfHomeSpeakers() {
        if (this.mActivity != null) {
            List<SpeakerModel> homeSpeakers = this.mSpeakersBuilder.buildHomeSpeakersFromMultiroomModels(MultiroomGroupManager.getInstance().getFlatGroupDeviceList(), this.mActivity.getApplicationContext());
            this.mAdapter.swapItems(homeSpeakers);
            checkForUpdatesIfNeeded(homeSpeakers);
        }
    }

    public void dispose() {
        this.mActivity = null;
        if (this.mRecyclerView != null) {
            this.mRecyclerView.setAdapter((RecyclerView.Adapter) null);
            this.mRecyclerView.clearOnChildAttachStateChangeListeners();
            this.mRecyclerView.clearOnScrollListeners();
            this.mRecyclerView.getRecycledViewPool().clear();
            this.mRecyclerView.removeAllViewsInLayout();
            this.mRecyclerView = null;
        }
        if (this.mAdapter != null) {
            this.mAdapter.dispose();
            this.mAdapter = null;
        }
    }

    private void checkForUpdatesIfNeeded(List<SpeakerModel> homeList) {
        Radio radio;
        if (homeList != null) {
            List<SpeakerModel> listOfSpeakersToBeCheckedForUpdate = new ArrayList<>();
            for (SpeakerModel speakerModel : homeList) {
                if (!(speakerModel == null || speakerModel.deviceModel == null || (radio = speakerModel.deviceModel.mRadio) == null)) {
                    if (getDifferenceInDaysFromNowToMomentOfLastUpdateCheck(radio) >= 7 || isSpeakerUpdateCheckedForTheFirstTime(radio)) {
                        listOfSpeakersToBeCheckedForUpdate.add(speakerModel);
                    }
                }
            }
            checkTheListOfSpeakersForSWUpdate(listOfSpeakersToBeCheckedForUpdate);
        }
    }

    private void checkTheListOfSpeakersForSWUpdate(List<SpeakerModel> speakerModels) {
        if ((speakerModels == null || speakerModels.size() != 0) && this.mCheckRunnable == null) {
            this.mCheckRunnable = new CheckTheListOfSpeakersForUpdateTask(speakerModels, new IUpdateCheckingFinishedListener() {
                public void onCheckFinished(List<SpeakerModel> speakerModels) {
                    List<String> serialNumbers = new ArrayList<>();
                    for (SpeakerModel speakerModel : speakerModels) {
                        serialNumbers.add(speakerModel.deviceModel.mRadio.getSN());
                    }
                    PersistenceMgr.getInstance().saveListOfUpdatebleSpeaker(serialNumbers);
                    CheckTheListOfSpeakersForUpdateTask unused = SpeakersMediator.this.mCheckRunnable = null;
                }
            });
            this.mCheckRunnable.execute(new Void[0]);
        }
    }

    private long getDifferenceInDaysFromNowToMomentOfLastUpdateCheck(Radio radio) {
        long daysDifference = 0;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd-MM-yyyy");
        Date currentDate = null;
        Date dateFromPreferences = null;
        try {
            dateFromPreferences = simpleDateFormat.parse(PersistenceMgr.getInstance().getMomentOfTheLastSpeakerUpdateCheck(radio.getSN()));
            currentDate = simpleDateFormat.parse(simpleDateFormat.format(Calendar.getInstance().getTime()));
        } catch (ParseException e) {
            ThrowableExtension.printStackTrace(e);
        }
        if (!(currentDate == null || dateFromPreferences == null)) {
            daysDifference = (currentDate.getTime() - dateFromPreferences.getTime()) / (((1000 * 60) * 60) * 24);
        }
        return Math.abs(daysDifference);
    }

    private boolean isSpeakerUpdateCheckedForTheFirstTime(Radio radio) {
        if (TextUtils.isEmpty(PersistenceMgr.getInstance().getMomentOfTheLastSpeakerUpdateCheck(radio.getSN()))) {
            return true;
        }
        return false;
    }

    @SuppressLint({"StaticFieldLeak"})
    private class CheckTheListOfSpeakersForUpdateTask extends AsyncTask<Void, Void, Void> {
        private IUpdateCheckingFinishedListener mListener;
        private List<SpeakerModel> mSpeakerModels;
        /* access modifiers changed from: private */
        public List<SpeakerModel> mUpdateAvailableSpeakerModels;

        private CheckTheListOfSpeakersForUpdateTask(List<SpeakerModel> speakerModels, IUpdateCheckingFinishedListener listener) {
            this.mSpeakerModels = speakerModels;
            this.mUpdateAvailableSpeakerModels = new ArrayList();
            this.mListener = listener;
        }

        /* access modifiers changed from: protected */
        public Void doInBackground(Void... voids) {
            final CountDownLatch countDownLatch = new CountDownLatch(this.mSpeakerModels.size());
            for (final SpeakerModel speakerModel : this.mSpeakerModels) {
                if (!(this.mSpeakerModels == null || speakerModel.deviceModel == null || speakerModel.deviceModel.mRadio == null)) {
                    new Thread(new CheckForUpdateRunnable(speakerModel.deviceModel.mRadio, new ICheckForUpdateListener() {
                        public void onAvailableUpdate() {
                            CheckTheListOfSpeakersForUpdateTask.this.mUpdateAvailableSpeakerModels.add(speakerModel);
                            SpeakersMediator.this.setDateOfCheck(speakerModel);
                            countDownLatch.countDown();
                        }

                        public void onNoAvailableUpdate() {
                            SpeakersMediator.this.setDateOfCheck(speakerModel);
                            countDownLatch.countDown();
                        }

                        public void onCheckFailed() {
                            countDownLatch.countDown();
                        }
                    })).start();
                }
            }
            try {
                countDownLatch.await();
                return null;
            } catch (Exception e) {
                ThrowableExtension.printStackTrace(e);
                return null;
            }
        }

        /* access modifiers changed from: protected */
        public void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            if (this.mListener != null) {
                this.mListener.onCheckFinished(this.mUpdateAvailableSpeakerModels);
            }
        }
    }

    /* access modifiers changed from: private */
    public void setDateOfCheck(SpeakerModel speakerModel) {
        PersistenceMgr.getInstance().setMomentOfTheLastSpeakerUpdateCheck(speakerModel.deviceModel.mRadio.getSN(), new SimpleDateFormat("dd-MM-yyyy").format(Calendar.getInstance().getTime()));
    }
}
