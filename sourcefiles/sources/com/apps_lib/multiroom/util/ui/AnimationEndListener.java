package com.apps_lib.multiroom.util.ui;

import android.view.animation.Animation;

public interface AnimationEndListener extends Animation.AnimationListener {
    void onAnimationRepeat(Animation animation);

    void onAnimationStart(Animation animation);
}
