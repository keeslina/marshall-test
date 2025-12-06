package com.zoundindustries.marshall.volume;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.databinding.Observable;
import android.databinding.ObservableBoolean;
import android.databinding.ObservableFloat;
import android.databinding.ObservableInt;
import android.support.v4.app.NotificationCompat;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.SeekBar;
import com.apps_lib.multiroom.myHome.speakers.SpeakerModel;
import com.apps_lib.multiroom.volume.VolumeModel;
import com.apps_lib.multiroom.volume.VolumesManager;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import com.zoundindustries.marshall.databinding.ListItemVolumeScreenMasterBinding;

public class MasterVolumeViewModel implements SeekBar.OnSeekBarChangeListener {
    private static int CHECK_TIME_LIMIT = 1000;
    private static int MAX_VIRTUAL_STEP_VALUE = 100;
    private boolean isSeeking = false;
    public ObservableBoolean isVisible = new ObservableBoolean(false);
    private Activity mActivity;
    private ListItemVolumeScreenMasterBinding mBinding;
    private long mLastVolumeChangeMoment;
    public ObservableBoolean mMasterIsPresent = new ObservableBoolean(true);
    /* access modifiers changed from: private */
    public VolumeModel mMasterVolumeModel;
    private Observable.OnPropertyChangedCallback mPropertyChangedCallback;
    private SpeakerModel mSpeakerModel;
    public ObservableInt maxLayoutValue = new ObservableInt(MAX_VIRTUAL_STEP_VALUE);
    private int maxValue = 0;
    public ObservableInt seekLayoutValue = new ObservableInt(0);
    public ObservableFloat seekbarOpacity = new ObservableFloat(0.9f);

    MasterVolumeViewModel(SpeakerModel speakerModel, boolean masterIsPresent, ListItemVolumeScreenMasterBinding binding, Activity activity) {
        this.mSpeakerModel = speakerModel;
        this.mMasterIsPresent.set(masterIsPresent);
        this.mBinding = binding;
        this.mActivity = activity;
        init();
    }

    /* access modifiers changed from: private */
    public void updateVolumeValue() {
        if (!this.isSeeking && shouldUpdateVolumeLayout()) {
            final int virtualMasterVolumeValue = realMasterStepToVirtual(this.mMasterVolumeModel.value.get());
            if (!isTheSameVirtualMasterValue(this.seekLayoutValue.get(), realMasterStepToVirtual(virtualMasterVolumeValue))) {
                final ObjectAnimator animation = ObjectAnimator.ofInt(this.mBinding.masterVolumeSeekBar, NotificationCompat.CATEGORY_PROGRESS, new int[]{virtualMasterVolumeValue});
                animation.setDuration(250);
                animation.setInterpolator(new AccelerateDecelerateInterpolator());
                animation.addListener(new Animator.AnimatorListener() {
                    public void onAnimationStart(Animator animation) {
                    }

                    public void onAnimationEnd(Animator animation) {
                        MasterVolumeViewModel.this.seekLayoutValue.set(virtualMasterVolumeValue);
                    }

                    public void onAnimationCancel(Animator animation) {
                    }

                    public void onAnimationRepeat(Animator animation) {
                    }
                });
                if (this.mActivity != null) {
                    this.mActivity.runOnUiThread(new Runnable() {
                        public void run() {
                            animation.start();
                        }
                    });
                }
            }
        }
    }

    private void init() {
        if (this.mSpeakerModel.deviceModel == null || this.mSpeakerModel.deviceModel.mRadio == null) {
            FsLogger.log("Device model or Radio from MasterVolumeViewModel is null", LogLevel.Error);
            return;
        }
        this.mMasterVolumeModel = VolumesManager.getInstance().masterVolumeModel;
        VolumesManager.getInstance().masterUdn = this.mSpeakerModel.deviceModel.mRadio.getUDN();
        addListeners();
        updateAll();
        this.mBinding.masterVolumeSeekBar.setOnSeekBarChangeListener(this);
    }

