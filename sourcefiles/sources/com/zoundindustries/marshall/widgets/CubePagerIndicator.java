package com.zoundindustries.marshall.widgets;

import android.animation.Animator;
import android.animation.AnimatorInflater;
import android.annotation.TargetApi;
import android.content.Context;
import android.content.res.TypedArray;
import android.database.DataSetObserver;
import android.support.annotation.AnimatorRes;
import android.support.annotation.DrawableRes;
import android.support.v4.view.ViewPager;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.Interpolator;
import android.widget.LinearLayout;
import com.zoundindustries.marshall.R;

public class CubePagerIndicator extends LinearLayout {
    private static final int DEFAULT_INDICATOR_WIDTH = 6;
    /* access modifiers changed from: private */
    public Animator mAnimatorIn;
    /* access modifiers changed from: private */
    public Animator mAnimatorOut;
    private int mAnimatorResId = R.animator.pager_indicator_alpha;
    private int mAnimatorReverseResId = 0;
    private Animator mImmediateAnimatorIn;
    private Animator mImmediateAnimatorOut;
    /* access modifiers changed from: private */
    public int mIndicatorBackgroundResId = R.drawable.cube_selected;
    private int mIndicatorHeight = -1;
    private int mIndicatorMargin = -1;
    /* access modifiers changed from: private */
    public int mIndicatorUnselectedBackgroundResId = R.drawable.cube_unselected;
    private int mIndicatorWidth = -1;
    private DataSetObserver mInternalDataSetObserver = new DataSetObserver() {
        public void onChanged() {
            int newCount;
            super.onChanged();
            if (CubePagerIndicator.this.mViewpager != null && (newCount = CubePagerIndicator.this.mViewpager.getAdapter().getCount()) != CubePagerIndicator.this.getChildCount()) {
                if (CubePagerIndicator.this.mLastPosition < newCount) {
                    int unused = CubePagerIndicator.this.mLastPosition = CubePagerIndicator.this.mViewpager.getCurrentItem();
                } else {
                    int unused2 = CubePagerIndicator.this.mLastPosition = -1;
                }
                CubePagerIndicator.this.createIndicators();
            }
        }
    };
    private final ViewPager.OnPageChangeListener mInternalPageChangeListener = new ViewPager.OnPageChangeListener() {
        public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
        }

        public void onPageSelected(int position) {
            View currentIndicator;
            if (CubePagerIndicator.this.mViewpager.getAdapter() != null && CubePagerIndicator.this.mViewpager.getAdapter().getCount() > 0) {
                if (CubePagerIndicator.this.mAnimatorIn.isRunning()) {
                    CubePagerIndicator.this.mAnimatorIn.end();
                    CubePagerIndicator.this.mAnimatorIn.cancel();
                }
                if (CubePagerIndicator.this.mAnimatorOut.isRunning()) {
                    CubePagerIndicator.this.mAnimatorOut.end();
                    CubePagerIndicator.this.mAnimatorOut.cancel();
                }
                if (CubePagerIndicator.this.mLastPosition >= 0 && (currentIndicator = CubePagerIndicator.this.getChildAt(CubePagerIndicator.this.mLastPosition)) != null) {
                    currentIndicator.setBackgroundResource(CubePagerIndicator.this.mIndicatorUnselectedBackgroundResId);
                    CubePagerIndicator.this.mAnimatorIn.setTarget(currentIndicator);
                    CubePagerIndicator.this.mAnimatorIn.start();
                }
                View selectedIndicator = CubePagerIndicator.this.getChildAt(position);
                if (selectedIndicator != null) {
                    selectedIndicator.setBackgroundResource(CubePagerIndicator.this.mIndicatorBackgroundResId);
                    CubePagerIndicator.this.mAnimatorOut.setTarget(selectedIndicator);
                    CubePagerIndicator.this.mAnimatorOut.start();
                }
                int unused = CubePagerIndicator.this.mLastPosition = position;
            }
        }

