package com.zoundindustries.marshall.source;

import android.view.View;
import com.apps_lib.multiroom.source.SourceFragment;

public abstract class SimpleSourceFragment extends SourceFragment implements IActiveStatusProvider {
    private boolean mIsActive = true;

    public void setFragmentAlphaForOffset(float currentOffset, SourceFragment.EFragmentPosition fragmentPosition) {
        float layoutAlpha;
        View rootView = getView();
        if (rootView != null) {
            if (fragmentPosition == SourceFragment.EFragmentPosition.PRIMARY) {
                layoutAlpha = 1.0f - (currentOffset * 1.0f);
            } else {
                layoutAlpha = currentOffset * 1.0f;
            }
            if (layoutAlpha < 0.75f) {
                setViewClickable(false);
                this.mIsActive = false;
            } else {
                setViewClickable(true);
                this.mIsActive = true;
            }
            rootView.setAlpha(layoutAlpha);
            changeViewVisibilityIfNeeded(rootView);
            rootView.invalidate();
        }
    }

    public void setFragmentAlphaForPosition(SourceFragment.EFragmentPosition fragmentPosition) {
        View rootView = getView();
        if (rootView != null) {
            switch (fragmentPosition) {
                case PRIMARY:
                    rootView.setAlpha(1.0f);
                    setViewClickable(true);
                    this.mIsActive = true;
                    break;
                case SECONDARY:
                    rootView.setAlpha(0.0f);
                    setViewClickable(false);
                    this.mIsActive = false;
                    break;
            }
            changeViewVisibilityIfNeeded(rootView);
        }
    }

    public void setFadeOutAlpha(float fadeOutAlpha, boolean adjustAlphaIfNeeded) {
    }

    public SourceFragment.ESourceFragmentType getFragmentType() {
        return SourceFragment.ESourceFragmentType.SIMPLE_SOURCE_FRAGMENT;
    }

    public final boolean isActive() {
        return this.mIsActive;
    }

    public void onOffsetChanged(float offset, int offsetPixel, boolean leftToRight, boolean rightToLeft) {
    }

    public final void setScaleToOffset(float currentOffset, SourceFragment.EFragmentPosition fragmentPosition) {
    }
}
