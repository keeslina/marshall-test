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
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.apps_lib.multiroom.widgets.EditTextWithBackEvent;
import com.zoundindustries.marshall.R;

public class ActivitySetupWifiPasswordBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final Button buttonNext;
    @NonNull
    public final CheckBox checkBoxShowPassword;
    @NonNull
    public final LinearLayout focusableLayout;
    @NonNull
    public final ScrollView layoutFragmentSetupWiFiPassword;
    private long mDirtyFlags = -1;
    @NonNull
    private final LinearLayout mboundView0;
    @NonNull
    public final TextView nameOfWiFiTextView;
    @NonNull
    public final EditTextWithBackEvent passwordEditText;
    @NonNull
    public final ImageView wifiImageView;

    static {
        sViewsWithIds.put(R.id.layoutFragmentSetupWiFiPassword, 1);
        sViewsWithIds.put(R.id.focusableLayout, 2);
        sViewsWithIds.put(R.id.wifiImageView, 3);
        sViewsWithIds.put(R.id.nameOfWiFiTextView, 4);
        sViewsWithIds.put(R.id.passwordEditText, 5);
        sViewsWithIds.put(R.id.checkBoxShowPassword, 6);
        sViewsWithIds.put(R.id.buttonNext, 7);
    }

    public ActivitySetupWifiPasswordBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 0);
        Object[] bindings = mapBindings(bindingComponent, root, 8, sIncludes, sViewsWithIds);
        this.buttonNext = (Button) bindings[7];
        this.checkBoxShowPassword = (CheckBox) bindings[6];
        this.focusableLayout = (LinearLayout) bindings[2];
        this.layoutFragmentSetupWiFiPassword = (ScrollView) bindings[1];
        this.mboundView0 = (LinearLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.nameOfWiFiTextView = (TextView) bindings[4];
        this.passwordEditText = (EditTextWithBackEvent) bindings[5];
        this.wifiImageView = (ImageView) bindings[3];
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
    public static ActivitySetupWifiPasswordBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupWifiPasswordBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ActivitySetupWifiPasswordBinding) DataBindingUtil.inflate(inflater, R.layout.activity_setup_wifi_password, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ActivitySetupWifiPasswordBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupWifiPasswordBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.activity_setup_wifi_password, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ActivitySetupWifiPasswordBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupWifiPasswordBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/activity_setup_wifi_password_0".equals(view.getTag())) {
            return new ActivitySetupWifiPasswordBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
