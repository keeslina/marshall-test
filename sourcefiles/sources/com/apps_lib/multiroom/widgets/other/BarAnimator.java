package com.apps_lib.multiroom.widgets.other;

import android.view.View;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import java.util.Random;

public final class BarAnimator {
    private int mDuration;
    private boolean mEnableRandom;
    private Random mRandom = new Random(999);
    private View mView;

    public BarAnimator(View view, int duration, boolean enableRandom) {
        this.mView = view;
        this.mDuration = duration;
        this.mEnableRandom = enableRandom;
    }

    public void animate() {
        this.mView.startAnimation(getAnimation());
    }

    private Animation getAnimation() {
        ScaleAnimation animation = new ScaleAnimation(1.0f, 1.0f, this.mView.getScaleY(), 0.0f, 1, 0.5f, 1, 1.0f);
        animation.setInterpolator(new CustomBounceInterpolator());
        animation.setDuration((long) ((this.mEnableRandom ? this.mRandom.nextInt(50) : 0) + this.mDuration));
        animation.setFillAfter(true);
        animation.setRepeatMode(2);
        animation.setRepeatCount(-1);
        return animation;
    }
}
