package com.zoundindustries.marshall.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.Observable;
import android.databinding.ObservableBoolean;
import android.databinding.ObservableField;
import android.databinding.ObservableFloat;
import android.databinding.ObservableInt;
import android.databinding.ViewDataBinding;
import android.databinding.adapters.ImageViewBindingAdapter;
import android.databinding.adapters.SeekBarBindingAdapter;
import android.databinding.adapters.TextViewBindingAdapter;
import android.graphics.drawable.BitmapDrawable;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.apps_lib.multiroom.widgets.NoJumpSeekBar;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.volume.VolumeSpeakerViewModel;

public class ListItemVolumeScreenSpeakerBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final LinearLayout animatedLayout;
    @NonNull
    public final NoJumpSeekBar bassSeekBar;
    @NonNull
    public final LinearLayout bassSeekBarContainerLayout;
    @NonNull
    public final Button buttonExpandEqualiser;
    private long mDirtyFlags = -1;
    @Nullable
    private VolumeSpeakerViewModel mViewModel;
    private OnClickListenerImpl mViewModelOnEqButtonClickedAndroidViewViewOnClickListener;
    @NonNull
    private final LinearLayout mboundView0;
    @NonNull
    private final LinearLayout mboundView4;
    @NonNull
    public final TextView soloMulti;
    @NonNull
    public final ImageView speakerIcon;
    @NonNull
    public final TextView speakerName;
    @NonNull
    public final NoJumpSeekBar trebleSeekBar;
    @NonNull
    public final LinearLayout trebleSeekBarContainerLayout;
    @NonNull
    public final NoJumpSeekBar volumeSeekBar;
    @NonNull
    public final LinearLayout volumeSeekBarContainerLayout;

    static {
        sViewsWithIds.put(R.id.animatedLayout, 10);
        sViewsWithIds.put(R.id.bassSeekBarContainerLayout, 11);
        sViewsWithIds.put(R.id.trebleSeekBarContainerLayout, 12);
    }

    public ListItemVolumeScreenSpeakerBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 10);
        Object[] bindings = mapBindings(bindingComponent, root, 13, sIncludes, sViewsWithIds);
        this.animatedLayout = (LinearLayout) bindings[10];
        this.bassSeekBar = (NoJumpSeekBar) bindings[7];
        this.bassSeekBar.setTag((Object) null);
        this.bassSeekBarContainerLayout = (LinearLayout) bindings[11];
        this.buttonExpandEqualiser = (Button) bindings[9];
        this.buttonExpandEqualiser.setTag((Object) null);
        this.mboundView0 = (LinearLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.mboundView4 = (LinearLayout) bindings[4];
        this.mboundView4.setTag((Object) null);
        this.soloMulti = (TextView) bindings[3];
        this.soloMulti.setTag((Object) null);
        this.speakerIcon = (ImageView) bindings[1];
        this.speakerIcon.setTag((Object) null);
        this.speakerName = (TextView) bindings[2];
        this.speakerName.setTag((Object) null);
        this.trebleSeekBar = (NoJumpSeekBar) bindings[8];
        this.trebleSeekBar.setTag((Object) null);
        this.trebleSeekBarContainerLayout = (LinearLayout) bindings[12];
        this.volumeSeekBar = (NoJumpSeekBar) bindings[6];
        this.volumeSeekBar.setTag((Object) null);
        this.volumeSeekBarContainerLayout = (LinearLayout) bindings[5];
        this.volumeSeekBarContainerLayout.setTag((Object) null);
        setRootTag(root);
        invalidateAll();
    }

    public void invalidateAll() {
        synchronized (this) {
            this.mDirtyFlags = PlaybackStateCompat.ACTION_PLAY_FROM_SEARCH;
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
        setViewModel((VolumeSpeakerViewModel) variable);
        return true;
    }

    public void setViewModel(@Nullable VolumeSpeakerViewModel ViewModel) {
        updateRegistration(8, (Observable) ViewModel);
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= 256;
        }
        notifyPropertyChanged(4);
        super.requestRebind();
    }

    @Nullable
    public VolumeSpeakerViewModel getViewModel() {
        return this.mViewModel;
    }

    /* access modifiers changed from: protected */
    public boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
            case 0:
                return onChangeViewModelVolumeMaxLayoutValue((ObservableInt) object, fieldId);
            case 1:
                return onChangeViewModelIsEqualiserShowing((ObservableBoolean) object, fieldId);
            case 2:
                return onChangeViewModelSpeakerImage((ObservableField) object, fieldId);
            case 3:
                return onChangeViewModelEqTrebleLayoutProgress((ObservableInt) object, fieldId);
            case 4:
                return onChangeViewModelVolumeSeekbarOpacity((ObservableFloat) object, fieldId);
            case 5:
                return onChangeViewModelEqMaxLayoutStep((ObservableInt) object, fieldId);
            case 6:
                return onChangeViewModelVolumeSeekLayoutValue((ObservableInt) object, fieldId);
            case 7:
                return onChangeViewModelEqBassLayoutProgress((ObservableInt) object, fieldId);
            case 8:
                return onChangeViewModel((VolumeSpeakerViewModel) object, fieldId);
            case 9:
                return onChangeViewModelSeekbarsOpacity((ObservableFloat) object, fieldId);
            default:
                return false;
        }
    }

    private boolean onChangeViewModelVolumeMaxLayoutValue(ObservableInt ViewModelVolumeMaxLayoutValue, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1;
        }
        return true;
    }

    private boolean onChangeViewModelIsEqualiserShowing(ObservableBoolean ViewModelIsEqualiserShowing, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 2;
        }
        return true;
    }

    private boolean onChangeViewModelSpeakerImage(ObservableField<BitmapDrawable> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 4;
        }
        return true;
    }

    private boolean onChangeViewModelEqTrebleLayoutProgress(ObservableInt ViewModelEqTrebleLayoutProgress, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 8;
        }
        return true;
    }

    private boolean onChangeViewModelVolumeSeekbarOpacity(ObservableFloat ViewModelVolumeSeekbarOpacity, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 16;
        }
        return true;
    }

    private boolean onChangeViewModelEqMaxLayoutStep(ObservableInt ViewModelEqMaxLayoutStep, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 32;
        }
        return true;
    }

    private boolean onChangeViewModelVolumeSeekLayoutValue(ObservableInt ViewModelVolumeSeekLayoutValue, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 64;
        }
        return true;
    }

    private boolean onChangeViewModelEqBassLayoutProgress(ObservableInt ViewModelEqBassLayoutProgress, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 128;
        }
        return true;
    }

    private boolean onChangeViewModel(VolumeSpeakerViewModel ViewModel, int fieldId) {
        if (fieldId == 0) {
            synchronized (this) {
                this.mDirtyFlags |= 256;
            }
            return true;
        } else if (fieldId != 1) {
            return false;
        } else {
            synchronized (this) {
                this.mDirtyFlags |= 1024;
            }
            return true;
        }
    }

    private boolean onChangeViewModelSeekbarsOpacity(ObservableFloat ViewModelSeekbarsOpacity, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 512;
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
        String viewModelSoloMulti = null;
        ObservableInt viewModelVolumeMaxLayoutValue = null;
        ObservableBoolean viewModelIsEqualiserShowing = null;
        String viewModelIsEqualiserShowingButtonExpandEqualiserAndroidStringVolumeCollapseEqButtonExpandEqualiserAndroidStringVolumeExpandEq = null;
        float viewModelVolumeSeekbarOpacityGet = 0.0f;
        int viewModelVolumeSeekLayoutValueGet = 0;
        int viewModelVolumeMaxLayoutValueGet = 0;
        ObservableField<BitmapDrawable> viewModelSpeakerImage = null;
        String viewModelRadioName = null;
        ObservableInt viewModelEqTrebleLayoutProgress = null;
        int viewModelEqTrebleLayoutProgressGet = 0;
        ObservableFloat viewModelVolumeSeekbarOpacity = null;
        OnClickListenerImpl onClickListenerImpl2 = null;
        float viewModelSeekbarsOpacityGet = 0.0f;
        boolean viewModelIsEqualiserShowingGet = false;
        BitmapDrawable viewModelSpeakerImageGet = null;
        ObservableInt viewModelEqMaxLayoutStep = null;
        ObservableInt viewModelVolumeSeekLayoutValue = null;
        int viewModelEqBassLayoutProgressGet = 0;
        int viewModelEqMaxLayoutStepGet = 0;
        ObservableInt viewModelEqBassLayoutProgress = null;
        VolumeSpeakerViewModel viewModel = this.mViewModel;
        ObservableFloat viewModelSeekbarsOpacity = null;
        if ((4095 & dirtyFlags) != 0) {
            if (!((2304 & dirtyFlags) == 0 || viewModel == null)) {
                viewModelSoloMulti = viewModel.getSoloMulti();
                if (this.mViewModelOnEqButtonClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl = new OnClickListenerImpl();
                    this.mViewModelOnEqButtonClickedAndroidViewViewOnClickListener = onClickListenerImpl;
                } else {
                    onClickListenerImpl = this.mViewModelOnEqButtonClickedAndroidViewViewOnClickListener;
                }
                onClickListenerImpl2 = onClickListenerImpl.setValue(viewModel);
            }
            if ((2305 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelVolumeMaxLayoutValue = viewModel.volumeMaxLayoutValue;
                }
                updateRegistration(0, (Observable) viewModelVolumeMaxLayoutValue);
                if (viewModelVolumeMaxLayoutValue != null) {
                    viewModelVolumeMaxLayoutValueGet = viewModelVolumeMaxLayoutValue.get();
                }
            }
            if ((2306 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsEqualiserShowing = viewModel.isEqualiserShowing;
                }
                updateRegistration(1, (Observable) viewModelIsEqualiserShowing);
                if (viewModelIsEqualiserShowing != null) {
                    viewModelIsEqualiserShowingGet = viewModelIsEqualiserShowing.get();
                }
                if ((2306 & dirtyFlags) != 0) {
                    if (viewModelIsEqualiserShowingGet) {
                        dirtyFlags |= PlaybackStateCompat.ACTION_PLAY_FROM_URI;
                    } else {
                        dirtyFlags |= PlaybackStateCompat.ACTION_SKIP_TO_QUEUE_ITEM;
                    }
                }
                viewModelIsEqualiserShowingButtonExpandEqualiserAndroidStringVolumeCollapseEqButtonExpandEqualiserAndroidStringVolumeExpandEq = viewModelIsEqualiserShowingGet ? this.buttonExpandEqualiser.getResources().getString(R.string.volume_collapse_eq) : this.buttonExpandEqualiser.getResources().getString(R.string.volume_expand_eq);
            }
            if ((2308 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelSpeakerImage = viewModel.speakerImage;
                }
                updateRegistration(2, (Observable) viewModelSpeakerImage);
                if (viewModelSpeakerImage != null) {
                    viewModelSpeakerImageGet = viewModelSpeakerImage.get();
                }
            }
            if (!((3328 & dirtyFlags) == 0 || viewModel == null)) {
                viewModelRadioName = viewModel.getRadioName();
            }
            if ((2312 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelEqTrebleLayoutProgress = viewModel.eqTrebleLayoutProgress;
                }
                updateRegistration(3, (Observable) viewModelEqTrebleLayoutProgress);
                if (viewModelEqTrebleLayoutProgress != null) {
                    viewModelEqTrebleLayoutProgressGet = viewModelEqTrebleLayoutProgress.get();
                }
            }
            if ((2320 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelVolumeSeekbarOpacity = viewModel.volumeSeekbarOpacity;
                }
                updateRegistration(4, (Observable) viewModelVolumeSeekbarOpacity);
                if (viewModelVolumeSeekbarOpacity != null) {
                    viewModelVolumeSeekbarOpacityGet = viewModelVolumeSeekbarOpacity.get();
                }
            }
            if ((2336 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelEqMaxLayoutStep = viewModel.eqMaxLayoutStep;
                }
                updateRegistration(5, (Observable) viewModelEqMaxLayoutStep);
                if (viewModelEqMaxLayoutStep != null) {
                    viewModelEqMaxLayoutStepGet = viewModelEqMaxLayoutStep.get();
                }
            }
            if ((2368 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelVolumeSeekLayoutValue = viewModel.volumeSeekLayoutValue;
                }
                updateRegistration(6, (Observable) viewModelVolumeSeekLayoutValue);
                if (viewModelVolumeSeekLayoutValue != null) {
                    viewModelVolumeSeekLayoutValueGet = viewModelVolumeSeekLayoutValue.get();
                }
            }
            if ((2432 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelEqBassLayoutProgress = viewModel.eqBassLayoutProgress;
                }
                updateRegistration(7, (Observable) viewModelEqBassLayoutProgress);
                if (viewModelEqBassLayoutProgress != null) {
                    viewModelEqBassLayoutProgressGet = viewModelEqBassLayoutProgress.get();
                }
            }
            if ((2816 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelSeekbarsOpacity = viewModel.seekbarsOpacity;
                }
                updateRegistration(9, (Observable) viewModelSeekbarsOpacity);
                if (viewModelSeekbarsOpacity != null) {
                    viewModelSeekbarsOpacityGet = viewModelSeekbarsOpacity.get();
                }
            }
        }
        if ((2336 & dirtyFlags) != 0) {
            this.bassSeekBar.setMax(viewModelEqMaxLayoutStepGet);
            this.trebleSeekBar.setMax(viewModelEqMaxLayoutStepGet);
        }
        if ((2432 & dirtyFlags) != 0) {
            SeekBarBindingAdapter.setProgress(this.bassSeekBar, viewModelEqBassLayoutProgressGet);
        }
        if ((2304 & dirtyFlags) != 0) {
            this.buttonExpandEqualiser.setOnClickListener(onClickListenerImpl2);
            TextViewBindingAdapter.setText(this.soloMulti, viewModelSoloMulti);
        }
        if ((2306 & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.buttonExpandEqualiser, viewModelIsEqualiserShowingButtonExpandEqualiserAndroidStringVolumeCollapseEqButtonExpandEqualiserAndroidStringVolumeExpandEq);
        }
        if ((2816 & dirtyFlags) != 0 && getBuildSdkInt() >= 11) {
            this.mboundView4.setAlpha(viewModelSeekbarsOpacityGet);
        }
        if ((2308 & dirtyFlags) != 0) {
            ImageViewBindingAdapter.setImageDrawable(this.speakerIcon, viewModelSpeakerImageGet);
        }
        if ((3328 & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.speakerName, viewModelRadioName);
        }
        if ((2312 & dirtyFlags) != 0) {
            SeekBarBindingAdapter.setProgress(this.trebleSeekBar, viewModelEqTrebleLayoutProgressGet);
        }
        if ((2305 & dirtyFlags) != 0) {
            this.volumeSeekBar.setMax(viewModelVolumeMaxLayoutValueGet);
        }
        if ((2368 & dirtyFlags) != 0) {
            SeekBarBindingAdapter.setProgress(this.volumeSeekBar, viewModelVolumeSeekLayoutValueGet);
        }
        if ((2320 & dirtyFlags) != 0 && getBuildSdkInt() >= 11) {
            this.volumeSeekBarContainerLayout.setAlpha(viewModelVolumeSeekbarOpacityGet);
        }
    }

    public static class OnClickListenerImpl implements View.OnClickListener {
        private VolumeSpeakerViewModel value;

        public OnClickListenerImpl setValue(VolumeSpeakerViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onEqButtonClicked(arg0);
        }
    }

    @NonNull
    public static ListItemVolumeScreenSpeakerBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ListItemVolumeScreenSpeakerBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ListItemVolumeScreenSpeakerBinding) DataBindingUtil.inflate(inflater, R.layout.list_item_volume_screen_speaker, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ListItemVolumeScreenSpeakerBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ListItemVolumeScreenSpeakerBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.list_item_volume_screen_speaker, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ListItemVolumeScreenSpeakerBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ListItemVolumeScreenSpeakerBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/list_item_volume_screen_speaker_0".equals(view.getTag())) {
            return new ListItemVolumeScreenSpeakerBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
