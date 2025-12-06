package com.sothree.slidinguppanel;

import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.ListView;
import android.widget.ScrollView;

public class ScrollableViewHelper {
    public int getScrollableViewScrollPosition(View scrollableView, boolean isSlidingUp) {
        if (scrollableView == null) {
            return 0;
        }
        if (scrollableView instanceof ScrollView) {
            if (isSlidingUp) {
                return scrollableView.getScrollY();
            }
            ScrollView sv = (ScrollView) scrollableView;
            return sv.getChildAt(0).getBottom() - (sv.getHeight() + sv.getScrollY());
        } else if ((scrollableView instanceof ListView) && ((ListView) scrollableView).getChildCount() > 0) {
            ListView lv = (ListView) scrollableView;
            if (lv.getAdapter() == null) {
                return 0;
            }
            if (isSlidingUp) {
                View firstChild = lv.getChildAt(0);
                return (lv.getFirstVisiblePosition() * firstChild.getHeight()) - firstChild.getTop();
            }
            View lastChild = lv.getChildAt(lv.getChildCount() - 1);
            return ((((lv.getAdapter().getCount() - lv.getLastVisiblePosition()) - 1) * lastChild.getHeight()) + lastChild.getBottom()) - lv.getBottom();
        } else if (!(scrollableView instanceof RecyclerView) || ((RecyclerView) scrollableView).getChildCount() <= 0) {
            return 0;
        } else {
            RecyclerView rv = (RecyclerView) scrollableView;
            RecyclerView.LayoutManager lm = rv.getLayoutManager();
            if (rv.getAdapter() == null) {
                return 0;
            }
            if (isSlidingUp) {
                View firstChild2 = rv.getChildAt(0);
                return (rv.getChildLayoutPosition(firstChild2) * lm.getDecoratedMeasuredHeight(firstChild2)) - lm.getDecoratedTop(firstChild2);
            }
            View lastChild2 = rv.getChildAt(rv.getChildCount() - 1);
            return (((rv.getAdapter().getItemCount() - 1) * lm.getDecoratedMeasuredHeight(lastChild2)) + lm.getDecoratedBottom(lastChild2)) - rv.getBottom();
        }
    }
}
