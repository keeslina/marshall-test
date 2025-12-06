package com.zoundindustries.marshall.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.Observable;
import android.databinding.ObservableBoolean;
import android.databinding.ObservableField;
import android.databinding.ViewDataBinding;
import android.databinding.adapters.ImageViewBindingAdapter;
import android.databinding.adapters.TextViewBindingAdapter;
import android.databinding.adapters.ViewBindingAdapter;
import android.graphics.drawable.BitmapDrawable;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.percent.PercentRelativeLayout;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.myHome.HomeSpeakerViewModel;
import com.zoundindustries.marshall.widgets.AnimationFreeSwitch;

public class ListItemHomeSpeakerBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final LinearLayout animatedAudioBars;
    @NonNull
    public final RelativeLayout animationSwitchContainer;
    @NonNull
    public final ProgressBar checkMultiRoomSpinner;
    @NonNull
    public final RelativeLayout checkMultiRoomSpinnerContainer;
    @NonNull
    public final ImageView imageViewChevron;
    @NonNull
    public final PercentRelativeLayout layoutGroupingSwitch;
    @NonNull
    public final PercentRelativeLayout layoutSpeakerInfo;
    @NonNull
    public final View leftAudioBar;
    private long mDirtyFlags = -1;
    @Nullable
    private HomeSpeakerViewModel mViewModel;
    private OnClickListenerImpl mViewModelOnListItemClickedAndroidViewViewOnClickListener;
    @NonNull
    private final LinearLayout mboundView0;
    @NonNull
    public final View midleAudioBar;
    @NonNull
    public final LinearLayout playInformationContainerView;
    @NonNull
    public final TextView playInformationTextView;
    @NonNull
    public final ProgressBar progressActivating;
    @NonNull
    public final View rightAudioBar;
    @NonNull
    public final ImageView speakerImageView;
    @NonNull
    public final AnimationFreeSwitch switchGrouping;
    @NonNull
    public final TextView textSpeakerName;

    static {
        sViewsWithIds.put(R.id.layoutSpeakerInfo, 8);
        sViewsWithIds.put(R.id.layoutGroupingSwitch, 9);
        sViewsWithIds.put(R.id.animationSwitchContainer, 10);
        sViewsWithIds.put(R.id.switchGrouping, 11);
        sViewsWithIds.put(R.id.checkMultiRoomSpinnerContainer, 12);
        sViewsWithIds.put(R.id.animatedAudioBars, 13);
        sViewsWithIds.put(R.id.leftAudioBar, 14);
        sViewsWithIds.put(R.id.midleAudioBar, 15);
        sViewsWithIds.put(R.id.rightAudioBar, 16);
    }

    public ListItemHomeSpeakerBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 8);
        Object[] bindings = mapBindings(bindingComponent, root, 17, sIncludes, sViewsWithIds);
        this.animatedAudioBars = (LinearLayout) bindings[13];
        this.animationSwitchContainer = (RelativeLayout) bindings[10];
        this.checkMultiRoomSpinner = (ProgressBar) bindings[3];
        this.checkMultiRoomSpinner.setTag((Object) null);
        this.checkMultiRoomSpinnerContainer = (RelativeLayout) bindings[12];
        this.imageViewChevron = (ImageView) bindings[4];
        this.imageViewChevron.setTag((Object) null);
        this.layoutGroupingSwitch = (PercentRelativeLayout) bindings[9];
        this.layoutSpeakerInfo = (PercentRelativeLayout) bindings[8];
        this.leftAudioBar = (View) bindings[14];
        this.mboundView0 = (LinearLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.midleAudioBar = (View) bindings[15];
        this.playInformationContainerView = (LinearLayout) bindings[6];
        this.playInformationContainerView.setTag((Object) null);
        this.playInformationTextView = (TextView) bindings[7];
        this.playInformationTextView.setTag((Object) null);
        this.progressActivating = (ProgressBar) bindings[5];
        this.progressActivating.setTag((Object) null);
        this.rightAudioBar = (View) bindings[16];
        this.speakerImageView = (ImageView) bindings[1];
        this.speakerImageView.setTag((Object) null);
        this.switchGrouping = (AnimationFreeSwitch) bindings[11];
        this.textSpeakerName = (TextView) bindings[2];
        this.textSpeakerName.setTag((Object) null);
        setRootTag(root);
        invalidateAll();
    }

    public void invalidateAll() {
        synchronized (this) {
            this.mDirtyFlags = 512;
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
        setViewModel((HomeSpeakerViewModel) variable);
        return true;
    }

    public void setViewModel(@Nullable HomeSpeakerViewModel ViewModel) {
        updateRegistration(7, (Observable) ViewModel);
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= 128;
        }
        notifyPropertyChanged(4);
        super.requestRebind();
    }

    @Nullable
    public HomeSpeakerViewModel getViewModel() {
        return this.mViewModel;
    }

    /* access modifiers changed from: protected */
    public boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
            case 0:
                return onChangeViewModelIsMultiModeChanging((ObservableBoolean) object, fieldId);
            case 1:
                return onChangeViewModelLoading((ObservableBoolean) object, fieldId);
            case 2:
                return onChangeViewModelIsPlaying((ObservableBoolean) object, fieldId);
            case 3:
                return onChangeViewModelPlayingInformation((ObservableField) object, fieldId);
            case 4:
                return onChangeViewModelSpeakerImage((ObservableField) object, fieldId);
            case 5:
                return onChangeViewModelIsGuestSpeaker((ObservableBoolean) object, fieldId);
            case 6:
                return onChangeViewModelIsMasterPresent((ObservableBoolean) object, fieldId);
            case 7:
                return onChangeViewModel((HomeSpeakerViewModel) object, fieldId);
            default:
                return false;
        }
    }

    private boolean onChangeViewModelIsMultiModeChanging(ObservableBoolean ViewModelIsMultiModeChanging, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1;
        }
        return true;
    }

    private boolean onChangeViewModelLoading(ObservableBoolean ViewModelLoading, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 2;
        }
        return true;
    }

    private boolean onChangeViewModelIsPlaying(ObservableBoolean ViewModelIsPlaying, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 4;
        }
        return true;
    }

    private boolean onChangeViewModelPlayingInformation(ObservableField<String> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 8;
        }
        return true;
    }

    private boolean onChangeViewModelSpeakerImage(ObservableField<BitmapDrawable> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 16;
        }
        return true;
    }

    private boolean onChangeViewModelIsGuestSpeaker(ObservableBoolean ViewModelIsGuestSpeaker, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 32;
        }
        return true;
    }

    private boolean onChangeViewModelIsMasterPresent(ObservableBoolean ViewModelIsMasterPresent, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 64;
        }
        return true;
    }

    private boolean onChangeViewModel(HomeSpeakerViewModel ViewModel, int fieldId) {
        if (fieldId == 0) {
            synchronized (this) {
                this.mDirtyFlags |= 128;
            }
            return true;
        } else if (fieldId != 1) {
            return false;
        } else {
            synchronized (this) {
                this.mDirtyFlags |= 256;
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
        int viewModelIsMultiModeChangingViewVISIBLEViewGONE = 0;
        float viewModelIsMasterPresentFloat10fFloat05f = 0.0f;
        boolean viewModelLoadingGet = false;
        boolean viewModelIsGuestSpeaker = false;
        ObservableBoolean viewModelIsMultiModeChanging = null;
        boolean viewModelLoading = false;
        OnClickListenerImpl onClickListenerImpl2 = null;
        ObservableBoolean ViewModelLoading1 = null;
        boolean viewModelIsGuestSpeakerGet = false;
        int viewModelIsPlayingViewVISIBLEViewINVISIBLE = 0;
        boolean viewModelIsMultiModeChangingGet = false;
        int viewModelLoadingViewModelIsGuestSpeakerBooleanFalseViewVISIBLEViewGONE = 0;
        ObservableBoolean viewModelIsPlaying = null;
        ObservableField<String> viewModelPlayingInformation = null;
        ObservableField<BitmapDrawable> viewModelSpeakerImage = null;
        String viewModelRadioName = null;
        String viewModelPlayingInformationGet = null;
        BitmapDrawable viewModelSpeakerImageGet = null;
        boolean viewModelIsMasterPresentGet = false;
        int viewModelLoadingViewVISIBLEViewGONE = 0;
        ObservableBoolean ViewModelIsGuestSpeaker1 = null;
        ObservableBoolean viewModelIsMasterPresent = null;
        boolean viewModelIsPlayingGet = false;
        HomeSpeakerViewModel viewModel = this.mViewModel;
        if ((1023 & dirtyFlags) != 0) {
            if ((641 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsMultiModeChanging = viewModel.isMultiModeChanging;
                }
                updateRegistration(0, (Observable) viewModelIsMultiModeChanging);
                if (viewModelIsMultiModeChanging != null) {
                    viewModelIsMultiModeChangingGet = viewModelIsMultiModeChanging.get();
                }
                if ((641 & dirtyFlags) != 0) {
                    if (viewModelIsMultiModeChangingGet) {
                        dirtyFlags |= PlaybackStateCompat.ACTION_PLAY_FROM_SEARCH;
                    } else {
                        dirtyFlags |= 1024;
                    }
                }
                viewModelIsMultiModeChangingViewVISIBLEViewGONE = viewModelIsMultiModeChangingGet ? 0 : 8;
            }
            if ((704 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    if (this.mViewModelOnListItemClickedAndroidViewViewOnClickListener == null) {
                        onClickListenerImpl = new OnClickListenerImpl();
                        this.mViewModelOnListItemClickedAndroidViewViewOnClickListener = onClickListenerImpl;
                    } else {
                        onClickListenerImpl = this.mViewModelOnListItemClickedAndroidViewViewOnClickListener;
                    }
                    onClickListenerImpl2 = onClickListenerImpl.setValue(viewModel);
                    viewModelIsMasterPresent = viewModel.isMasterPresent;
                }
                updateRegistration(6, (Observable) viewModelIsMasterPresent);
                if (viewModelIsMasterPresent != null) {
                    viewModelIsMasterPresentGet = viewModelIsMasterPresent.get();
                }
                if ((704 & dirtyFlags) != 0) {
                    if (viewModelIsMasterPresentGet) {
                        dirtyFlags |= PlaybackStateCompat.ACTION_PLAY_FROM_URI;
                    } else {
                        dirtyFlags |= PlaybackStateCompat.ACTION_SKIP_TO_QUEUE_ITEM;
                    }
                }
                viewModelIsMasterPresentFloat10fFloat05f = viewModelIsMasterPresentGet ? 1.0f : 0.5f;
            }
            if ((674 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    ViewModelLoading1 = viewModel.loading;
                }
                updateRegistration(1, (Observable) ViewModelLoading1);
                if (ViewModelLoading1 != null) {
                    viewModelLoadingGet = ViewModelLoading1.get();
                }
                if ((642 & dirtyFlags) != 0) {
                    if (viewModelLoadingGet) {
                        dirtyFlags |= 2097152;
                    } else {
                        dirtyFlags |= 1048576;
                    }
                }
                viewModelLoading = !viewModelLoadingGet;
                if ((674 & dirtyFlags) != 0) {
                    if (viewModelLoading) {
                        dirtyFlags |= PlaybackStateCompat.ACTION_PREPARE_FROM_URI;
                    } else {
                        dirtyFlags |= PlaybackStateCompat.ACTION_PREPARE_FROM_SEARCH;
                    }
                }
                if ((642 & dirtyFlags) != 0) {
                    viewModelLoadingViewVISIBLEViewGONE = viewModelLoadingGet ? 0 : 8;
                }
            }
            if ((644 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsPlaying = viewModel.isPlaying;
                }
                updateRegistration(2, (Observable) viewModelIsPlaying);
                if (viewModelIsPlaying != null) {
                    viewModelIsPlayingGet = viewModelIsPlaying.get();
                }
                if ((644 & dirtyFlags) != 0) {
                    if (viewModelIsPlayingGet) {
                        dirtyFlags |= PlaybackStateCompat.ACTION_PREPARE_FROM_MEDIA_ID;
                    } else {
                        dirtyFlags |= PlaybackStateCompat.ACTION_PREPARE;
                    }
                }
                viewModelIsPlayingViewVISIBLEViewINVISIBLE = viewModelIsPlayingGet ? 0 : 4;
            }
            if ((648 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelPlayingInformation = viewModel.playingInformation;
                }
                updateRegistration(3, (Observable) viewModelPlayingInformation);
                if (viewModelPlayingInformation != null) {
                    viewModelPlayingInformationGet = viewModelPlayingInformation.get();
                }
            }
            if ((656 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelSpeakerImage = viewModel.speakerImage;
                }
                updateRegistration(4, (Observable) viewModelSpeakerImage);
                if (viewModelSpeakerImage != null) {
                    viewModelSpeakerImageGet = viewModelSpeakerImage.get();
                }
            }
            if (!((896 & dirtyFlags) == 0 || viewModel == null)) {
                viewModelRadioName = viewModel.getRadioName();
            }
        }
        if ((PlaybackStateCompat.ACTION_PREPARE_FROM_URI & dirtyFlags) != 0) {
            if (viewModel != null) {
                ViewModelIsGuestSpeaker1 = viewModel.isGuestSpeaker;
            }
            updateRegistration(5, (Observable) ViewModelIsGuestSpeaker1);
            if (ViewModelIsGuestSpeaker1 != null) {
                viewModelIsGuestSpeakerGet = ViewModelIsGuestSpeaker1.get();
            }
            viewModelIsGuestSpeaker = !viewModelIsGuestSpeakerGet;
        }
        if ((674 & dirtyFlags) != 0) {
            boolean viewModelLoadingViewModelIsGuestSpeakerBooleanFalse = viewModelLoading ? viewModelIsGuestSpeaker : false;
            if ((674 & dirtyFlags) != 0) {
                if (viewModelLoadingViewModelIsGuestSpeakerBooleanFalse) {
                    dirtyFlags |= PlaybackStateCompat.ACTION_SET_SHUFFLE_MODE_ENABLED;
                } else {
                    dirtyFlags |= PlaybackStateCompat.ACTION_SET_REPEAT_MODE;
                }
            }
            viewModelLoadingViewModelIsGuestSpeakerBooleanFalseViewVISIBLEViewGONE = viewModelLoadingViewModelIsGuestSpeakerBooleanFalse ? 0 : 8;
        }
        if ((641 & dirtyFlags) != 0) {
            this.checkMultiRoomSpinner.setVisibility(viewModelIsMultiModeChangingViewVISIBLEViewGONE);
        }
        if ((674 & dirtyFlags) != 0) {
            this.imageViewChevron.setVisibility(viewModelLoadingViewModelIsGuestSpeakerBooleanFalseViewVISIBLEViewGONE);
        }
        if ((704 & dirtyFlags) != 0) {
            ViewBindingAdapter.setOnClick(this.mboundView0, onClickListenerImpl2, viewModelIsMasterPresentGet);
            if (getBuildSdkInt() >= 11) {
                this.speakerImageView.setAlpha(viewModelIsMasterPresentFloat10fFloat05f);
                this.textSpeakerName.setAlpha(viewModelIsMasterPresentFloat10fFloat05f);
            }
        }
        if ((644 & dirtyFlags) != 0) {
            this.playInformationContainerView.setVisibility(viewModelIsPlayingViewVISIBLEViewINVISIBLE);
        }
        if ((648 & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.playInformationTextView, viewModelPlayingInformationGet);
        }
        if ((642 & dirtyFlags) != 0) {
            this.progressActivating.setVisibility(viewModelLoadingViewVISIBLEViewGONE);
        }
        if ((656 & dirtyFlags) != 0) {
            ImageViewBindingAdapter.setImageDrawable(this.speakerImageView, viewModelSpeakerImageGet);
        }
        if ((896 & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.textSpeakerName, viewModelRadioName);
        }
    }

    public static class OnClickListenerImpl implements View.OnClickListener {
        private HomeSpeakerViewModel value;

        public OnClickListenerImpl setValue(HomeSpeakerViewModel value2) {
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
    public static ListItemHomeSpeakerBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ListItemHomeSpeakerBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (ListItemHomeSpeakerBinding) DataBindingUtil.inflate(inflater, R.layout.list_item_home_speaker, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static ListItemHomeSpeakerBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ListItemHomeSpeakerBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.list_item_home_speaker, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static ListItemHomeSpeakerBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static ListItemHomeSpeakerBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/list_item_home_speaker_0".equals(view.getTag())) {
            return new ListItemHomeSpeakerBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
