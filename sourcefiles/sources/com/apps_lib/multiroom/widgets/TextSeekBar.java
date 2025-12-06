package com.apps_lib.multiroom.widgets;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Build;
import android.util.AttributeSet;
import com.apps_lib.multiroom.R;

public class TextSeekBar extends NoJumpSeekBar {
    private String mText = null;
    private final Paint mTextPaint = createTextPaint();

    public TextSeekBar(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    public TextSeekBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    public TextSeekBar(Context context) {
        super(context);
    }

    private void init(Context context, AttributeSet attributeSet) {
        TypedArray array = context.obtainStyledAttributes(attributeSet, R.styleable.TextSeekBar, 0, 0);
        this.mText = array.getString(R.styleable.TextSeekBar_textContent);
        getDeltaProgressOnTap(context, attributeSet);
        array.recycle();
    }

    private void getDeltaProgressOnTap(Context context, AttributeSet attributeSet) {
        DELTA_PROGRESS_ON_TAP = context.obtainStyledAttributes(attributeSet, R.styleable.CircleViewPagerIndicator).getInt(R.styleable.CircleViewPagerIndicator_delta_progress_on_tap, 4);
    }

    private Paint createTextPaint() {
        Paint textPaint = new Paint();
        textPaint.setColor(getContext().getResources().getColor(R.color.switch_text_color));
        textPaint.setTextSize(getFixedSize());
        textPaint.setAntiAlias(true);
        textPaint.setStyle(Paint.Style.FILL);
        textPaint.setTextAlign(Paint.Align.CENTER);
        return textPaint;
    }

    private float getFixedSize() {
        float textSizeInDP = 12.0f;
        float density = getContext().getResources().getDisplayMetrics().density;
        if (Build.VERSION.SDK_INT < 21 && density < 1.75f) {
            textSizeInDP = 9.0f;
        }
        return (textSizeInDP * density) + 0.5f;
    }

    /* access modifiers changed from: protected */
    public synchronized void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (this.mText != null) {
            Rect textBounds = new Rect();
            this.mTextPaint.getTextBounds(this.mText, 0, this.mText.length(), textBounds);
            int heightBaseline = (canvas.getClipBounds().height() / 2) + (textBounds.height() / 2);
            Rect rect = getSeekbarThumb().getBounds();
            Canvas canvas2 = canvas;
            canvas2.drawText(this.mText, 0, this.mText.length(), (float) (((rect.left + rect.right) / 2) - (textBounds.width() / 7)), (float) heightBaseline, this.mTextPaint);
        }
    }
}
