package com.zoundindustries.marshall.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.Observable;
import android.databinding.ObservableField;
import android.databinding.ObservableInt;
import android.databinding.ViewDataBinding;
import android.databinding.adapters.ImageViewBindingAdapter;
import android.databinding.adapters.SeekBarBindingAdapter;
import android.graphics.drawable.Drawable;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.apps_lib.multiroom.widgets.NoJumpSeekBar;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.settings.solo.lightIntensity.LightsViewModel;

public class ActivityLedAdjusterBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final ImageView adjusterImage;
    @NonNull
    public final ImageView knobLabels;
    @NonNull
    public final NoJumpSeekBar ledAdjusterSeekBar;
    @NonNull
    public final TextView ledIntensityText;
    private long mDirtyFlags = -1;
    @Nullable
    private LightsViewModel mViewModel;
    @NonNull
    private final LinearLayout mboundView0;
    @NonNull
    public final RelativeLayout relativeLayout;

    static {
        sViewsWithIds.put(R.id.ledIntensityText, 3);
        sViewsWithIds.put(R.id.knobLabels, 4);
        sViewsWithIds.put(R.id.relativeLayout, 5);
    }

    public ActivityLedAdjusterBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 4);
        Object[] bindings = mapBindings(bindingComponent, root, 6, sIncludes, sViewsWithIds);
        this.adjusterImage = (ImageView) bindings[1];
        this.adjusterImage.setTag((Object) null);
        this.knobLabels = (ImageView) bindings[4];
        this.ledAdjusterSeekBar = (NoJumpSeekBar) bindings[2];
        this.ledAdjusterSeekBar.setTag((Object) null);
        this.ledIntensityText = (TextView) bindings[3];
        this.mboundView0 = (LinearLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.relativeLayout = (RelativeLayout) bindings[5];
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
        setViewModel((LightsViewModel) variable);
        return true;
    }

    public void setViewModel(@Nullable LightsViewModel ViewModel) {
        updateRegistration(3, (Observable) ViewModel);
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= 8;
        }
        notifyPropertyChanged(4);
        super.requestRebind();
    }

    @Nullable
    public LightsViewModel getViewModel() {
        return this.mViewModel;
    }

    /* access modifiers changed from: protected */
    public boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
            case 0:
                return onChangeViewModelMaxSteps((ObservableInt) object, fieldId);
            case 1:
                return onChangeViewModelSeekValue((ObservableInt) object, fieldId);
            case 2:
                return onChangeViewModelLedIntensityImage((ObservableField) object, fieldId);
            case 3:
                return onChangeViewModel((LightsViewModel) object, fieldId);
            default:
                return false;
        }
    }

    private boolean onChangeViewModelMaxSteps(ObservableInt ViewModelMaxSteps, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1;
        }
        return true;
    }

    private boolean onChangeViewModelSeekValue(ObservableInt ViewModelSeekValue, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 2;
        }
        return true;
    }

    private boolean onChangeViewModelLedIntensityImage(ObservableField<Drawable> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 4;
        }
        return true;
    }

    private boolean onChangeViewModel(LightsViewModel ViewModel, int fieldId) {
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
        ObservableInt viewModelMaxSteps = null;
        ObservableInt viewModelSeekValue = null;
        int viewModelMaxStepsGet = 0;
        ObservableField<Drawable> viewModelLedIntensityImage = null;
        Drawable viewModelLedIntensityImageGet = null;
        int viewModelSeekValueGet = 0;
        LightsViewModel viewModel = this.mViewModel;
        if ((31 & dirtyFlags) != 0) {
            if ((25 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelMaxSteps = viewModel.maxSteps;
                }
                updateRegistration(0, (Observable) viewModelMaxSteps);
                if (viewModelMaxSteps != null) {
                    viewModelMaxStepsGet = viewModelMaxSteps.get();
                }
            }
            if ((26 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelSeekValue = viewModel.seekValue;
                }
                updateRegistration(1, (Observable) viewModelSeekValue);
                if (viewModelSeekValue != null) {
                    viewModelSeekValueGet = viewModelSeekValue.get();
                }
            }
            if ((28 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelLedIntensityImage = viewModel.ledIntensityImage;
                }
                updateRegistration(2, (Observable) viewModelLedIntensityImage);
                if (viewModelLedIntensityImage != null) {
                    viewModelLedIntensityImageGet = viewModelLedIntensityImage.get();
                }
            }
        }
        if ((28 & dirtyFlags) != 0) {
            ImageViewBindingAdapter.setImageDrawable(this.adjusterImage, viewModelLedIntensityImageGet);
        }
        if ((25 & dirtyFlags) != 0) {
            this.ledAdjusterSeekBar.setMax(viewModelMaxStepsGet);
        }
        if ((26 & dirtyFlags) != 0) {
            SeekBarBindingAdapter.setProgress(this.ledAdjusterSeekBar, viewModelSeekValueGet);
        }
    }

    @NonNull
    public static ActivityLedAdjusterBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityLedAdjusterBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ActivityLedAdjusterBinding) DataBindingUtil.inflate(inflater, R.layout.activity_led_adjuster, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ActivityLedAdjusterBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityLedAdjusterBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.activity_led_adjuster, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ActivityLedAdjusterBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ActivityLedAdjusterBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/activity_led_adjuster_0".equals(view.getTag())) {
            return new ActivityLedAdjusterBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
