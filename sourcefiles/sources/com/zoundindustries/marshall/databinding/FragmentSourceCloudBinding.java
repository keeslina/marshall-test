package com.zoundindustries.marshall.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.Observable;
import android.databinding.ObservableBoolean;
import android.databinding.ViewDataBinding;
import android.databinding.adapters.TextViewBindingAdapter;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.source.CloudSourceViewModel;

public class FragmentSourceCloudBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = null;
    @NonNull
    public final LinearLayout activePart;
    @NonNull
    public final Button buttonActivateIR;
    @NonNull
    public final Button buttonAirplay;
    @NonNull
    public final Button buttonGoogleCast;
    @NonNull
    public final Button buttonSpotifyConnect;
    private long mDirtyFlags = -1;
    @Nullable
    private CloudSourceViewModel mViewModel;

    public FragmentSourceCloudBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 4);
        Object[] bindings = mapBindings(bindingComponent, root, 5, sIncludes, sViewsWithIds);
        this.activePart = (LinearLayout) bindings[0];
        this.activePart.setTag((Object) null);
        this.buttonActivateIR = (Button) bindings[1];
        this.buttonActivateIR.setTag((Object) null);
        this.buttonAirplay = (Button) bindings[4];
        this.buttonAirplay.setTag((Object) null);
        this.buttonGoogleCast = (Button) bindings[3];
        this.buttonGoogleCast.setTag((Object) null);
        this.buttonSpotifyConnect = (Button) bindings[2];
        this.buttonSpotifyConnect.setTag((Object) null);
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
        setViewModel((CloudSourceViewModel) variable);
        return true;
    }

    public void setViewModel(@Nullable CloudSourceViewModel ViewModel) {
        updateRegistration(3, (Observable) ViewModel);
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= 8;
        }
        notifyPropertyChanged(4);
        super.requestRebind();
    }

    @Nullable
    public CloudSourceViewModel getViewModel() {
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
                return onChangeViewModel((CloudSourceViewModel) object, fieldId);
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

    private boolean onChangeViewModel(CloudSourceViewModel ViewModel, int fieldId) {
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
        boolean viewModelModeActivatingOrCheckingIfActivated = false;
        boolean viewModelModeActivatedGet = false;
        ObservableBoolean viewModelIsClickable = null;
        String viewModelModeActivatedButtonActivateIRAndroidStringCarouselPlayInternetRadioCapsButtonActivateIRAndroidStringCarouselPlayInternetRadioCaps = null;
        boolean viewModelIsClickableGet = false;
        ObservableBoolean ViewModelModeActivatingOrCheckingIfActivated1 = null;
        boolean viewModelModeActivatingOrCheckingIfActivatedGet = false;
        ObservableBoolean viewModelModeActivated = null;
        CloudSourceViewModel viewModel = this.mViewModel;
        if ((31 & dirtyFlags) != 0) {
            if ((25 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsClickable = viewModel.isClickable;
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
                viewModelModeActivatingOrCheckingIfActivated = !viewModelModeActivatingOrCheckingIfActivatedGet;
            }
            if ((28 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelModeActivated = viewModel.modeActivated;
                }
                updateRegistration(2, (Observable) viewModelModeActivated);
                if (viewModelModeActivated != null) {
                    viewModelModeActivatedGet = viewModelModeActivated.get();
                }
                if ((28 & dirtyFlags) != 0) {
                    if (viewModelModeActivatedGet) {
                        dirtyFlags |= 64;
                    } else {
                        dirtyFlags |= 32;
                    }
                }
                viewModelModeActivatedButtonActivateIRAndroidStringCarouselPlayInternetRadioCapsButtonActivateIRAndroidStringCarouselPlayInternetRadioCaps = viewModelModeActivatedGet ? this.buttonActivateIR.getResources().getString(R.string.f12carouselplay_internet_radio_caps) : this.buttonActivateIR.getResources().getString(R.string.f12carouselplay_internet_radio_caps);
            }
        }
        if ((25 & dirtyFlags) != 0) {
            this.buttonActivateIR.setClickable(viewModelIsClickableGet);
            this.buttonAirplay.setClickable(viewModelIsClickableGet);
            this.buttonGoogleCast.setClickable(viewModelIsClickableGet);
            this.buttonSpotifyConnect.setClickable(viewModelIsClickableGet);
        }
        if ((26 & dirtyFlags) != 0) {
            this.buttonActivateIR.setEnabled(viewModelModeActivatingOrCheckingIfActivated);
        }
        if ((28 & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.buttonActivateIR, viewModelModeActivatedButtonActivateIRAndroidStringCarouselPlayInternetRadioCapsButtonActivateIRAndroidStringCarouselPlayInternetRadioCaps);
        }
    }

    @NonNull
    public static FragmentSourceCloudBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentSourceCloudBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (FragmentSourceCloudBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_source_cloud, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static FragmentSourceCloudBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentSourceCloudBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.fragment_source_cloud, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static FragmentSourceCloudBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentSourceCloudBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/fragment_source_cloud_0".equals(view.getTag())) {
            return new FragmentSourceCloudBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
