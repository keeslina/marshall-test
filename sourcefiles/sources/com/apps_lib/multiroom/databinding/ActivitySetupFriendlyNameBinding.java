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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.apps_lib.multiroom.widgets.EditTextWithBackEvent;
import com.zoundindustries.marshall.R;

public class ActivitySetupFriendlyNameBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final Button buttonNext;
    @NonNull
    public final EditTextWithBackEvent editTextFriendlyName;
    @NonNull
    public final LinearLayout focusableLayout;
    private long mDirtyFlags = -1;
    @NonNull
    public final ProgressBar progressBarRetrievingFriendlyName;
    @NonNull
    public final ImageView speakerImageView;
    @NonNull
    public final TextView textViewRetrievingFriendlyName;

    static {
        sViewsWithIds.put(R.id.speakerImageView, 1);
        sViewsWithIds.put(R.id.editTextFriendlyName, 2);
        sViewsWithIds.put(R.id.textViewRetrievingFriendlyName, 3);
        sViewsWithIds.put(R.id.progressBarRetrievingFriendlyName, 4);
        sViewsWithIds.put(R.id.buttonNext, 5);
    }

    public ActivitySetupFriendlyNameBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 0);
        Object[] bindings = mapBindings(bindingComponent, root, 6, sIncludes, sViewsWithIds);
        this.buttonNext = (Button) bindings[5];
        this.editTextFriendlyName = (EditTextWithBackEvent) bindings[2];
        this.focusableLayout = (LinearLayout) bindings[0];
        this.focusableLayout.setTag((Object) null);
        this.progressBarRetrievingFriendlyName = (ProgressBar) bindings[4];
        this.speakerImageView = (ImageView) bindings[1];
        this.textViewRetrievingFriendlyName = (TextView) bindings[3];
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
    public static ActivitySetupFriendlyNameBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupFriendlyNameBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ActivitySetupFriendlyNameBinding) DataBindingUtil.inflate(inflater, R.layout.activity_setup_friendly_name, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ActivitySetupFriendlyNameBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupFriendlyNameBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.activity_setup_friendly_name, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ActivitySetupFriendlyNameBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupFriendlyNameBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/activity_setup_friendly_name_0".equals(view.getTag())) {
            return new ActivitySetupFriendlyNameBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
