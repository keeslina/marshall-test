package com.zoundindustries.marshall.source;

import android.animation.ArgbEvaluator;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.support.v4.view.PagerAdapter;
import android.support.v4.view.ViewPager;
import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import com.apps_lib.multiroom.source.SourcesRegistry;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import com.zoundindustries.marshall.R;

class SourceTabsAdapter extends PagerAdapter implements ViewPager.OnPageChangeListener {
    private static float PRIMARY_ITEM_SCALE = 0.8f;
    private static float SECONDARY_ITEM_SCALE = 0.5f;
    private static Integer[] colors = {Integer.valueOf(Color.argb(0, 255, 255, 255)), Integer.valueOf(Color.argb(255, 173, 145, 92))};
    private ArgbEvaluator mArgbEvaluator;
    private Context mContext;
    private SparseArray<View> sparseArray = new SparseArray<>();

    SourceTabsAdapter(Context context) {
        this.mContext = context;
        this.mArgbEvaluator = new ArgbEvaluator();
    }

    public int getCount() {
        return SourcesRegistry.getInstance().getTotalPageNumbers();
    }

    public boolean isViewFromObject(View view, Object object) {
        return view == object;
    }

    public Object instantiateItem(ViewGroup container, int position) {
        int virtualPosition = SourcesRegistry.getInstance().getVirtualPosition(position);
        View view = LayoutInflater.from(this.mContext).inflate(R.layout.tabs_layout, container, false);
        try {
            ((ImageView) view).setImageResource(SourcesRegistry.getInstance().getResourceIdBasedOnVirtualPosition(virtualPosition));
        } catch (Resources.NotFoundException e) {
            ThrowableExtension.printStackTrace(e);
        }
        this.sparseArray.put(virtualPosition, view);
        container.addView(view);
        return view;
    }

    public void destroyItem(ViewGroup container, int position, Object object) {
        this.sparseArray.delete(SourcesRegistry.getInstance().getVirtualPosition(position));
        container.removeView((View) object);
    }

    public float getPageWidth(int position) {
        return 1.0f;
    }

    public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
        int virtualPosition = SourcesRegistry.getInstance().getVirtualPosition(position);
        adjustViewToOffset(this.sparseArray.get(virtualPosition), positionOffset, true);
        adjustViewToOffset(this.sparseArray.get(virtualPosition + 1 == SourcesRegistry.getInstance().getPageCount() ? 0 : virtualPosition + 1), positionOffset, false);
    }

    public void onPageSelected(int position) {
        View view = this.sparseArray.get(SourcesRegistry.getInstance().getVirtualPosition(position));
        if (view != null) {
            view.setScaleX(PRIMARY_ITEM_SCALE);
            view.setScaleY(PRIMARY_ITEM_SCALE);
        }
    }

    public void onPageScrollStateChanged(int state) {
    }

    private void adjustViewToOffset(View view, float positionOffset, boolean isPrimary) {
        float scale;
        if (view != null) {
            if (isPrimary) {
                scale = PRIMARY_ITEM_SCALE - positionOffset;
            } else {
                scale = positionOffset <= PRIMARY_ITEM_SCALE ? positionOffset : PRIMARY_ITEM_SCALE;
            }
            if (scale > SECONDARY_ITEM_SCALE) {
                view.setScaleX(scale);
                view.setScaleY(scale);
            } else {
                view.setScaleX(SECONDARY_ITEM_SCALE);
                view.setScaleY(SECONDARY_ITEM_SCALE);
            }
            changeColorFilter(view, positionOffset, isPrimary);
        }
    }

    private void changeColorFilter(View view, float positionOffset, boolean isPrimary) {
        int color;
        if (view != null) {
            if (isPrimary) {
                color = ((Integer) this.mArgbEvaluator.evaluate(positionOffset, colors[1], colors[0])).intValue();
            } else {
                color = ((Integer) this.mArgbEvaluator.evaluate(positionOffset, colors[0], colors[1])).intValue();
            }
            ImageView imageView = (ImageView) view;
            imageView.getDrawable().clearColorFilter();
            imageView.getDrawable().setColorFilter(color, PorterDuff.Mode.SRC_ATOP);
        }
    }
}
