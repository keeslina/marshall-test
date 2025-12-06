package com.zoundindustries.marshall.myHome;

import android.app.Activity;
import android.content.res.Resources;
import android.databinding.BaseObservable;
import android.databinding.Bindable;
import android.databinding.ObservableBoolean;
import android.databinding.ObservableField;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.support.v4.app.DialogFragment;
import android.support.v4.app.FragmentActivity;
import android.support.v4.app.FragmentManager;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.View;
import android.widget.CompoundButton;
import com.apps_lib.multiroom.Preferences;
import com.apps_lib.multiroom.multiroom.MultiroomRebuildGroups;
import com.apps_lib.multiroom.myHome.HomeSpeakerPlayInformationProvider;
import com.apps_lib.multiroom.myHome.HomeSpeakerPlayModel;
import com.apps_lib.multiroom.myHome.ISwitchCastToMultiroomListener;
import com.apps_lib.multiroom.myHome.IToManyMultiSpeakersDialogListener;
import com.apps_lib.multiroom.myHome.IUnlockedSpeakersDialogListener;
import com.apps_lib.multiroom.myHome.PlayingCastInfoDialogFragment;
import com.apps_lib.multiroom.myHome.SpeakerSelectedEvent;
import com.apps_lib.multiroom.myHome.speakers.SpeakerModel;
import com.apps_lib.multiroom.myHome.speakers.SpeakerNameManager;
import com.apps_lib.multiroom.persistence.PersistenceMgr;
import com.apps_lib.multiroom.settings.multi.streamingQuality.StreamingQualityMgr;
import com.apps_lib.multiroom.speakerImages.ESpeakerImageSizeType;
import com.apps_lib.multiroom.speakerImages.ISpeakerImageIdListener;
import com.apps_lib.multiroom.speakerImages.SpeakerManager;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomSinglegroupState;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeMultiroomSinglegroupState;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.components.common.DelayedPostsManager;
import com.frontier_silicon.components.multiroom.MultiroomGroupManager;
import com.frontier_silicon.components.multiroom.MultiroomGroupModel;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ListItemHomeSpeakerBinding;
import com.zoundindustries.marshall.speakerImages.MarshallSpeakerTypeDecoder;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import org.greenrobot.eventbus.EventBus;

public class HomeSpeakerViewModel extends BaseObservable implements CompoundButton.OnCheckedChangeListener, DelayedPostsManager.IPostCallback {
    private static final int CONTENT_REFRESH_TIMEOUT = 15000;
    private static final int MAX_SPEAKER_COUNT_IN_MULTI_ROOM = 5;
    private static final int RETRY_COUNT = 3;
    private static final int[] RETRY_TIMEOUTS = {5000, 5000, 1500, 500};
    private final long REFRESH_MODEL_TIMER_ID;
    private final long SPINNER_TIMER_ID;
    public ObservableBoolean isGuestSpeaker = new ObservableBoolean(false);
    public ObservableBoolean isMasterPresent = new ObservableBoolean(false);
    public ObservableBoolean isMultiModeChanging = new ObservableBoolean(false);
    public ObservableBoolean isPlaying = new ObservableBoolean(false);
    public ObservableBoolean loading = new ObservableBoolean(false);
    /* access modifiers changed from: private */
    public Activity mActivity;
    private ListItemHomeSpeakerBinding mBinding;
    private CompoundButton mCompoundButton = null;
    private boolean mCompoundButtonOriginalValue = false;
    private int mFallbackNumber;
    public SpeakerModel mHomeSpeakerModel;
    public boolean mIsMultiMode = false;
    /* access modifiers changed from: private */
    public boolean mIsPlayingCast = false;
    public ObservableField<String> playingInformation = new ObservableField<>();
    public ObservableField<BitmapDrawable> speakerImage = new ObservableField<>();

    public HomeSpeakerViewModel(Activity activity, ListItemHomeSpeakerBinding binding, SpeakerModel homeSpeakerModel, boolean masterIsPresent) {
        this.mActivity = activity;
        this.mHomeSpeakerModel = homeSpeakerModel;
        this.mBinding = binding;
        DelayedPostsManager delayedPostsManager = DelayedPostsManager.getInstance();
        this.SPINNER_TIMER_ID = delayedPostsManager.registerNewCallbackID();
        this.REFRESH_MODEL_TIMER_ID = delayedPostsManager.registerNewCallbackID();
        this.isMasterPresent.set(masterIsPresent);
        checkSpeakerType();
        init();
    }

