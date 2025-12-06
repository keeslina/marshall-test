package com.zoundindustries.marshall.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.Observable;
import android.databinding.ObservableBoolean;
import android.databinding.ViewDataBinding;
import android.databinding.adapters.TextViewBindingAdapter;
import android.databinding.adapters.ViewBindingAdapter;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.source.AuxinSourceViewModel;

public class FragmentSourceAuxinBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = null;
    @NonNull
    public final ProgressBar activatingProgress;
    @NonNull
    public final LinearLayout activePart;
    @NonNull
    public final Button buttonActivate;
    private long mDirtyFlags = -1;
    @Nullable
    private AuxinSourceViewModel mViewModel;
    private OnClickListenerImpl mViewModelOnActivateClickedAndroidViewViewOnClickListener;

    public FragmentSourceAuxinBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 4);
        Object[] bindings = mapBindings(bindingComponent, root, 3, sIncludes, sViewsWithIds);
        this.activatingProgress = (ProgressBar) bindings[2];
        this.activatingProgress.setTag((Object) null);
        this.activePart = (LinearLayout) bindings[0];
        this.activePart.setTag((Object) null);
        this.buttonActivate = (Button) bindings[1];
        this.buttonActivate.setTag((Object) null);
        setRootTag(root);
        invalidateAll();
    }

    public void invalidateAll() {
        synchronized (this) {
            this.mDirtyFlags = 16;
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
        setViewModel((AuxinSourceViewModel) variable);
        return true;
    }

    public void setViewModel(@Nullable AuxinSourceViewModel ViewModel) {
        updateRegistration(3, (Observable) ViewModel);
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= 8;
        }
        notifyPropertyChanged(4);
        super.requestRebind();
    }

    @Nullable
    public AuxinSourceViewModel getViewModel() {
        return this.mViewModel;
    }

    /* access modifiers changed from: protected */
    public boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
            case 0:
                return onChangeViewModelIsClickable((ObservableBoolean) object, fieldId);
            case 1:
                return onChangeViewModelModeActivatingOrCheckingIfActivated((ObservableBoolean) object, fieldId);
            case 2:
                return onChangeViewModelModeActivated((ObservableBoolean) object, fieldId);
            case 3:
                return onChangeViewModel((AuxinSourceViewModel) object, fieldId);
            default:
                return false;
        }
    }

    private boolean onChangeViewModelIsClickable(ObservableBoolean ViewModelIsClickable, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1;
        }
        return true;
    }

    private boolean onChangeViewModelModeActivatingOrCheckingIfActivated(ObservableBoolean ViewModelModeActivatingOrCheckingIfActivated, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 2;
        }
        return true;
    }

    private boolean onChangeViewModelModeActivated(ObservableBoolean ViewModelModeActivated, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 4;
        }
        return true;
    }

    private boolean onChangeViewModel(AuxinSourceViewModel ViewModel, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 8;
        }
        return true;
    }

    /* access modifiers changed from: protected */
    public void executeBindings() {
        long dirtyFlags;
        OnClickListenerImpl onClickListenerImpl;
        synchronized (this) {
            dirtyFlags = this.mDirtyFlags;
            this.mDirtyFlags = 0;
        }
        int viewModelModeActivatingOrCheckingIfActivatedViewVISIBLEViewINVISIBLE = 0;
        boolean viewModelModeActivated = false;
        String viewModelModeActivatedButtonActivateAndroidStringBtnActivatedButtonActivateAndroidStringBtnActivate = null;
        boolean viewModelModeActivatingOrCheckingIfActivated = false;
        boolean viewModelModeActivatedGet = false;
        ObservableBoolean viewModelIsClickable = null;
        OnClickListenerImpl onClickListenerImpl2 = null;
        boolean viewModelModeActivatedViewModelModeActivatingOrCheckingIfActivatedBooleanFalse = false;
        boolean viewModelIsClickableGet = false;
        ObservableBoolean ViewModelModeActivatingOrCheckingIfActivated1 = null;
        boolean viewModelModeActivatingOrCheckingIfActivatedGet = false;
        ObservableBoolean ViewModelModeActivated1 = null;
        AuxinSourceViewModel viewModel = this.mViewModel;
        if ((31 & dirtyFlags) != 0) {
            if ((25 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsClickable = viewModel.isClickable;
                    if (this.mViewModelOnActivateClickedAndroidViewViewOnClickListener == null) {
                        onClickListenerImpl = new OnClickListenerImpl();
                        this.mViewModelOnActivateClickedAndroidViewViewOnClickListener = onClickListenerImpl;
                    } else {
                        onClickListenerImpl = this.mViewModelOnActivateClickedAndroidViewViewOnClickListener;
                    }
                    onClickListenerImpl2 = onClickListenerImpl.setValue(viewModel);
                }
                updateRegistration(0, (Observable) viewModelIsClickable);
                if (viewModelIsClickable != null) {
                    viewModelIsClickableGet = viewModelIsClickable.get();
                }
            }
            if ((26 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    ViewModelModeActivatingOrCheckingIfActivated1 = viewModel.modeActivatingOrCheckingIfActivated;
                }
                updateRegistration(1, (Observable) ViewModelModeActivatingOrCheckingIfActivated1);
                if (ViewModelModeActivatingOrCheckingIfActivated1 != null) {
                    viewModelModeActivatingOrCheckingIfActivatedGet = ViewModelModeActivatingOrCheckingIfActivated1.get();
                }
                if ((26 & dirtyFlags) != 0) {
                    if (viewModelModeActivatingOrCheckingIfActivatedGet) {
                        dirtyFlags |= 64;
                    } else {
                        dirtyFlags |= 32;
                    }
                }
                viewModelModeActivatingOrCheckingIfActivatedViewVISIBLEViewINVISIBLE = viewModelModeActivatingOrCheckingIfActivatedGet ? 0 : 4;
            }
            if ((30 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    ViewModelModeActivated1 = viewModel.modeActivated;
                }
                updateRegistration(2, (Observable) ViewModelModeActivated1);
                if (ViewModelModeActivated1 != null) {
                    viewModelModeActivatedGet = ViewModelModeActivated1.get();
                }
                if ((28 & dirtyFlags) != 0) {
                    if (viewModelModeActivatedGet) {
                        dirtyFlags |= 256;
                    } else {
                        dirtyFlags |= 128;
                    }
                }
                viewModelModeActivated = !viewModelModeActivatedGet;
                if ((30 & dirtyFlags) != 0) {
                    if (viewModelModeActivated) {
                        dirtyFlags |= 1024;
                    } else {
                        dirtyFlags |= 512;
                    }
                }
                if ((28 & dirtyFlags) != 0) {
                    viewModelModeActivatedButtonActivateAndroidStringBtnActivatedButtonActivateAndroidStringBtnActivate = viewModelModeActivatedGet ? this.buttonActivate.getResources().getString(R.string.btn_activated) : this.buttonActivate.getResources().getString(R.string.btn_activate);
                }
            }
        }
        if ((1024 & dirtyFlags) != 0) {
            if (viewModel != null) {
                ViewModelModeActivatingOrCheckingIfActivated1 = viewModel.modeActivatingOrCheckingIfActivated;
            }
            updateRegistration(1, (Observable) ViewModelModeActivatingOrCheckingIfActivated1);
            if (ViewModelModeActivatingOrCheckingIfActivated1 != null) {
                viewModelModeActivatingOrCheckingIfActivatedGet = ViewModelModeActivatingOrCheckingIfActivated1.get();
            }
            if ((26 & dirtyFlags) != 0) {
                if (viewModelModeActivatingOrCheckingIfActivatedGet) {
                    dirtyFlags |= 64;
                } else {
                    dirtyFlags |= 32;
                }
            }
            viewModelModeActivatingOrCheckingIfActivated = !viewModelModeActivatingOrCheckingIfActivatedGet;
        }
        if ((30 & dirtyFlags) != 0) {
            viewModelModeActivatedViewModelModeActivatingOrCheckingIfActivatedBooleanFalse = viewModelModeActivated ? viewModelModeActivatingOrCheckingIfActivated : false;
        }
        if ((26 & dirtyFlags) != 0) {
            this.activatingProgress.setVisibility(viewModelModeActivatingOrCheckingIfActivatedViewVISIBLEViewINVISIBLE);
        }
        if ((30 & dirtyFlags) != 0) {
            this.buttonActivate.setEnabled(viewModelModeActivatedViewModelModeActivatingOrCheckingIfActivatedBooleanFalse);
        }
        if ((28 & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.buttonActivate, viewModelModeActivatedButtonActivateAndroidStringBtnActivatedButtonActivateAndroidStringBtnActivate);
        }
        if ((25 & dirtyFlags) != 0) {
            ViewBindingAdapter.setOnClick(this.buttonActivate, onClickListenerImpl2, viewModelIsClickableGet);
        }
    }

    public static class OnClickListenerImpl implements View.OnClickListener {
        private AuxinSourceViewModel value;

        public OnClickListenerImpl setValue(AuxinSourceViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onActivateClicked(arg0);
        }
    }

    @NonNull
    public static FragmentSourceAuxinBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentSourceAuxinBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (FragmentSourceAuxinBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_source_auxin, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static FragmentSourceAuxinBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentSourceAuxinBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.fragment_source_auxin, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static FragmentSourceAuxinBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentSourceAuxinBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/fragment_source_auxin_0".equals(view.getTag())) {
            return new FragmentSourceAuxinBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
