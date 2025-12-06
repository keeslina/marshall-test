package com.apps_lib.multiroom.widgets;

import android.content.Context;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.widget.Switch;
import com.apps_lib.multiroom.R;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public abstract class AnimationFreeSwitchBase extends Switch {
    protected String mLeftString;
    protected Paint mNotSelectedTextPaint;
    protected String mRightString;
    protected Paint mSelectedTextPaint;
    private Method methodCancelPositionAnimator = null;
    private Method methodSetThumbPosition = null;

    /* access modifiers changed from: protected */
    public abstract Paint createNotSelectedTextPaint();

    /* access modifiers changed from: protected */
    public abstract Paint createSelectedTextPaint();

    /* access modifiers changed from: protected */
    public abstract float getFixedSize();

    public AnimationFreeSwitchBase(Context context) {
        super(context);
        initHack();
        this.mSelectedTextPaint = createSelectedTextPaint();
        this.mNotSelectedTextPaint = createNotSelectedTextPaint();
        this.mLeftString = context.getResources().getString(R.string.solo_caps);
        this.mRightString = context.getResources().getString(R.string.multi_caps);
    }

    public AnimationFreeSwitchBase(Context context, AttributeSet attrs) {
        super(context, attrs);
        initHack();
        this.mSelectedTextPaint = createSelectedTextPaint();
        this.mNotSelectedTextPaint = createNotSelectedTextPaint();
        this.mLeftString = context.getResources().getString(R.string.solo_caps);
        this.mRightString = context.getResources().getString(R.string.multi_caps);
    }

    public AnimationFreeSwitchBase(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initHack();
        this.mSelectedTextPaint = createSelectedTextPaint();
        this.mNotSelectedTextPaint = createNotSelectedTextPaint();
        this.mLeftString = context.getResources().getString(R.string.solo_caps);
        this.mRightString = context.getResources().getString(R.string.multi_caps);
    }

    private void initHack() {
        try {
            this.methodCancelPositionAnimator = Switch.class.getDeclaredMethod("cancelPositionAnimator", new Class[0]);
            this.methodSetThumbPosition = Switch.class.getDeclaredMethod("setThumbPosition", new Class[]{Float.TYPE});
            this.methodCancelPositionAnimator.setAccessible(true);
            this.methodSetThumbPosition.setAccessible(true);
        } catch (NoSuchMethodException e) {
            ThrowableExtension.printStackTrace(e);
        }
    }

    public void setChecked(boolean checked, boolean animate) {
        super.setChecked(checked);
        if (!animate) {
            boolean checked2 = isChecked();
            try {
                if (this.methodCancelPositionAnimator != null && this.methodSetThumbPosition != null) {
                    this.methodCancelPositionAnimator.invoke(this, (Object[]) null);
                    Method method = this.methodSetThumbPosition;
                    Object[] objArr = new Object[1];
                    objArr[0] = Integer.valueOf(checked2 ? 1 : 0);
                    method.invoke(this, objArr);
                }
            } catch (IllegalAccessException e) {
                ThrowableExtension.printStackTrace(e);
            } catch (InvocationTargetException e2) {
                ThrowableExtension.printStackTrace(e2);
            }
        }
    }
}
