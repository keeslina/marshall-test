package com.apps_lib.multiroom.widgets;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.VelocityTracker;
import android.widget.SeekBar;
import com.apps_lib.multiroom.R;

public class NoJumpSeekBar extends SeekBar {
    private static final int DELTA_PROGRESS_ON_FAKE_TAP = 2;
    protected static int DELTA_PROGRESS_ON_TAP = 4;
    private boolean extra_space_on_thumb;
    private IMotionEvent mMotionListener;
    private SeekBar.OnSeekBarChangeListener mOnSeekBarChangeListener;
    private IOnValueChangeListener mOnValueChangeListener;
    private Drawable mThumb;
    private VelocityTracker mVelocityTracker = null;

    public interface IMotionEvent {
        void onFinishMoving(SeekBar seekBar);

        void onMoving(SeekBar seekBar);
    }

    public interface IOnValueChangeListener {
        void onValueChanged(int i);
    }

    public void setOnValueChangeListener(IOnValueChangeListener onValueChangeListener) {
        this.mOnValueChangeListener = onValueChangeListener;
    }

    public NoJumpSeekBar(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        checkIfThumbIsEnabled(context, attrs);
        getDeltaProgressOnTap(context, attrs);
    }

    public NoJumpSeekBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        checkIfThumbIsEnabled(context, attrs);
        getDeltaProgressOnTap(context, attrs);
    }

    private void getDeltaProgressOnTap(Context context, AttributeSet attributeSet) {
        DELTA_PROGRESS_ON_TAP = context.obtainStyledAttributes(attributeSet, R.styleable.CircleViewPagerIndicator).getInt(R.styleable.CircleViewPagerIndicator_delta_progress_on_tap, 4);
    }

    public void checkIfThumbIsEnabled(Context context, AttributeSet attrs) {
        this.extra_space_on_thumb = context.obtainStyledAttributes(attrs, R.styleable.CircleViewPagerIndicator).getBoolean(R.styleable.CircleViewPagerIndicator_extra_space_on_thumb, false);
    }

    public NoJumpSeekBar(Context context) {
        super(context);
    }

    public void setThumb(Drawable thumb) {
        super.setThumb(thumb);
        this.mThumb = thumb;
    }

    public Drawable getSeekbarThumb() {
        return this.mThumb;
    }

    public void setOnSeekBarChangeListener(SeekBar.OnSeekBarChangeListener l) {
        this.mOnSeekBarChangeListener = l;
        super.setOnSeekBarChangeListener(l);
    }

    public void setMotionListener(IMotionEvent listenr) {
        this.mMotionListener = listenr;
    }

    /* JADX WARNING: Code restructure failed: missing block: B:15:0x006c, code lost:
        if (r13.getY() >= ((float) (r12.mThumb.getBounds().top - r4))) goto L_0x00b1;
     */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public boolean onTouchEvent(android.view.MotionEvent r13) {
        /*
            r12 = this;
            r8 = 0
            int r9 = r13.getAction()
            if (r9 != 0) goto L_0x00b1
            android.graphics.drawable.Drawable r9 = r12.mThumb
            android.graphics.Rect r9 = r9.getBounds()
            int r5 = r9.width()
            android.graphics.drawable.Drawable r9 = r12.mThumb
            android.graphics.Rect r9 = r9.getBounds()
            int r4 = r9.height()
            float r10 = r13.getX()
            android.graphics.drawable.Drawable r9 = r12.mThumb
            android.graphics.Rect r9 = r9.getBounds()
            int r11 = r9.left
            boolean r9 = r12.extra_space_on_thumb
            if (r9 == 0) goto L_0x00a8
            r9 = r5
        L_0x002c:
            int r9 = r11 - r9
            float r9 = (float) r9
            int r9 = (r10 > r9 ? 1 : (r10 == r9 ? 0 : -1))
            if (r9 < 0) goto L_0x006e
            float r10 = r13.getX()
            android.graphics.drawable.Drawable r9 = r12.mThumb
            android.graphics.Rect r9 = r9.getBounds()
            int r11 = r9.right
            boolean r9 = r12.extra_space_on_thumb
            if (r9 == 0) goto L_0x00aa
            r9 = r5
        L_0x0044:
            int r9 = r9 + r11
            float r9 = (float) r9
            int r9 = (r10 > r9 ? 1 : (r10 == r9 ? 0 : -1))
            if (r9 > 0) goto L_0x006e
            float r9 = r13.getY()
            android.graphics.drawable.Drawable r10 = r12.mThumb
            android.graphics.Rect r10 = r10.getBounds()
            int r10 = r10.bottom
            int r10 = r10 + r4
            float r10 = (float) r10
            int r9 = (r9 > r10 ? 1 : (r9 == r10 ? 0 : -1))
            if (r9 > 0) goto L_0x006e
            float r9 = r13.getY()
            android.graphics.drawable.Drawable r10 = r12.mThumb
            android.graphics.Rect r10 = r10.getBounds()
            int r10 = r10.top
            int r10 = r10 - r4
            float r10 = (float) r10
            int r9 = (r9 > r10 ? 1 : (r9 == r10 ? 0 : -1))
            if (r9 >= 0) goto L_0x00b1
        L_0x006e:
            float r9 = r13.getX()
            android.graphics.drawable.Drawable r10 = r12.mThumb
            android.graphics.Rect r10 = r10.getBounds()
            int r10 = r10.left
            boolean r11 = r12.extra_space_on_thumb
            if (r11 == 0) goto L_0x00ac
        L_0x007e:
            int r10 = r10 - r5
            float r10 = (float) r10
            int r9 = (r9 > r10 ? 1 : (r9 == r10 ? 0 : -1))
            if (r9 >= 0) goto L_0x00ae
            int r9 = DELTA_PROGRESS_ON_TAP
            int r7 = -r9
        L_0x0087:
            int r9 = r12.getProgress()
            int r9 = r9 + r7
            r12.setProgress(r9)
            android.widget.SeekBar$OnSeekBarChangeListener r9 = r12.mOnSeekBarChangeListener
            if (r9 == 0) goto L_0x00a7
            r2 = 1
            android.widget.SeekBar$OnSeekBarChangeListener r9 = r12.mOnSeekBarChangeListener
            r9.onStartTrackingTouch(r12)
            android.widget.SeekBar$OnSeekBarChangeListener r9 = r12.mOnSeekBarChangeListener
            int r10 = r12.getProgress()
            r9.onProgressChanged(r12, r10, r2)
            android.widget.SeekBar$OnSeekBarChangeListener r9 = r12.mOnSeekBarChangeListener
            r9.onStopTrackingTouch(r12)
        L_0x00a7:
            return r8
        L_0x00a8:
            r9 = r8
            goto L_0x002c
        L_0x00aa:
            r9 = r8
            goto L_0x0044
        L_0x00ac:
            r5 = r8
            goto L_0x007e
        L_0x00ae:
            int r7 = DELTA_PROGRESS_ON_TAP
            goto L_0x0087
        L_0x00b1:
            int r8 = r13.getAction()
            r9 = 2
            if (r8 != r9) goto L_0x00f7
            int r8 = r13.getAction()
            r9 = 4
            if (r8 == r9) goto L_0x00f7
            com.apps_lib.multiroom.widgets.NoJumpSeekBar$IMotionEvent r8 = r12.mMotionListener
            if (r8 == 0) goto L_0x00f7
            android.view.VelocityTracker r8 = r12.mVelocityTracker
            if (r8 != 0) goto L_0x010c
            android.view.VelocityTracker r8 = android.view.VelocityTracker.obtain()
            r12.mVelocityTracker = r8
        L_0x00cd:
            int r3 = r13.getActionIndex()
            int r6 = r13.getPointerId(r3)
            android.view.VelocityTracker r8 = r12.mVelocityTracker
            r8.addMovement(r13)
            android.view.VelocityTracker r8 = r12.mVelocityTracker
            r9 = 10
            r8.computeCurrentVelocity(r9)
            android.view.VelocityTracker r8 = r12.mVelocityTracker
            float r8 = android.support.v4.view.VelocityTrackerCompat.getXVelocity(r8, r6)
            double r0 = (double) r8
            double r8 = java.lang.Math.abs(r0)
            r10 = 4607182418800017408(0x3ff0000000000000, double:1.0)
            int r8 = (r8 > r10 ? 1 : (r8 == r10 ? 0 : -1))
            if (r8 <= 0) goto L_0x00f7
            com.apps_lib.multiroom.widgets.NoJumpSeekBar$IMotionEvent r8 = r12.mMotionListener
            r8.onMoving(r12)
        L_0x00f7:
            int r8 = r13.getAction()
            r9 = 1
            if (r8 != r9) goto L_0x0107
            com.apps_lib.multiroom.widgets.NoJumpSeekBar$IMotionEvent r8 = r12.mMotionListener
            if (r8 == 0) goto L_0x0107
            com.apps_lib.multiroom.widgets.NoJumpSeekBar$IMotionEvent r8 = r12.mMotionListener
            r8.onFinishMoving(r12)
        L_0x0107:
            boolean r8 = super.onTouchEvent(r13)
            goto L_0x00a7
        L_0x010c:
            android.view.VelocityTracker r8 = r12.mVelocityTracker
            r8.clear()
            goto L_0x00cd
        */
        throw new UnsupportedOperationException("Method not decompiled: com.apps_lib.multiroom.widgets.NoJumpSeekBar.onTouchEvent(android.view.MotionEvent):boolean");
    }

    public void increase(boolean increase) {
        if (increase) {
            setProgress(getProgress() + 2);
        } else {
            setProgress(getProgress() - 2);
        }
        if (this.mOnSeekBarChangeListener != null) {
            this.mOnSeekBarChangeListener.onStartTrackingTouch(this);
            this.mOnSeekBarChangeListener.onProgressChanged(this, getProgress(), true);
            this.mOnSeekBarChangeListener.onStopTrackingTouch(this);
        }
        if (this.mOnValueChangeListener != null) {
            this.mOnValueChangeListener.onValueChanged(getProgress());
        }
    }
}