    private void init() {
        updateCheckBox();
        updateSpeakerImage();
        updatePlayingInformation();
        this.mFallbackNumber = 3;
        scheduleUpdateRefresh();
    }

    private void checkSpeakerType() {
        if (!MarshallSpeakerTypeDecoder.isMarshallSpeaker(this.mHomeSpeakerModel.deviceModel.mRadio.getModelName())) {
            this.isGuestSpeaker.set(true);
        }
    }

    private void updatePlayingInformation() {
        if (this.mHomeSpeakerModel.deviceModel == null) {
            FsLogger.log("HomeSpeakerViewModel: mHomeSpeakerModel.deviceModel was found null in updatePlayingInformation", LogLevel.Error);
        } else {
            HomeSpeakerPlayInformationProvider.retrieveSpeakerPlayingInfo(this.mHomeSpeakerModel.deviceModel, this.mActivity, new HomeSpeakerPlayInformationProvider.IHomeSpeakerPlayInformationListener() {
                public void onPlayInfoRetrieved(HomeSpeakerPlayModel homeSpeakerPlayModel) {
                    if (HomeSpeakerViewModel.this.mHomeSpeakerModel != null) {
                        HomeSpeakerViewModel.this.isPlaying.set(!HomeSpeakerViewModel.this.mHomeSpeakerModel.deviceModel.isClient() && homeSpeakerPlayModel.isPlaying);
                        boolean unused = HomeSpeakerViewModel.this.mIsPlayingCast = homeSpeakerPlayModel.isPlayingCast;
                        HomeSpeakerViewModel.this.playingInformation.set(HomeSpeakerViewModel.this.getModesForUE(homeSpeakerPlayModel.playingInformation));
                    }
                }
            });
        }
    }

    /* access modifiers changed from: private */
    public String getModesForUE(String mode) {
        if (mode == null) {
            return mode;
        }
        if (mode.equals("Internet Radio")) {
            return this.mActivity.getResources().getString(R.string.adding_presets_internet_radio);
        }
        if (mode.equals("Chromecast built-in")) {
            return this.mActivity.getResources().getString(R.string.update_fragment4_chromecast);
        }
        return mode;
    }

    private void updateSpeakerImage() {
        SpeakerManager.getInstance().retrieveImageIdAndSoftwareVersionForRadio(getRadio(), ESpeakerImageSizeType.Home, new ISpeakerImageIdListener() {
            public void onImageIdRetrieved(int imageId) {
                if (HomeSpeakerViewModel.this.mActivity != null) {
                    Resources resources = HomeSpeakerViewModel.this.mActivity.getResources();
                    HomeSpeakerViewModel.this.speakerImage.set(new BitmapDrawable(resources, BitmapFactory.decodeResource(resources, imageId)));
                }
            }
        });
    }

    private boolean checkIfIsUnlockedSpeaker(String softwareVersion) {
        if (softwareVersion.contains("unlocked")) {
            return true;
        }
        return false;
    }

    private void updateCheckBox() {
        this.mIsMultiMode = !this.mHomeSpeakerModel.isInMultiMode;
    }

    @Bindable
    public String getRadioName() {
        return SpeakerNameManager.getInstance().getNameForRadio(getRadio());
    }

    private Radio getRadio() {
        if (this.mHomeSpeakerModel.deviceModel == null || this.mHomeSpeakerModel.deviceModel.mRadio == null) {
            return null;
        }
        return this.mHomeSpeakerModel.deviceModel.mRadio;
    }

    public void onListItemClicked(View view) {
        if (!MarshallSpeakerTypeDecoder.isMarshallSpeaker(this.mHomeSpeakerModel.deviceModel.mRadio.getModelName())) {
            EventBus.getDefault().post(new SpeakerSelectedEvent(this.mHomeSpeakerModel.deviceModel));
            this.loading.set(true);
        } else if (checkIfIsUnlockedSpeaker(getRadio().getFirmwareVersion()) && (getDifferenceInDaysFromNowToLastTimeShowingTheUnlockedSpeakerMsg() >= 7 || isTheFirstTimeConnectingToUnlockedSpeaker())) {
            displayUnlockedDialogFragmentIfNeeded();
        } else if (!checkIfIsUpdateAvailable(this.mHomeSpeakerModel.deviceModel.mRadio.getSN()) || (getDifferenceInDaysFromNowToLastTimeShowingTheUpdateAvailableMsg() < 7 && !isTheFirstTimeShowingTheUpdateAvailableMsg())) {
            EventBus.getDefault().post(new SpeakerSelectedEvent(this.mHomeSpeakerModel.deviceModel));
            this.loading.set(true);
        } else {
            displayUpdateDialogFragmentIfNeeded();
        }
    }

