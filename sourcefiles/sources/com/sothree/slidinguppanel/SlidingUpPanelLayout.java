package com.sothree.slidinguppanel;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Parcelable;
import android.support.v4.view.MotionEventCompat;
import android.support.v4.view.ViewCompat;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.view.animation.Interpolator;
import com.sothree.slidinguppanel.ViewDragHelper;
import com.sothree.slidinguppanel.library.R;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class SlidingUpPanelLayout extends ViewGroup {
    private static final float DEFAULT_ANCHOR_POINT = 1.0f;
    private static final int[] DEFAULT_ATTRS = {16842927};
    private static final boolean DEFAULT_CLIP_PANEL_FLAG = true;
    private static final int DEFAULT_FADE_COLOR = -1728053248;
    private static final int DEFAULT_MIN_FLING_VELOCITY = 400;
    private static final boolean DEFAULT_OVERLAY_FLAG = false;
    private static final int DEFAULT_PANEL_HEIGHT = 68;
    private static final int DEFAULT_PARALLAX_OFFSET = 0;
    private static final int DEFAULT_SHADOW_HEIGHT = 4;
    private static PanelState DEFAULT_SLIDE_STATE = PanelState.COLLAPSED;
    public static final String SLIDING_STATE = "sliding_state";
    private static final String TAG = SlidingUpPanelLayout.class.getSimpleName();
    /* access modifiers changed from: private */
    public float mAnchorPoint;
    private boolean mClipPanel;
    private int mCoveredFadeColor;
    private final Paint mCoveredFadePaint;
    /* access modifiers changed from: private */
    public final ViewDragHelper mDragHelper;
    private View mDragView;
    private int mDragViewResId;
    private View.OnClickListener mFadeOnClickListener;
    private boolean mFirstLayout;
    private float mInitialMotionX;
    private float mInitialMotionY;
    private boolean mIsScrollableViewHandlingTouch;
    /* access modifiers changed from: private */
    public boolean mIsSlidingUp;
    private boolean mIsTouchEnabled;
    /* access modifiers changed from: private */
    public boolean mIsUnableToDrag;
    private PanelState mLastNotDraggingSlideState;
    private View mMainView;
    private int mMinFlingVelocity;
    private boolean mOverlayContent;
    private int mPanelHeight;
    private final List<PanelSlideListener> mPanelSlideListeners;
    private int mParallaxOffset;
    private float mPrevMotionX;
    private float mPrevMotionY;
    private View mScrollableView;
    private ScrollableViewHelper mScrollableViewHelper;
    private int mScrollableViewResId;
    private final Drawable mShadowDrawable;
    private int mShadowHeight;
    /* access modifiers changed from: private */
    public float mSlideOffset;
    /* access modifiers changed from: private */
    public int mSlideRange;
    /* access modifiers changed from: private */
    public PanelState mSlideState;
    /* access modifiers changed from: private */
    public View mSlideableView;
    private final Rect mTmpRect;

    public interface PanelSlideListener {
        void onPanelSlide(View view, float f);

        void onPanelStateChanged(View view, PanelState panelState, PanelState panelState2);
    }

    public enum PanelState {
        EXPANDED,
        COLLAPSED,
        ANCHORED,
        HIDDEN,
        DRAGGING
    }

    public static class SimplePanelSlideListener implements PanelSlideListener {
        public void onPanelSlide(View panel, float slideOffset) {
        }

        public void onPanelStateChanged(View panel, PanelState previousState, PanelState newState) {
        }
    }

    public SlidingUpPanelLayout(Context context) {
        this(context, (AttributeSet) null);
    }

    public SlidingUpPanelLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SlidingUpPanelLayout(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.mMinFlingVelocity = DEFAULT_MIN_FLING_VELOCITY;
        this.mCoveredFadeColor = DEFAULT_FADE_COLOR;
        this.mCoveredFadePaint = new Paint();
        this.mPanelHeight = -1;
        this.mShadowHeight = -1;
        this.mParallaxOffset = -1;
        this.mOverlayContent = false;
        this.mClipPanel = true;
        this.mDragViewResId = -1;
        this.mScrollableViewHelper = new ScrollableViewHelper();
        this.mSlideState = DEFAULT_SLIDE_STATE;
        this.mLastNotDraggingSlideState = DEFAULT_SLIDE_STATE;
        this.mAnchorPoint = 1.0f;
        this.mIsScrollableViewHandlingTouch = false;
        this.mPanelSlideListeners = new CopyOnWriteArrayList();
        this.mFirstLayout = true;
        this.mTmpRect = new Rect();
        if (isInEditMode()) {
            this.mShadowDrawable = null;
            this.mDragHelper = null;
            return;
        }
        Interpolator scrollerInterpolator = null;
        if (attrs != null) {
            TypedArray defAttrs = context.obtainStyledAttributes(attrs, DEFAULT_ATTRS);
            if (defAttrs != null) {
                setGravity(defAttrs.getInt(0, 0));
                defAttrs.recycle();
            }
            TypedArray ta = context.obtainStyledAttributes(attrs, R.styleable.SlidingUpPanelLayout);
            if (ta != null) {
                this.mPanelHeight = ta.getDimensionPixelSize(R.styleable.SlidingUpPanelLayout_umanoPanelHeight, -1);
                this.mShadowHeight = ta.getDimensionPixelSize(R.styleable.SlidingUpPanelLayout_umanoShadowHeight, -1);
                this.mParallaxOffset = ta.getDimensionPixelSize(R.styleable.SlidingUpPanelLayout_umanoParallaxOffset, -1);
                this.mMinFlingVelocity = ta.getInt(R.styleable.SlidingUpPanelLayout_umanoFlingVelocity, DEFAULT_MIN_FLING_VELOCITY);
                this.mCoveredFadeColor = ta.getColor(R.styleable.SlidingUpPanelLayout_umanoFadeColor, DEFAULT_FADE_COLOR);
                this.mDragViewResId = ta.getResourceId(R.styleable.SlidingUpPanelLayout_umanoDragView, -1);
                this.mScrollableViewResId = ta.getResourceId(R.styleable.SlidingUpPanelLayout_umanoScrollableView, -1);
                this.mOverlayContent = ta.getBoolean(R.styleable.SlidingUpPanelLayout_umanoOverlay, false);
                this.mClipPanel = ta.getBoolean(R.styleable.SlidingUpPanelLayout_umanoClipPanel, true);
                this.mAnchorPoint = ta.getFloat(R.styleable.SlidingUpPanelLayout_umanoAnchorPoint, 1.0f);
                this.mSlideState = PanelState.values()[ta.getInt(R.styleable.SlidingUpPanelLayout_umanoInitialState, DEFAULT_SLIDE_STATE.ordinal())];
                int interpolatorResId = ta.getResourceId(R.styleable.SlidingUpPanelLayout_umanoScrollInterpolator, -1);
                scrollerInterpolator = interpolatorResId != -1 ? AnimationUtils.loadInterpolator(context, interpolatorResId) : scrollerInterpolator;
                ta.recycle();
            }
        }
        float density = context.getResources().getDisplayMetrics().density;
        if (this.mPanelHeight == -1) {
            this.mPanelHeight = (int) ((68.0f * density) + 0.5f);
        }
        if (this.mShadowHeight == -1) {
            this.mShadowHeight = (int) ((4.0f * density) + 0.5f);
        }
        if (this.mParallaxOffset == -1) {
            this.mParallaxOffset = (int) (0.0f * density);
        }
        if (this.mShadowHeight <= 0) {
            this.mShadowDrawable = null;
        } else if (this.mIsSlidingUp) {
            this.mShadowDrawable = getResources().getDrawable(R.drawable.above_shadow);
        } else {
            this.mShadowDrawable = getResources().getDrawable(R.drawable.below_shadow);
        }
        setWillNotDraw(false);
        this.mDragHelper = ViewDragHelper.create(this, 0.5f, scrollerInterpolator, new DragHelperCallback());
        this.mDragHelper.setMinVelocity(((float) this.mMinFlingVelocity) * density);
        this.mIsTouchEnabled = true;
    }

    /* access modifiers changed from: protected */
    public void onFinishInflate() {
        super.onFinishInflate();
        if (this.mDragViewResId != -1) {
            setDragView(findViewById(this.mDragViewResId));
        }
        if (this.mScrollableViewResId != -1) {
            setScrollableView(findViewById(this.mScrollableViewResId));
        }
    }

    public void setGravity(int gravity) {
        if (gravity == 48 || gravity == 80) {
            this.mIsSlidingUp = gravity == 80;
            if (!this.mFirstLayout) {
                requestLayout();
                return;
            }
            return;
        }
        throw new IllegalArgumentException("gravity must be set to either top or bottom");
    }

    public void setCoveredFadeColor(int color) {
        this.mCoveredFadeColor = color;
        requestLayout();
    }

    public int getCoveredFadeColor() {
        return this.mCoveredFadeColor;
    }

    public void setTouchEnabled(boolean enabled) {
        this.mIsTouchEnabled = enabled;
    }

    public boolean isTouchEnabled() {
        return (!this.mIsTouchEnabled || this.mSlideableView == null || this.mSlideState == PanelState.HIDDEN) ? false : true;
    }

    public void setPanelHeight(int val) {
        if (getPanelHeight() != val) {
            this.mPanelHeight = val;
            if (!this.mFirstLayout) {
                requestLayout();
            }
            if (getPanelState() == PanelState.COLLAPSED) {
                smoothToBottom();
                invalidate();
            }
        }
    }

    /* access modifiers changed from: protected */
    public void smoothToBottom() {
        smoothSlideTo(0.0f, 0);
    }

    public int getShadowHeight() {
        return this.mShadowHeight;
    }

    public void setShadowHeight(int val) {
        this.mShadowHeight = val;
        if (!this.mFirstLayout) {
            invalidate();
        }
    }

    public int getPanelHeight() {
        return this.mPanelHeight;
    }

    public int getCurrentParallaxOffset() {
        int offset = (int) (((float) this.mParallaxOffset) * Math.max(this.mSlideOffset, 0.0f));
        return this.mIsSlidingUp ? -offset : offset;
    }

    public void setParallaxOffset(int val) {
        this.mParallaxOffset = val;
        if (!this.mFirstLayout) {
            requestLayout();
        }
    }

    public int getMinFlingVelocity() {
        return this.mMinFlingVelocity;
    }

    public void setMinFlingVelocity(int val) {
        this.mMinFlingVelocity = val;
    }

    public void addPanelSlideListener(PanelSlideListener listener) {
        synchronized (this.mPanelSlideListeners) {
            this.mPanelSlideListeners.add(listener);
        }
    }

    public void removePanelSlideListener(PanelSlideListener listener) {
        synchronized (this.mPanelSlideListeners) {
            this.mPanelSlideListeners.remove(listener);
        }
    }

    public void setFadeOnClickListener(View.OnClickListener listener) {
        this.mFadeOnClickListener = listener;
    }

    public void setDragView(View dragView) {
        if (this.mDragView != null) {
            this.mDragView.setOnClickListener((View.OnClickListener) null);
        }
        this.mDragView = dragView;
        if (this.mDragView != null) {
            this.mDragView.setClickable(true);
            this.mDragView.setFocusable(false);
            this.mDragView.setFocusableInTouchMode(false);
            this.mDragView.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (SlidingUpPanelLayout.this.isEnabled() && SlidingUpPanelLayout.this.isTouchEnabled()) {
                        if (SlidingUpPanelLayout.this.mSlideState == PanelState.EXPANDED || SlidingUpPanelLayout.this.mSlideState == PanelState.ANCHORED) {
                            SlidingUpPanelLayout.this.setPanelState(PanelState.COLLAPSED);
                        } else if (SlidingUpPanelLayout.this.mAnchorPoint < 1.0f) {
                            SlidingUpPanelLayout.this.setPanelState(PanelState.ANCHORED);
                        } else {
                            SlidingUpPanelLayout.this.setPanelState(PanelState.EXPANDED);
                        }
                    }
                }
            });
        }
    }

    public void setDragView(int dragViewResId) {
        this.mDragViewResId = dragViewResId;
        setDragView(findViewById(dragViewResId));
    }

    public void setScrollableView(View scrollableView) {
        this.mScrollableView = scrollableView;
    }

    public void setScrollableViewHelper(ScrollableViewHelper helper) {
        this.mScrollableViewHelper = helper;
    }

    public void setAnchorPoint(float anchorPoint) {
        if (anchorPoint > 0.0f && anchorPoint <= 1.0f) {
            this.mAnchorPoint = anchorPoint;
            this.mFirstLayout = true;
            requestLayout();
        }
    }

    public float getAnchorPoint() {
        return this.mAnchorPoint;
    }

    public void setOverlayed(boolean overlayed) {
        this.mOverlayContent = overlayed;
    }

    public boolean isOverlayed() {
        return this.mOverlayContent;
    }

    public void setClipPanel(boolean clip) {
        this.mClipPanel = clip;
    }

    public boolean isClipPanel() {
        return this.mClipPanel;
    }

    /* access modifiers changed from: package-private */
    public void dispatchOnPanelSlide(View panel) {
        synchronized (this.mPanelSlideListeners) {
            for (PanelSlideListener l : this.mPanelSlideListeners) {
                l.onPanelSlide(panel, this.mSlideOffset);
            }
        }
    }

    /* access modifiers changed from: package-private */
    public void dispatchOnPanelStateChanged(View panel, PanelState previousState, PanelState newState) {
        synchronized (this.mPanelSlideListeners) {
            for (PanelSlideListener l : this.mPanelSlideListeners) {
                l.onPanelStateChanged(panel, previousState, newState);
            }
        }
        sendAccessibilityEvent(32);
    }

    /* access modifiers changed from: package-private */
    public void updateObscuredViewVisibility() {
        int bottom;
        int top;
        int right;
        int left;
        int vis;
        if (getChildCount() != 0) {
            int leftBound = getPaddingLeft();
            int rightBound = getWidth() - getPaddingRight();
            int topBound = getPaddingTop();
            int bottomBound = getHeight() - getPaddingBottom();
            if (this.mSlideableView == null || !hasOpaqueBackground(this.mSlideableView)) {
                bottom = 0;
                top = 0;
                right = 0;
                left = 0;
            } else {
                left = this.mSlideableView.getLeft();
                right = this.mSlideableView.getRight();
                top = this.mSlideableView.getTop();
                bottom = this.mSlideableView.getBottom();
            }
            View child = getChildAt(0);
            int clampedChildLeft = Math.max(leftBound, child.getLeft());
            int clampedChildTop = Math.max(topBound, child.getTop());
            int clampedChildRight = Math.min(rightBound, child.getRight());
            int clampedChildBottom = Math.min(bottomBound, child.getBottom());
            if (clampedChildLeft < left || clampedChildTop < top || clampedChildRight > right || clampedChildBottom > bottom) {
                vis = 0;
            } else {
                vis = 4;
            }
            child.setVisibility(vis);
        }
    }

    /* access modifiers changed from: package-private */
    public void setAllChildrenVisible() {
        int childCount = getChildCount();
        for (int i = 0; i < childCount; i++) {
            View child = getChildAt(i);
            if (child.getVisibility() == 4) {
                child.setVisibility(0);
            }
        }
    }

    private static boolean hasOpaqueBackground(View v) {
        Drawable bg = v.getBackground();
        return bg != null && bg.getOpacity() == -1;
    }

    /* access modifiers changed from: protected */
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.mFirstLayout = true;
    }

    /* access modifiers changed from: protected */
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mFirstLayout = true;
    }

    /* access modifiers changed from: protected */
    public void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int childWidthSpec;
        int childHeightSpec;
        int widthMode = View.MeasureSpec.getMode(widthMeasureSpec);
        int widthSize = View.MeasureSpec.getSize(widthMeasureSpec);
        int heightMode = View.MeasureSpec.getMode(heightMeasureSpec);
        int heightSize = View.MeasureSpec.getSize(heightMeasureSpec);
        if (widthMode != 1073741824 && widthMode != Integer.MIN_VALUE) {
            throw new IllegalStateException("Width must have an exact value or MATCH_PARENT");
        } else if (heightMode == 1073741824 || heightMode == Integer.MIN_VALUE) {
            int childCount = getChildCount();
            if (childCount != 2) {
                throw new IllegalStateException("Sliding up panel layout must have exactly 2 children!");
            }
            this.mMainView = getChildAt(0);
            this.mSlideableView = getChildAt(1);
            if (this.mDragView == null) {
                setDragView(this.mSlideableView);
            }
            if (this.mSlideableView.getVisibility() != 0) {
                this.mSlideState = PanelState.HIDDEN;
            }
            int layoutHeight = (heightSize - getPaddingTop()) - getPaddingBottom();
            int layoutWidth = (widthSize - getPaddingLeft()) - getPaddingRight();
            for (int i = 0; i < childCount; i++) {
                View child = getChildAt(i);
                LayoutParams lp = (LayoutParams) child.getLayoutParams();
                if (child.getVisibility() != 8 || i != 0) {
                    int height = layoutHeight;
                    int width = layoutWidth;
                    if (child == this.mMainView) {
                        if (!this.mOverlayContent && this.mSlideState != PanelState.HIDDEN) {
                            height -= this.mPanelHeight;
                        }
                        width -= lp.leftMargin + lp.rightMargin;
                    } else if (child == this.mSlideableView) {
                        height -= lp.topMargin;
                    }
                    if (lp.width == -2) {
                        childWidthSpec = View.MeasureSpec.makeMeasureSpec(width, Integer.MIN_VALUE);
                    } else if (lp.width == -1) {
                        childWidthSpec = View.MeasureSpec.makeMeasureSpec(width, 1073741824);
                    } else {
                        childWidthSpec = View.MeasureSpec.makeMeasureSpec(lp.width, 1073741824);
                    }
                    if (lp.height == -2) {
                        childHeightSpec = View.MeasureSpec.makeMeasureSpec(height, Integer.MIN_VALUE);
                    } else {
                        if (lp.weight > 0.0f && lp.weight < 1.0f) {
                            height = (int) (((float) height) * lp.weight);
                        } else if (lp.height != -1) {
                            height = lp.height;
                        }
                        childHeightSpec = View.MeasureSpec.makeMeasureSpec(height, 1073741824);
                    }
                    child.measure(childWidthSpec, childHeightSpec);
                    if (child == this.mSlideableView) {
                        this.mSlideRange = this.mSlideableView.getMeasuredHeight() - this.mPanelHeight;
                    }
                }
            }
            setMeasuredDimension(widthSize, heightSize);
        } else {
            throw new IllegalStateException("Height must have an exact value or MATCH_PARENT");
        }
    }

    /* access modifiers changed from: protected */
    public void onLayout(boolean changed, int l, int t, int r, int b) {
        int i;
        int paddingLeft = getPaddingLeft();
        int paddingTop = getPaddingTop();
        int childCount = getChildCount();
        if (this.mFirstLayout) {
            switch (this.mSlideState) {
                case EXPANDED:
                    this.mSlideOffset = 1.0f;
                    break;
                case ANCHORED:
                    this.mSlideOffset = this.mAnchorPoint;
                    break;
                case HIDDEN:
                    int computePanelTopPosition = computePanelTopPosition(0.0f);
                    if (this.mIsSlidingUp) {
                        i = this.mPanelHeight;
                    } else {
                        i = -this.mPanelHeight;
                    }
                    this.mSlideOffset = computeSlideOffset(computePanelTopPosition + i);
                    break;
                default:
                    this.mSlideOffset = 0.0f;
                    break;
            }
        }
        for (int i2 = 0; i2 < childCount; i2++) {
            View child = getChildAt(i2);
            LayoutParams lp = (LayoutParams) child.getLayoutParams();
            if (child.getVisibility() != 8 || (i2 != 0 && !this.mFirstLayout)) {
                int childHeight = child.getMeasuredHeight();
                int childTop = paddingTop;
                if (child == this.mSlideableView) {
                    childTop = computePanelTopPosition(this.mSlideOffset);
                }
                if (!this.mIsSlidingUp && child == this.mMainView && !this.mOverlayContent) {
                    childTop = computePanelTopPosition(this.mSlideOffset) + this.mSlideableView.getMeasuredHeight();
                }
                int childLeft = paddingLeft + lp.leftMargin;
                child.layout(childLeft, childTop, childLeft + child.getMeasuredWidth(), childTop + childHeight);
            }
        }
        if (this.mFirstLayout) {
            updateObscuredViewVisibility();
        }
        applyParallaxForCurrentSlideOffset();
        this.mFirstLayout = false;
    }

    /* access modifiers changed from: protected */
    public void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (h != oldh) {
            this.mFirstLayout = true;
        }
    }

    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (this.mIsScrollableViewHandlingTouch || !isTouchEnabled()) {
            this.mDragHelper.abort();
            return false;
        }
        int action = MotionEventCompat.getActionMasked(ev);
        float x = ev.getX();
        float y = ev.getY();
        float adx = Math.abs(x - this.mInitialMotionX);
        float ady = Math.abs(y - this.mInitialMotionY);
        int dragSlop = this.mDragHelper.getTouchSlop();
        switch (action) {
            case 0:
                this.mIsUnableToDrag = false;
                this.mInitialMotionX = x;
                this.mInitialMotionY = y;
                if (!isViewUnder(this.mDragView, (int) x, (int) y)) {
                    this.mDragHelper.cancel();
                    this.mIsUnableToDrag = true;
                    return false;
                }
                break;
            case 1:
            case 3:
                if (this.mDragHelper.isDragging()) {
                    this.mDragHelper.processTouchEvent(ev);
                    return true;
                } else if (ady <= ((float) dragSlop) && adx <= ((float) dragSlop) && this.mSlideOffset > 0.0f && !isViewUnder(this.mSlideableView, (int) this.mInitialMotionX, (int) this.mInitialMotionY) && this.mFadeOnClickListener != null) {
                    playSoundEffect(0);
                    this.mFadeOnClickListener.onClick(this);
                    return true;
                }
            case 2:
                if (ady > ((float) dragSlop) && adx > ady) {
                    this.mDragHelper.cancel();
                    this.mIsUnableToDrag = true;
                    return false;
                }
        }
        return this.mDragHelper.shouldInterceptTouchEvent(ev);
    }

    public boolean onTouchEvent(MotionEvent ev) {
        if (!isEnabled() || !isTouchEnabled()) {
            return super.onTouchEvent(ev);
        }
        try {
            this.mDragHelper.processTouchEvent(ev);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean dispatchTouchEvent(MotionEvent ev) {
        int i = -1;
        int action = MotionEventCompat.getActionMasked(ev);
        if (!isEnabled() || !isTouchEnabled() || (this.mIsUnableToDrag && action != 0)) {
            this.mDragHelper.abort();
            return super.dispatchTouchEvent(ev);
        }
        float x = ev.getX();
        float y = ev.getY();
        if (action == 0) {
            this.mIsScrollableViewHandlingTouch = false;
            this.mPrevMotionX = x;
            this.mPrevMotionY = y;
        } else if (action == 2) {
            float dx = x - this.mPrevMotionX;
            float dy = y - this.mPrevMotionY;
            this.mPrevMotionX = x;
            this.mPrevMotionY = y;
            if (Math.abs(dx) > Math.abs(dy)) {
                return super.dispatchTouchEvent(ev);
            }
            if (!isViewUnder(this.mScrollableView, (int) this.mInitialMotionX, (int) this.mInitialMotionY)) {
                return super.dispatchTouchEvent(ev);
            }
            if (((float) (this.mIsSlidingUp ? 1 : -1)) * dy <= 0.0f) {
                if (this.mIsSlidingUp) {
                    i = 1;
                }
                if (((float) i) * dy < 0.0f) {
                    if (this.mSlideOffset < 1.0f) {
                        this.mIsScrollableViewHandlingTouch = false;
                        return onTouchEvent(ev);
                    }
                    if (!this.mIsScrollableViewHandlingTouch && this.mDragHelper.isDragging()) {
                        this.mDragHelper.cancel();
                        ev.setAction(0);
                    }
                    this.mIsScrollableViewHandlingTouch = true;
                    return super.dispatchTouchEvent(ev);
                }
            } else if (this.mScrollableViewHelper.getScrollableViewScrollPosition(this.mScrollableView, this.mIsSlidingUp) > 0) {
                this.mIsScrollableViewHandlingTouch = true;
                return super.dispatchTouchEvent(ev);
            } else {
                if (this.mIsScrollableViewHandlingTouch) {
                    MotionEvent up = MotionEvent.obtain(ev);
                    up.setAction(3);
                    super.dispatchTouchEvent(up);
                    up.recycle();
                    ev.setAction(0);
                }
                this.mIsScrollableViewHandlingTouch = false;
                return onTouchEvent(ev);
            }
        } else if (action == 1 && this.mIsScrollableViewHandlingTouch) {
            this.mDragHelper.setDragState(0);
        }
        return super.dispatchTouchEvent(ev);
    }

    private boolean isViewUnder(View view, int x, int y) {
        boolean z = true;
        if (view == null) {
            return false;
        }
        int[] viewLocation = new int[2];
        view.getLocationOnScreen(viewLocation);
        int[] parentLocation = new int[2];
        getLocationOnScreen(parentLocation);
        int screenX = parentLocation[0] + x;
        int screenY = parentLocation[1] + y;
        if (screenX < viewLocation[0] || screenX >= viewLocation[0] + view.getWidth() || screenY < viewLocation[1] || screenY >= viewLocation[1] + view.getHeight()) {
            z = false;
        }
        return z;
    }

    /* access modifiers changed from: private */
    public int computePanelTopPosition(float slideOffset) {
        int slidingViewHeight = this.mSlideableView != null ? this.mSlideableView.getMeasuredHeight() : 0;
        int slidePixelOffset = (int) (((float) this.mSlideRange) * slideOffset);
        if (this.mIsSlidingUp) {
            return ((getMeasuredHeight() - getPaddingBottom()) - this.mPanelHeight) - slidePixelOffset;
        }
        return (getPaddingTop() - slidingViewHeight) + this.mPanelHeight + slidePixelOffset;
    }

    /* access modifiers changed from: private */
    public float computeSlideOffset(int topPosition) {
        int topBoundCollapsed = computePanelTopPosition(0.0f);
        return this.mIsSlidingUp ? ((float) (topBoundCollapsed - topPosition)) / ((float) this.mSlideRange) : ((float) (topPosition - topBoundCollapsed)) / ((float) this.mSlideRange);
    }

    public PanelState getPanelState() {
        return this.mSlideState;
    }

    public void setPanelState(PanelState state) {
        int i;
        if (this.mDragHelper.getViewDragState() == 2) {
            Log.d(TAG, "View is settling. Aborting animation.");
            this.mDragHelper.abort();
        }
        if (state == null || state == PanelState.DRAGGING) {
            throw new IllegalArgumentException("Panel state cannot be null or DRAGGING.");
        } else if (!isEnabled()) {
        } else {
            if ((this.mFirstLayout || this.mSlideableView != null) && state != this.mSlideState && this.mSlideState != PanelState.DRAGGING) {
                if (this.mFirstLayout) {
                    setPanelStateInternal(state);
                    return;
                }
                if (this.mSlideState == PanelState.HIDDEN) {
                    this.mSlideableView.setVisibility(0);
                    requestLayout();
                }
                switch (state) {
                    case EXPANDED:
                        smoothSlideTo(1.0f, 0);
                        return;
                    case ANCHORED:
                        smoothSlideTo(this.mAnchorPoint, 0);
                        return;
                    case HIDDEN:
                        int computePanelTopPosition = computePanelTopPosition(0.0f);
                        if (this.mIsSlidingUp) {
                            i = this.mPanelHeight;
                        } else {
                            i = -this.mPanelHeight;
                        }
                        smoothSlideTo(computeSlideOffset(computePanelTopPosition + i), 0);
                        return;
                    case COLLAPSED:
                        smoothSlideTo(0.0f, 0);
                        return;
                    default:
                        return;
                }
            }
        }
    }

    /* access modifiers changed from: private */
    public void setPanelStateInternal(PanelState state) {
        if (this.mSlideState != state) {
            PanelState oldState = this.mSlideState;
            this.mSlideState = state;
            dispatchOnPanelStateChanged(this, oldState, state);
        }
    }

    /* access modifiers changed from: private */
    @SuppressLint({"NewApi"})
    public void applyParallaxForCurrentSlideOffset() {
        if (this.mParallaxOffset > 0) {
            ViewCompat.setTranslationY(this.mMainView, (float) getCurrentParallaxOffset());
        }
    }

    /* access modifiers changed from: private */
    public void onPanelDragged(int newTop) {
        if (this.mSlideState != PanelState.DRAGGING) {
            this.mLastNotDraggingSlideState = this.mSlideState;
        }
        setPanelStateInternal(PanelState.DRAGGING);
        this.mSlideOffset = computeSlideOffset(newTop);
        applyParallaxForCurrentSlideOffset();
        dispatchOnPanelSlide(this.mSlideableView);
        LayoutParams lp = (LayoutParams) this.mMainView.getLayoutParams();
        int defaultHeight = ((getHeight() - getPaddingBottom()) - getPaddingTop()) - this.mPanelHeight;
        if (this.mSlideOffset <= 0.0f && !this.mOverlayContent) {
            lp.height = this.mIsSlidingUp ? newTop - getPaddingBottom() : ((getHeight() - getPaddingBottom()) - this.mSlideableView.getMeasuredHeight()) - newTop;
            if (lp.height == defaultHeight) {
                lp.height = -1;
            }
            this.mMainView.requestLayout();
        } else if (lp.height != -1 && !this.mOverlayContent) {
            lp.height = -1;
            this.mMainView.requestLayout();
        }
    }

    /* access modifiers changed from: protected */
    public boolean drawChild(Canvas canvas, View child, long drawingTime) {
        boolean result;
        int save = canvas.save(2);
        if (this.mSlideableView == null || this.mSlideableView == child) {
            result = super.drawChild(canvas, child, drawingTime);
        } else {
            canvas.getClipBounds(this.mTmpRect);
            if (!this.mOverlayContent) {
                if (this.mIsSlidingUp) {
                    this.mTmpRect.bottom = Math.min(this.mTmpRect.bottom, this.mSlideableView.getTop());
                } else {
                    this.mTmpRect.top = Math.max(this.mTmpRect.top, this.mSlideableView.getBottom());
                }
            }
            if (this.mClipPanel) {
                canvas.clipRect(this.mTmpRect);
            }
            result = super.drawChild(canvas, child, drawingTime);
            if (this.mCoveredFadeColor != 0 && this.mSlideOffset > 0.0f) {
                this.mCoveredFadePaint.setColor((((int) (((float) ((this.mCoveredFadeColor & ViewCompat.MEASURED_STATE_MASK) >>> 24)) * this.mSlideOffset)) << 24) | (this.mCoveredFadeColor & ViewCompat.MEASURED_SIZE_MASK));
                canvas.drawRect(this.mTmpRect, this.mCoveredFadePaint);
            }
        }
        canvas.restoreToCount(save);
        return result;
    }

    /* access modifiers changed from: package-private */
    public boolean smoothSlideTo(float slideOffset, int velocity) {
        if (!isEnabled() || this.mSlideableView == null) {
            return false;
        }
        if (!this.mDragHelper.smoothSlideViewTo(this.mSlideableView, this.mSlideableView.getLeft(), computePanelTopPosition(slideOffset))) {
            return false;
        }
        setAllChildrenVisible();
        ViewCompat.postInvalidateOnAnimation(this);
        return true;
    }

    public void computeScroll() {
        if (this.mDragHelper != null && this.mDragHelper.continueSettling(true)) {
            if (!isEnabled()) {
                this.mDragHelper.abort();
            } else {
                ViewCompat.postInvalidateOnAnimation(this);
            }
        }
    }

    public void draw(Canvas c) {
        int top;
        int bottom;
        super.draw(c);
        if (this.mShadowDrawable != null && this.mSlideableView != null) {
            int right = this.mSlideableView.getRight();
            if (this.mIsSlidingUp) {
                top = this.mSlideableView.getTop() - this.mShadowHeight;
                bottom = this.mSlideableView.getTop();
            } else {
                top = this.mSlideableView.getBottom();
                bottom = this.mSlideableView.getBottom() + this.mShadowHeight;
            }
            this.mShadowDrawable.setBounds(this.mSlideableView.getLeft(), top, right, bottom);
            this.mShadowDrawable.draw(c);
        }
    }

    /* access modifiers changed from: protected */
    public boolean canScroll(View v, boolean checkV, int dx, int x, int y) {
        if (v instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) v;
            int scrollX = v.getScrollX();
            int scrollY = v.getScrollY();
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                View child = group.getChildAt(i);
                if (x + scrollX >= child.getLeft() && x + scrollX < child.getRight() && y + scrollY >= child.getTop() && y + scrollY < child.getBottom()) {
                    if (canScroll(child, true, dx, (x + scrollX) - child.getLeft(), (y + scrollY) - child.getTop())) {
                        return true;
                    }
                }
            }
        }
        return checkV && ViewCompat.canScrollHorizontally(v, -dx);
    }

    /* access modifiers changed from: protected */
    public ViewGroup.LayoutParams generateDefaultLayoutParams() {
        return new LayoutParams();
    }

    /* access modifiers changed from: protected */
    public ViewGroup.LayoutParams generateLayoutParams(ViewGroup.LayoutParams p) {
        return p instanceof ViewGroup.MarginLayoutParams ? new LayoutParams((ViewGroup.MarginLayoutParams) p) : new LayoutParams(p);
    }

    /* access modifiers changed from: protected */
    public boolean checkLayoutParams(ViewGroup.LayoutParams p) {
        return (p instanceof LayoutParams) && super.checkLayoutParams(p);
    }

    public ViewGroup.LayoutParams generateLayoutParams(AttributeSet attrs) {
        return new LayoutParams(getContext(), attrs);
    }

    public Parcelable onSaveInstanceState() {
        Bundle bundle = new Bundle();
        bundle.putParcelable("superState", super.onSaveInstanceState());
        bundle.putSerializable(SLIDING_STATE, this.mSlideState != PanelState.DRAGGING ? this.mSlideState : this.mLastNotDraggingSlideState);
        return bundle;
    }

    public void onRestoreInstanceState(Parcelable state) {
        if (state instanceof Bundle) {
            Bundle bundle = (Bundle) state;
            this.mSlideState = (PanelState) bundle.getSerializable(SLIDING_STATE);
            this.mSlideState = this.mSlideState == null ? DEFAULT_SLIDE_STATE : this.mSlideState;
            state = bundle.getParcelable("superState");
        }
        super.onRestoreInstanceState(state);
    }

    private class DragHelperCallback extends ViewDragHelper.Callback {
        private DragHelperCallback() {
        }

        public boolean tryCaptureView(View child, int pointerId) {
            return !SlidingUpPanelLayout.this.mIsUnableToDrag && child == SlidingUpPanelLayout.this.mSlideableView;
        }

        public void onViewDragStateChanged(int state) {
            if (SlidingUpPanelLayout.this.mDragHelper != null && SlidingUpPanelLayout.this.mDragHelper.getViewDragState() == 0) {
                float unused = SlidingUpPanelLayout.this.mSlideOffset = SlidingUpPanelLayout.this.computeSlideOffset(SlidingUpPanelLayout.this.mSlideableView.getTop());
                SlidingUpPanelLayout.this.applyParallaxForCurrentSlideOffset();
                if (SlidingUpPanelLayout.this.mSlideOffset == 1.0f) {
                    SlidingUpPanelLayout.this.updateObscuredViewVisibility();
                    SlidingUpPanelLayout.this.setPanelStateInternal(PanelState.EXPANDED);
                } else if (SlidingUpPanelLayout.this.mSlideOffset == 0.0f) {
                    SlidingUpPanelLayout.this.setPanelStateInternal(PanelState.COLLAPSED);
                } else if (SlidingUpPanelLayout.this.mSlideOffset < 0.0f) {
                    SlidingUpPanelLayout.this.setPanelStateInternal(PanelState.HIDDEN);
                    SlidingUpPanelLayout.this.mSlideableView.setVisibility(4);
                } else {
                    SlidingUpPanelLayout.this.updateObscuredViewVisibility();
                    SlidingUpPanelLayout.this.setPanelStateInternal(PanelState.ANCHORED);
                }
            }
        }

        public void onViewCaptured(View capturedChild, int activePointerId) {
            SlidingUpPanelLayout.this.setAllChildrenVisible();
        }

        public void onViewPositionChanged(View changedView, int left, int top, int dx, int dy) {
            SlidingUpPanelLayout.this.onPanelDragged(top);
            SlidingUpPanelLayout.this.invalidate();
        }

        public void onViewReleased(View releasedChild, float xvel, float yvel) {
            float direction;
            int target;
            if (SlidingUpPanelLayout.this.mIsSlidingUp) {
                direction = -yvel;
            } else {
                direction = yvel;
            }
            if (direction > 0.0f && SlidingUpPanelLayout.this.mSlideOffset <= SlidingUpPanelLayout.this.mAnchorPoint) {
                target = SlidingUpPanelLayout.this.computePanelTopPosition(SlidingUpPanelLayout.this.mAnchorPoint);
            } else if (direction > 0.0f && SlidingUpPanelLayout.this.mSlideOffset > SlidingUpPanelLayout.this.mAnchorPoint) {
                target = SlidingUpPanelLayout.this.computePanelTopPosition(1.0f);
            } else if (direction < 0.0f && SlidingUpPanelLayout.this.mSlideOffset >= SlidingUpPanelLayout.this.mAnchorPoint) {
                target = SlidingUpPanelLayout.this.computePanelTopPosition(SlidingUpPanelLayout.this.mAnchorPoint);
            } else if (direction < 0.0f && SlidingUpPanelLayout.this.mSlideOffset < SlidingUpPanelLayout.this.mAnchorPoint) {
                target = SlidingUpPanelLayout.this.computePanelTopPosition(0.0f);
            } else if (SlidingUpPanelLayout.this.mSlideOffset >= (SlidingUpPanelLayout.this.mAnchorPoint + 1.0f) / 2.0f) {
                target = SlidingUpPanelLayout.this.computePanelTopPosition(1.0f);
            } else if (SlidingUpPanelLayout.this.mSlideOffset >= SlidingUpPanelLayout.this.mAnchorPoint / 2.0f) {
                target = SlidingUpPanelLayout.this.computePanelTopPosition(SlidingUpPanelLayout.this.mAnchorPoint);
            } else {
                target = SlidingUpPanelLayout.this.computePanelTopPosition(0.0f);
            }
            if (SlidingUpPanelLayout.this.mDragHelper != null) {
                SlidingUpPanelLayout.this.mDragHelper.settleCapturedViewAt(releasedChild.getLeft(), target);
            }
            SlidingUpPanelLayout.this.invalidate();
        }

        public int getViewVerticalDragRange(View child) {
            return SlidingUpPanelLayout.this.mSlideRange;
        }

        public int clampViewPositionVertical(View child, int top, int dy) {
            int collapsedTop = SlidingUpPanelLayout.this.computePanelTopPosition(0.0f);
            int expandedTop = SlidingUpPanelLayout.this.computePanelTopPosition(1.0f);
            if (SlidingUpPanelLayout.this.mIsSlidingUp) {
                return Math.min(Math.max(top, expandedTop), collapsedTop);
            }
            return Math.min(Math.max(top, collapsedTop), expandedTop);
        }
    }

    public static class LayoutParams extends ViewGroup.MarginLayoutParams {
        private static final int[] ATTRS = {16843137};
        public float weight = 0.0f;

        public LayoutParams() {
            super(-1, -1);
        }

        public LayoutParams(int width, int height) {
            super(width, height);
        }

        public LayoutParams(int width, int height, float weight2) {
            super(width, height);
            this.weight = weight2;
        }

        public LayoutParams(ViewGroup.LayoutParams source) {
            super(source);
        }

        public LayoutParams(ViewGroup.MarginLayoutParams source) {
            super(source);
        }

        public LayoutParams(LayoutParams source) {
            super(source);
        }

        public LayoutParams(Context c, AttributeSet attrs) {
            super(c, attrs);
            TypedArray ta = c.obtainStyledAttributes(attrs, ATTRS);
            if (ta != null) {
                this.weight = ta.getFloat(0, 0.0f);
                ta.recycle();
            }
        }
    }
}
