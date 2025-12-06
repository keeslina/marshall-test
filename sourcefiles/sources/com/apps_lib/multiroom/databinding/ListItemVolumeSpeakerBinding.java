package com.apps_lib.multiroom.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.Observable;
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
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.apps_lib.multiroom.volume.VolumeSpeakerViewModel;
import com.apps_lib.multiroom.widgets.NoJumpSeekBar;
import com.zoundindustries.marshall.R;

public class ListItemVolumeSpeakerBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final LinearLayout layoutSpeakerInfo;
    private long mDirtyFlags = -1;
    @Nullable
    private VolumeSpeakerViewModel mViewModel;
    @NonNull
    private final LinearLayout mboundView0;
    @NonNull
    private final ImageView mboundView1;
    @NonNull
    public final TextView textSoloMulti;
    @NonNull
    public final TextView textSpeakerName;
    @NonNull
    public final NoJumpSeekBar volumeSeekBar;

    static {
        sViewsWithIds.put(R.id.layoutSpeakerInfo, 5);
    }

    public ListItemVolumeSpeakerBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 5);
        Object[] bindings = mapBindings(bindingComponent, root, 6, sIncludes, sViewsWithIds);
        this.layoutSpeakerInfo = (LinearLayout) bindings[5];
        this.mboundView0 = (LinearLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.mboundView1 = (ImageView) bindings[1];
        this.mboundView1.setTag((Object) null);
        this.textSoloMulti = (TextView) bindings[3];
        this.textSoloMulti.setTag((Object) null);
        this.textSpeakerName = (TextView) bindings[2];
        this.textSpeakerName.setTag((Object) null);
        this.volumeSeekBar = (NoJumpSeekBar) bindings[4];
        this.volumeSeekBar.setTag((Object) null);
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
        setViewModel((VolumeSpeakerViewModel) variable);
        return true;
    }

    public void setViewModel(@Nullable VolumeSpeakerViewModel ViewModel) {
        updateRegistration(3, (Observable) ViewModel);
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= 8;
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
                return onChangeViewModelSpeakerImage((ObservableField) object, fieldId);
            case 2:
                return onChangeViewModelVolumeSeekLayoutValue((ObservableInt) object, fieldId);
            case 3:
                return onChangeViewModel((VolumeSpeakerViewModel) object, fieldId);
            case 4:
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

    private boolean onChangeViewModelSpeakerImage(ObservableField<BitmapDrawable> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 2;
        }
        return true;
    }

    private boolean onChangeViewModelVolumeSeekLayoutValue(ObservableInt ViewModelVolumeSeekLayoutValue, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 4;
        }
        return true;
    }

    private boolean onChangeViewModel(VolumeSpeakerViewModel ViewModel, int fieldId) {
        if (fieldId == 0) {
            synchronized (this) {
                this.mDirtyFlags |= 8;
            }
            return true;
        } else if (fieldId != 1) {
            return false;
        } else {
            synchronized (this) {
                this.mDirtyFlags |= 32;
            }
            return true;
        }
    }

    private boolean onChangeViewModelSeekbarsOpacity(ObservableFloat ViewModelSeekbarsOpacity, int fieldId) {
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
        synchronized (this) {
            dirtyFlags = this.mDirtyFlags;
            this.mDirtyFlags = 0;
        }
        String viewModelSoloMulti = null;
        ObservableInt viewModelVolumeMaxLayoutValue = null;
        int viewModelVolumeSeekLayoutValueGet = 0;
        int viewModelVolumeMaxLayoutValueGet = 0;
        ObservableField<BitmapDrawable> viewModelSpeakerImage = null;
        String viewModelRadioName = null;
        float viewModelSeekbarsOpacityGet = 0.0f;
        BitmapDrawable viewModelSpeakerImageGet = null;
        ObservableInt viewModelVolumeSeekLayoutValue = null;
        VolumeSpeakerViewModel viewModel = this.mViewModel;
        ObservableFloat viewModelSeekbarsOpacity = null;
        if ((127 & dirtyFlags) != 0) {
            if (!((72 & dirtyFlags) == 0 || viewModel == null)) {
                viewModelSoloMulti = viewModel.getSoloMulti();
            }
            if ((73 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelVolumeMaxLayoutValue = viewModel.volumeMaxLayoutValue;
                }
                updateRegistration(0, (Observable) viewModelVolumeMaxLayoutValue);
                if (viewModelVolumeMaxLayoutValue != null) {
                    viewModelVolumeMaxLayoutValueGet = viewModelVolumeMaxLayoutValue.get();
                }
            }
            if ((74 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelSpeakerImage = viewModel.speakerImage;
                }
                updateRegistration(1, (Observable) viewModelSpeakerImage);
                if (viewModelSpeakerImage != null) {
                    viewModelSpeakerImageGet = viewModelSpeakerImage.get();
                }
            }
            if (!((104 & dirtyFlags) == 0 || viewModel == null)) {
                viewModelRadioName = viewModel.getRadioName();
            }
            if ((76 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelVolumeSeekLayoutValue = viewModel.volumeSeekLayoutValue;
                }
                updateRegistration(2, (Observable) viewModelVolumeSeekLayoutValue);
                if (viewModelVolumeSeekLayoutValue != null) {
                    viewModelVolumeSeekLayoutValueGet = viewModelVolumeSeekLayoutValue.get();
                }
            }
            if ((88 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelSeekbarsOpacity = viewModel.seekbarsOpacity;
                }
                updateRegistration(4, (Observable) viewModelSeekbarsOpacity);
                if (viewModelSeekbarsOpacity != null) {
                    viewModelSeekbarsOpacityGet = viewModelSeekbarsOpacity.get();
                }
            }
        }
        if ((74 & dirtyFlags) != 0) {
            ImageViewBindingAdapter.setImageDrawable(this.mboundView1, viewModelSpeakerImageGet);
        }
        if ((72 & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.textSoloMulti, viewModelSoloMulti);
        }
        if ((104 & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.textSpeakerName, viewModelRadioName);
        }
        if ((73 & dirtyFlags) != 0) {
            this.volumeSeekBar.setMax(viewModelVolumeMaxLayoutValueGet);
        }
        if ((76 & dirtyFlags) != 0) {
            SeekBarBindingAdapter.setProgress(this.volumeSeekBar, viewModelVolumeSeekLayoutValueGet);
        }
        if ((88 & dirtyFlags) != 0 && getBuildSdkInt() >= 11) {
            this.volumeSeekBar.setAlpha(viewModelSeekbarsOpacityGet);
        }
    }

    @NonNull
    public static ListItemVolumeSpeakerBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ListItemVolumeSpeakerBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ListItemVolumeSpeakerBinding) DataBindingUtil.inflate(inflater, R.layout.list_item_volume_speaker, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ListItemVolumeSpeakerBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ListItemVolumeSpeakerBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.list_item_volume_speaker, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ListItemVolumeSpeakerBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ListItemVolumeSpeakerBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/list_item_volume_speaker_0".equals(view.getTag())) {
            return new ListItemVolumeSpeakerBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
