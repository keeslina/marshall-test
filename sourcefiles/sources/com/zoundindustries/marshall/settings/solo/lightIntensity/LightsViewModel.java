package com.zoundindustries.marshall.settings.solo.lightIntensity;

import android.app.Activity;
import android.databinding.BaseObservable;
import android.databinding.Observable;
import android.databinding.ObservableField;
import android.databinding.ObservableInt;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.widget.SeekBar;
import com.apps_lib.multiroom.widgets.NoJumpSeekBar;
import com.frontier_silicon.NetRemoteLib.NetRemote;

public class LightsViewModel extends BaseObservable implements SeekBar.OnSeekBarChangeListener, NoJumpSeekBar.IMotionEvent {
    private boolean isDragging = false;
    /* access modifiers changed from: private */
    public boolean isSeeking = false;
    public ObservableField<Drawable> ledIntensityImage = new ObservableField<>();
    private LightIntensityManager lightIntensityManager;
    /* access modifiers changed from: private */
    public LightIntensityModel lightIntensityModel = LightIntensityManager.getInstance().getLightIntensityModel();
    /* access modifiers changed from: private */
    public Activity mActivity;
    public Observable.OnPropertyChangedCallback mPropertyChangedCallback;
    public ObservableInt maxSteps = new ObservableInt(0);
    public ObservableInt seekValue = new ObservableInt(0);
    private int virtualMaxSteps = 1300;

    public void init(Activity activity) {
        this.mActivity = activity;
        this.lightIntensityManager = LightIntensityManager.getInstance();
        updateLightIntensitySteps();
        addListeners();
        updateSeekbarAndledIntensity();
    }

    private void addListeners() {
        this.mPropertyChangedCallback = new Observable.OnPropertyChangedCallback() {
            public void onPropertyChanged(Observable observable, int i) {
                if (observable == LightsViewModel.this.lightIntensityModel.lightIntensity && !LightsViewModel.this.isSeeking) {
                    LightsViewModel.this.updateSeekbarAndledIntensity();
                }
            }
        };
        this.lightIntensityModel.lightIntensity.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
    }

    private void updateLightIntensitySteps() {
        this.maxSteps.set(this.lightIntensityManager.getStepsNumber());
    }

    /* access modifiers changed from: private */
    public void updateSeekbarAndledIntensity() {
        decideLedAdjusterImage(this.lightIntensityManager.transformValueToSteps(this.lightIntensityModel.lightIntensity.get()));
        this.seekValue.set(this.lightIntensityManager.transformValueToSteps(this.lightIntensityModel.lightIntensity.get()));
    }

    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        int i;
        if (this.isSeeking) {
            LightIntensityManager lightIntensityManager2 = this.lightIntensityManager;
            if (this.isDragging) {
                i = progress / 100;
            } else {
                i = progress;
            }
            lightIntensityManager2.transformStepsToValueAndSetLedIntensity(i);
            if (this.isDragging) {
                progress /= 100;
            }
            setLedAdjusterValue(progress);
        }
    }

    public void onStartTrackingTouch(SeekBar seekBar) {
        this.isSeeking = true;
    }

    public void onStopTrackingTouch(SeekBar seekBar) {
        this.isSeeking = false;
    }

    private void setLedAdjusterValue(int progress) {
        if (this.seekValue.get() != progress) {
            decideLedAdjusterImage(progress);
        }
    }

    private void decideLedAdjusterImage(int stepNumber) {
        if (this.mActivity != null) {
            if (stepNumber <= 9) {
                setImage(this.mActivity.getResources().getIdentifier("led_intensity_0" + stepNumber, "drawable", this.mActivity.getPackageName()));
            } else if (stepNumber > 9 && stepNumber <= this.lightIntensityManager.getStepsNumber()) {
                setImage(this.mActivity.getResources().getIdentifier("led_intensity_" + stepNumber, "drawable", this.mActivity.getPackageName()));
            }
        }
    }

    private void setImage(final int imgResource) {
        NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
            public void run() {
                if (LightsViewModel.this.mActivity != null) {
                    LightsViewModel.this.ledIntensityImage.set(new BitmapDrawable(LightsViewModel.this.mActivity.getResources(), BitmapFactory.decodeResource(LightsViewModel.this.mActivity.getResources(), imgResource)));
                }
            }
        });
    }

    private void removeListeners() {
        this.lightIntensityModel.lightIntensity.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
    }

    public void dispose() {
        removeListeners();
        this.lightIntensityManager = null;
        this.mActivity = null;
    }

    public void onMoving(SeekBar seekBar) {
        this.isDragging = true;
        this.isSeeking = false;
        seekBar.setMax(this.virtualMaxSteps);
        this.isSeeking = true;
    }

    public void onFinishMoving(SeekBar seekBar) {
        this.isDragging = false;
        this.isSeeking = false;
        seekBar.setMax(this.lightIntensityManager.getStepsNumber());
        this.isSeeking = true;
    }
}
