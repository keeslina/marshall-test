package com.zoundindustries.marshall.source;

import android.support.v4.view.ViewPager;
import android.view.MotionEvent;
import android.view.View;
import com.apps_lib.multiroom.presets.PresetsManager;
import com.apps_lib.multiroom.source.SourceFragment;

class SourcesInteractionHandler implements ViewPager.OnPageChangeListener, View.OnTouchListener {
    private SourcesAdapter mAdapter;
    private boolean mIsFirstRun = true;
    private boolean mLeftToRight = true;
    private boolean mRightToLeft = true;
    private float mStartX = 0.0f;
    private ViewPager mViewPager;

    SourcesInteractionHandler(ViewPager viewPager, SourcesAdapter sourcesAdapter) {
        this.mViewPager = viewPager;
        this.mAdapter = sourcesAdapter;
    }

    public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
        if (this.mIsFirstRun) {
            this.mIsFirstRun = false;
            int selectedPosition = this.mViewPager.getCurrentItem();
            SourceFragment previousFragment = this.mAdapter.getResgisteredFragment(selectedPosition - 1);
            SourceFragment currentFragment = this.mAdapter.getResgisteredFragment(selectedPosition);
            SourceFragment nextFragment = this.mAdapter.getResgisteredFragment(selectedPosition + 1);
            currentFragment.setFragmentAlphaForPosition(SourceFragment.EFragmentPosition.PRIMARY);
            if (currentFragment.getFragmentType() == SourceFragment.ESourceFragmentType.PRESET_SOURCE_FRAGMENT) {
                if (previousFragment.getFragmentType() == SourceFragment.ESourceFragmentType.PRESET_SOURCE_FRAGMENT) {
                    previousFragment.setFadeOutAlpha(0.25f, true);
                } else {
                    previousFragment.setFadeOutAlpha(0.0f, true);
                }
                if (nextFragment.getFragmentType() == SourceFragment.ESourceFragmentType.PRESET_SOURCE_FRAGMENT) {
                    nextFragment.setFadeOutAlpha(0.25f, true);
                } else {
                    nextFragment.setFadeOutAlpha(0.0f, true);
                }
            } else {
                previousFragment.setFadeOutAlpha(0.0f, true);
                nextFragment.setFadeOutAlpha(0.0f, true);
            }
            previousFragment.setScaleToOffset(0.0f, SourceFragment.EFragmentPosition.SECONDARY);
            currentFragment.setScaleToOffset(0.0f, SourceFragment.EFragmentPosition.PRIMARY);
            nextFragment.setScaleToOffset(0.0f, SourceFragment.EFragmentPosition.SECONDARY);
            return;
        }
        SourceFragment currentFragment2 = this.mAdapter.getResgisteredFragment(position);
        currentFragment2.setFragmentAlphaForOffset(positionOffset, SourceFragment.EFragmentPosition.PRIMARY);
        currentFragment2.setScaleToOffset(positionOffset, SourceFragment.EFragmentPosition.PRIMARY);
        SourceFragment previousFragment2 = this.mAdapter.getResgisteredFragment(position + 1);
        previousFragment2.setFragmentAlphaForOffset(positionOffset, SourceFragment.EFragmentPosition.SECONDARY);
        previousFragment2.setScaleToOffset(positionOffset, SourceFragment.EFragmentPosition.SECONDARY);
        currentFragment2.onOffsetChanged(positionOffset, positionOffsetPixels, this.mLeftToRight, this.mRightToLeft);
        previousFragment2.onOffsetChanged(positionOffset, -(((int) (((float) positionOffsetPixels) / positionOffset)) - positionOffsetPixels), this.mLeftToRight, this.mRightToLeft);
    }

    public void onPageSelected(int position) {
        setAlpha(position);
        PresetsManager.getInstance().setCurrentTabIndex(position % 10);
    }

    public void onPageScrollStateChanged(int state) {
        if (state == 0) {
            int position = this.mViewPager.getCurrentItem();
            this.mAdapter.getResgisteredFragment(position - 1).setFragmentAlphaForPosition(SourceFragment.EFragmentPosition.SECONDARY);
            this.mAdapter.getResgisteredFragment(position).setFragmentAlphaForPosition(SourceFragment.EFragmentPosition.PRIMARY);
            this.mAdapter.getResgisteredFragment(position + 1).setFragmentAlphaForPosition(SourceFragment.EFragmentPosition.SECONDARY);
            setAlpha(position);
        }
    }

    public boolean onTouch(View v, MotionEvent event) {
        boolean z;
        boolean z2 = true;
        switch (event.getAction()) {
            case 0:
                this.mStartX = event.getX();
                break;
            case 1:
                float endX = event.getX();
                if (endX - this.mStartX > 0.0f) {
                    z = true;
                } else {
                    z = false;
                }
                this.mLeftToRight = z;
                if (endX - this.mStartX >= 0.0f) {
                    z2 = false;
                }
                this.mRightToLeft = z2;
                break;
        }
        return false;
    }

    private void setAlpha(int position) {
        SourceFragment previousFragment = null;
        SourceFragment currentFragment = null;
        SourceFragment nextFragmentInThatDirection = null;
        if (this.mLeftToRight) {
            previousFragment = this.mAdapter.getResgisteredFragment(position + 1);
            currentFragment = this.mAdapter.getResgisteredFragment(position);
            nextFragmentInThatDirection = this.mAdapter.getResgisteredFragment(position - 1);
        } else if (this.mRightToLeft) {
            previousFragment = this.mAdapter.getResgisteredFragment(position - 1);
            currentFragment = this.mAdapter.getResgisteredFragment(position);
            nextFragmentInThatDirection = this.mAdapter.getResgisteredFragment(position + 1);
        }
        if (previousFragment != null && currentFragment != null && nextFragmentInThatDirection != null) {
            switch (currentFragment.getFragmentType()) {
                case PRESET_SOURCE_FRAGMENT:
                    previousFragment.setFadeOutAlpha(0.25f, true);
                    nextFragmentInThatDirection.setFadeOutAlpha(0.25f, true);
                    return;
                case SIMPLE_SOURCE_FRAGMENT:
                    previousFragment.setFadeOutAlpha(0.0f, true);
                    nextFragmentInThatDirection.setFadeOutAlpha(0.0f, true);
                    return;
                default:
                    return;
            }
        }
    }
}
