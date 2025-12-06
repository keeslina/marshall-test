package com.zoundindustries.marshall.nowPlaying;

import android.databinding.ObservableField;
import android.graphics.drawable.BitmapDrawable;
import android.view.animation.Animation;
import android.widget.ImageView;
import com.apps_lib.multiroom.util.ui.AnimationEndListener;
import com.apps_lib.multiroom.util.ui.AnimationEndListener$$CC;

final /* synthetic */ class NowPlayingViewModel$$Lambda$0 implements AnimationEndListener {
    private final ObservableField arg$1;
    private final BitmapDrawable arg$2;
    private final ImageView arg$3;
    private final Animation arg$4;

    NowPlayingViewModel$$Lambda$0(ObservableField observableField, BitmapDrawable bitmapDrawable, ImageView imageView, Animation animation) {
        this.arg$1 = observableField;
        this.arg$2 = bitmapDrawable;
        this.arg$3 = imageView;
        this.arg$4 = animation;
    }

    public void onAnimationEnd(Animation animation) {
        NowPlayingViewModel.lambda$setImageAnimated$0$NowPlayingViewModel(this.arg$1, this.arg$2, this.arg$3, this.arg$4, animation);
    }

    public void onAnimationRepeat(Animation animation) {
        AnimationEndListener$$CC.onAnimationRepeat(this, animation);
    }

    public void onAnimationStart(Animation animation) {
        AnimationEndListener$$CC.onAnimationStart(this, animation);
    }
}
