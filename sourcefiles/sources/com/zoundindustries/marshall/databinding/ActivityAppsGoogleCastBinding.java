package com.zoundindustries.marshall.databinding;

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
import android.widget.ImageView;
import android.widget.LinearLayout;
import com.zoundindustries.marshall.R;

public class ActivityAppsGoogleCastBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final LinearLayout appsLayout;
    @NonNull
    public final Button buttonCancel;
    @NonNull
    public final Button buttonFindCastApps;
    @NonNull
    public final LinearLayout firstAppLayout;
    @NonNull
    public final ImageView googleCastImageView;
    private long mDirtyFlags = -1;
    @NonNull
    private final LinearLayout mboundView0;
    @NonNull
    public final LinearLayout secondAppLayout;
    @NonNull
    public final LinearLayout thirdAppLayout;

    static {
        sViewsWithIds.put(R.id.googleCastImageView, 1);
        sViewsWithIds.put(R.id.appsLayout, 2);
        sViewsWithIds.put(R.id.firstAppLayout, 3);
        sViewsWithIds.put(R.id.secondAppLayout, 4);
        sViewsWithIds.put(R.id.thirdAppLayout, 5);
        sViewsWithIds.put(R.id.buttonFindCastApps, 6);
        sViewsWithIds.put(R.id.buttonCancel, 7);
    }

    public ActivityAppsGoogleCastBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 0);
        Object[] bindings = mapBindings(bindingComponent, root, 8, sIncludes, sViewsWithIds);
        this.appsLayout = (LinearLayout) bindings[2];
        this.buttonCancel = (Button) bindings[7];
        this.buttonFindCastApps = (Button) bindings[6];
        this.firstAppLayout = (LinearLayout) bindings[3];
        this.googleCastImageView = (ImageView) bindings[1];
        this.mboundView0 = (LinearLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.secondAppLayout = (LinearLayout) bindings[4];
        this.thirdAppLayout = (LinearLayout) bindings[5];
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
    public static ActivityAppsGoogleCastBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityAppsGoogleCastBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ActivityAppsGoogleCastBinding) DataBindingUtil.inflate(inflater, R.layout.activity_apps_google_cast, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ActivityAppsGoogleCastBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityAppsGoogleCastBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.activity_apps_google_cast, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ActivityAppsGoogleCastBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityAppsGoogleCastBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/activity_apps_google_cast_0".equals(view.getTag())) {
            return new ActivityAppsGoogleCastBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
