package com.apps_lib.multiroom.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.Observable;
import android.databinding.ObservableBoolean;
import android.databinding.ObservableField;
import android.databinding.ViewDataBinding;
import android.databinding.adapters.TextViewBindingAdapter;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.percent.PercentRelativeLayout;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.apps_lib.multiroom.setup.update.UpdateViewModel;
import com.zoundindustries.marshall.R;

public class ActivitySetupUpdateBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = null;
    private long mDirtyFlags = -1;
    @Nullable
    private UpdateViewModel mViewModel;
    @NonNull
    private final PercentRelativeLayout mboundView0;
    @NonNull
    private final TextView mboundView1;
    @NonNull
    private final ProgressBar mboundView2;
    @NonNull
    public final TextView updateStatusTextView;

    public ActivitySetupUpdateBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 3);
        Object[] bindings = mapBindings(bindingComponent, root, 4, sIncludes, sViewsWithIds);
        this.mboundView0 = (PercentRelativeLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.mboundView1 = (TextView) bindings[1];
        this.mboundView1.setTag((Object) null);
        this.mboundView2 = (ProgressBar) bindings[2];
        this.mboundView2.setTag((Object) null);
        this.updateStatusTextView = (TextView) bindings[3];
        this.updateStatusTextView.setTag((Object) null);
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
        setViewModel((UpdateViewModel) variable);
        return true;
    }

    public void setViewModel(@Nullable UpdateViewModel ViewModel) {
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= 8;
        }
        notifyPropertyChanged(4);
        super.requestRebind();
    }

    @Nullable
    public UpdateViewModel getViewModel() {
        return this.mViewModel;
    }

    /* access modifiers changed from: protected */
    public boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
            case 0:
                return onChangeViewModelUpdatePercentIsVisible((ObservableBoolean) object, fieldId);
            case 1:
                return onChangeViewModelUpdateDescription((ObservableField) object, fieldId);
            case 2:
                return onChangeViewModelUpdatePercent((ObservableField) object, fieldId);
            default:
                return false;
        }
    }

    private boolean onChangeViewModelUpdatePercentIsVisible(ObservableBoolean ViewModelUpdatePercentIsVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1;
        }
        return true;
    }

    private boolean onChangeViewModelUpdateDescription(ObservableField<String> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 2;
        }
        return true;
    }

    private boolean onChangeViewModelUpdatePercent(ObservableField<String> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 4;
        }
        return true;
    }

    /* access modifiers changed from: protected */
    public void executeBindings() {
        long dirtyFlags;
        synchronized (this) {
            dirtyFlags = this.mDirtyFlags;
            this.mDirtyFlags = 0;
        }
        ObservableBoolean viewModelUpdatePercentIsVisible = null;
        ObservableField<String> viewModelUpdateDescription = null;
        ObservableField<String> viewModelUpdatePercent = null;
        String viewModelUpdatePercentGet = null;
        int viewModelUpdatePercentIsVisibleViewGONEViewVISIBLE = 0;
        String viewModelUpdateDescriptionGet = null;
        boolean viewModelUpdatePercentIsVisibleGet = false;
        int viewModelUpdatePercentIsVisibleViewVISIBLEViewGONE = 0;
        UpdateViewModel viewModel = this.mViewModel;
        if ((31 & dirtyFlags) != 0) {
            if ((25 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelUpdatePercentIsVisible = viewModel.updatePercentIsVisible;
                }
                updateRegistration(0, (Observable) viewModelUpdatePercentIsVisible);
                if (viewModelUpdatePercentIsVisible != null) {
                    viewModelUpdatePercentIsVisibleGet = viewModelUpdatePercentIsVisible.get();
                }
                if ((25 & dirtyFlags) != 0) {
                    if (viewModelUpdatePercentIsVisibleGet) {
                        dirtyFlags = dirtyFlags | 64 | 256;
                    } else {
                        dirtyFlags = dirtyFlags | 32 | 128;
                    }
                }
                viewModelUpdatePercentIsVisibleViewGONEViewVISIBLE = viewModelUpdatePercentIsVisibleGet ? 8 : 0;
                viewModelUpdatePercentIsVisibleViewVISIBLEViewGONE = viewModelUpdatePercentIsVisibleGet ? 0 : 8;
            }
            if ((26 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelUpdateDescription = viewModel.updateDescription;
                }
                updateRegistration(1, (Observable) viewModelUpdateDescription);
                if (viewModelUpdateDescription != null) {
                    viewModelUpdateDescriptionGet = viewModelUpdateDescription.get();
                }
            }
            if ((28 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelUpdatePercent = viewModel.updatePercent;
                }
                updateRegistration(2, (Observable) viewModelUpdatePercent);
                if (viewModelUpdatePercent != null) {
                    viewModelUpdatePercentGet = viewModelUpdatePercent.get();
                }
            }
        }
        if ((25 & dirtyFlags) != 0) {
            this.mboundView1.setVisibility(viewModelUpdatePercentIsVisibleViewVISIBLEViewGONE);
            this.mboundView2.setVisibility(viewModelUpdatePercentIsVisibleViewGONEViewVISIBLE);
        }
        if ((28 & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.mboundView1, viewModelUpdatePercentGet);
        }
        if ((26 & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.updateStatusTextView, viewModelUpdateDescriptionGet);
        }
    }

    @NonNull
    public static ActivitySetupUpdateBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupUpdateBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ActivitySetupUpdateBinding) DataBindingUtil.inflate(inflater, R.layout.activity_setup_update, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ActivitySetupUpdateBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupUpdateBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.activity_setup_update, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ActivitySetupUpdateBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivitySetupUpdateBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/activity_setup_update_0".equals(view.getTag())) {
            return new ActivitySetupUpdateBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
