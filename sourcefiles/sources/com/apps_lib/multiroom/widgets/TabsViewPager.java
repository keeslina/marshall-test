package com.apps_lib.multiroom.widgets;

import android.content.Context;
import android.support.v4.view.ViewPager;
import android.util.AttributeSet;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

public class TabsViewPager extends ViewPager {
    /* access modifiers changed from: private */
    public ViewPager mBottomViewPager;
    private ViewPager.OnPageChangeListener mOnPageChangeListener;
    private ViewPager.OnPageChangeListener mOnPageChangeOffBottomViewPagerListener;

    public TabsViewPager(Context context, AttributeSet attrs) {
        super(context, attrs);
        addListeners();
    }

    private void addListeners() {
        this.mOnPageChangeListener = new ViewPager.OnPageChangeListener() {
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            }

            public void onPageSelected(int position) {
                TabsViewPager.this.mBottomViewPager.setCurrentItem(position);
            }

            public void onPageScrollStateChanged(int state) {
            }
        };
        addOnPageChangeListener(this.mOnPageChangeListener);
        EventBus.getDefault().register(this);
    }

    public void setBottomViewPager(ViewPager viewPager) {
        this.mBottomViewPager = viewPager;
        this.mOnPageChangeOffBottomViewPagerListener = new ViewPager.OnPageChangeListener() {
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            }

            public void onPageSelected(int position) {
                TabsViewPager.this.setCurrentItem(position);
            }

            public void onPageScrollStateChanged(int state) {
            }
        };
        this.mBottomViewPager.addOnPageChangeListener(this.mOnPageChangeOffBottomViewPagerListener);
    }

    @Subscribe
    public void onTabClicked(TabSelectedEvent tabSelectedEvent) {
        setCurrentItem(tabSelectedEvent.position);
    }

    public void dispose() {
        if (this.mBottomViewPager != null) {
            this.mBottomViewPager.removeOnPageChangeListener(this.mOnPageChangeOffBottomViewPagerListener);
            this.mBottomViewPager = null;
            this.mOnPageChangeOffBottomViewPagerListener = null;
        }
        removeOnPageChangeListener(this.mOnPageChangeListener);
        this.mOnPageChangeListener = null;
        EventBus.getDefault().unregister(this);
    }
}
