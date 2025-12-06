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
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.zoundindustries.marshall.R;

public class ActivitySetupPresetsSetBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final FrameLayout containerLayout;
    @NonNull
    public final ImageView knobLabels;
    private long mDirtyFlags = -1;
    @NonNull
    private final LinearLayout mboundView0;
    @NonNull
    public final ImageView presetsKnob;
    @NonNull
    public final LinearLayout progressActivating;
    @NonNull
    public final TextView textViewAddingPresetsDescription;
    @NonNull
    public final TextView textViewPresetNumber;
    @NonNull
    public final TextView textViewRetrievingPresets;

    static {
        sViewsWithIds.put(R.id.containerLayout, 1);
        sViewsWithIds.put(R.id.textViewPresetNumber, 2);
        sViewsWithIds.put(R.id.textViewAddingPresetsDescription, 3);
        sViewsWithIds.put(R.id.knobLabels, 4);
        sViewsWithIds.put(R.id.presetsKnob, 5);
        sViewsWithIds.put(R.id.progressActivating, 6);
        sViewsWithIds.put(R.id.textViewRetrievingPresets, 7);
    }

    public ActivitySetupPresetsSetBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 0);
        Object[] bindings = mapBindings(bindingComponent, root, 8, sIncludes, sViewsWithIds);
        this.containerLayout = (FrameLayout) bindings[1];
        this.knobLabels = (ImageView) bindings[4];
        this.mboundView0 = (LinearLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.presetsKnob = (ImageView) bindings[5];
        this.progressActivating = (LinearLayout) bindings[6];
        this.textViewAddingPresetsDescription = (TextView) bindings[3];
        this.textViewPresetNumber = (TextView) bindings[2];
        this.textViewRetrievingPresets = (TextView) bindings[7];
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
    public static ActivitySetupPresetsSetBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupPresetsSetBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ActivitySetupPresetsSetBinding) DataBindingUtil.inflate(inflater, R.layout.activity_setup_presets_set, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ActivitySetupPresetsSetBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupPresetsSetBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.activity_setup_presets_set, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ActivitySetupPresetsSetBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupPresetsSetBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/activity_setup_presets_set_0".equals(view.getTag())) {
            return new ActivitySetupPresetsSetBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
