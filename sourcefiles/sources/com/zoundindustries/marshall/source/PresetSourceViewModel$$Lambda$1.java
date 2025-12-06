package com.zoundindustries.marshall.source;

import android.view.animation.Animation;
import com.apps_lib.multiroom.util.ui.AnimationEndListener;
import com.apps_lib.multiroom.util.ui.AnimationEndListener$$CC;

final /* synthetic */ class PresetSourceViewModel$$Lambda$1 implements AnimationEndListener {
    private final PresetSourceViewModel arg$1;

    PresetSourceViewModel$$Lambda$1(PresetSourceViewModel presetSourceViewModel) {
        this.arg$1 = presetSourceViewModel;
    }

    public void onAnimationEnd(Animation animation) {
        this.arg$1.lambda$null$0$PresetSourceViewModel(animation);
    }

    public void onAnimationRepeat(Animation animation) {
        AnimationEndListener$$CC.onAnimationRepeat(this, animation);
    }

    public void onAnimationStart(Animation animation) {
        AnimationEndListener$$CC.onAnimationStart(this, animation);
    }
}