    private void updateAll() {
        requestVolumeStepsIfNeeded();
        updateVolumeSteps();
        updateVolumeValue();
        updateMuted();
    }

    private void addListeners() {
        this.mPropertyChangedCallback = new Observable.OnPropertyChangedCallback() {
            public void onPropertyChanged(Observable observable, int i) {
                if (observable == MasterVolumeViewModel.this.mMasterVolumeModel.steps) {
                    MasterVolumeViewModel.this.updateVolumeSteps();
                } else if (observable == MasterVolumeViewModel.this.mMasterVolumeModel.value) {
                    MasterVolumeViewModel.this.updateVolumeValue();
                } else if (observable == MasterVolumeViewModel.this.mMasterVolumeModel.muted) {
                    MasterVolumeViewModel.this.updateMuted();
                }
            }
        };
        this.mMasterVolumeModel.steps.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mMasterVolumeModel.value.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mMasterVolumeModel.muted.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
    }

    /* access modifiers changed from: private */
    public void updateVolumeSteps() {
        this.maxValue = this.mMasterVolumeModel.steps.get() - 1;
        this.maxLayoutValue.set(MAX_VIRTUAL_STEP_VALUE - (MAX_VIRTUAL_STEP_VALUE % this.maxValue));
        this.isVisible.set(this.maxValue != 0);
    }

    /* access modifiers changed from: private */
    public void updateMuted() {
        this.seekbarOpacity.set(this.mMasterVolumeModel.muted.get() ? 0.3f : 0.9f);
    }

    private void requestVolumeStepsIfNeeded() {
        if (!this.mMasterVolumeModel.stepsRetrieved) {
            VolumesManager.getInstance().retrieveVolumeSteps(this.mSpeakerModel.deviceModel, this.mMasterVolumeModel);
        }
    }

    public void dispose() {
        if (this.mMasterVolumeModel != null) {
            this.mMasterVolumeModel.steps.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
            this.mMasterVolumeModel.value.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
            this.mMasterVolumeModel.muted.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
            this.mMasterVolumeModel = null;
        }
        this.mSpeakerModel = null;
        this.mPropertyChangedCallback = null;
    }

    public void onProgressChanged(SeekBar seekBar, int progress, boolean b) {
        if (this.isSeeking && this.mMasterVolumeModel != null && !isTheSameVirtualMasterValue(this.seekLayoutValue.get(), progress)) {
            VolumesManager.getInstance().setMasterVolumeValueToRadio(this.mSpeakerModel.deviceModel.mRadio, virtualMasterStepToReal(progress));
            setMomentOfVolumeSet();
        }
    }

    public void onStartTrackingTouch(SeekBar seekBar) {
        this.isSeeking = true;
    }

    public void onStopTrackingTouch(SeekBar seekBar) {
        this.isSeeking = false;
    }

    private boolean isTheSameVirtualMasterValue(int actualValue, int newValue) {
        return this.maxValue != 0 && virtualMasterStepToReal(actualValue) == virtualMasterStepToReal(newValue);
    }

    private int realMasterStepToVirtual(int realEqStep) {
        if (this.maxValue != 0) {
            return (MAX_VIRTUAL_STEP_VALUE / this.maxValue) * realEqStep;
        }
        return 0;
    }

    private int virtualMasterStepToReal(int virtualEqStep) {
        if (this.maxValue == 0) {
            return 0;
        }
        return virtualEqStep / (MAX_VIRTUAL_STEP_VALUE / this.maxValue);
    }

    private void setMomentOfVolumeSet() {
        this.mLastVolumeChangeMoment = System.currentTimeMillis();
    }

    private boolean shouldUpdateVolumeLayout() {
        return System.currentTimeMillis() - this.mLastVolumeChangeMoment > ((long) CHECK_TIME_LIMIT);
    }
}
