package com.frontier_silicon.components.widgets;

import android.content.Context;
import android.graphics.Rect;
import android.support.v4.view.ViewPager;
import android.util.AttributeSet;
import android.util.Log;
import android.view.FocusFinder;
import android.view.MotionEvent;
import android.view.SoundEffectConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

public class BlockingViewPager extends ViewPager {
    private static final float MAX_X_VALUE_CHANGE = 0.0f;
    private static final String TAG = "BlockingViewPager";
    private boolean mMultiplePointerCnt = false;
    private float mPrevX = -1.0f;
    private float mStartDragX = -1.0f;
    private final Rect mTempRect = new Rect();
    private boolean swipeLeftToRight = false;

    public BlockingViewPager(Context context) {
        super(context);
    }

    public BlockingViewPager(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (isEnabled()) {
            return super.onInterceptTouchEvent(ev);
        }
        return false;
    }

    public boolean onTouchEvent(MotionEvent ev) {
        if (isEnabled()) {
            return super.onTouchEvent(ev);
        }
        return false;
    }

    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
    }

    public boolean arrowScroll(int direction) {
        View currentFocused = findFocus();
        if (currentFocused == this) {
            currentFocused = null;
        } else if (currentFocused != null) {
            boolean isChild = false;
            ViewParent parent = currentFocused.getParent();
            while (true) {
                if (!(parent instanceof ViewGroup)) {
                    break;
                } else if (parent == this) {
                    isChild = true;
                    break;
                } else {
                    parent = parent.getParent();
                }
            }
            if (!isChild) {
                StringBuilder sb = new StringBuilder();
                sb.append(currentFocused.getClass().getSimpleName());
                for (ViewParent parent2 = currentFocused.getParent(); parent2 instanceof ViewGroup; parent2 = parent2.getParent()) {
                    sb.append(" => ").append(parent2.getClass().getSimpleName());
                }
                Log.e(TAG, "arrowScroll tried to find focus based on non-child current focused view " + sb.toString());
                currentFocused = null;
            }
        }
        boolean handled = false;
        View nextFocused = FocusFinder.getInstance().findNextFocus(this, currentFocused, direction);
        if (nextFocused == null || nextFocused == currentFocused) {
            if (direction == 17 || direction == 1 || direction == 66 || direction != 2) {
            }
        } else if (direction == 17) {
            int nextLeft = getChildRectInPagerCoordinates(this.mTempRect, nextFocused).left;
            int currLeft = getChildRectInPagerCoordinates(this.mTempRect, currentFocused).left;
            if (currentFocused == null || nextLeft < currLeft) {
                handled = nextFocused.requestFocus();
            }
        } else if (direction == 66) {
            int nextLeft2 = getChildRectInPagerCoordinates(this.mTempRect, nextFocused).left;
            int currLeft2 = getChildRectInPagerCoordinates(this.mTempRect, currentFocused).left;
            if (currentFocused == null || nextLeft2 > currLeft2) {
                handled = nextFocused.requestFocus();
            }
        }
        if (handled) {
            playSoundEffect(SoundEffectConstants.getContantForFocusDirection(direction));
        }
        return handled;
    }

    private Rect getChildRectInPagerCoordinates(Rect outRect, View child) {
        if (outRect == null) {
            outRect = new Rect();
        }
        if (child == null) {
            outRect.set(0, 0, 0, 0);
        } else {
            outRect.left = child.getLeft();
            outRect.right = child.getRight();
            outRect.top = child.getTop();
            outRect.bottom = child.getBottom();
            ViewParent parent = child.getParent();
            while ((parent instanceof ViewGroup) && parent != this) {
                ViewGroup group = (ViewGroup) parent;
                outRect.left += group.getLeft();
                outRect.right += group.getRight();
                outRect.top += group.getTop();
                outRect.bottom += group.getBottom();
                parent = group.getParent();
            }
        }
        return outRect;
    }
}
