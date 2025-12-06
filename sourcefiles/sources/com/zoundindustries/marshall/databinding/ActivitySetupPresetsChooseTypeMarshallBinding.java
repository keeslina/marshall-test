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
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.kyleduo.switchbutton.SwitchButton;
import com.zoundindustries.marshall.R;

public class ActivitySetupPresetsChooseTypeMarshallBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final Button buttonSelect;
    @NonNull
    public final Button buttonSkip;
    @NonNull
    public final TextView internetRadioText;
    @NonNull
    public final SwitchButton internetRadioToggleButton;
    @NonNull
    public final TextView irDescription;
    @NonNull
    public final RelativeLayout irLayout;
    private long mDirtyFlags = -1;
    @NonNull
    private final LinearLayout mboundView0;
    @NonNull
    public final TextView populatePresetsText;
    @NonNull
    public final TextView presetText;
    @NonNull
    public final TextView signUpSpotify;
    @NonNull
    public final TextView spotifyDescription;
    @NonNull
    public final ImageView spotifyIconWithText;
    @NonNull
    public final RelativeLayout spotifyLayout;
    @NonNull
    public final LinearLayout spotifySignupLayout;
    @NonNull
    public final SwitchButton spotifyToggleButton;

    static {
        sViewsWithIds.put(R.id.populatePresetsText, 1);
        sViewsWithIds.put(R.id.spotifyIconWithText, 2);
        sViewsWithIds.put(R.id.spotifyToggleButton, 3);
        sViewsWithIds.put(R.id.spotifyLayout, 4);
        sViewsWithIds.put(R.id.spotifyDescription, 5);
        sViewsWithIds.put(R.id.internetRadioText, 6);
        sViewsWithIds.put(R.id.internetRadioToggleButton, 7);
        sViewsWithIds.put(R.id.irLayout, 8);
        sViewsWithIds.put(R.id.irDescription, 9);
        sViewsWithIds.put(R.id.presetText, 10);
        sViewsWithIds.put(R.id.spotifySignupLayout, 11);
        sViewsWithIds.put(R.id.signUpSpotify, 12);
        sViewsWithIds.put(R.id.buttonSelect, 13);
        sViewsWithIds.put(R.id.buttonSkip, 14);
    }

    public ActivitySetupPresetsChooseTypeMarshallBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 0);
        Object[] bindings = mapBindings(bindingComponent, root, 15, sIncludes, sViewsWithIds);
        this.buttonSelect = (Button) bindings[13];
        this.buttonSkip = (Button) bindings[14];
        this.internetRadioText = (TextView) bindings[6];
        this.internetRadioToggleButton = (SwitchButton) bindings[7];
        this.irDescription = (TextView) bindings[9];
        this.irLayout = (RelativeLayout) bindings[8];
        this.mboundView0 = (LinearLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.populatePresetsText = (TextView) bindings[1];
        this.presetText = (TextView) bindings[10];
        this.signUpSpotify = (TextView) bindings[12];
        this.spotifyDescription = (TextView) bindings[5];
        this.spotifyIconWithText = (ImageView) bindings[2];
        this.spotifyLayout = (RelativeLayout) bindings[4];
        this.spotifySignupLayout = (LinearLayout) bindings[11];
        this.spotifyToggleButton = (SwitchButton) bindings[3];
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
    public static ActivitySetupPresetsChooseTypeMarshallBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupPresetsChooseTypeMarshallBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ActivitySetupPresetsChooseTypeMarshallBinding) DataBindingUtil.inflate(inflater, R.layout.activity_setup_presets_choose_type_marshall, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ActivitySetupPresetsChooseTypeMarshallBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupPresetsChooseTypeMarshallBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.activity_setup_presets_choose_type_marshall, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ActivitySetupPresetsChooseTypeMarshallBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupPresetsChooseTypeMarshallBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/activity_setup_presets_choose_type_marshall_0".equals(view.getTag())) {
            return new ActivitySetupPresetsChooseTypeMarshallBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
