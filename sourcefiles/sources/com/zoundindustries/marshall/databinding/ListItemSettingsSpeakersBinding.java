package com.zoundindustries.marshall.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.Observable;
import android.databinding.ObservableBoolean;
import android.databinding.ObservableField;
import android.databinding.ViewDataBinding;
import android.databinding.adapters.ImageViewBindingAdapter;
import android.databinding.adapters.TextViewBindingAdapter;
import android.graphics.drawable.BitmapDrawable;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.percent.PercentRelativeLayout;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.settings.solo.speakerList.SettingsSpeakersItemViewModel;

public class ListItemSettingsSpeakersBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final FrameLayout imageContainerLayout;
    @NonNull
    public final ImageView imageViewChevron;
    private long mDirtyFlags = -1;
    @Nullable
    private SettingsSpeakersItemViewModel mViewModel;
    private OnClickListenerImpl mViewModelOnListItemClickedAndroidViewViewOnClickListener;
    @NonNull
    private final PercentRelativeLayout mboundView0;
    @NonNull
    public final ImageView speakerImageView;
    @NonNull
    public final TextView speakerNameTextView;

    static {
        sViewsWithIds.put(R.id.imageContainerLayout, 4);
    }

    public ListItemSettingsSpeakersBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 3);
        Object[] bindings = mapBindings(bindingComponent, root, 5, sIncludes, sViewsWithIds);
        this.imageContainerLayout = (FrameLayout) bindings[4];
        this.imageViewChevron = (ImageView) bindings[3];
        this.imageViewChevron.setTag((Object) null);
        this.mboundView0 = (PercentRelativeLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.speakerImageView = (ImageView) bindings[1];
        this.speakerImageView.setTag((Object) null);
        this.speakerNameTextView = (TextView) bindings[2];
        this.speakerNameTextView.setTag((Object) null);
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
        setViewModel((SettingsSpeakersItemViewModel) variable);
        return true;
    }

    public void setViewModel(@Nullable SettingsSpeakersItemViewModel ViewModel) {
        updateRegistration(2, (Observable) ViewModel);
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= 4;
        }
        notifyPropertyChanged(4);
        super.requestRebind();
    }

    @Nullable
    public SettingsSpeakersItemViewModel getViewModel() {
        return this.mViewModel;
    }

    /* access modifiers changed from: protected */
    public boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
            case 0:
                return onChangeViewModelIsMarshallSpeaker((ObservableBoolean) object, fieldId);
            case 1:
                return onChangeViewModelSpeakerImage((ObservableField) object, fieldId);
            case 2:
                return onChangeViewModel((SettingsSpeakersItemViewModel) object, fieldId);
            default:
                return false;
        }
    }

    private boolean onChangeViewModelIsMarshallSpeaker(ObservableBoolean ViewModelIsMarshallSpeaker, int fieldId) {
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

    private boolean onChangeViewModel(SettingsSpeakersItemViewModel ViewModel, int fieldId) {
        if (fieldId == 0) {
            synchronized (this) {
                this.mDirtyFlags |= 4;
            }
            return true;
        } else if (fieldId != 3) {
            return false;
        } else {
            synchronized (this) {
                this.mDirtyFlags |= 8;
            }
            return true;
        }
    }

    /* access modifiers changed from: protected */
    public void executeBindings() {
        long dirtyFlags;
        OnClickListenerImpl onClickListenerImpl;
        synchronized (this) {
            dirtyFlags = this.mDirtyFlags;
            this.mDirtyFlags = 0;
        }
        String viewModelSpeakerName = null;
        boolean viewModelIsMarshallSpeakerGet = false;
        View.OnClickListener viewModelOnListItemClickedAndroidViewViewOnClickListener = null;
        float viewModelIsMarshallSpeakerFloat10fFloat05f = 0.0f;
        ObservableBoolean viewModelIsMarshallSpeaker = null;
        ObservableField<BitmapDrawable> viewModelSpeakerImage = null;
        int viewModelIsMarshallSpeakerViewVISIBLEViewGONE = 0;
        BitmapDrawable viewModelSpeakerImageGet = null;
        SettingsSpeakersItemViewModel viewModel = this.mViewModel;
        if ((31 & dirtyFlags) != 0) {
            if (!((28 & dirtyFlags) == 0 || viewModel == null)) {
                viewModelSpeakerName = viewModel.getSpeakerName();
            }
            if (!((20 & dirtyFlags) == 0 || viewModel == null)) {
                if (this.mViewModelOnListItemClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl = new OnClickListenerImpl();
                    this.mViewModelOnListItemClickedAndroidViewViewOnClickListener = onClickListenerImpl;
                } else {
                    onClickListenerImpl = this.mViewModelOnListItemClickedAndroidViewViewOnClickListener;
                }
                viewModelOnListItemClickedAndroidViewViewOnClickListener = onClickListenerImpl.setValue(viewModel);
            }
            if ((21 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsMarshallSpeaker = viewModel.isMarshallSpeaker;
                }
                updateRegistration(0, (Observable) viewModelIsMarshallSpeaker);
                if (viewModelIsMarshallSpeaker != null) {
                    viewModelIsMarshallSpeakerGet = viewModelIsMarshallSpeaker.get();
                }
                if ((21 & dirtyFlags) != 0) {
                    if (viewModelIsMarshallSpeakerGet) {
                        dirtyFlags = dirtyFlags | 64 | 256;
                    } else {
                        dirtyFlags = dirtyFlags | 32 | 128;
                    }
                }
                viewModelIsMarshallSpeakerFloat10fFloat05f = viewModelIsMarshallSpeakerGet ? 1.0f : 0.5f;
                viewModelIsMarshallSpeakerViewVISIBLEViewGONE = viewModelIsMarshallSpeakerGet ? 0 : 8;
            }
            if ((22 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelSpeakerImage = viewModel.speakerImage;
                }
                updateRegistration(1, (Observable) viewModelSpeakerImage);
                if (viewModelSpeakerImage != null) {
                    viewModelSpeakerImageGet = viewModelSpeakerImage.get();
                }
            }
        }
        if ((21 & dirtyFlags) != 0) {
            this.imageViewChevron.setVisibility(viewModelIsMarshallSpeakerViewVISIBLEViewGONE);
            if (getBuildSdkInt() >= 11) {
                this.speakerImageView.setAlpha(viewModelIsMarshallSpeakerFloat10fFloat05f);
                this.speakerNameTextView.setAlpha(viewModelIsMarshallSpeakerFloat10fFloat05f);
            }
        }
        if ((20 & dirtyFlags) != 0) {
            this.mboundView0.setOnClickListener(viewModelOnListItemClickedAndroidViewViewOnClickListener);
        }
        if ((22 & dirtyFlags) != 0) {
            ImageViewBindingAdapter.setImageDrawable(this.speakerImageView, viewModelSpeakerImageGet);
        }
        if ((28 & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.speakerNameTextView, viewModelSpeakerName);
        }
    }

    public static class OnClickListenerImpl implements View.OnClickListener {
        private SettingsSpeakersItemViewModel value;

        public OnClickListenerImpl setValue(SettingsSpeakersItemViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onListItemClicked(arg0);
        }
    }

    @NonNull
    public static ListItemSettingsSpeakersBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ListItemSettingsSpeakersBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ListItemSettingsSpeakersBinding) DataBindingUtil.inflate(inflater, R.layout.list_item_settings_speakers, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ListItemSettingsSpeakersBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ListItemSettingsSpeakersBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.list_item_settings_speakers, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ListItemSettingsSpeakersBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ListItemSettingsSpeakersBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/list_item_settings_speakers_0".equals(view.getTag())) {
            return new ListItemSettingsSpeakersBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
