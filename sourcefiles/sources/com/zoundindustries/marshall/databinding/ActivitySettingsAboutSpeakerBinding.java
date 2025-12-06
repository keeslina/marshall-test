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
import android.widget.LinearLayout;
import android.widget.TextView;
import com.zoundindustries.marshall.R;

public class ActivitySettingsAboutSpeakerBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final Button buttonUpdate;
    @NonNull
    public final TextView firmwareVersionTextView;
    @NonNull
    public final TextView googleCastVersionTextView;
    private long mDirtyFlags = -1;
    @NonNull
    private final LinearLayout mboundView0;
    @NonNull
    public final TextView speakerIpTextView;
    @NonNull
    public final TextView speakerMACTextView;
    @NonNull
    public final TextView speakerModelTextView;
    @NonNull
    public final TextView speakerNameTextView;
    @NonNull
    public final TextView wifiNetworkNameTextView;

    static {
        sViewsWithIds.put(R.id.speakerNameTextView, 1);
        sViewsWithIds.put(R.id.speakerModelTextView, 2);
        sViewsWithIds.put(R.id.wifiNetworkNameTextView, 3);
        sViewsWithIds.put(R.id.speakerIpTextView, 4);
        sViewsWithIds.put(R.id.speakerMACTextView, 5);
        sViewsWithIds.put(R.id.firmwareVersionTextView, 6);
        sViewsWithIds.put(R.id.googleCastVersionTextView, 7);
        sViewsWithIds.put(R.id.buttonUpdate, 8);
    }

    public ActivitySettingsAboutSpeakerBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 0);
        Object[] bindings = mapBindings(bindingComponent, root, 9, sIncludes, sViewsWithIds);
        this.buttonUpdate = (Button) bindings[8];
        this.firmwareVersionTextView = (TextView) bindings[6];
        this.googleCastVersionTextView = (TextView) bindings[7];
        this.mboundView0 = (LinearLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.speakerIpTextView = (TextView) bindings[4];
        this.speakerMACTextView = (TextView) bindings[5];
        this.speakerModelTextView = (TextView) bindings[2];
        this.speakerNameTextView = (TextView) bindings[1];
        this.wifiNetworkNameTextView = (TextView) bindings[3];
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
    public static ActivitySettingsAboutSpeakerBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySettingsAboutSpeakerBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ActivitySettingsAboutSpeakerBinding) DataBindingUtil.inflate(inflater, R.layout.activity_settings_about_speaker, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ActivitySettingsAboutSpeakerBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySettingsAboutSpeakerBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.activity_settings_about_speaker, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ActivitySettingsAboutSpeakerBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySettingsAboutSpeakerBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/activity_settings_about_speaker_0".equals(view.getTag())) {
            return new ActivitySettingsAboutSpeakerBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