    private void displayUpdateDialogFragmentIfNeeded() {
        DialogFragment updateFragment = OldSWWarningDialogFragment.newInstance(this.mHomeSpeakerModel, new IOldUpdateListener() {
            public void onDialogFinished() {
                if (HomeSpeakerViewModel.this.mHomeSpeakerModel != null) {
                    HomeSpeakerViewModel.this.loading.set(true);
                    EventBus.getDefault().post(new SpeakerSelectedEvent(HomeSpeakerViewModel.this.mHomeSpeakerModel.deviceModel));
                }
            }
        });
        FragmentManager fragmentManager = ((FragmentActivity) this.mActivity).getSupportFragmentManager();
        if (fragmentManager.findFragmentByTag("OldUpdateWarningDialogFragment") == null) {
            updateFragment.show(fragmentManager, "OldUpdateWarningDialogFragment");
        }
    }

    private boolean checkIfIsUpdateAvailable(String serialNumber) {
        return PersistenceMgr.getInstance().checkIfSpeakerIsUpdatable(serialNumber);
    }

    private void displayUnlockedDialogFragmentIfNeeded() {
        DialogFragment unlockedSpeakersDialogFragment = UnlockedModulesDialogFragment.newInstance(this.mHomeSpeakerModel, new IUnlockedSpeakersDialogListener() {
            public void onDialogFinished() {
                if (HomeSpeakerViewModel.this.mHomeSpeakerModel != null) {
                    EventBus.getDefault().post(new SpeakerSelectedEvent(HomeSpeakerViewModel.this.mHomeSpeakerModel.deviceModel));
                }
            }
        });
        FragmentManager fragmentManager = ((FragmentActivity) this.mActivity).getSupportFragmentManager();
        if (fragmentManager.findFragmentByTag("SwitchingToUnlockedDialogFragment") == null) {
            unlockedSpeakersDialogFragment.show(fragmentManager, "SwitchingToUnlockedDialogFragment");
        }
    }

    private long getDifferenceInDaysFromNowToLastTimeShowingTheUnlockedSpeakerMsg() {
        long dayDifference = 0;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd-MM-yyyy");
        Date currentDate = null;
        Date dateFromPreferences = null;
        try {
            dateFromPreferences = simpleDateFormat.parse(PersistenceMgr.getInstance().getCheckingDateForUnlocekdSpeakers(this.mHomeSpeakerModel.deviceModel.mRadio.getSN()));
        } catch (ParseException e) {
            ThrowableExtension.printStackTrace(e);
        }
        try {
            currentDate = simpleDateFormat.parse(simpleDateFormat.format(Calendar.getInstance().getTime()));
        } catch (ParseException e2) {
            ThrowableExtension.printStackTrace(e2);
        }
        if (!(currentDate == null || dateFromPreferences == null)) {
            dayDifference = (currentDate.getTime() - dateFromPreferences.getTime()) / (((1000 * 60) * 60) * 24);
        }
        return Math.abs(dayDifference);
    }

    private long getDifferenceInDaysFromNowToLastTimeShowingTheUpdateAvailableMsg() {
        long dayDifference = 0;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd-MM-yyyy");
        Date currentDate = null;
        Date dateFromPreferences = null;
        try {
            dateFromPreferences = simpleDateFormat.parse(PersistenceMgr.getInstance().getMomentOfShowingTheUpdateSpeakerMsg(this.mHomeSpeakerModel.deviceModel.mRadio.getSN()));
            currentDate = simpleDateFormat.parse(simpleDateFormat.format(Calendar.getInstance().getTime()));
        } catch (ParseException e) {
            ThrowableExtension.printStackTrace(e);
        }
        if (!(currentDate == null || dateFromPreferences == null)) {
            dayDifference = (currentDate.getTime() - dateFromPreferences.getTime()) / (((1000 * 60) * 60) * 24);
        }
        return Math.abs(dayDifference);
    }

    private boolean isTheFirstTimeConnectingToUnlockedSpeaker() {
        if (TextUtils.isEmpty(PersistenceMgr.getInstance().getCheckingDateForUnlocekdSpeakers(this.mHomeSpeakerModel.deviceModel.mRadio.getSN()))) {
            return true;
        }
        return false;
    }

    private boolean isTheFirstTimeShowingTheUpdateAvailableMsg() {
        if (TextUtils.isEmpty(PersistenceMgr.getInstance().getMomentOfShowingTheUpdateSpeakerMsg(this.mHomeSpeakerModel.deviceModel.mRadio.getSN()))) {
            return true;
        }
        return false;
    }

