package com.frontier_silicon.components.widgets;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.SeekBar;

public class NoJumpSeekBar extends SeekBar {
    private static final int DELTA_PROGRESS_ON_TAP = 4;
    private SeekBar.OnSeekBarChangeListener mOnSeekBarChangeListener;
    private Drawable mThumb;

    public NoJumpSeekBar(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public NoJumpSeekBar(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public NoJumpSeekBar(Context context) {
        super(context);
    }

    public void setThumb(Drawable thumb) {
        super.setThumb(thumb);
        this.mThumb = thumb;
    }

    public void setOnSeekBarChangeListener(SeekBar.OnSeekBarChangeListener l) {
        this.mOnSeekBarChangeListener = l;
        super.setOnSeekBarChangeListener(l);
    }

    public boolean onTouchEvent(MotionEvent event) {
        int progressDiff;
        if (event.getAction() == 0) {
            int paddingWidth = this.mThumb.getBounds().width();
            int paddingHeight = this.mThumb.getBounds().height();
            if (event.getX() < ((float) (this.mThumb.getBounds().left - paddingWidth)) || event.getX() > ((float) (this.mThumb.getBounds().right + paddingWidth)) || event.getY() > ((float) (this.mThumb.getBounds().bottom + paddingHeight)) || event.getY() < ((float) (this.mThumb.getBounds().top - paddingHeight))) {
                if (event.getX() < ((float) (this.mThumb.getBounds().left - paddingWidth))) {
                    progressDiff = -4;
                } else {
                    progressDiff = 4;
                }
                setProgress(getProgress() + progressDiff);
                if (this.mOnSeekBarChangeListener != null) {
                    this.mOnSeekBarChangeListener.onProgressChanged(this, getProgress(), true);
                }
                return false;
            }
        }
        return super.onTouchEvent(event);
    }
}
