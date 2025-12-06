package com.zoundindustries.marshall.source;

import android.view.animation.Animation;
import com.apps_lib.multiroom.util.ui.AnimationEndListener;
import com.apps_lib.multiroom.util.ui.AnimationEndListener$$CC;

final /* synthetic */ class PresetSourceFragment$$Lambda$4 implements AnimationEndListener {
    private final PresetSourceFragment arg$1;

    PresetSourceFragment$$Lambda$4(PresetSourceFragment presetSourceFragment) {
        this.arg$1 = presetSourceFragment;
    }

    public void onAnimationEnd(Animation animation) {
        this.arg$1.lambda$null$1$PresetSourceFragment(animation);
    }

    public void onAnimationRepeat(Animation animation) {
        AnimationEndListener$$CC.onAnimationRepeat(this, animation);
    }

    public void onAnimationStart(Animation animation) {
        AnimationEndListener$$CC.onAnimationStart(this, animation);
    }
}
