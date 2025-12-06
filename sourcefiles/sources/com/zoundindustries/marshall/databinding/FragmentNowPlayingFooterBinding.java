package com.zoundindustries.marshall.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.Observable;
import android.databinding.ObservableBoolean;
import android.databinding.ObservableField;
import android.databinding.ViewDataBinding;
import android.databinding.adapters.ImageViewBindingAdapter;
import android.databinding.adapters.TextViewBindingAdapter;
import android.graphics.drawable.Drawable;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.percent.PercentRelativeLayout;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.nowPlaying.NowPlayingFooterViewModel;
import org.apache.commons.io.FileUtils;

public class FragmentNowPlayingFooterBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final ImageView imageSource;
    private long mDirtyFlags = -1;
    @Nullable
    private NowPlayingFooterViewModel mViewModel;
    private OnClickListenerImpl1 mViewModelOnPauseClickedAndroidViewViewOnClickListener;
    private OnClickListenerImpl mViewModelOnPlayClickedAndroidViewViewOnClickListener;
    @NonNull
    private final FrameLayout mboundView0;
    @NonNull
    private final ProgressBar mboundView9;
    @NonNull
    public final TextView multiOrSpeakerName;
    @NonNull
    public final TextView nowPlayingContent;
    @NonNull
    public final PercentRelativeLayout nowPlayingFooterLayout;
    @NonNull
    public final ImageButton pauseButton;
    @NonNull
    public final ImageButton playButton;
    @NonNull
    public final FrameLayout playPauseLayout;
    @NonNull
    public final TextView preset;
    @NonNull
    public final LinearLayout sourceLayout;
    @NonNull
    public final ImageView spotifyImageView;
    @NonNull
    public final ImageButton stopButton;

    static {
        sViewsWithIds.put(R.id.sourceLayout, 12);
    }

    public FragmentNowPlayingFooterBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 13);
        Object[] bindings = mapBindings(bindingComponent, root, 13, sIncludes, sViewsWithIds);
        this.imageSource = (ImageView) bindings[3];
        this.imageSource.setTag((Object) null);
        this.mboundView0 = (FrameLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.mboundView9 = (ProgressBar) bindings[9];
        this.mboundView9.setTag((Object) null);
        this.multiOrSpeakerName = (TextView) bindings[10];
        this.multiOrSpeakerName.setTag((Object) null);
        this.nowPlayingContent = (TextView) bindings[11];
        this.nowPlayingContent.setTag((Object) null);
        this.nowPlayingFooterLayout = (PercentRelativeLayout) bindings[1];
        this.nowPlayingFooterLayout.setTag((Object) null);
        this.pauseButton = (ImageButton) bindings[7];
        this.pauseButton.setTag((Object) null);
        this.playButton = (ImageButton) bindings[6];
        this.playButton.setTag((Object) null);
        this.playPauseLayout = (FrameLayout) bindings[5];
        this.playPauseLayout.setTag((Object) null);
        this.preset = (TextView) bindings[2];
        this.preset.setTag((Object) null);
        this.sourceLayout = (LinearLayout) bindings[12];
        this.spotifyImageView = (ImageView) bindings[4];
        this.spotifyImageView.setTag((Object) null);
        this.stopButton = (ImageButton) bindings[8];
        this.stopButton.setTag((Object) null);
        setRootTag(root);
        invalidateAll();
    }

    public void invalidateAll() {
        synchronized (this) {
            this.mDirtyFlags = PlaybackStateCompat.ACTION_PREPARE;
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
        setViewModel((NowPlayingFooterViewModel) variable);
        return true;
    }

    public void setViewModel(@Nullable NowPlayingFooterViewModel ViewModel) {
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= PlaybackStateCompat.ACTION_PLAY_FROM_URI;
        }
        notifyPropertyChanged(4);
        super.requestRebind();
    }

    @Nullable
    public NowPlayingFooterViewModel getViewModel() {
        return this.mViewModel;
    }

    /* access modifiers changed from: protected */
    public boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
            case 0:
                return onChangeViewModelIsPauseButtonVisible((ObservableBoolean) object, fieldId);
            case 1:
                return onChangeViewModelPlayPauseButtonsLayoutVisible((ObservableBoolean) object, fieldId);
            case 2:
                return onChangeViewModelSourceImage((ObservableField) object, fieldId);
            case 3:
                return onChangeViewModelMultiOrSpeakerName((ObservableField) object, fieldId);
            case 4:
                return onChangeViewModelFooterIsVisible((ObservableBoolean) object, fieldId);
            case 5:
                return onChangeViewModelIsPlayButtonVisible((ObservableBoolean) object, fieldId);
            case 6:
                return onChangeViewModelSourceIsSelected((ObservableBoolean) object, fieldId);
            case 7:
                return onChangeViewModelIsStopButtonVisible((ObservableBoolean) object, fieldId);
            case 8:
                return onChangeViewModelIsSmallSpotifyLogoVisible((ObservableBoolean) object, fieldId);
            case 9:
                return onChangeViewModelPresetIsSelected((ObservableBoolean) object, fieldId);
            case 10:
                return onChangeViewModelIsBuffering((ObservableBoolean) object, fieldId);
            case 11:
                return onChangeViewModelNowPlayingContent((ObservableField) object, fieldId);
            case 12:
                return onChangeViewModelPresetNumber((ObservableField) object, fieldId);
            default:
                return false;
        }
    }

    private boolean onChangeViewModelIsPauseButtonVisible(ObservableBoolean ViewModelIsPauseButtonVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1;
        }
        return true;
    }

    private boolean onChangeViewModelPlayPauseButtonsLayoutVisible(ObservableBoolean ViewModelPlayPauseButtonsLayoutVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 2;
        }
        return true;
    }

    private boolean onChangeViewModelSourceImage(ObservableField<Drawable> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 4;
        }
        return true;
    }

    private boolean onChangeViewModelMultiOrSpeakerName(ObservableField<String> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 8;
        }
        return true;
    }

    private boolean onChangeViewModelFooterIsVisible(ObservableBoolean ViewModelFooterIsVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 16;
        }
        return true;
    }

    private boolean onChangeViewModelIsPlayButtonVisible(ObservableBoolean ViewModelIsPlayButtonVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 32;
        }
        return true;
    }

    private boolean onChangeViewModelSourceIsSelected(ObservableBoolean ViewModelSourceIsSelected, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 64;
        }
        return true;
    }

    private boolean onChangeViewModelIsStopButtonVisible(ObservableBoolean ViewModelIsStopButtonVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 128;
        }
        return true;
    }

    private boolean onChangeViewModelIsSmallSpotifyLogoVisible(ObservableBoolean ViewModelIsSmallSpotifyLogoVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 256;
        }
        return true;
    }

    private boolean onChangeViewModelPresetIsSelected(ObservableBoolean ViewModelPresetIsSelected, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 512;
        }
        return true;
    }

    private boolean onChangeViewModelIsBuffering(ObservableBoolean ViewModelIsBuffering, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1024;
        }
        return true;
    }

    private boolean onChangeViewModelNowPlayingContent(ObservableField<String> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= PlaybackStateCompat.ACTION_PLAY_FROM_SEARCH;
        }
        return true;
    }

    private boolean onChangeViewModelPresetNumber(ObservableField<String> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= PlaybackStateCompat.ACTION_SKIP_TO_QUEUE_ITEM;
        }
        return true;
    }

    /* access modifiers changed from: protected */
    public void executeBindings() {
        long dirtyFlags;
        OnClickListenerImpl onClickListenerImpl;
        OnClickListenerImpl1 onClickListenerImpl1;
        synchronized (this) {
            dirtyFlags = this.mDirtyFlags;
            this.mDirtyFlags = 0;
        }
        int viewModelIsPauseButtonVisibleViewVISIBLEViewGONE = 0;
        ObservableBoolean viewModelIsPauseButtonVisible = null;
        ObservableBoolean viewModelPlayPauseButtonsLayoutVisible = null;
        boolean viewModelIsPlayButtonVisibleGet = false;
        ObservableField<Drawable> viewModelSourceImage = null;
        boolean viewModelSourceIsSelectedGet = false;
        OnClickListenerImpl onClickListenerImpl2 = null;
        ObservableField<String> viewModelMultiOrSpeakerName = null;
        int viewModelIsBufferingViewVISIBLEViewINVISIBLE = 0;
        String viewModelPresetNumberGet = null;
        boolean viewModelFooterIsVisibleGet = false;
        int viewModelIsPlayButtonVisibleViewVISIBLEViewGONE = 0;
        boolean viewModelPresetIsSelectedGet = false;
        ObservableBoolean viewModelFooterIsVisible = null;
        ObservableBoolean viewModelIsPlayButtonVisible = null;
        int viewModelPresetIsSelectedViewVISIBLEViewGONE = 0;
        int viewModelFooterIsVisibleViewVISIBLEViewGONE = 0;
        String viewModelNowPlayingContentGet = null;
        int viewModelIsSmallSpotifyLogoVisibleViewVISIBLEViewGONE = 0;
        boolean viewModelIsSmallSpotifyLogoVisibleGet = false;
        ObservableBoolean viewModelSourceIsSelected = null;
        OnClickListenerImpl1 onClickListenerImpl12 = null;
        Drawable viewModelSourceImageGet = null;
        ObservableBoolean viewModelIsStopButtonVisible = null;
        ObservableBoolean viewModelIsSmallSpotifyLogoVisible = null;
        boolean viewModelIsPauseButtonVisibleGet = false;
        boolean viewModelIsBufferingGet = false;
        boolean viewModelIsStopButtonVisibleGet = false;
        int viewModelSourceIsSelectedViewVISIBLEViewGONE = 0;
        ObservableBoolean viewModelPresetIsSelected = null;
        ObservableBoolean viewModelIsBuffering = null;
        int viewModelPlayPauseButtonsLayoutVisibleViewVISIBLEViewINVISIBLE = 0;
        boolean viewModelPlayPauseButtonsLayoutVisibleGet = false;
        int viewModelIsStopButtonVisibleViewVISIBLEViewGONE = 0;
        String viewModelMultiOrSpeakerNameGet = null;
        ObservableField<String> viewModelNowPlayingContent = null;
        ObservableField<String> viewModelPresetNumber = null;
        NowPlayingFooterViewModel viewModel = this.mViewModel;
        if ((32767 & dirtyFlags) != 0) {
            if ((24577 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsPauseButtonVisible = viewModel.isPauseButtonVisible;
                }
                updateRegistration(0, (Observable) viewModelIsPauseButtonVisible);
                if (viewModelIsPauseButtonVisible != null) {
                    viewModelIsPauseButtonVisibleGet = viewModelIsPauseButtonVisible.get();
                }
                if ((24577 & dirtyFlags) != 0) {
                    if (viewModelIsPauseButtonVisibleGet) {
                        dirtyFlags |= PlaybackStateCompat.ACTION_PREPARE_FROM_SEARCH;
                    } else {
                        dirtyFlags |= PlaybackStateCompat.ACTION_PREPARE_FROM_MEDIA_ID;
                    }
                }
                viewModelIsPauseButtonVisibleViewVISIBLEViewGONE = viewModelIsPauseButtonVisibleGet ? 0 : 8;
            }
            if ((24578 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelPlayPauseButtonsLayoutVisible = viewModel.playPauseButtonsLayoutVisible;
                }
                updateRegistration(1, (Observable) viewModelPlayPauseButtonsLayoutVisible);
                if (viewModelPlayPauseButtonsLayoutVisible != null) {
                    viewModelPlayPauseButtonsLayoutVisibleGet = viewModelPlayPauseButtonsLayoutVisible.get();
                }
                if ((24578 & dirtyFlags) != 0) {
                    if (viewModelPlayPauseButtonsLayoutVisibleGet) {
                        dirtyFlags |= FileUtils.ONE_GB;
                    } else {
                        dirtyFlags |= 536870912;
                    }
                }
                viewModelPlayPauseButtonsLayoutVisibleViewVISIBLEViewINVISIBLE = viewModelPlayPauseButtonsLayoutVisibleGet ? 0 : 4;
            }
            if ((24580 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelSourceImage = viewModel.sourceImage;
                }
                updateRegistration(2, (Observable) viewModelSourceImage);
                if (viewModelSourceImage != null) {
                    viewModelSourceImageGet = viewModelSourceImage.get();
                }
            }
            if (!((24576 & dirtyFlags) == 0 || viewModel == null)) {
                if (this.mViewModelOnPlayClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl = new OnClickListenerImpl();
                    this.mViewModelOnPlayClickedAndroidViewViewOnClickListener = onClickListenerImpl;
                } else {
                    onClickListenerImpl = this.mViewModelOnPlayClickedAndroidViewViewOnClickListener;
                }
                onClickListenerImpl2 = onClickListenerImpl.setValue(viewModel);
                if (this.mViewModelOnPauseClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl1 = new OnClickListenerImpl1();
                    this.mViewModelOnPauseClickedAndroidViewViewOnClickListener = onClickListenerImpl1;
                } else {
                    onClickListenerImpl1 = this.mViewModelOnPauseClickedAndroidViewViewOnClickListener;
                }
                onClickListenerImpl12 = onClickListenerImpl1.setValue(viewModel);
            }
            if ((24584 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelMultiOrSpeakerName = viewModel.multiOrSpeakerName;
                }
                updateRegistration(3, (Observable) viewModelMultiOrSpeakerName);
                if (viewModelMultiOrSpeakerName != null) {
                    viewModelMultiOrSpeakerNameGet = viewModelMultiOrSpeakerName.get();
                }
            }
            if ((24592 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelFooterIsVisible = viewModel.footerIsVisible;
                }
                updateRegistration(4, (Observable) viewModelFooterIsVisible);
                if (viewModelFooterIsVisible != null) {
                    viewModelFooterIsVisibleGet = viewModelFooterIsVisible.get();
                }
                if ((24592 & dirtyFlags) != 0) {
                    if (viewModelFooterIsVisibleGet) {
                        dirtyFlags |= 16777216;
                    } else {
                        dirtyFlags |= 8388608;
                    }
                }
                viewModelFooterIsVisibleViewVISIBLEViewGONE = viewModelFooterIsVisibleGet ? 0 : 8;
            }
            if ((24608 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsPlayButtonVisible = viewModel.isPlayButtonVisible;
                }
                updateRegistration(5, (Observable) viewModelIsPlayButtonVisible);
                if (viewModelIsPlayButtonVisible != null) {
                    viewModelIsPlayButtonVisibleGet = viewModelIsPlayButtonVisible.get();
                }
                if ((24608 & dirtyFlags) != 0) {
                    if (viewModelIsPlayButtonVisibleGet) {
                        dirtyFlags |= 1048576;
                    } else {
                        dirtyFlags |= PlaybackStateCompat.ACTION_SET_SHUFFLE_MODE_ENABLED;
                    }
                }
                viewModelIsPlayButtonVisibleViewVISIBLEViewGONE = viewModelIsPlayButtonVisibleGet ? 0 : 8;
            }
            if ((24640 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelSourceIsSelected = viewModel.sourceIsSelected;
                }
                updateRegistration(6, (Observable) viewModelSourceIsSelected);
                if (viewModelSourceIsSelected != null) {
                    viewModelSourceIsSelectedGet = viewModelSourceIsSelected.get();
                }
                if ((24640 & dirtyFlags) != 0) {
                    if (viewModelSourceIsSelectedGet) {
                        dirtyFlags |= 268435456;
                    } else {
                        dirtyFlags |= 134217728;
                    }
                }
                viewModelSourceIsSelectedViewVISIBLEViewGONE = viewModelSourceIsSelectedGet ? 0 : 8;
            }
            if ((24704 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsStopButtonVisible = viewModel.isStopButtonVisible;
                }
                updateRegistration(7, (Observable) viewModelIsStopButtonVisible);
                if (viewModelIsStopButtonVisible != null) {
                    viewModelIsStopButtonVisibleGet = viewModelIsStopButtonVisible.get();
                }
                if ((24704 & dirtyFlags) != 0) {
                    if (viewModelIsStopButtonVisibleGet) {
                        dirtyFlags |= 4294967296L;
                    } else {
                        dirtyFlags |= 2147483648L;
                    }
                }
                viewModelIsStopButtonVisibleViewVISIBLEViewGONE = viewModelIsStopButtonVisibleGet ? 0 : 8;
            }
            if ((24832 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsSmallSpotifyLogoVisible = viewModel.isSmallSpotifyLogoVisible;
                }
                updateRegistration(8, (Observable) viewModelIsSmallSpotifyLogoVisible);
                if (viewModelIsSmallSpotifyLogoVisible != null) {
                    viewModelIsSmallSpotifyLogoVisibleGet = viewModelIsSmallSpotifyLogoVisible.get();
                }
                if ((24832 & dirtyFlags) != 0) {
                    if (viewModelIsSmallSpotifyLogoVisibleGet) {
                        dirtyFlags |= 67108864;
                    } else {
                        dirtyFlags |= 33554432;
                    }
                }
                viewModelIsSmallSpotifyLogoVisibleViewVISIBLEViewGONE = viewModelIsSmallSpotifyLogoVisibleGet ? 0 : 8;
            }
            if ((25088 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelPresetIsSelected = viewModel.presetIsSelected;
                }
                updateRegistration(9, (Observable) viewModelPresetIsSelected);
                if (viewModelPresetIsSelected != null) {
                    viewModelPresetIsSelectedGet = viewModelPresetIsSelected.get();
                }
                if ((25088 & dirtyFlags) != 0) {
                    if (viewModelPresetIsSelectedGet) {
                        dirtyFlags |= 4194304;
                    } else {
                        dirtyFlags |= 2097152;
                    }
                }
                viewModelPresetIsSelectedViewVISIBLEViewGONE = viewModelPresetIsSelectedGet ? 0 : 8;
            }
            if ((25600 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsBuffering = viewModel.isBuffering;
                }
                updateRegistration(10, (Observable) viewModelIsBuffering);
                if (viewModelIsBuffering != null) {
                    viewModelIsBufferingGet = viewModelIsBuffering.get();
                }
                if ((25600 & dirtyFlags) != 0) {
                    if (viewModelIsBufferingGet) {
                        dirtyFlags |= PlaybackStateCompat.ACTION_SET_REPEAT_MODE;
                    } else {
                        dirtyFlags |= PlaybackStateCompat.ACTION_PREPARE_FROM_URI;
                    }
                }
                viewModelIsBufferingViewVISIBLEViewINVISIBLE = viewModelIsBufferingGet ? 0 : 4;
            }
            if ((26624 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelNowPlayingContent = viewModel.nowPlayingContent;
                }
                updateRegistration(11, (Observable) viewModelNowPlayingContent);
                if (viewModelNowPlayingContent != null) {
                    viewModelNowPlayingContentGet = viewModelNowPlayingContent.get();
                }
            }
            if ((28672 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelPresetNumber = viewModel.presetNumber;
                }
                updateRegistration(12, (Observable) viewModelPresetNumber);
                if (viewModelPresetNumber != null) {
                    viewModelPresetNumberGet = viewModelPresetNumber.get();
                }
            }
        }
        if ((24580 & dirtyFlags) != 0) {
            ImageViewBindingAdapter.setImageDrawable(this.imageSource, viewModelSourceImageGet);
        }
        if ((24640 & dirtyFlags) != 0) {
            this.imageSource.setVisibility(viewModelSourceIsSelectedViewVISIBLEViewGONE);
        }
        if ((25600 & dirtyFlags) != 0) {
            this.mboundView9.setVisibility(viewModelIsBufferingViewVISIBLEViewINVISIBLE);
        }
        if ((24584 & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.multiOrSpeakerName, viewModelMultiOrSpeakerNameGet);
        }
        if ((26624 & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.nowPlayingContent, viewModelNowPlayingContentGet);
        }
        if ((24592 & dirtyFlags) != 0) {
            this.nowPlayingFooterLayout.setVisibility(viewModelFooterIsVisibleViewVISIBLEViewGONE);
        }
        if ((24576 & dirtyFlags) != 0) {
            this.pauseButton.setOnClickListener(onClickListenerImpl12);
            this.playButton.setOnClickListener(onClickListenerImpl2);
            this.stopButton.setOnClickListener(onClickListenerImpl12);
        }
        if ((24577 & dirtyFlags) != 0) {
            this.pauseButton.setVisibility(viewModelIsPauseButtonVisibleViewVISIBLEViewGONE);
        }
        if ((24608 & dirtyFlags) != 0) {
            this.playButton.setVisibility(viewModelIsPlayButtonVisibleViewVISIBLEViewGONE);
        }
        if ((24578 & dirtyFlags) != 0) {
            this.playPauseLayout.setVisibility(viewModelPlayPauseButtonsLayoutVisibleViewVISIBLEViewINVISIBLE);
        }
        if ((28672 & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.preset, viewModelPresetNumberGet);
        }
        if ((25088 & dirtyFlags) != 0) {
            this.preset.setVisibility(viewModelPresetIsSelectedViewVISIBLEViewGONE);
        }
        if ((24832 & dirtyFlags) != 0) {
            this.spotifyImageView.setVisibility(viewModelIsSmallSpotifyLogoVisibleViewVISIBLEViewGONE);
        }
        if ((24704 & dirtyFlags) != 0) {
            this.stopButton.setVisibility(viewModelIsStopButtonVisibleViewVISIBLEViewGONE);
        }
    }

    public static class OnClickListenerImpl implements View.OnClickListener {
        private NowPlayingFooterViewModel value;

        public OnClickListenerImpl setValue(NowPlayingFooterViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onPlayClicked(arg0);
        }
    }

    public static class OnClickListenerImpl1 implements View.OnClickListener {
        private NowPlayingFooterViewModel value;

        public OnClickListenerImpl1 setValue(NowPlayingFooterViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onPauseClicked(arg0);
        }
    }

    @NonNull
    public static FragmentNowPlayingFooterBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentNowPlayingFooterBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (FragmentNowPlayingFooterBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_now_playing_footer, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static FragmentNowPlayingFooterBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentNowPlayingFooterBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.fragment_now_playing_footer, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static FragmentNowPlayingFooterBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentNowPlayingFooterBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/fragment_now_playing_footer_0".equals(view.getTag())) {
            return new FragmentNowPlayingFooterBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
