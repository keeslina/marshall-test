package com.zoundindustries.marshall.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.ViewDataBinding;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v7.widget.RecyclerView;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.ToggleButton;
import com.zoundindustries.marshall.R;

public class ActivityVolumeBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final RelativeLayout actionBar;
    @NonNull
    public final RecyclerView listVolume;
    private long mDirtyFlags = -1;
    @NonNull
    public final ToggleButton muteAllToggleButton;
    @NonNull
    public final RelativeLayout rootView;
    @NonNull
    public final ImageButton upButton;

    static {
        sViewsWithIds.put(R.id.actionBar, 1);
        sViewsWithIds.put(R.id.muteAllToggleButton, 2);
        sViewsWithIds.put(R.id.upButton, 3);
        sViewsWithIds.put(R.id.listVolume, 4);
    }

    public ActivityVolumeBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 0);
        Object[] bindings = mapBindings(bindingComponent, root, 5, sIncludes, sViewsWithIds);
        this.actionBar = (RelativeLayout) bindings[1];
        this.listVolume = (RecyclerView) bindings[4];
        this.muteAllToggleButton = (ToggleButton) bindings[2];
        this.rootView = (RelativeLayout) bindings[0];
        this.rootView.setTag((Object) null);
        this.upButton = (ImageButton) bindings[3];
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
    public static ActivityVolumeBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityVolumeBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ActivityVolumeBinding) DataBindingUtil.inflate(inflater, R.layout.activity_volume, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ActivityVolumeBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityVolumeBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.activity_volume, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ActivityVolumeBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityVolumeBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/activity_volume_0".equals(view.getTag())) {
            return new ActivityVolumeBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
