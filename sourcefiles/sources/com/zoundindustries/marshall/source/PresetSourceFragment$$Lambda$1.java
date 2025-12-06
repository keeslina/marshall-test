package com.zoundindustries.marshall.source;

import android.graphics.drawable.Drawable;
import android.view.animation.Animation;
import com.apps_lib.multiroom.util.ui.AnimationEndListener;
import com.apps_lib.multiroom.util.ui.AnimationEndListener$$CC;

final /* synthetic */ class PresetSourceFragment$$Lambda$1 implements AnimationEndListener {
    private final PresetSourceFragment arg$1;
    private final Drawable arg$2;
    private final Animation arg$3;

    PresetSourceFragment$$Lambda$1(PresetSourceFragment presetSourceFragment, Drawable drawable, Animation animation) {
        this.arg$1 = presetSourceFragment;
        this.arg$2 = drawable;
        this.arg$3 = animation;
    }

    public void onAnimationEnd(Animation animation) {
        this.arg$1.lambda$startLeftToRightRotation$2$PresetSourceFragment(this.arg$2, this.arg$3, animation);
    }

    public void onAnimationRepeat(Animation animation) {
        AnimationEndListener$$CC.onAnimationRepeat(this, animation);
    }

    public void onAnimationStart(Animation animation) {
        AnimationEndListener$$CC.onAnimationStart(this, animation);
    }
}
