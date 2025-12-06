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
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.zoundindustries.marshall.R;

public class ListItemSettingsActivitySoloMultiBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final RelativeLayout containerLayout;
    private long mDirtyFlags = -1;
    @NonNull
    public final ImageView nextIcon;
    @NonNull
    public final TextView titleTextView;

    static {
        sViewsWithIds.put(R.id.titleTextView, 1);
        sViewsWithIds.put(R.id.nextIcon, 2);
    }

    public ListItemSettingsActivitySoloMultiBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 0);
        Object[] bindings = mapBindings(bindingComponent, root, 3, sIncludes, sViewsWithIds);
        this.containerLayout = (RelativeLayout) bindings[0];
        this.containerLayout.setTag((Object) null);
        this.nextIcon = (ImageView) bindings[2];
        this.titleTextView = (TextView) bindings[1];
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
    public static ListItemSettingsActivitySoloMultiBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ListItemSettingsActivitySoloMultiBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ListItemSettingsActivitySoloMultiBinding) DataBindingUtil.inflate(inflater, R.layout.list_item_settings_activity_solo_multi, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ListItemSettingsActivitySoloMultiBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ListItemSettingsActivitySoloMultiBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.list_item_settings_activity_solo_multi, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ListItemSettingsActivitySoloMultiBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ListItemSettingsActivitySoloMultiBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/list_item_settings_activity_solo_multi_0".equals(view.getTag())) {
            return new ListItemSettingsActivitySoloMultiBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
