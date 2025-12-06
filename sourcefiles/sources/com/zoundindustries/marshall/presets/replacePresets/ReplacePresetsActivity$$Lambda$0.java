package com.zoundindustries.marshall.presets.replacePresets;

import android.view.View;
import android.view.animation.Animation;
import com.apps_lib.multiroom.util.ui.AnimationEndListener;
import com.apps_lib.multiroom.util.ui.AnimationEndListener$$CC;

final /* synthetic */ class ReplacePresetsActivity$$Lambda$0 implements AnimationEndListener {
    private final ReplacePresetsActivity arg$1;
    private final View arg$2;
    private final View arg$3;

    ReplacePresetsActivity$$Lambda$0(ReplacePresetsActivity replacePresetsActivity, View view, View view2) {
        this.arg$1 = replacePresetsActivity;
        this.arg$2 = view;
        this.arg$3 = view2;
    }

    public void onAnimationEnd(Animation animation) {
        this.arg$1.lambda$animateModifiedPreset$0$ReplacePresetsActivity(this.arg$2, this.arg$3, animation);
    }

    public void onAnimationRepeat(Animation animation) {
        AnimationEndListener$$CC.onAnimationRepeat(this, animation);
    }

    public void onAnimationStart(Animation animation) {
        AnimationEndListener$$CC.onAnimationStart(this, animation);
    }
}