        public void onPageScrollStateChanged(int state) {
        }
    };
    /* access modifiers changed from: private */
    public int mLastPosition = -1;
    /* access modifiers changed from: private */
    public ViewPager mViewpager;

    public CubePagerIndicator(Context context) {
        super(context);
        init(context, (AttributeSet) null);
    }

    public CubePagerIndicator(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    public CubePagerIndicator(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    @TargetApi(21)
    public CubePagerIndicator(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(context, attrs);
    }

    private void init(Context context, AttributeSet attrs) {
        handleTypedArray(context, attrs);
        checkIndicatorConfig(context);
    }

    private void handleTypedArray(Context context, AttributeSet attrs) {
        int i = 1;
        if (attrs != null) {
            TypedArray typedArray = context.obtainStyledAttributes(attrs, R.styleable.CircleViewPagerIndicator);
            this.mIndicatorWidth = typedArray.getDimensionPixelSize(8, -1);
            this.mIndicatorHeight = typedArray.getDimensionPixelSize(5, -1);
            this.mIndicatorMargin = typedArray.getDimensionPixelSize(6, -1);
            this.mAnimatorResId = typedArray.getResourceId(0, R.animator.pager_indicator_alpha);
            this.mAnimatorReverseResId = typedArray.getResourceId(1, 0);
            this.mIndicatorBackgroundResId = typedArray.getResourceId(2, R.drawable.cube_selected);
            this.mIndicatorUnselectedBackgroundResId = typedArray.getResourceId(3, this.mIndicatorBackgroundResId);
            if (typedArray.getInt(7, -1) != 1) {
                i = 0;
            }
            setOrientation(i);
            int gravity = typedArray.getInt(4, -1);
            if (gravity < 0) {
                gravity = 17;
            }
            setGravity(gravity);
            typedArray.recycle();
        }
    }

    public void configureIndicator(int indicatorWidth, int indicatorHeight, int indicatorMargin) {
        configureIndicator(indicatorWidth, indicatorHeight, indicatorMargin, R.animator.pager_indicator_alpha, 0, R.drawable.cube_selected, R.drawable.cube_selected);
    }

    public void configureIndicator(int indicatorWidth, int indicatorHeight, int indicatorMargin, @AnimatorRes int animatorId, @AnimatorRes int animatorReverseId, @DrawableRes int indicatorBackgroundId, @DrawableRes int indicatorUnselectedBackgroundId) {
        this.mIndicatorWidth = indicatorWidth;
        this.mIndicatorHeight = indicatorHeight;
        this.mIndicatorMargin = indicatorMargin;
        this.mAnimatorResId = animatorId;
        this.mAnimatorReverseResId = animatorReverseId;
        this.mIndicatorBackgroundResId = indicatorBackgroundId;
        this.mIndicatorUnselectedBackgroundResId = indicatorUnselectedBackgroundId;
        checkIndicatorConfig(getContext());
    }

    private void checkIndicatorConfig(Context context) {
        this.mIndicatorWidth = this.mIndicatorWidth < 0 ? dip2px(6.0f) : this.mIndicatorWidth;
        this.mIndicatorHeight = this.mIndicatorHeight < 0 ? dip2px(6.0f) : this.mIndicatorHeight;
        this.mIndicatorMargin = this.mIndicatorMargin < 0 ? dip2px(6.0f) : this.mIndicatorMargin;
        this.mAnimatorResId = this.mAnimatorResId == 0 ? R.animator.pager_indicator_alpha : this.mAnimatorResId;
        this.mAnimatorOut = createAnimatorOut(context);
        this.mImmediateAnimatorOut = createAnimatorOut(context);
        this.mImmediateAnimatorOut.setDuration(0);
        this.mAnimatorIn = createAnimatorIn(context);
        this.mImmediateAnimatorIn = createAnimatorIn(context);
        this.mImmediateAnimatorIn.setDuration(0);
        this.mIndicatorBackgroundResId = this.mIndicatorBackgroundResId == 0 ? R.drawable.cube_selected : this.mIndicatorBackgroundResId;
        this.mIndicatorUnselectedBackgroundResId = this.mIndicatorUnselectedBackgroundResId == 0 ? this.mIndicatorBackgroundResId : this.mIndicatorUnselectedBackgroundResId;
    }

    private Animator createAnimatorOut(Context context) {
        return AnimatorInflater.loadAnimator(context, this.mAnimatorResId);
    }

    private Animator createAnimatorIn(Context context) {
        if (this.mAnimatorReverseResId != 0) {
            return AnimatorInflater.loadAnimator(context, this.mAnimatorReverseResId);
        }
        Animator animatorIn = AnimatorInflater.loadAnimator(context, this.mAnimatorResId);
        animatorIn.setInterpolator(new ReverseInterpolator());
        return animatorIn;
    }

    public void setViewPager(ViewPager viewPager) {
        this.mViewpager = viewPager;
        if (this.mViewpager != null && this.mViewpager.getAdapter() != null) {
            this.mLastPosition = -1;
            createIndicators();
            this.mViewpager.removeOnPageChangeListener(this.mInternalPageChangeListener);
            this.mViewpager.addOnPageChangeListener(this.mInternalPageChangeListener);
            this.mInternalPageChangeListener.onPageSelected(this.mViewpager.getCurrentItem());
        }
    }

    public DataSetObserver getDataSetObserver() {
        return this.mInternalDataSetObserver;
    }

    @Deprecated
    public void setOnPageChangeListener(ViewPager.OnPageChangeListener onPageChangeListener) {
        if (this.mViewpager == null) {
            throw new NullPointerException("can not find Viewpager , setViewPager first");
        }
        this.mViewpager.removeOnPageChangeListener(onPageChangeListener);
        this.mViewpager.addOnPageChangeListener(onPageChangeListener);
    }

    /* access modifiers changed from: private */
    public void createIndicators() {
        removeAllViews();
        int count = this.mViewpager.getAdapter().getCount();
        if (count > 0) {
            int currentItem = this.mViewpager.getCurrentItem();
            for (int i = 0; i < count; i++) {
                if (currentItem == i) {
                    addIndicator(this.mIndicatorBackgroundResId, this.mImmediateAnimatorOut);
                } else {
                    addIndicator(this.mIndicatorUnselectedBackgroundResId, this.mImmediateAnimatorIn);
                }
            }
        }
    }

    private void addIndicator(@DrawableRes int backgroundDrawableId, Animator animator) {
        if (animator.isRunning()) {
            animator.end();
            animator.cancel();
        }
        View Indicator = new View(getContext());
        Indicator.setBackgroundResource(backgroundDrawableId);
        addView(Indicator, this.mIndicatorWidth, this.mIndicatorHeight);
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) Indicator.getLayoutParams();
        lp.leftMargin = this.mIndicatorMargin;
        lp.rightMargin = this.mIndicatorMargin;
        Indicator.setLayoutParams(lp);
        animator.setTarget(Indicator);
        animator.start();
    }

    private class ReverseInterpolator implements Interpolator {
        private ReverseInterpolator() {
        }

        public float getInterpolation(float value) {
            return Math.abs(1.0f - value);
        }
    }

    public int dip2px(float dpValue) {
        return (int) ((dpValue * getResources().getDisplayMetrics().density) + 0.5f);
    }
}
