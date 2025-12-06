package com.zoundindustries.marshall.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.ViewDataBinding;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.percent.PercentFrameLayout;
import android.support.v4.view.ViewPager;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.widgets.CubePagerIndicator;

public class ActivityUpdateBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final CubePagerIndicator cubeIndicator;
    @NonNull
    public final LinearLayout layoutToHide;
    private long mDirtyFlags = -1;
    @NonNull
    private final PercentFrameLayout mboundView0;
    @NonNull
    public final ViewPager pager;
    @NonNull
    public final Button skipButton;

    static {
        sViewsWithIds.put(R.id.pager, 1);
        sViewsWithIds.put(R.id.layoutToHide, 2);
        sViewsWithIds.put(R.id.cubeIndicator, 3);
        sViewsWithIds.put(R.id.skipButton, 4);
    }

    public ActivityUpdateBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 0);
        Object[] bindings = mapBindings(bindingComponent, root, 5, sIncludes, sViewsWithIds);
        this.cubeIndicator = (CubePagerIndicator) bindings[3];
        this.layoutToHide = (LinearLayout) bindings[2];
        this.mboundView0 = (PercentFrameLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.pager = (ViewPager) bindings[1];
        this.skipButton = (Button) bindings[4];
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
    public static ActivityUpdateBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityUpdateBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ActivityUpdateBinding) DataBindingUtil.inflate(inflater, R.layout.activity_update, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ActivityUpdateBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityUpdateBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.activity_update, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ActivityUpdateBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityUpdateBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/activity_update_0".equals(view.getTag())) {
            return new ActivityUpdateBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
