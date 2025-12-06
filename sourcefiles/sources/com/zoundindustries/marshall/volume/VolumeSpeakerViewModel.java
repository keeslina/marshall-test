package com.zoundindustries.marshall.volume;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.res.Resources;
import android.databinding.BaseObservable;
import android.databinding.Bindable;
import android.databinding.Observable;
import android.databinding.ObservableBoolean;
import android.databinding.ObservableField;
import android.databinding.ObservableFloat;
import android.databinding.ObservableInt;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.os.Build;
import android.support.v4.app.NotificationCompat;
import android.support.v4.content.ContextCompat;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.Transformation;
import android.widget.SeekBar;
import com.apps_lib.multiroom.myHome.speakers.SpeakerModel;
import com.apps_lib.multiroom.settings.solo.equalizer.EqualizerManager;
import com.apps_lib.multiroom.settings.solo.equalizer.EqualizerNodesUtil;
import com.apps_lib.multiroom.settings.solo.speaker.IRetrieveTaskListener;
import com.apps_lib.multiroom.speakerImages.ESpeakerImageSizeType;
import com.apps_lib.multiroom.speakerImages.ISpeakerImageIdListener;
import com.apps_lib.multiroom.speakerImages.SpeakerManager;
import com.apps_lib.multiroom.volume.VolumeModel;
import com.apps_lib.multiroom.volume.VolumesManager;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysMode;
import com.frontier_silicon.NetRemoteLib.Radio.INodeNotificationCallback;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ListItemVolumeScreenSpeakerBinding;

public class VolumeSpeakerViewModel extends BaseObservable implements SeekBar.OnSeekBarChangeListener, INodeNotificationCallback {
    private static int CHECK_TIME_LIMIT = 1000;
    private static int MAX_VIRTUAL_STEP_VALUE = 100;
    @SuppressLint({"StaticFieldLeak"})
    private static VolumeSpeakerViewModel theExpandedOne = null;
    public ObservableInt eqBassLayoutProgress = new ObservableInt(0);
    public ObservableInt eqMaxLayoutStep = new ObservableInt(MAX_VIRTUAL_STEP_VALUE);
    private int eqMaxValue = 0;
    public ObservableInt eqTrebleLayoutProgress = new ObservableInt(0);
    public ObservableBoolean isEqualiserShowing = new ObservableBoolean(false);
    /* access modifiers changed from: private */
    public boolean isSeeking = false;
    /* access modifiers changed from: private */
    public Activity mActivity;
    /* access modifiers changed from: private */
    public ListItemVolumeScreenSpeakerBinding mBinding;
    private long mLastEqValueChangeMoment;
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
    public ObservableFloat volumeSeekbarOpacity = new ObservableFloat(0.9f);

