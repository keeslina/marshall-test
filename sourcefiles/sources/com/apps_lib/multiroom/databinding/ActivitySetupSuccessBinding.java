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
import android.widget.TextView;
import com.zoundindustries.marshall.R;

public class ActivitySetupSuccessBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final Button buttonSkip;
    @NonNull
    public final Button goToCloudTutorialButton;
    private long mDirtyFlags = -1;
    @NonNull
    private final LinearLayout mboundView0;
    @NonNull
    public final TextView nameOfSpeakerTextView;
    @NonNull
    public final ImageView speakerImageView;
    @NonNull
    public final TextView textSayHello;

    static {
        sViewsWithIds.put(R.id.speakerImageView, 1);
        sViewsWithIds.put(R.id.textSayHello, 2);
        sViewsWithIds.put(R.id.nameOfSpeakerTextView, 3);
        sViewsWithIds.put(R.id.goToCloudTutorialButton, 4);
        sViewsWithIds.put(R.id.buttonSkip, 5);
    }

    public ActivitySetupSuccessBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 0);
        Object[] bindings = mapBindings(bindingComponent, root, 6, sIncludes, sViewsWithIds);
        this.buttonSkip = (Button) bindings[5];
        this.goToCloudTutorialButton = (Button) bindings[4];
        this.mboundView0 = (LinearLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.nameOfSpeakerTextView = (TextView) bindings[3];
        this.speakerImageView = (ImageView) bindings[1];
        this.textSayHello = (TextView) bindings[2];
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
    public static ActivitySetupSuccessBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupSuccessBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ActivitySetupSuccessBinding) DataBindingUtil.inflate(inflater, R.layout.activity_setup_success, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ActivitySetupSuccessBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupSuccessBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.activity_setup_success, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ActivitySetupSuccessBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupSuccessBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/activity_setup_success_0".equals(view.getTag())) {
            return new ActivitySetupSuccessBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
