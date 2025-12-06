package com.apps_lib.multiroom.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.ViewDataBinding;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.zoundindustries.marshall.R;

public class ActivityTroubleshootingBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final Button buttonCancel;
    @NonNull
    public final Button buttonContactSupport;
    @NonNull
    public final Button buttonRestartApp;
    private long mDirtyFlags = -1;
    @NonNull
    private final LinearLayout mboundView0;
    @NonNull
    public final TextView titleView;
    @NonNull
    public final TextView tvContent1;
    @NonNull
    public final TextView tvContent2;

    static {
        sViewsWithIds.put(R.id.titleView, 1);
        sViewsWithIds.put(R.id.tvContent1, 2);
        sViewsWithIds.put(R.id.tvContent2, 3);
        sViewsWithIds.put(R.id.buttonRestartApp, 4);
        sViewsWithIds.put(R.id.buttonContactSupport, 5);
        sViewsWithIds.put(R.id.buttonCancel, 6);
    }

    public ActivityTroubleshootingBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 0);
        Object[] bindings = mapBindings(bindingComponent, root, 7, sIncludes, sViewsWithIds);
        this.buttonCancel = (Button) bindings[6];
        this.buttonContactSupport = (Button) bindings[5];
        this.buttonRestartApp = (Button) bindings[4];
        this.mboundView0 = (LinearLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.titleView = (TextView) bindings[1];
        this.tvContent1 = (TextView) bindings[2];
        this.tvContent2 = (TextView) bindings[3];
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
    public static ActivityTroubleshootingBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityTroubleshootingBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ActivityTroubleshootingBinding) DataBindingUtil.inflate(inflater, R.layout.activity_troubleshooting, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ActivityTroubleshootingBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityTroubleshootingBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.activity_troubleshooting, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ActivityTroubleshootingBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityTroubleshootingBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/activity_troubleshooting_0".equals(view.getTag())) {
            return new ActivityTroubleshootingBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