    private void sendMultiroomCommand(boolean checked) {
        Radio radio = this.mHomeSpeakerModel.deviceModel.mRadio;
        BaseMultiroomSinglegroupState.Ord ord = checked ? BaseMultiroomSinglegroupState.Ord.MULTIROOM : BaseMultiroomSinglegroupState.Ord.SINGLE;
        if (radio != null) {
            radio.setNode((NodeInfo) new NodeMultiroomSinglegroupState(ord), false);
        }
    }

    public void onCheckedChanged(final CompoundButton buttonView, boolean isChecked) {
        if (this.mHomeSpeakerModel.isInMultiMode != isChecked) {
            if (isChecked) {
                MultiroomGroupManager groupManager = MultiroomGroupManager.getInstance();
                MultiroomGroupModel theGroup = null;
                Iterator<MultiroomGroupModel> it = groupManager.getGroupsFromDeviceMap().iterator();
                while (true) {
                    if (!it.hasNext()) {
                        break;
                    }
                    MultiroomGroupModel group = it.next();
                    if (!groupManager.isUngroupedDevicesGroup(group.mGroupId)) {
                        theGroup = group;
                        break;
                    }
                }
                if (theGroup != null && groupManager.getAllDevicesForGroupId(theGroup.mGroupId).size() >= 5) {
                    this.mActivity.runOnUiThread(new Runnable() {
                        public void run() {
                            buttonView.setChecked(false);
                            HomeSpeakerViewModel.this.showTooManySpeakersInMultiRoomAlert(buttonView);
                        }
                    });
                    return;
                }
            }
            lockCompoundButton(buttonView, !isChecked);
            if (!isChecked || !this.mIsPlayingCast) {
                setGroupingModeChanged(isChecked);
                return;
            }
            DialogFragment fragment = SwitchingToMultiRoomPlayingCastDialogFragment.newInstance(new ISwitchCastToMultiroomListener() {
                public void onResult(boolean switchToMultiroom) {
                    Preferences.getInstance().setMultiroomCastDialogWasShown(true);
                    if (switchToMultiroom) {
                        HomeSpeakerViewModel.this.setGroupingModeChanged(true);
                    } else if (HomeSpeakerViewModel.this.mActivity != null) {
                        HomeSpeakerViewModel.this.mActivity.runOnUiThread(new Runnable() {
                            public void run() {
                                HomeSpeakerViewModel.this.restoreCompoundButton();
                                HomeSpeakerViewModel.this.unlockCompoundButton();
                            }
                        });
                    }
                }
            });
            FragmentManager fragmentManager = ((FragmentActivity) this.mActivity).getSupportFragmentManager();
            if (fragmentManager.findFragmentByTag("SwitchingToMultiRoomPlayingCastDialogFragment") == null) {
                fragment.show(fragmentManager, "SwitchingToMultiRoomPlayingCastDialogFragment");
            }
        }
    }

    /* access modifiers changed from: private */
    public void showTooManySpeakersInMultiRoomAlert(final CompoundButton buttonView) {
        DialogFragment fragment = ToManyMultiSpeakersDialogFragment.newInstance(new IToManyMultiSpeakersDialogListener() {
            public void onDialogFinished() {
                if (HomeSpeakerViewModel.this.mActivity != null) {
                    HomeSpeakerViewModel.this.mActivity.runOnUiThread(new Runnable() {
                        public void run() {
                            buttonView.setChecked(true);
                        }
                    });
                }
            }
        });
        FragmentManager fragmentManager = ((FragmentActivity) this.mActivity).getSupportFragmentManager();
        if (fragmentManager.findFragmentByTag("ToManyMultiSpeakersDialogFragment") == null) {
            fragment.show(fragmentManager, "ToManyMultiSpeakersDialogFragment");
        }
    }

    /* access modifiers changed from: private */
    public void setGroupingModeChanged(boolean isChecked) {
        if (this.mActivity != null) {
            this.isMultiModeChanging.set(true);
            initSpinnerTimer();
            scheduleSpinnerTimer();
            this.mHomeSpeakerModel.isInMultiMode = isChecked;
            updateCheckBox();
            sendMultiroomCommand(isChecked);
            setOptimizationIfNeeded();
        }
    }

    public void onInfoIconClicked(View view) {
        DialogFragment dialogFragment = PlayingCastInfoDialogFragment.newInstance();
        FragmentManager fragmentManager = ((FragmentActivity) this.mActivity).getSupportFragmentManager();
        if (fragmentManager.findFragmentByTag("PlayingCastInfoDialogFragment") == null) {
            dialogFragment.show(fragmentManager, "PlayingCastInfoDialogFragment");
        }
    }

