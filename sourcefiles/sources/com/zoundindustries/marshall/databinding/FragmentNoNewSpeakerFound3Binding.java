package com.zoundindustries.marshall.databinding;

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
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import com.zoundindustries.marshall.R;

public class FragmentNoNewSpeakerFound3Binding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final ImageView blinkingLedsImageAnimated;
    @NonNull
    public final Button buttonNo;
    @NonNull
    public final Button buttonYes;
    @NonNull
    public final ImageView knobLabels;
    private long mDirtyFlags = -1;
    @NonNull
    private final PercentRelativeLayout mboundView0;
    @NonNull
    public final TextView textView;

    static {
        sViewsWithIds.put(R.id.knobLabels, 1);
        sViewsWithIds.put(R.id.blinkingLedsImageAnimated, 2);
        sViewsWithIds.put(R.id.textView, 3);
        sViewsWithIds.put(R.id.buttonYes, 4);
        sViewsWithIds.put(R.id.buttonNo, 5);
    }

    public FragmentNoNewSpeakerFound3Binding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 0);
        Object[] bindings = mapBindings(bindingComponent, root, 6, sIncludes, sViewsWithIds);
        this.blinkingLedsImageAnimated = (ImageView) bindings[2];
        this.buttonNo = (Button) bindings[5];
        this.buttonYes = (Button) bindings[4];
        this.knobLabels = (ImageView) bindings[1];
        this.mboundView0 = (PercentRelativeLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.textView = (TextView) bindings[3];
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
    public static FragmentNoNewSpeakerFound3Binding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentNoNewSpeakerFound3Binding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (FragmentNoNewSpeakerFound3Binding) DataBindingUtil.inflate(inflater, R.layout.fragment_no_new_speaker_found_3, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static FragmentNoNewSpeakerFound3Binding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentNoNewSpeakerFound3Binding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.fragment_no_new_speaker_found_3, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static FragmentNoNewSpeakerFound3Binding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentNoNewSpeakerFound3Binding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/fragment_no_new_speaker_found_3_0".equals(view.getTag())) {
            return new FragmentNoNewSpeakerFound3Binding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
