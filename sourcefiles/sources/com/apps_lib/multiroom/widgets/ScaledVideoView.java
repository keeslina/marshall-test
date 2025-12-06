package com.apps_lib.multiroom.widgets;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.VideoView;

public class ScaledVideoView extends VideoView {
    public ScaledVideoView(Context context) {
        super(context);
    }

    public ScaledVideoView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public ScaledVideoView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    /* access modifiers changed from: protected */
    public void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(getDefaultSize(0, widthMeasureSpec), getDefaultSize(0, heightMeasureSpec));
    }
}