    public void dispose() {
        this.mActivity = null;
        this.mHomeSpeakerModel = null;
        cancelSpinnerTimer();
        cancelRefreshTimer();
        unlockCompoundButton();
        this.loading.set(false);
        this.mBinding = null;
    }

    private void hideSpinner() {
        this.isMultiModeChanging.set(false);
        this.mHomeSpeakerModel.isInMultiMode = this.mCompoundButtonOriginalValue;
        this.mIsMultiMode = this.mCompoundButtonOriginalValue;
        this.mActivity.runOnUiThread(new Runnable() {
            public void run() {
                HomeSpeakerViewModel.this.unlockCompoundButton();
                HomeSpeakerViewModel.this.restoreCompoundButton();
            }
        });
        cancelSpinnerTimer();
    }

    private void setOptimizationIfNeeded() {
        List<Radio> radios = NetRemoteManager.getInstance().getRadios();
        Radio radio = getRadio();
        StreamingQualityMgr streamingQualityMgr = StreamingQualityMgr.getInstance();
        boolean enableOptimization = streamingQualityMgr.getGeneralOptimizationStatus(radios);
        if (streamingQualityMgr.isTransportOptimizationEnabled(radio) != enableOptimization) {
            streamingQualityMgr.changeStreamingQuality(radio, (StreamingQualityMgr.IStreamingQualityChangeListener) new StreamingQualityMgr.IStreamingQualityChangeListener() {
                public void onStreamingQualityChanged(boolean success) {
                }
            }, enableOptimization);
        }
    }

    private void initSpinnerTimer() {
        DelayedPostsManager.getInstance().cancelCallback(this.SPINNER_TIMER_ID);
        this.mFallbackNumber = 3;
    }

    private void scheduleSpinnerTimer() {
        DelayedPostsManager.getInstance().postDelayed((DelayedPostsManager.IPostCallback) this, this.SPINNER_TIMER_ID, (long) RETRY_TIMEOUTS[this.mFallbackNumber]);
    }

    private void cancelSpinnerTimer() {
        DelayedPostsManager.getInstance().removeCallbackId(this.SPINNER_TIMER_ID);
    }

    private void lockCompoundButton(CompoundButton compoundButton, boolean value) {
        if (compoundButton != null) {
            this.mCompoundButton = compoundButton;
            this.mCompoundButtonOriginalValue = value;
            this.mCompoundButton.setClickable(false);
            this.mCompoundButton.setOnCheckedChangeListener((CompoundButton.OnCheckedChangeListener) null);
            this.mCompoundButton.setOnTouchListener(new View.OnTouchListener() {
                public boolean onTouch(View v, MotionEvent event) {
                    return true;
                }
            });
        }
    }

    /* access modifiers changed from: private */
    public void restoreCompoundButton() {
        if (this.mCompoundButton != null) {
            this.mCompoundButton.setChecked(this.mCompoundButtonOriginalValue);
        }
    }

    /* access modifiers changed from: private */
    public void unlockCompoundButton() {
        if (this.mCompoundButton != null) {
            this.mCompoundButton.setClickable(true);
            this.mCompoundButton.setOnCheckedChangeListener(this);
            this.mCompoundButton.setOnTouchListener(new View.OnTouchListener() {
                public boolean onTouch(View v, MotionEvent event) {
                    return false;
                }
            });
        }
    }

    private void scheduleUpdateRefresh() {
        DelayedPostsManager.getInstance().postDelayed((DelayedPostsManager.IPostCallback) this, this.REFRESH_MODEL_TIMER_ID, 15000);
    }

    private void cancelRefreshTimer() {
        DelayedPostsManager.getInstance().removeCallbackId(this.REFRESH_MODEL_TIMER_ID);
    }

    public void onPost(long callbackID) {
        if (callbackID == this.SPINNER_TIMER_ID) {
            this.mFallbackNumber--;
            MultiroomRebuildGroups.getInstance().rebuildMultiroomGroupsAndDevices();
            if (this.mFallbackNumber >= 0) {
                DelayedPostsManager.getInstance().postDelayed((DelayedPostsManager.IPostCallback) this, this.SPINNER_TIMER_ID, (long) RETRY_TIMEOUTS[this.mFallbackNumber]);
                return;
            }
            hideSpinner();
        } else if (callbackID == this.REFRESH_MODEL_TIMER_ID) {
            updatePlayingInformation();
            scheduleUpdateRefresh();
        }
    }
}
