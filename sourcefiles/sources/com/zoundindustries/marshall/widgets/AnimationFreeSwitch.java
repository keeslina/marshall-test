package com.zoundindustries.marshall.widgets;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.Build;
import android.util.AttributeSet;
import com.apps_lib.multiroom.widgets.AnimationFreeSwitchBase;
import com.zoundindustries.marshall.R;

public class AnimationFreeSwitch extends AnimationFreeSwitchBase {
    public AnimationFreeSwitch(Context context) {
        super(context);
        this.mLeftString = context.getResources().getString(R.string.single).toUpperCase();
        this.mRightString = context.getResources().getString(R.string.multi).toUpperCase();
    }

    public AnimationFreeSwitch(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mLeftString = context.getResources().getString(R.string.single).toUpperCase();
        this.mRightString = context.getResources().getString(R.string.multi).toUpperCase();
    }

    public AnimationFreeSwitch(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.mLeftString = context.getResources().getString(R.string.single).toUpperCase();
        this.mRightString = context.getResources().getString(R.string.multi).toUpperCase();
    }

    /* access modifiers changed from: protected */
    public Paint createSelectedTextPaint() {
        Paint textPaint = new Paint();
        textPaint.setColor(getContext().getResources().getColor(R.color.m_home_switch_color));
        textPaint.setTextSize(getFixedSize());
        textPaint.setAntiAlias(true);
        textPaint.setStyle(Paint.Style.FILL);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, 1));
        return textPaint;
    }

    /* access modifiers changed from: protected */
    public Paint createNotSelectedTextPaint() {
        Paint textPaint = new Paint();
        textPaint.setColor(getContext().getResources().getColor(R.color.colorAccent));
        textPaint.setTextSize(getFixedSize());
        textPaint.setAntiAlias(true);
        textPaint.setStyle(Paint.Style.FILL);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, 1));
        return textPaint;
    }

    /* access modifiers changed from: protected */
    public float getFixedSize() {
        float textSizeInDP = 12.0f;
        float density = getContext().getResources().getDisplayMetrics().density;
        if (Build.VERSION.SDK_INT < 21 && density < 1.75f) {
            textSizeInDP = 9.0f;
        }
        return (textSizeInDP * density) + 0.5f;
    }

    public void draw(Canvas canvas) {
        super.draw(canvas);
        Rect textBounds = new Rect();
        this.mNotSelectedTextPaint.getTextBounds(this.mRightString, 0, this.mRightString.length(), textBounds);
        int heightBaseline = (canvas.getClipBounds().height() / 2) + (textBounds.height() / 2);
        int widthQuarter = canvas.getClipBounds().width() / 4;
        canvas.drawText(this.mLeftString, 0, this.mLeftString.length(), (float) (widthQuarter + 4), (float) heightBaseline, !isChecked() ? this.mNotSelectedTextPaint : this.mSelectedTextPaint);
        canvas.drawText(this.mRightString, 0, this.mRightString.length(), (float) ((widthQuarter * 3) - 4), (float) heightBaseline, isChecked() ? this.mNotSelectedTextPaint : this.mSelectedTextPaint);
    }
}
