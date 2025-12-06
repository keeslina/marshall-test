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
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.ToggleButton;
import com.zoundindustries.marshall.R;

public class ActivitySetupPresetsChooseTypeBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final Button buttonSelect;
    @NonNull
    public final Button buttonSkip;
    @NonNull
    public final ToggleButton internetRadioToggleButton;
    @NonNull
    public final TextView irRadioTextDescription;
    @NonNull
    public final TextView irRadioTextTitle;
    private long mDirtyFlags = -1;
    @NonNull
    private final LinearLayout mboundView0;
    @NonNull
    public final RelativeLayout relative1;
    @NonNull
    public final TextView setupPresetsChooseQuestion;
    @NonNull
    public final ScrollView setupPresetsChooseQuestionContainer;
    @NonNull
    public final RelativeLayout spotifyRadioButtonLayout;
    @NonNull
    public final TextView spotifyRadioTextDescription;
    @NonNull
    public final ImageView spotifyRadioTextTitle;
    @NonNull
    public final ToggleButton spotifyToggleButton;

    static {
        sViewsWithIds.put(R.id.setup_presets_choose_question_container, 1);
        sViewsWithIds.put(R.id.setup_presets_choose_question, 2);
        sViewsWithIds.put(R.id.relative1, 3);
        sViewsWithIds.put(R.id.spotifyRadioButtonLayout, 4);
        sViewsWithIds.put(R.id.spotifyToggleButton, 5);
        sViewsWithIds.put(R.id.spotifyRadioTextTitle, 6);
        sViewsWithIds.put(R.id.spotifyRadioTextDescription, 7);
        sViewsWithIds.put(R.id.internetRadioToggleButton, 8);
        sViewsWithIds.put(R.id.irRadioTextTitle, 9);
        sViewsWithIds.put(R.id.irRadioTextDescription, 10);
        sViewsWithIds.put(R.id.buttonSelect, 11);
        sViewsWithIds.put(R.id.buttonSkip, 12);
    }

    public ActivitySetupPresetsChooseTypeBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 0);
        Object[] bindings = mapBindings(bindingComponent, root, 13, sIncludes, sViewsWithIds);
        this.buttonSelect = (Button) bindings[11];
        this.buttonSkip = (Button) bindings[12];
        this.internetRadioToggleButton = (ToggleButton) bindings[8];
        this.irRadioTextDescription = (TextView) bindings[10];
        this.irRadioTextTitle = (TextView) bindings[9];
        this.mboundView0 = (LinearLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.relative1 = (RelativeLayout) bindings[3];
        this.setupPresetsChooseQuestion = (TextView) bindings[2];
        this.setupPresetsChooseQuestionContainer = (ScrollView) bindings[1];
        this.spotifyRadioButtonLayout = (RelativeLayout) bindings[4];
        this.spotifyRadioTextDescription = (TextView) bindings[7];
        this.spotifyRadioTextTitle = (ImageView) bindings[6];
        this.spotifyToggleButton = (ToggleButton) bindings[5];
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
    public static ActivitySetupPresetsChooseTypeBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupPresetsChooseTypeBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ActivitySetupPresetsChooseTypeBinding) DataBindingUtil.inflate(inflater, R.layout.activity_setup_presets_choose_type, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ActivitySetupPresetsChooseTypeBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupPresetsChooseTypeBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.activity_setup_presets_choose_type, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ActivitySetupPresetsChooseTypeBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupPresetsChooseTypeBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/activity_setup_presets_choose_type_0".equals(view.getTag())) {
            return new ActivitySetupPresetsChooseTypeBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