    VolumeSpeakerViewModel(Activity activity, SpeakerModel speakerModel, ListItemVolumeScreenSpeakerBinding binding) {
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
        updateEqualizerValues();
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
        if (!this.isSeeking && shouldUpdateVolumeLayout()) {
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

    private void updateEqualizerValues() {
        EqualizerManager.getInstance().init(this.mSpeakerModel.deviceModel.mRadio, this.mActivity);
        EqualizerManager.getInstance().startEqualizerTask(new IRetrieveTaskListener() {
            public void onFinish() {
                VolumeSpeakerViewModel.this.setSeekbarValues();
            }
        });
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
        String soloMulti = this.mActivity.getResources().getString(this.mSpeakerModel.isInMultiMode ? R.string.multi : R.string.single);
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
        if (this.isSeeking) {
            int id = seekBar.getId();
            if (id == this.mBinding.volumeSeekBar.getId()) {
                setVolume(i);
            }
            if (id == this.mBinding.bassSeekBar.getId()) {
                setBass(virtualEqStepToReal(i));
            }
            if (id == this.mBinding.trebleSeekBar.getId()) {
                setTreble(virtualEqStepToReal(i));
            }
        }
    }

    public void onStartTrackingTouch(SeekBar seekBar) {
        this.isSeeking = true;
    }

    public void onStopTrackingTouch(SeekBar seekBar) {
        this.isSeeking = false;
    }

    public void onEqButtonClicked(View view) {
        boolean z = true;
        if (!this.isEqualiserShowing.get()) {
            EqualizerManager.getInstance().init(this.mSpeakerModel.deviceModel.mRadio, this.mActivity);
            ObservableBoolean observableBoolean = this.isEqualiserShowing;
            if (this.isEqualiserShowing.get()) {
                z = false;
            }
            observableBoolean.set(z);
            expand(this.mBinding.animatedLayout);
            EqualizerManager.getInstance().startEqValueChecking(new EqualizerManager.IEqualiserListener() {
                public void onBassUpdated(long bass) {
                    if (!VolumeSpeakerViewModel.this.isSeeking && VolumeSpeakerViewModel.this.shouldUpdateEqLayout()) {
                        final int newBassValue = VolumeSpeakerViewModel.this.realEqStepToVirtual((int) bass);
                        final ObjectAnimator animation = ObjectAnimator.ofInt(VolumeSpeakerViewModel.this.mBinding.bassSeekBar, NotificationCompat.CATEGORY_PROGRESS, new int[]{newBassValue});
                        animation.setDuration(250);
                        animation.setInterpolator(new AccelerateDecelerateInterpolator());
                        animation.addListener(new Animator.AnimatorListener() {
                            public void onAnimationStart(Animator animation) {
                            }

                            public void onAnimationEnd(Animator animation) {
                                VolumeSpeakerViewModel.this.eqBassLayoutProgress.set(newBassValue);
                            }

                            public void onAnimationCancel(Animator animation) {
                            }

                            public void onAnimationRepeat(Animator animation) {
                            }
                        });
                        if (VolumeSpeakerViewModel.this.mActivity != null) {
                            VolumeSpeakerViewModel.this.mActivity.runOnUiThread(new Runnable() {
                                public void run() {
                                    animation.start();
                                }
                            });
                        }
                    }
                }

                public void onTrebleUpdated(long treble) {
                    if (!VolumeSpeakerViewModel.this.isSeeking && VolumeSpeakerViewModel.this.shouldUpdateEqLayout()) {
                        final int newTrebleValue = VolumeSpeakerViewModel.this.realEqStepToVirtual((int) treble);
                        final ObjectAnimator animation = ObjectAnimator.ofInt(VolumeSpeakerViewModel.this.mBinding.trebleSeekBar, NotificationCompat.CATEGORY_PROGRESS, new int[]{newTrebleValue});
                        animation.setDuration(250);
                        animation.setInterpolator(new AccelerateDecelerateInterpolator());
                        animation.addListener(new Animator.AnimatorListener() {
                            public void onAnimationStart(Animator animation) {
                            }

                            public void onAnimationEnd(Animator animation) {
                                VolumeSpeakerViewModel.this.eqTrebleLayoutProgress.set(newTrebleValue);
                            }

                            public void onAnimationCancel(Animator animation) {
                            }

                            public void onAnimationRepeat(Animator animation) {
                            }
                        });
                        if (VolumeSpeakerViewModel.this.mActivity != null) {
                            VolumeSpeakerViewModel.this.mActivity.runOnUiThread(new Runnable() {
                                public void run() {
                                    animation.start();
                                }
                            });
                        }
                    }
                }
            });
            if (Build.VERSION.SDK_INT >= 16) {
                this.mBinding.buttonExpandEqualiser.setBackground(ContextCompat.getDrawable(this.mBinding.buttonExpandEqualiser.getContext(), R.drawable.btn_small_outlined));
            } else {
                this.mBinding.buttonExpandEqualiser.setBackgroundDrawable(ContextCompat.getDrawable(this.mBinding.buttonExpandEqualiser.getContext(), R.drawable.btn_small_outlined));
            }
            if (theExpandedOne != null) {
                theExpandedOne.onEqButtonClicked((View) null);
            }
            theExpandedOne = this;
            return;
        }
        ObservableBoolean observableBoolean2 = this.isEqualiserShowing;
        if (this.isEqualiserShowing.get()) {
            z = false;
        }
        observableBoolean2.set(z);
        collapse(this.mBinding.animatedLayout);
        if (Build.VERSION.SDK_INT >= 16) {
            this.mBinding.buttonExpandEqualiser.setBackground(ContextCompat.getDrawable(this.mBinding.buttonExpandEqualiser.getContext(), R.drawable.btn_small_filled));
        } else {
            this.mBinding.buttonExpandEqualiser.setBackgroundDrawable(ContextCompat.getDrawable(this.mBinding.buttonExpandEqualiser.getContext(), R.drawable.btn_small_filled));
        }
        EqualizerManager.getInstance().stopEqValueChecking();
        theExpandedOne = null;
    }

    private void expand(final View v) {
        v.measure(-1, -2);
        final int targetHeight = v.getMeasuredHeight();
        v.getLayoutParams().height = 1;
        v.setVisibility(0);
        Animation a = new Animation() {
            /* access modifiers changed from: protected */
            public void applyTransformation(float interpolatedTime, Transformation t) {
                v.getLayoutParams().height = interpolatedTime == 1.0f ? -2 : (int) (((float) targetHeight) * interpolatedTime);
                v.requestLayout();
            }

            public boolean willChangeBounds() {
                return true;
            }
        };
        a.setDuration((long) ((int) (((double) (((float) targetHeight) / v.getContext().getResources().getDisplayMetrics().density)) * 1.5d)));
        v.startAnimation(a);
    }

    private void collapse(final View v) {
        final int initialHeight = v.getMeasuredHeight();
        Animation a = new Animation() {
            /* access modifiers changed from: protected */
            public void applyTransformation(float interpolatedTime, Transformation t) {
                if (interpolatedTime == 1.0f) {
                    v.setVisibility(8);
                    return;
                }
                v.getLayoutParams().height = initialHeight - ((int) (((float) initialHeight) * interpolatedTime));
                v.requestLayout();
            }

            public boolean willChangeBounds() {
                return true;
            }
        };
        a.setDuration((long) ((int) (((double) (((float) initialHeight) / v.getContext().getResources().getDisplayMetrics().density)) * 1.5d)));
        v.startAnimation(a);
    }

    private void setVolume(int progress) {
        if (!isTheSameVirtualVolumeValue(this.volumeSeekLayoutValue.get(), progress) && this.isSeeking) {
            VolumesManager.getInstance().setVolumeValueToRadio(this.mSpeakerModel.deviceModel.mRadio, virtualVolumeStepToReal(progress));
            this.volumeSeekLayoutValue.set(progress);
            setMomentOfVolumeSet();
        }
    }

    private void setBass(int progress) {
        if (!isTheSameVirtualEqValue(this.eqBassLayoutProgress.get(), realEqStepToVirtual(progress))) {
            EqualizerNodesUtil.sendBassValue(this.mSpeakerModel.deviceModel.mRadio, (long) progress);
            setMomentOfEqValueSet();
        }
    }

    private void setTreble(int progress) {
        if (!isTheSameVirtualEqValue(this.eqTrebleLayoutProgress.get(), realEqStepToVirtual(progress))) {
            EqualizerNodesUtil.sendTrebleValue(this.mSpeakerModel.deviceModel.mRadio, (long) progress);
            setMomentOfEqValueSet();
        }
    }

    /* access modifiers changed from: private */
    public void setSeekbarValues() {
        this.eqMaxValue = (int) EqualizerManager.getInstance().max;
        if (this.eqMaxValue != 0) {
            this.eqBassLayoutProgress.set(MAX_VIRTUAL_STEP_VALUE - (MAX_VIRTUAL_STEP_VALUE % this.eqMaxValue));
            this.eqTrebleLayoutProgress.set(MAX_VIRTUAL_STEP_VALUE - (MAX_VIRTUAL_STEP_VALUE % this.eqMaxValue));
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
            this.volumeSeekbarOpacity.set(0.3f);
            this.mBinding.volumeSeekBar.setOnTouchListener(new View.OnTouchListener() {
                public boolean onTouch(View v, MotionEvent event) {
                    return true;
                }
            });
            return;
        }
        this.volumeSeekbarOpacity.set(0.9f);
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

    /* access modifiers changed from: private */
    public int realEqStepToVirtual(int realEqStep) {
        if (this.eqMaxValue != 0) {
            return (MAX_VIRTUAL_STEP_VALUE / this.eqMaxValue) * realEqStep;
        }
        return 0;
    }

    private int virtualEqStepToReal(int virtualEqStep) {
        if (this.eqMaxValue == 0) {
            return 0;
        }
        return virtualEqStep / (MAX_VIRTUAL_STEP_VALUE / this.eqMaxValue);
    }

    private boolean isTheSameVirtualEqValue(int actualValue, int newValue) {
        return this.eqMaxValue != 0 && virtualEqStepToReal(actualValue) == virtualEqStepToReal(newValue);
    }

    private boolean isTheSameVirtualVolumeValue(int actualValue, int newValue) {
        return this.volumeMaxValue != 0 && virtualVolumeStepToReal(actualValue) == virtualVolumeStepToReal(newValue);
    }

    private void setMomentOfVolumeSet() {
        this.mLastVolumeChangeMoment = System.currentTimeMillis();
    }

    private boolean shouldUpdateVolumeLayout() {
        return System.currentTimeMillis() - this.mLastVolumeChangeMoment > ((long) CHECK_TIME_LIMIT);
    }

    private void setMomentOfEqValueSet() {
        this.mLastEqValueChangeMoment = System.currentTimeMillis();
    }

    /* access modifiers changed from: private */
    public boolean shouldUpdateEqLayout() {
        return System.currentTimeMillis() - this.mLastEqValueChangeMoment > ((long) CHECK_TIME_LIMIT);
    }
}
