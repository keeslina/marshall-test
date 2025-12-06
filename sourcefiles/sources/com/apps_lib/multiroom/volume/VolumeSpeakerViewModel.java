package com.apps_lib.multiroom.volume;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.res.Resources;
import android.databinding.BaseObservable;
import android.databinding.Bindable;
import android.databinding.Observable;
import android.databinding.ObservableField;
import android.databinding.ObservableFloat;
import android.databinding.ObservableInt;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.support.v4.app.NotificationCompat;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.SeekBar;
import com.apps_lib.multiroom.R;
import com.apps_lib.multiroom.databinding.ListItemVolumeSpeakerBinding;
import com.apps_lib.multiroom.myHome.speakers.SpeakerModel;
import com.apps_lib.multiroom.speakerImages.ESpeakerImageSizeType;
import com.apps_lib.multiroom.speakerImages.ISpeakerImageIdListener;
import com.apps_lib.multiroom.speakerImages.SpeakerManager;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysMode;
import com.frontier_silicon.NetRemoteLib.Radio.INodeNotificationCallback;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;

public class VolumeSpeakerViewModel extends BaseObservable implements SeekBar.OnSeekBarChangeListener, INodeNotificationCallback {
    private static int CHECK_TIME_LIMIT = 1000;
    private static int MAX_VIRTUAL_STEP_VALUE = 100;
    private boolean isSeeking = false;
    /* access modifiers changed from: private */
    public Activity mActivity;
    private ListItemVolumeSpeakerBinding mBinding;
    private long mLastVolumeChangeMoment;
    private Observable.OnPropertyChangedCallback mPropertyChangedCallback;
    private SpeakerModel mSpeakerModel;
    /* access modifiers changed from: private */
    public VolumeModel mVolumeModel;
    public ObservableFloat seekbarsOpacity = new ObservableFloat(0.9f);
    public ObservableField<BitmapDrawable> speakerImage = new ObservableField<>();
    public ObservableInt volumeMaxLayoutValue = new ObservableInt(MAX_VIRTUAL_STEP_VALUE);
    private int volumeMaxValue = 0;
    public ObservableInt volumeSeekLayoutValue = new ObservableInt(0);

    VolumeSpeakerViewModel(Activity activity, SpeakerModel speakerModel, ListItemVolumeSpeakerBinding binding) {
        this.mActivity = activity;
        this.mSpeakerModel = speakerModel;
        this.mBinding = binding;
        init();
    }

    private void init() {
        if (this.mSpeakerModel.deviceModel == null || this.mSpeakerModel.deviceModel.mRadio == null) {
            FsLogger.log("Device model or Radio from VolumeSpeakerViewModel is null", LogLevel.Error);
            return;
        }
        this.mVolumeModel = VolumesManager.getInstance().getVolumeModel(this.mSpeakerModel.deviceModel.mRadio.getUDN());
        this.mSpeakerModel.deviceModel.mRadio.getMode(new Radio.IRadioModeCallback() {
            public void getCurrentMode(NodeSysCapsValidModes.Mode currentMode) {
                VolumeSpeakerViewModel.this.setVolumeProgressEnabled(currentMode);
            }
        });
        addListeners();
        updateAll();
    }

    private void addListeners() {
        this.mPropertyChangedCallback = new Observable.OnPropertyChangedCallback() {
            public void onPropertyChanged(Observable observable, int i) {
                if (observable == VolumeSpeakerViewModel.this.mVolumeModel.steps) {
                    VolumeSpeakerViewModel.this.updateVolumeSteps();
                } else if (observable == VolumeSpeakerViewModel.this.mVolumeModel.value) {
                    VolumeSpeakerViewModel.this.updateVolumeValue();
                } else if (observable == VolumeSpeakerViewModel.this.mVolumeModel.muted) {
                    VolumeSpeakerViewModel.this.updateMuted();
                }
            }
        };
        this.mVolumeModel.steps.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mVolumeModel.muted.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mVolumeModel.value.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mSpeakerModel.deviceModel.mRadio.addNotificationListener(this);
    }

    private void updateAll() {
        updateSpeakerImage();
        requestVolumeStepsIfNeeded();
        updateVolumeSteps();
        updateVolumeValue();
        updateMuted();
    }

    /* access modifiers changed from: private */
    public void updateMuted() {
        this.seekbarsOpacity.set(this.mVolumeModel.muted.get() ? 0.3f : 0.9f);
    }

    /* access modifiers changed from: private */
    public void updateVolumeSteps() {
        this.volumeMaxValue = this.mVolumeModel.steps.get() - 1;
        this.volumeMaxLayoutValue.set(MAX_VIRTUAL_STEP_VALUE - (MAX_VIRTUAL_STEP_VALUE % this.volumeMaxValue));
    }

    private void requestVolumeStepsIfNeeded() {
        if (!this.mVolumeModel.stepsRetrieved) {
            VolumesManager.getInstance().retrieveVolumeSteps(this.mSpeakerModel.deviceModel, this.mVolumeModel);
        }
    }

