package com.zoundindustries.marshall.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.Observable;
import android.databinding.ObservableBoolean;
import android.databinding.ObservableFloat;
import android.databinding.ObservableInt;
import android.databinding.ViewDataBinding;
import android.databinding.adapters.SeekBarBindingAdapter;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import com.apps_lib.multiroom.widgets.TextSeekBar;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.volume.MasterVolumeViewModel;

public class ListItemVolumeScreenMasterBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = null;
    private long mDirtyFlags = -1;
    @Nullable
    private MasterVolumeViewModel mViewModel;
    @NonNull
    public final TextSeekBar masterVolumeSeekBar;
    @NonNull
    private final FrameLayout mboundView0;

    public ListItemVolumeScreenMasterBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 5);
        Object[] bindings = mapBindings(bindingComponent, root, 2, sIncludes, sViewsWithIds);
        this.masterVolumeSeekBar = (TextSeekBar) bindings[1];
        this.masterVolumeSeekBar.setTag((Object) null);
        this.mboundView0 = (FrameLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        setRootTag(root);
        invalidateAll();
    }

    public void invalidateAll() {
        synchronized (this) {
            this.mDirtyFlags = 64;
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
        setViewModel((MasterVolumeViewModel) variable);
        return true;
    }

    public void setViewModel(@Nullable MasterVolumeViewModel ViewModel) {
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= 32;
        }
        notifyPropertyChanged(4);
        super.requestRebind();
    }

    @Nullable
    public MasterVolumeViewModel getViewModel() {
        return this.mViewModel;
    }

    /* access modifiers changed from: protected */
    public boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
            case 0:
                return onChangeViewModelSeekbarOpacity((ObservableFloat) object, fieldId);
            case 1:
                return onChangeViewModelMaxLayoutValue((ObservableInt) object, fieldId);
            case 2:
                return onChangeViewModelSeekLayoutValue((ObservableInt) object, fieldId);
            case 3:
                return onChangeViewModelIsVisible((ObservableBoolean) object, fieldId);
            case 4:
                return onChangeViewModelMMasterIsPresent((ObservableBoolean) object, fieldId);
            default:
                return false;
        }
    }

    private boolean onChangeViewModelSeekbarOpacity(ObservableFloat ViewModelSeekbarOpacity, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1;
        }
        return true;
    }

    private boolean onChangeViewModelMaxLayoutValue(ObservableInt ViewModelMaxLayoutValue, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 2;
        }
        return true;
    }

    private boolean onChangeViewModelSeekLayoutValue(ObservableInt ViewModelSeekLayoutValue, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 4;
        }
        return true;
    }

    private boolean onChangeViewModelIsVisible(ObservableBoolean ViewModelIsVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 8;
        }
        return true;
    }

    private boolean onChangeViewModelMMasterIsPresent(ObservableBoolean ViewModelMMasterIsPresent, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 16;
        }
        return true;
    }

    /* access modifiers changed from: protected */
    public void executeBindings() {
        long dirtyFlags;
        boolean viewModelIsVisibleBooleanTrueViewModelMMasterIsPresent;
        synchronized (this) {
            dirtyFlags = this.mDirtyFlags;
            this.mDirtyFlags = 0;
        }
        int viewModelMaxLayoutValueGet = 0;
        int viewModelSeekLayoutValueGet = 0;
        ObservableFloat viewModelSeekbarOpacity = null;
        float viewModelMMasterIsPresentViewModelSeekbarOpacityFloat05f = 0.0f;
        float viewModelSeekbarOpacityGet = 0.0f;
        boolean viewModelIsVisibleGet = false;
        int viewModelIsVisibleBooleanTrueViewModelMMasterIsPresentViewVISIBLEViewGONE = 0;
        boolean viewModelMMasterIsPresentGet = false;
        ObservableInt viewModelMaxLayoutValue = null;
        ObservableInt viewModelSeekLayoutValue = null;
        ObservableBoolean viewModelIsVisible = null;
        ObservableBoolean viewModelMMasterIsPresent = null;
        boolean ViewModelMMasterIsPresent1 = false;
        MasterVolumeViewModel viewModel = this.mViewModel;
        if ((127 & dirtyFlags) != 0) {
            if ((98 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelMaxLayoutValue = viewModel.maxLayoutValue;
                }
                updateRegistration(1, (Observable) viewModelMaxLayoutValue);
                if (viewModelMaxLayoutValue != null) {
                    viewModelMaxLayoutValueGet = viewModelMaxLayoutValue.get();
                }
            }
            if ((100 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelSeekLayoutValue = viewModel.seekLayoutValue;
                }
                updateRegistration(2, (Observable) viewModelSeekLayoutValue);
                if (viewModelSeekLayoutValue != null) {
                    viewModelSeekLayoutValueGet = viewModelSeekLayoutValue.get();
                }
            }
            if ((120 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsVisible = viewModel.isVisible;
                }
                updateRegistration(3, (Observable) viewModelIsVisible);
                if (viewModelIsVisible != null) {
                    viewModelIsVisibleGet = viewModelIsVisible.get();
                }
                if ((120 & dirtyFlags) != 0) {
                    dirtyFlags = viewModelIsVisibleGet ? dirtyFlags | 1024 : dirtyFlags | 512;
                }
            }
            if ((113 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelMMasterIsPresent = viewModel.mMasterIsPresent;
                }
                updateRegistration(4, (Observable) viewModelMMasterIsPresent);
                if (viewModelMMasterIsPresent != null) {
                    viewModelMMasterIsPresentGet = viewModelMMasterIsPresent.get();
                }
                if ((113 & dirtyFlags) != 0) {
                    if (viewModelMMasterIsPresentGet) {
                        dirtyFlags |= 256;
                    } else {
                        dirtyFlags |= 128;
                    }
                }
            }
        }
        if ((512 & dirtyFlags) != 0) {
            if (viewModel != null) {
                viewModelMMasterIsPresent = viewModel.mMasterIsPresent;
            }
            updateRegistration(4, (Observable) viewModelMMasterIsPresent);
            if (viewModelMMasterIsPresent != null) {
                viewModelMMasterIsPresentGet = viewModelMMasterIsPresent.get();
            }
            if ((113 & dirtyFlags) != 0) {
                if (viewModelMMasterIsPresentGet) {
                    dirtyFlags |= 256;
                } else {
                    dirtyFlags |= 128;
                }
            }
            ViewModelMMasterIsPresent1 = !viewModelMMasterIsPresentGet;
        }
        if ((120 & dirtyFlags) != 0) {
            if (viewModelIsVisibleGet) {
                viewModelIsVisibleBooleanTrueViewModelMMasterIsPresent = true;
            } else {
                viewModelIsVisibleBooleanTrueViewModelMMasterIsPresent = ViewModelMMasterIsPresent1;
            }
            if ((120 & dirtyFlags) != 0) {
                if (viewModelIsVisibleBooleanTrueViewModelMMasterIsPresent) {
                    dirtyFlags |= PlaybackStateCompat.ACTION_SKIP_TO_QUEUE_ITEM;
                } else {
                    dirtyFlags |= PlaybackStateCompat.ACTION_PLAY_FROM_SEARCH;
                }
            }
            viewModelIsVisibleBooleanTrueViewModelMMasterIsPresentViewVISIBLEViewGONE = viewModelIsVisibleBooleanTrueViewModelMMasterIsPresent ? 0 : 8;
        }
        if ((256 & dirtyFlags) != 0) {
            if (viewModel != null) {
                viewModelSeekbarOpacity = viewModel.seekbarOpacity;
            }
            updateRegistration(0, (Observable) viewModelSeekbarOpacity);
            if (viewModelSeekbarOpacity != null) {
                viewModelSeekbarOpacityGet = viewModelSeekbarOpacity.get();
            }
        }
        if ((113 & dirtyFlags) != 0) {
            viewModelMMasterIsPresentViewModelSeekbarOpacityFloat05f = viewModelMMasterIsPresentGet ? viewModelSeekbarOpacityGet : 0.5f;
        }
        if ((113 & dirtyFlags) != 0 && getBuildSdkInt() >= 11) {
            this.masterVolumeSeekBar.setAlpha(viewModelMMasterIsPresentViewModelSeekbarOpacityFloat05f);
        }
        if ((98 & dirtyFlags) != 0) {
            this.masterVolumeSeekBar.setMax(viewModelMaxLayoutValueGet);
        }
        if ((100 & dirtyFlags) != 0) {
            SeekBarBindingAdapter.setProgress(this.masterVolumeSeekBar, viewModelSeekLayoutValueGet);
        }
        if ((120 & dirtyFlags) != 0) {
            this.masterVolumeSeekBar.setVisibility(viewModelIsVisibleBooleanTrueViewModelMMasterIsPresentViewVISIBLEViewGONE);
        }
    }

    @NonNull
    public static ListItemVolumeScreenMasterBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ListItemVolumeScreenMasterBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ListItemVolumeScreenMasterBinding) DataBindingUtil.inflate(inflater, R.layout.list_item_volume_screen_master, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ListItemVolumeScreenMasterBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ListItemVolumeScreenMasterBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.list_item_volume_screen_master, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ListItemVolumeScreenMasterBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ListItemVolumeScreenMasterBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/list_item_volume_screen_master_0".equals(view.getTag())) {
            return new ListItemVolumeScreenMasterBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
