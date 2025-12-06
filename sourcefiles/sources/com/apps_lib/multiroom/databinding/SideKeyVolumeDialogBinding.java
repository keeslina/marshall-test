package com.apps_lib.multiroom.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.Observable;
import android.databinding.ObservableBoolean;
import android.databinding.ObservableInt;
import android.databinding.ViewDataBinding;
import android.databinding.adapters.SeekBarBindingAdapter;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.percent.PercentRelativeLayout;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import com.apps_lib.multiroom.volume.VolumePopupViewModel;
import com.apps_lib.multiroom.widgets.NoJumpSeekBar;
import com.zoundindustries.marshall.R;

public class SideKeyVolumeDialogBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = null;
    private long mDirtyFlags = -1;
    @Nullable
    private VolumePopupViewModel mViewModel;
    @NonNull
    private final PercentRelativeLayout mboundView0;
    @NonNull
    public final ProgressBar volumeProgress;
    @NonNull
    public final NoJumpSeekBar volumeSeekBar;

    public SideKeyVolumeDialogBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 4);
        Object[] bindings = mapBindings(bindingComponent, root, 3, sIncludes, sViewsWithIds);
        this.mboundView0 = (PercentRelativeLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.volumeProgress = (ProgressBar) bindings[2];
        this.volumeProgress.setTag((Object) null);
        this.volumeSeekBar = (NoJumpSeekBar) bindings[1];
        this.volumeSeekBar.setTag((Object) null);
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
        setViewModel((VolumePopupViewModel) variable);
        return true;
    }

    public void setViewModel(@Nullable VolumePopupViewModel ViewModel) {
        updateRegistration(3, (Observable) ViewModel);
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= 8;
        }
        notifyPropertyChanged(4);
        super.requestRebind();
    }

    @Nullable
    public VolumePopupViewModel getViewModel() {
        return this.mViewModel;
    }

    /* access modifiers changed from: protected */
    public boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
            case 0:
                return onChangeViewModelSeekValue((ObservableInt) object, fieldId);
            case 1:
                return onChangeViewModelIsVisible((ObservableBoolean) object, fieldId);
            case 2:
                return onChangeViewModelMax((ObservableInt) object, fieldId);
            case 3:
                return onChangeViewModel((VolumePopupViewModel) object, fieldId);
            default:
                return false;
        }
    }

    private boolean onChangeViewModelSeekValue(ObservableInt ViewModelSeekValue, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1;
        }
        return true;
    }

    private boolean onChangeViewModelIsVisible(ObservableBoolean ViewModelIsVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 2;
        }
        return true;
    }

    private boolean onChangeViewModelMax(ObservableInt ViewModelMax, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 4;
        }
        return true;
    }

    private boolean onChangeViewModel(VolumePopupViewModel ViewModel, int fieldId) {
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
        synchronized (this) {
            dirtyFlags = this.mDirtyFlags;
            this.mDirtyFlags = 0;
        }
        boolean viewModelIsVisibleGet = false;
        ObservableInt viewModelSeekValue = null;
        int viewModelMaxGet = 0;
        ObservableBoolean viewModelIsVisible = null;
        ObservableInt viewModelMax = null;
        int viewModelSeekValueGet = 0;
        int viewModelIsVisibleViewVISIBLEViewGONE = 0;
        VolumePopupViewModel viewModel = this.mViewModel;
        if ((31 & dirtyFlags) != 0) {
            if ((25 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelSeekValue = viewModel.seekValue;
                }
                updateRegistration(0, (Observable) viewModelSeekValue);
                if (viewModelSeekValue != null) {
                    viewModelSeekValueGet = viewModelSeekValue.get();
                }
            }
            if ((26 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsVisible = viewModel.isVisible;
                }
                updateRegistration(1, (Observable) viewModelIsVisible);
                if (viewModelIsVisible != null) {
                    viewModelIsVisibleGet = viewModelIsVisible.get();
                }
                if ((26 & dirtyFlags) != 0) {
                    if (viewModelIsVisibleGet) {
                        dirtyFlags |= 64;
                    } else {
                        dirtyFlags |= 32;
                    }
                }
                viewModelIsVisibleViewVISIBLEViewGONE = viewModelIsVisibleGet ? 0 : 8;
            }
            if ((28 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelMax = viewModel.max;
                }
                updateRegistration(2, (Observable) viewModelMax);
                if (viewModelMax != null) {
                    viewModelMaxGet = viewModelMax.get();
                }
            }
        }
        if ((28 & dirtyFlags) != 0) {
            this.volumeProgress.setMax(viewModelMaxGet);
            this.volumeSeekBar.setMax(viewModelMaxGet);
        }
        if ((26 & dirtyFlags) != 0) {
            this.volumeProgress.setVisibility(viewModelIsVisibleViewVISIBLEViewGONE);
        }
        if ((25 & dirtyFlags) != 0) {
            SeekBarBindingAdapter.setProgress(this.volumeSeekBar, viewModelSeekValueGet);
        }
    }

    @NonNull
    public static SideKeyVolumeDialogBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static SideKeyVolumeDialogBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (SideKeyVolumeDialogBinding) DataBindingUtil.inflate(inflater, R.layout.side_key_volume_dialog, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static SideKeyVolumeDialogBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static SideKeyVolumeDialogBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.side_key_volume_dialog, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static SideKeyVolumeDialogBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static SideKeyVolumeDialogBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/side_key_volume_dialog_0".equals(view.getTag())) {
            return new SideKeyVolumeDialogBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
