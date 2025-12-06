package com.zoundindustries.marshall.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.ViewDataBinding;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.view.ViewPager;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import com.apps_lib.multiroom.widgets.TabsViewPager;
import com.sothree.slidinguppanel.SlidingUpPanelLayout;
import com.zoundindustries.marshall.R;

public class ActivitySourcesBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final LinearLayout footerFragmentContainer;
    private long mDirtyFlags = -1;
    @NonNull
    private final LinearLayout mboundView1;
    @NonNull
    public final LinearLayout nowPlayingContainer;
    @NonNull
    public final SlidingUpPanelLayout slidingLayout;
    @NonNull
    public final TabsViewPager sourceTabsViewPager;
    @NonNull
    public final ViewPager sourcesViewPager;

    static {
        sViewsWithIds.put(R.id.sourceTabsViewPager, 2);
        sViewsWithIds.put(R.id.sourcesViewPager, 3);
        sViewsWithIds.put(R.id.footerFragmentContainer, 4);
        sViewsWithIds.put(R.id.nowPlayingContainer, 5);
    }

    public ActivitySourcesBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 0);
        Object[] bindings = mapBindings(bindingComponent, root, 6, sIncludes, sViewsWithIds);
        this.footerFragmentContainer = (LinearLayout) bindings[4];
        this.mboundView1 = (LinearLayout) bindings[1];
        this.mboundView1.setTag((Object) null);
        this.nowPlayingContainer = (LinearLayout) bindings[5];
        this.slidingLayout = (SlidingUpPanelLayout) bindings[0];
        this.slidingLayout.setTag((Object) null);
        this.sourceTabsViewPager = (TabsViewPager) bindings[2];
        this.sourcesViewPager = (ViewPager) bindings[3];
        setRootTag(root);
        invalidateAll();
    }

    public void invalidateAll() {
        synchronized (this) {
            this.mDirtyFlags = 1;
        }
        requestRebind();
    }

    public boolean hasPendingBindings() {
        synchronized (this) {
            if (this.mDirtyFlags != 0) {
                return true;
            }
            return false;
        }
    }

    public boolean setVariable(int variableId, @Nullable Object variable) {
        return true;
    }

    /* access modifiers changed from: protected */
    public boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        return false;
    }

    /* access modifiers changed from: protected */
    public void executeBindings() {
        synchronized (this) {
            long dirtyFlags = this.mDirtyFlags;
            this.mDirtyFlags = 0;
        }
    }

    @NonNull
    public static ActivitySourcesBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySourcesBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ActivitySourcesBinding) DataBindingUtil.inflate(inflater, R.layout.activity_sources, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ActivitySourcesBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySourcesBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.activity_sources, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ActivitySourcesBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySourcesBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/activity_sources_0".equals(view.getTag())) {
            return new ActivitySourcesBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
