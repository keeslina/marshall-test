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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.zoundindustries.marshall.R;

public class ActivitySetupFinalizingBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final PercentRelativeLayout layoutFinalizingSetup;
    private long mDirtyFlags = -1;
    @NonNull
    private final LinearLayout mboundView0;
    @NonNull
    public final TextView settingUpAudioSystemTextView;
    @NonNull
    public final ProgressBar setupProgressBar;
    @NonNull
    public final ImageView speakerImageView;
    @NonNull
    public final TextView textSetupStatus;

    static {
        sViewsWithIds.put(R.id.layoutFinalizingSetup, 1);
        sViewsWithIds.put(R.id.speakerImageView, 2);
        sViewsWithIds.put(R.id.settingUpAudioSystemTextView, 3);
        sViewsWithIds.put(R.id.textSetupStatus, 4);
        sViewsWithIds.put(R.id.setupProgressBar, 5);
    }

    public ActivitySetupFinalizingBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 0);
        Object[] bindings = mapBindings(bindingComponent, root, 6, sIncludes, sViewsWithIds);
        this.layoutFinalizingSetup = (PercentRelativeLayout) bindings[1];
        this.mboundView0 = (LinearLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.settingUpAudioSystemTextView = (TextView) bindings[3];
        this.setupProgressBar = (ProgressBar) bindings[5];
        this.speakerImageView = (ImageView) bindings[2];
        this.textSetupStatus = (TextView) bindings[4];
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
    public static ActivitySetupFinalizingBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupFinalizingBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ActivitySetupFinalizingBinding) DataBindingUtil.inflate(inflater, R.layout.activity_setup_finalizing, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ActivitySetupFinalizingBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupFinalizingBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.activity_setup_finalizing, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ActivitySetupFinalizingBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupFinalizingBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/activity_setup_finalizing_0".equals(view.getTag())) {
            return new ActivitySetupFinalizingBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
