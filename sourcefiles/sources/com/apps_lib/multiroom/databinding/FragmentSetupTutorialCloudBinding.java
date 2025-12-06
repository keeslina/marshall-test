package com.apps_lib.multiroom.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.ViewDataBinding;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.percent.PercentRelativeLayout;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.zoundindustries.marshall.R;

public class FragmentSetupTutorialCloudBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final PercentRelativeLayout cloudIconsLayout;
    @NonNull
    public final LinearLayout firstAppLayout;
    private long mDirtyFlags = -1;
    @NonNull
    private final PercentRelativeLayout mboundView0;
    @NonNull
    public final LinearLayout secondAppLayout;
    @NonNull
    public final LinearLayout thirdAppLayout;
    @NonNull
    public final TextView topTextView;

    static {
        sViewsWithIds.put(R.id.topTextView, 1);
        sViewsWithIds.put(R.id.cloudIconsLayout, 2);
        sViewsWithIds.put(R.id.firstAppLayout, 3);
        sViewsWithIds.put(R.id.secondAppLayout, 4);
        sViewsWithIds.put(R.id.thirdAppLayout, 5);
    }

    public FragmentSetupTutorialCloudBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 0);
        Object[] bindings = mapBindings(bindingComponent, root, 6, sIncludes, sViewsWithIds);
        this.cloudIconsLayout = (PercentRelativeLayout) bindings[2];
        this.firstAppLayout = (LinearLayout) bindings[3];
        this.mboundView0 = (PercentRelativeLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.secondAppLayout = (LinearLayout) bindings[4];
        this.thirdAppLayout = (LinearLayout) bindings[5];
        this.topTextView = (TextView) bindings[1];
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
    public static FragmentSetupTutorialCloudBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentSetupTutorialCloudBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (FragmentSetupTutorialCloudBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_setup_tutorial_cloud, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static FragmentSetupTutorialCloudBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentSetupTutorialCloudBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.fragment_setup_tutorial_cloud, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static FragmentSetupTutorialCloudBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentSetupTutorialCloudBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/fragment_setup_tutorial_cloud_0".equals(view.getTag())) {
            return new FragmentSetupTutorialCloudBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
