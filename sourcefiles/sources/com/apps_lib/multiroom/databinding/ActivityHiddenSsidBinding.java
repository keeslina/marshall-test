package com.apps_lib.multiroom.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.Observable;
import android.databinding.ObservableField;
import android.databinding.ViewDataBinding;
import android.databinding.adapters.TextViewBindingAdapter;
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
import android.widget.TextView;
import com.apps_lib.multiroom.setup.normalSetup.HiddenSSIDViewModel;
import com.apps_lib.multiroom.widgets.EditTextWithBackEvent;
import com.zoundindustries.marshall.R;

public class ActivityHiddenSsidBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final EditTextWithBackEvent authType;
    @NonNull
    public final Button buttonConnect;
    @NonNull
    public final LinearLayout dhcpLayout;
    @NonNull
    public final EditTextWithBackEvent encType;
    @NonNull
    public final LinearLayout focusableLayout;
    @NonNull
    public final EditTextWithBackEvent gatewayAddress;
    @NonNull
    public final ImageView iconAuthType;
    @NonNull
    public final ImageView iconEncType;
    @NonNull
    public final EditTextWithBackEvent ipAddress;
    @NonNull
    public final TextView labelAuthType;
    @NonNull
    public final TextView labelEncTypes;
    private long mDirtyFlags = -1;
    @Nullable
    private HiddenSSIDViewModel mViewModel;
    private OnClickListenerImpl3 mViewModelOnConnectClickAndroidViewViewOnClickListener;
    private OnClickListenerImpl1 mViewModelOnOpenAuthTypeChooserActivityClickedAndroidViewViewOnClickListener;
    private OnClickListenerImpl mViewModelOnOpenEncTypeChooserActivityClickedAndroidViewViewOnClickListener;
    private OnClickListenerImpl2 mViewModelOnShowPasswordClickedAndroidViewViewOnClickListener;
    private OnClickListenerImpl4 mViewModelOnUseDhcpClickedAndroidViewViewOnClickListener;
    @NonNull
    public final EditTextWithBackEvent networkName;
    @NonNull
    public final EditTextWithBackEvent passwordText;
    @NonNull
    public final EditTextWithBackEvent primaryAddress;
    @NonNull
    public final EditTextWithBackEvent secondaryAddress;
    @NonNull
    public final CheckBox showPasswordCheckBox;
    @NonNull
    public final TextView showPasswordLabel;
    @NonNull
    public final EditTextWithBackEvent subnetMask;
    @NonNull
    public final TextView titleTextView;
    @NonNull
    public final CheckBox useDhcpCheckBox;
    @NonNull
    public final TextView useDhcpLabel;

    static {
        sViewsWithIds.put(R.id.titleTextView, 12);
        sViewsWithIds.put(R.id.networkName, 13);
        sViewsWithIds.put(R.id.passwordText, 14);
        sViewsWithIds.put(R.id.dhcpLayout, 15);
        sViewsWithIds.put(R.id.ipAddress, 16);
        sViewsWithIds.put(R.id.subnetMask, 17);
        sViewsWithIds.put(R.id.gatewayAddress, 18);
        sViewsWithIds.put(R.id.primaryAddress, 19);
        sViewsWithIds.put(R.id.secondaryAddress, 20);
    }

    public ActivityHiddenSsidBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 2);
        Object[] bindings = mapBindings(bindingComponent, root, 21, sIncludes, sViewsWithIds);
        this.authType = (EditTextWithBackEvent) bindings[2];
        this.authType.setTag((Object) null);
        this.buttonConnect = (Button) bindings[11];
        this.buttonConnect.setTag((Object) null);
        this.dhcpLayout = (LinearLayout) bindings[15];
        this.encType = (EditTextWithBackEvent) bindings[5];
        this.encType.setTag((Object) null);
        this.focusableLayout = (LinearLayout) bindings[0];
        this.focusableLayout.setTag((Object) null);
        this.gatewayAddress = (EditTextWithBackEvent) bindings[18];
        this.iconAuthType = (ImageView) bindings[3];
        this.iconAuthType.setTag((Object) null);
        this.iconEncType = (ImageView) bindings[6];
        this.iconEncType.setTag((Object) null);
        this.ipAddress = (EditTextWithBackEvent) bindings[16];
        this.labelAuthType = (TextView) bindings[1];
        this.labelAuthType.setTag((Object) null);
        this.labelEncTypes = (TextView) bindings[4];
        this.labelEncTypes.setTag((Object) null);
        this.networkName = (EditTextWithBackEvent) bindings[13];
        this.passwordText = (EditTextWithBackEvent) bindings[14];
        this.primaryAddress = (EditTextWithBackEvent) bindings[19];
        this.secondaryAddress = (EditTextWithBackEvent) bindings[20];
        this.showPasswordCheckBox = (CheckBox) bindings[8];
        this.showPasswordCheckBox.setTag((Object) null);
        this.showPasswordLabel = (TextView) bindings[7];
        this.showPasswordLabel.setTag((Object) null);
        this.subnetMask = (EditTextWithBackEvent) bindings[17];
        this.titleTextView = (TextView) bindings[12];
        this.useDhcpCheckBox = (CheckBox) bindings[10];
        this.useDhcpCheckBox.setTag((Object) null);
        this.useDhcpLabel = (TextView) bindings[9];
        this.useDhcpLabel.setTag((Object) null);
        setRootTag(root);
        invalidateAll();
    }

    public void invalidateAll() {
        synchronized (this) {
            this.mDirtyFlags = 8;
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
        if (4 != variableId) {
            return false;
        }
        setViewModel((HiddenSSIDViewModel) variable);
        return true;
    }

    public void setViewModel(@Nullable HiddenSSIDViewModel ViewModel) {
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= 4;
        }
        notifyPropertyChanged(4);
        super.requestRebind();
    }

    @Nullable
    public HiddenSSIDViewModel getViewModel() {
        return this.mViewModel;
    }

    /* access modifiers changed from: protected */
    public boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
            case 0:
                return onChangeViewModelMEncType((ObservableField) object, fieldId);
            case 1:
                return onChangeViewModelMAuthType((ObservableField) object, fieldId);
            default:
                return false;
        }
    }

    private boolean onChangeViewModelMEncType(ObservableField<String> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1;
        }
        return true;
    }

    private boolean onChangeViewModelMAuthType(ObservableField<String> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 2;
        }
        return true;
    }

    /* access modifiers changed from: protected */
    public void executeBindings() {
        long dirtyFlags;
        OnClickListenerImpl onClickListenerImpl;
        OnClickListenerImpl1 onClickListenerImpl1;
        OnClickListenerImpl2 onClickListenerImpl2;
        OnClickListenerImpl3 onClickListenerImpl3;
        OnClickListenerImpl4 onClickListenerImpl4;
        synchronized (this) {
            dirtyFlags = this.mDirtyFlags;
            this.mDirtyFlags = 0;
        }
        View.OnClickListener viewModelOnOpenEncTypeChooserActivityClickedAndroidViewViewOnClickListener = null;
        String viewModelMAuthTypeGet = null;
        ObservableField<String> viewModelMEncType = null;
        View.OnClickListener viewModelOnOpenAuthTypeChooserActivityClickedAndroidViewViewOnClickListener = null;
        View.OnClickListener viewModelOnShowPasswordClickedAndroidViewViewOnClickListener = null;
        String viewModelMEncTypeGet = null;
        View.OnClickListener viewModelOnConnectClickAndroidViewViewOnClickListener = null;
        ObservableField<String> viewModelMAuthType = null;
        View.OnClickListener viewModelOnUseDhcpClickedAndroidViewViewOnClickListener = null;
        HiddenSSIDViewModel viewModel = this.mViewModel;
        if ((15 & dirtyFlags) != 0) {
            if (!((12 & dirtyFlags) == 0 || viewModel == null)) {
                if (this.mViewModelOnOpenEncTypeChooserActivityClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl = new OnClickListenerImpl();
                    this.mViewModelOnOpenEncTypeChooserActivityClickedAndroidViewViewOnClickListener = onClickListenerImpl;
                } else {
                    onClickListenerImpl = this.mViewModelOnOpenEncTypeChooserActivityClickedAndroidViewViewOnClickListener;
                }
                viewModelOnOpenEncTypeChooserActivityClickedAndroidViewViewOnClickListener = onClickListenerImpl.setValue(viewModel);
                if (this.mViewModelOnOpenAuthTypeChooserActivityClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl1 = new OnClickListenerImpl1();
                    this.mViewModelOnOpenAuthTypeChooserActivityClickedAndroidViewViewOnClickListener = onClickListenerImpl1;
                } else {
                    onClickListenerImpl1 = this.mViewModelOnOpenAuthTypeChooserActivityClickedAndroidViewViewOnClickListener;
                }
                viewModelOnOpenAuthTypeChooserActivityClickedAndroidViewViewOnClickListener = onClickListenerImpl1.setValue(viewModel);
                if (this.mViewModelOnShowPasswordClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl2 = new OnClickListenerImpl2();
                    this.mViewModelOnShowPasswordClickedAndroidViewViewOnClickListener = onClickListenerImpl2;
                } else {
                    onClickListenerImpl2 = this.mViewModelOnShowPasswordClickedAndroidViewViewOnClickListener;
                }
                viewModelOnShowPasswordClickedAndroidViewViewOnClickListener = onClickListenerImpl2.setValue(viewModel);
                if (this.mViewModelOnConnectClickAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl3 = new OnClickListenerImpl3();
                    this.mViewModelOnConnectClickAndroidViewViewOnClickListener = onClickListenerImpl3;
                } else {
                    onClickListenerImpl3 = this.mViewModelOnConnectClickAndroidViewViewOnClickListener;
                }
                viewModelOnConnectClickAndroidViewViewOnClickListener = onClickListenerImpl3.setValue(viewModel);
                if (this.mViewModelOnUseDhcpClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl4 = new OnClickListenerImpl4();
                    this.mViewModelOnUseDhcpClickedAndroidViewViewOnClickListener = onClickListenerImpl4;
                } else {
                    onClickListenerImpl4 = this.mViewModelOnUseDhcpClickedAndroidViewViewOnClickListener;
                }
                viewModelOnUseDhcpClickedAndroidViewViewOnClickListener = onClickListenerImpl4.setValue(viewModel);
            }
            if ((13 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelMEncType = viewModel.mEncType;
                }
                updateRegistration(0, (Observable) viewModelMEncType);
                if (viewModelMEncType != null) {
                    viewModelMEncTypeGet = viewModelMEncType.get();
                }
            }
            if ((14 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelMAuthType = viewModel.mAuthType;
                }
                updateRegistration(1, (Observable) viewModelMAuthType);
                if (viewModelMAuthType != null) {
                    viewModelMAuthTypeGet = viewModelMAuthType.get();
                }
            }
        }
        if ((12 & dirtyFlags) != 0) {
            this.authType.setOnClickListener(viewModelOnOpenAuthTypeChooserActivityClickedAndroidViewViewOnClickListener);
            this.buttonConnect.setOnClickListener(viewModelOnConnectClickAndroidViewViewOnClickListener);
            this.encType.setOnClickListener(viewModelOnOpenEncTypeChooserActivityClickedAndroidViewViewOnClickListener);
            this.iconAuthType.setOnClickListener(viewModelOnOpenAuthTypeChooserActivityClickedAndroidViewViewOnClickListener);
            this.iconEncType.setOnClickListener(viewModelOnOpenEncTypeChooserActivityClickedAndroidViewViewOnClickListener);
            this.labelAuthType.setOnClickListener(viewModelOnOpenAuthTypeChooserActivityClickedAndroidViewViewOnClickListener);
            this.labelEncTypes.setOnClickListener(viewModelOnOpenEncTypeChooserActivityClickedAndroidViewViewOnClickListener);
            this.showPasswordCheckBox.setOnClickListener(viewModelOnShowPasswordClickedAndroidViewViewOnClickListener);
            this.showPasswordLabel.setOnClickListener(viewModelOnShowPasswordClickedAndroidViewViewOnClickListener);
            this.useDhcpCheckBox.setOnClickListener(viewModelOnUseDhcpClickedAndroidViewViewOnClickListener);
            this.useDhcpLabel.setOnClickListener(viewModelOnUseDhcpClickedAndroidViewViewOnClickListener);
        }
        if ((14 & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.authType, viewModelMAuthTypeGet);
        }
        if ((13 & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.encType, viewModelMEncTypeGet);
        }
    }

    public static class OnClickListenerImpl implements View.OnClickListener {
        private HiddenSSIDViewModel value;

        public OnClickListenerImpl setValue(HiddenSSIDViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onOpenEncTypeChooserActivityClicked(arg0);
        }
    }

    public static class OnClickListenerImpl1 implements View.OnClickListener {
        private HiddenSSIDViewModel value;

        public OnClickListenerImpl1 setValue(HiddenSSIDViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onOpenAuthTypeChooserActivityClicked(arg0);
        }
    }

    public static class OnClickListenerImpl2 implements View.OnClickListener {
        private HiddenSSIDViewModel value;

        public OnClickListenerImpl2 setValue(HiddenSSIDViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onShowPasswordClicked(arg0);
        }
    }

    public static class OnClickListenerImpl3 implements View.OnClickListener {
        private HiddenSSIDViewModel value;

        public OnClickListenerImpl3 setValue(HiddenSSIDViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onConnectClick(arg0);
        }
    }

    public static class OnClickListenerImpl4 implements View.OnClickListener {
        private HiddenSSIDViewModel value;

        public OnClickListenerImpl4 setValue(HiddenSSIDViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onUseDhcpClicked(arg0);
        }
    }

    @NonNull
    public static ActivityHiddenSsidBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityHiddenSsidBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ActivityHiddenSsidBinding) DataBindingUtil.inflate(inflater, R.layout.activity_hidden_ssid, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ActivityHiddenSsidBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityHiddenSsidBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.activity_hidden_ssid, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ActivityHiddenSsidBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityHiddenSsidBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/activity_hidden_ssid_0".equals(view.getTag())) {
            return new ActivityHiddenSsidBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
