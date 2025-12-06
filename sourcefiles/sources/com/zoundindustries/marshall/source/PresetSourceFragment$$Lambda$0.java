package com.zoundindustries.marshall.source;

import android.view.animation.Animation;
import com.apps_lib.multiroom.util.ui.AnimationEndListener;
import com.apps_lib.multiroom.util.ui.AnimationEndListener$$CC;

final /* synthetic */ class PresetSourceFragment$$Lambda$0 implements AnimationEndListener {
    private final PresetSourceFragment arg$1;
    private final AnimationEndListener arg$2;

    PresetSourceFragment$$Lambda$0(PresetSourceFragment presetSourceFragment, AnimationEndListener animationEndListener) {
        this.arg$1 = presetSourceFragment;
        this.arg$2 = animationEndListener;
    }

    public void onAnimationEnd(Animation animation) {
        this.arg$1.lambda$animatePresets$0$PresetSourceFragment(this.arg$2, animation);
    }

    public void onAnimationRepeat(Animation animation) {
        AnimationEndListener$$CC.onAnimationRepeat(this, animation);
    }

    public void onAnimationStart(Animation animation) {
        AnimationEndListener$$CC.onAnimationStart(this, animation);
    }
}