    /* access modifiers changed from: private */
    public void updateVolumeValue() {
        if (!this.isSeeking && shouldUpdateLayout()) {
            final int newValue = realVolumeStepToVirtual(this.mVolumeModel.value.get());
            if (!isTheSameVirtualVolumeValue(this.volumeSeekLayoutValue.get(), newValue)) {
                final ObjectAnimator animation = ObjectAnimator.ofInt(this.mBinding.volumeSeekBar, NotificationCompat.CATEGORY_PROGRESS, new int[]{newValue});
                animation.setDuration(250);
                animation.setInterpolator(new AccelerateDecelerateInterpolator());
                animation.addListener(new Animator.AnimatorListener() {
                    public void onAnimationStart(Animator animation) {
                    }

                    public void onAnimationEnd(Animator animation) {
                        VolumeSpeakerViewModel.this.volumeSeekLayoutValue.set(newValue);
                    }

                    public void onAnimationCancel(Animator animation) {
                    }

                    public void onAnimationRepeat(Animator animation) {
                    }
                });
                this.mActivity.runOnUiThread(new Runnable() {
                    public void run() {
                        animation.start();
                    }
                });
            }
        }
    }

    private void updateSpeakerImage() {
        SpeakerManager.getInstance().retrieveImageIdForRadio(getRadio(), ESpeakerImageSizeType.Volume, new ISpeakerImageIdListener() {
            public void onImageIdRetrieved(int imageId) {
                if (VolumeSpeakerViewModel.this.mActivity != null) {
                    Resources resources = VolumeSpeakerViewModel.this.mActivity.getResources();
                    VolumeSpeakerViewModel.this.speakerImage.set(new BitmapDrawable(resources, BitmapFactory.decodeResource(resources, imageId)));
                }
            }
        });
    }

    @Bindable
    public String getRadioName() {
        Radio radio = getRadio();
        if (radio != null) {
            return radio.getFriendlyName();
        }
        return "";
    }

    public String getSoloMulti() {
        String soloMulti = this.mActivity.getResources().getString(this.mSpeakerModel.isInMultiMode ? R.string.multi_caps : R.string.solo_caps);
        return soloMulti.substring(0, 1).toUpperCase() + soloMulti.substring(1);
    }

    private Radio getRadio() {
        if (this.mSpeakerModel.deviceModel == null || this.mSpeakerModel.deviceModel.mRadio == null) {
            return null;
        }
        return this.mSpeakerModel.deviceModel.mRadio;
    }

    public void dispose() {
        this.mVolumeModel.steps.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mVolumeModel.muted.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mVolumeModel.value.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mSpeakerModel.deviceModel.mRadio.removeNotificationListener(this);
        this.mPropertyChangedCallback = null;
        this.mVolumeModel = null;
        this.mActivity = null;
        this.mSpeakerModel = null;
        this.speakerImage.set(null);
    }

    public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
        if (this.isSeeking && seekBar.getId() == this.mBinding.volumeSeekBar.getId()) {
            setVolume(i);
        }
    }

    public void onStartTrackingTouch(SeekBar seekBar) {
        this.isSeeking = true;
    }

    public void onStopTrackingTouch(SeekBar seekBar) {
        this.isSeeking = false;
    }

    private void setVolume(int progress) {
        if (!isTheSameVirtualVolumeValue(this.volumeSeekLayoutValue.get(), progress) && this.isSeeking) {
            VolumesManager.getInstance().setVolumeValueToRadio(this.mSpeakerModel.deviceModel.mRadio, virtualVolumeStepToReal(progress));
            setMomentOfVolumeSet();
        }
    }

    public void onNodeUpdated(NodeInfo node) {
        if (node instanceof NodeSysMode) {
            setVolumeProgressEnabled(this.mSpeakerModel.deviceModel.mRadio.getModeSync());
        }
    }

    /* access modifiers changed from: private */
    @SuppressLint({"ClickableViewAccessibility"})
    public void setVolumeProgressEnabled(NodeSysCapsValidModes.Mode currentMode) {
        if (currentMode == NodeSysCapsValidModes.Mode.Cast) {
            this.seekbarsOpacity.set(0.3f);
            this.mBinding.volumeSeekBar.setOnTouchListener(new View.OnTouchListener() {
                public boolean onTouch(View v, MotionEvent event) {
                    return true;
                }
            });
            return;
        }
        this.seekbarsOpacity.set(0.9f);
        this.mBinding.volumeSeekBar.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View v, MotionEvent event) {
                return false;
            }
        });
    }

    private int realVolumeStepToVirtual(int realVolumeStep) {
        if (this.volumeMaxValue != 0) {
            return (MAX_VIRTUAL_STEP_VALUE / this.volumeMaxValue) * realVolumeStep;
        }
        return 0;
    }

    private int virtualVolumeStepToReal(int virtualVolumeStep) {
        if (this.volumeMaxValue == 0) {
            return 0;
        }
        return virtualVolumeStep / (MAX_VIRTUAL_STEP_VALUE / this.volumeMaxValue);
    }

    private boolean isTheSameVirtualVolumeValue(int actualValue, int newValue) {
        return this.volumeMaxValue != 0 && virtualVolumeStepToReal(actualValue) == virtualVolumeStepToReal(newValue);
    }

    private void setMomentOfVolumeSet() {
        this.mLastVolumeChangeMoment = System.currentTimeMillis();
    }

    private boolean shouldUpdateLayout() {
        return System.currentTimeMillis() - this.mLastVolumeChangeMoment > ((long) CHECK_TIME_LIMIT);
    }
}
