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
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.source.PresetSourceViewModel;
import org.apache.commons.io.FileUtils;

public class FragmentSourcePresetBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final ImageButton addPresetButton;
    @NonNull
    public final ImageView artworkAnimationViewBackground;
    @NonNull
    public final LinearLayout artworkAnimationViewForeground;
    @NonNull
    public final ImageView artworkAnimationViewIcon;
    @NonNull
    public final TextView artworkAnimationViewTitle;
    @NonNull
    public final FrameLayout artworkContainer;
    @NonNull
    public final ImageView artworkImageView;
    @NonNull
    public final PercentRelativeLayout buttonsLayout;
    @NonNull
    public final FrameLayout container;
    @NonNull
    public final ImageButton deletePresetButton;
    @NonNull
    public final View fakeViewAdd;
    @NonNull
    public final ImageButton fakeViewDelete;
    private long mDirtyFlags = -1;
    @Nullable
    private PresetSourceViewModel mViewModel;
    private OnClickListenerImpl5 mViewModelLogInToSpotifyAndroidViewViewOnClickListener;
    private OnClickListenerImpl6 mViewModelOnAddPresetClickedAndroidViewViewOnClickListener;
    private OnClickListenerImpl2 mViewModelOnDeletePresetAndroidViewViewOnClickListener;
    private OnClickListenerImpl4 mViewModelOnPauseClickedAndroidViewViewOnClickListener;
    private OnClickListenerImpl1 mViewModelOnPlayClickedAndroidViewViewOnClickListener;
    private OnClickListenerImpl3 mViewModelOnRedoButtonPressedAndroidViewViewOnClickListener;
    private OnClickListenerImpl mViewModelOnUndoButtonPressedAndroidViewViewOnClickListener;
    @NonNull
    private final PercentRelativeLayout mboundView0;
    @NonNull
    private final ImageView mboundView1;
    @NonNull
    private final ImageView mboundView13;
    @NonNull
    private final ProgressBar mboundView16;
    @NonNull
    private final ImageView mboundView6;
    @NonNull
    public final ImageButton pauseButton;
    @NonNull
    public final ImageButton playButton;
    @NonNull
    public final FrameLayout playPauseLayout;
    @NonNull
    public final PercentRelativeLayout presetButtonsLayout;
    @NonNull
    public final TextView presetName;
    @NonNull
    public final TextView presetSourceText;
    @NonNull
    public final FrameLayout presetTypeLayout;
    @NonNull
    public final ImageButton redoDeletePresetButton;
    @NonNull
    public final TextView spotifyAuthenticationRequiredNote;
    @NonNull
    public final RelativeLayout spotifyAuthenticationRequiredNoteContainer;
    @NonNull
    public final ImageButton stopButton;
    @NonNull
    public final ImageButton undoAddPresetButton;

    static {
        sViewsWithIds.put(R.id.container, 17);
        sViewsWithIds.put(R.id.artworkContainer, 18);
        sViewsWithIds.put(R.id.artworkAnimationViewBackground, 19);
        sViewsWithIds.put(R.id.artworkAnimationViewForeground, 20);
        sViewsWithIds.put(R.id.artworkAnimationViewIcon, 21);
        sViewsWithIds.put(R.id.artworkAnimationViewTitle, 22);
        sViewsWithIds.put(R.id.buttonsLayout, 23);
        sViewsWithIds.put(R.id.presetTypeLayout, 24);
        sViewsWithIds.put(R.id.presetButtonsLayout, 25);
        sViewsWithIds.put(R.id.fakeViewAdd, 26);
        sViewsWithIds.put(R.id.fakeViewDelete, 27);
        sViewsWithIds.put(R.id.playPauseLayout, 28);
    }

    public FragmentSourcePresetBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 12);
        Object[] bindings = mapBindings(bindingComponent, root, 29, sIncludes, sViewsWithIds);
        this.addPresetButton = (ImageButton) bindings[7];
        this.addPresetButton.setTag((Object) null);
        this.artworkAnimationViewBackground = (ImageView) bindings[19];
        this.artworkAnimationViewForeground = (LinearLayout) bindings[20];
        this.artworkAnimationViewIcon = (ImageView) bindings[21];
        this.artworkAnimationViewTitle = (TextView) bindings[22];
        this.artworkContainer = (FrameLayout) bindings[18];
        this.artworkImageView = (ImageView) bindings[2];
        this.artworkImageView.setTag((Object) null);
        this.buttonsLayout = (PercentRelativeLayout) bindings[23];
        this.container = (FrameLayout) bindings[17];
        this.deletePresetButton = (ImageButton) bindings[10];
        this.deletePresetButton.setTag((Object) null);
        this.fakeViewAdd = (View) bindings[26];
        this.fakeViewDelete = (ImageButton) bindings[27];
        this.mboundView0 = (PercentRelativeLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.mboundView1 = (ImageView) bindings[1];
        this.mboundView1.setTag((Object) null);
        this.mboundView13 = (ImageView) bindings[13];
        this.mboundView13.setTag((Object) null);
        this.mboundView16 = (ProgressBar) bindings[16];
        this.mboundView16.setTag((Object) null);
        this.mboundView6 = (ImageView) bindings[6];
        this.mboundView6.setTag((Object) null);
        this.pauseButton = (ImageButton) bindings[14];
        this.pauseButton.setTag((Object) null);
        this.playButton = (ImageButton) bindings[12];
        this.playButton.setTag((Object) null);
        this.playPauseLayout = (FrameLayout) bindings[28];
        this.presetButtonsLayout = (PercentRelativeLayout) bindings[25];
        this.presetName = (TextView) bindings[9];
        this.presetName.setTag((Object) null);
        this.presetSourceText = (TextView) bindings[5];
        this.presetSourceText.setTag((Object) null);
        this.presetTypeLayout = (FrameLayout) bindings[24];
        this.redoDeletePresetButton = (ImageButton) bindings[11];
        this.redoDeletePresetButton.setTag((Object) null);
        this.spotifyAuthenticationRequiredNote = (TextView) bindings[4];
        this.spotifyAuthenticationRequiredNote.setTag((Object) null);
        this.spotifyAuthenticationRequiredNoteContainer = (RelativeLayout) bindings[3];
        this.spotifyAuthenticationRequiredNoteContainer.setTag((Object) null);
        this.stopButton = (ImageButton) bindings[15];
        this.stopButton.setTag((Object) null);
        this.undoAddPresetButton = (ImageButton) bindings[8];
        this.undoAddPresetButton.setTag((Object) null);
        setRootTag(root);
        invalidateAll();
    }

    public void invalidateAll() {
        synchronized (this) {
            this.mDirtyFlags = PlaybackStateCompat.ACTION_SKIP_TO_QUEUE_ITEM;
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
        setViewModel((PresetSourceViewModel) variable);
        return true;
    }

    public void setViewModel(@Nullable PresetSourceViewModel ViewModel) {
        updateRegistration(9, (Observable) ViewModel);
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= 512;
        }
        notifyPropertyChanged(4);
        super.requestRebind();
    }

    @Nullable
    public PresetSourceViewModel getViewModel() {
        return this.mViewModel;
    }

    /* access modifiers changed from: protected */
    public boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
            case 0:
                return onChangeViewModelIsSpotify((ObservableBoolean) object, fieldId);
            case 1:
                return onChangeViewModelIsPauseButtonVisible((ObservableBoolean) object, fieldId);
            case 2:
                return onChangeViewModelShowSpotifyWarning((ObservableBoolean) object, fieldId);
            case 3:
                return onChangeViewModelIsPlayButtonVisible((ObservableBoolean) object, fieldId);
            case 4:
                return onChangeViewModelIsPresetable((ObservableBoolean) object, fieldId);
            case 5:
                return onChangeViewModelPresetIsEmpty((ObservableBoolean) object, fieldId);
            case 6:
                return onChangeViewModelName((ObservableField) object, fieldId);
            case 7:
                return onChangeViewModelIsStopButtonVisible((ObservableBoolean) object, fieldId);
            case 8:
                return onChangeViewModelIsBuffering((ObservableBoolean) object, fieldId);
            case 9:
                return onChangeViewModel((PresetSourceViewModel) object, fieldId);
            case 10:
                return onChangeViewModelArtwork((ObservableField) object, fieldId);
            case 11:
                return onChangeViewModelType((ObservableField) object, fieldId);
            default:
                return false;
        }
    }

    private boolean onChangeViewModelIsSpotify(ObservableBoolean ViewModelIsSpotify, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1;
        }
        return true;
    }

    private boolean onChangeViewModelIsPauseButtonVisible(ObservableBoolean ViewModelIsPauseButtonVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 2;
        }
        return true;
    }

    private boolean onChangeViewModelShowSpotifyWarning(ObservableBoolean ViewModelShowSpotifyWarning, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 4;
        }
        return true;
    }

    private boolean onChangeViewModelIsPlayButtonVisible(ObservableBoolean ViewModelIsPlayButtonVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 8;
        }
        return true;
    }

    private boolean onChangeViewModelIsPresetable(ObservableBoolean ViewModelIsPresetable, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 16;
        }
        return true;
    }

    private boolean onChangeViewModelPresetIsEmpty(ObservableBoolean ViewModelPresetIsEmpty, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 32;
        }
        return true;
    }

    private boolean onChangeViewModelName(ObservableField<String> observableField, int fieldId) {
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

    private boolean onChangeViewModelIsBuffering(ObservableBoolean ViewModelIsBuffering, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 256;
        }
        return true;
    }

    private boolean onChangeViewModel(PresetSourceViewModel ViewModel, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 512;
        }
        return true;
    }

    private boolean onChangeViewModelArtwork(ObservableField<Drawable> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1024;
        }
        return true;
    }

    private boolean onChangeViewModelType(ObservableField<String> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= PlaybackStateCompat.ACTION_PLAY_FROM_SEARCH;
        }
        return true;
    }

    /* access modifiers changed from: protected */
    public void executeBindings() {
        long dirtyFlags;
        boolean viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisible;
        OnClickListenerImpl1 onClickListenerImpl1;
        OnClickListenerImpl2 onClickListenerImpl2;
        OnClickListenerImpl onClickListenerImpl;
        OnClickListenerImpl3 onClickListenerImpl3;
        OnClickListenerImpl4 onClickListenerImpl4;
        OnClickListenerImpl5 onClickListenerImpl5;
        OnClickListenerImpl6 onClickListenerImpl6;
        synchronized (this) {
            dirtyFlags = this.mDirtyFlags;
            this.mDirtyFlags = 0;
        }
        ObservableBoolean viewModelIsSpotify = null;
        int viewModelIsPauseButtonVisibleViewVISIBLEViewGONE = 0;
        ObservableBoolean viewModelIsPauseButtonVisible = null;
        int viewModelIsBufferingViewINVISIBLEViewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisibleViewVISIBLEViewINVISIBLE = 0;
        boolean viewModelIsPlayButtonVisibleGet = false;
        int viewModelIsSpotifyViewVISIBLEViewGONE = 0;
        boolean viewModelIsSpotifyGet = false;
        OnClickListenerImpl onClickListenerImpl7 = null;
        boolean viewModelPresetIsEmptyBooleanFalseBooleanTrue = false;
        OnClickListenerImpl1 onClickListenerImpl12 = null;
        int viewModelIsBufferingViewVISIBLEViewINVISIBLE = 0;
        Drawable viewModelIsPresetableAddPresetButtonAndroidDrawableIcAddPresetAddPresetButtonAndroidDrawableIcInfo = null;
        int viewModelShowSpotifyWarningViewVISIBLEViewGONE = 0;
        ObservableBoolean viewModelShowSpotifyWarning = null;
        OnClickListenerImpl2 onClickListenerImpl22 = null;
        int viewModelIsPlayButtonVisibleViewVISIBLEViewGONE = 0;
        ObservableBoolean viewModelIsPlayButtonVisible = null;
        ObservableBoolean viewModelIsPresetable = null;
        OnClickListenerImpl3 onClickListenerImpl32 = null;
        ObservableBoolean viewModelPresetIsEmpty = null;
        OnClickListenerImpl4 onClickListenerImpl42 = null;
        int viewModelIsSpotifyViewGONEViewVISIBLE = 0;
        ObservableField<String> viewModelName = null;
        ObservableBoolean viewModelIsStopButtonVisible = null;
        Drawable viewModelArtworkGet = null;
        OnClickListenerImpl5 onClickListenerImpl52 = null;
        boolean viewModelIsPauseButtonVisibleGet = false;
        OnClickListenerImpl6 onClickListenerImpl62 = null;
        boolean viewModelIsBufferingGet = false;
        boolean viewModelIsStopButtonVisibleGet = false;
        boolean viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisible = false;
        boolean viewModelIsPresetableGet = false;
        String viewModelTypeGet = null;
        int viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisibleViewVISIBLEViewINVISIBLE = 0;
        String viewModelNameGet = null;
        ObservableBoolean viewModelIsBuffering = null;
        boolean viewModelShowSpotifyWarningGet = false;
        int viewModelIsStopButtonVisibleViewVISIBLEViewGONE = 0;
        boolean viewModelPresetIsEmptyGet = false;
        float viewModelPresetIsEmptyFloat05fFloat1f = 0.0f;
        PresetSourceViewModel viewModel = this.mViewModel;
        ObservableField<Drawable> viewModelArtwork = null;
        ObservableField<String> viewModelType = null;
        if ((8191 & dirtyFlags) != 0) {
            if ((4609 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsSpotify = viewModel.isSpotify;
                }
                updateRegistration(0, (Observable) viewModelIsSpotify);
                if (viewModelIsSpotify != null) {
                    viewModelIsSpotifyGet = viewModelIsSpotify.get();
                }
                if ((4609 & dirtyFlags) != 0) {
                    if (viewModelIsSpotifyGet) {
                        dirtyFlags = dirtyFlags | 1048576 | 4294967296L;
                    } else {
                        dirtyFlags = dirtyFlags | PlaybackStateCompat.ACTION_SET_SHUFFLE_MODE_ENABLED | 2147483648L;
                    }
                }
                viewModelIsSpotifyViewVISIBLEViewGONE = viewModelIsSpotifyGet ? 0 : 8;
                viewModelIsSpotifyViewGONEViewVISIBLE = viewModelIsSpotifyGet ? 8 : 0;
            }
            if ((4610 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsPauseButtonVisible = viewModel.isPauseButtonVisible;
                }
                updateRegistration(1, (Observable) viewModelIsPauseButtonVisible);
                if (viewModelIsPauseButtonVisible != null) {
                    viewModelIsPauseButtonVisibleGet = viewModelIsPauseButtonVisible.get();
                }
                if ((4610 & dirtyFlags) != 0) {
                    if (viewModelIsPauseButtonVisibleGet) {
                        dirtyFlags |= PlaybackStateCompat.ACTION_PREPARE_FROM_SEARCH;
                    } else {
                        dirtyFlags |= PlaybackStateCompat.ACTION_PREPARE_FROM_MEDIA_ID;
                    }
                }
                if ((PlaybackStateCompat.ACTION_PREPARE_FROM_URI & dirtyFlags) != 0) {
                    if (viewModelIsPauseButtonVisibleGet) {
                        dirtyFlags |= 17179869184L;
                    } else {
                        dirtyFlags |= 8589934592L;
                    }
                }
                viewModelIsPauseButtonVisibleViewVISIBLEViewGONE = viewModelIsPauseButtonVisibleGet ? 0 : 8;
            }
            if (!((4608 & dirtyFlags) == 0 || viewModel == null)) {
                if (this.mViewModelOnUndoButtonPressedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl = new OnClickListenerImpl();
                    this.mViewModelOnUndoButtonPressedAndroidViewViewOnClickListener = onClickListenerImpl;
                } else {
                    onClickListenerImpl = this.mViewModelOnUndoButtonPressedAndroidViewViewOnClickListener;
                }
                onClickListenerImpl7 = onClickListenerImpl.setValue(viewModel);
                if (this.mViewModelOnRedoButtonPressedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl3 = new OnClickListenerImpl3();
                    this.mViewModelOnRedoButtonPressedAndroidViewViewOnClickListener = onClickListenerImpl3;
                } else {
                    onClickListenerImpl3 = this.mViewModelOnRedoButtonPressedAndroidViewViewOnClickListener;
                }
                onClickListenerImpl32 = onClickListenerImpl3.setValue(viewModel);
                if (this.mViewModelOnPauseClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl4 = new OnClickListenerImpl4();
                    this.mViewModelOnPauseClickedAndroidViewViewOnClickListener = onClickListenerImpl4;
                } else {
                    onClickListenerImpl4 = this.mViewModelOnPauseClickedAndroidViewViewOnClickListener;
                }
                onClickListenerImpl42 = onClickListenerImpl4.setValue(viewModel);
                if (this.mViewModelLogInToSpotifyAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl5 = new OnClickListenerImpl5();
                    this.mViewModelLogInToSpotifyAndroidViewViewOnClickListener = onClickListenerImpl5;
                } else {
                    onClickListenerImpl5 = this.mViewModelLogInToSpotifyAndroidViewViewOnClickListener;
                }
                onClickListenerImpl52 = onClickListenerImpl5.setValue(viewModel);
                if (this.mViewModelOnAddPresetClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl6 = new OnClickListenerImpl6();
                    this.mViewModelOnAddPresetClickedAndroidViewViewOnClickListener = onClickListenerImpl6;
                } else {
                    onClickListenerImpl6 = this.mViewModelOnAddPresetClickedAndroidViewViewOnClickListener;
                }
                onClickListenerImpl62 = onClickListenerImpl6.setValue(viewModel);
            }
            if ((4640 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    if (this.mViewModelOnPlayClickedAndroidViewViewOnClickListener == null) {
                        onClickListenerImpl1 = new OnClickListenerImpl1();
                        this.mViewModelOnPlayClickedAndroidViewViewOnClickListener = onClickListenerImpl1;
                    } else {
                        onClickListenerImpl1 = this.mViewModelOnPlayClickedAndroidViewViewOnClickListener;
                    }
                    onClickListenerImpl12 = onClickListenerImpl1.setValue(viewModel);
                    if (this.mViewModelOnDeletePresetAndroidViewViewOnClickListener == null) {
                        onClickListenerImpl2 = new OnClickListenerImpl2();
                        this.mViewModelOnDeletePresetAndroidViewViewOnClickListener = onClickListenerImpl2;
                    } else {
                        onClickListenerImpl2 = this.mViewModelOnDeletePresetAndroidViewViewOnClickListener;
                    }
                    onClickListenerImpl22 = onClickListenerImpl2.setValue(viewModel);
                    viewModelPresetIsEmpty = viewModel.presetIsEmpty;
                }
                updateRegistration(5, (Observable) viewModelPresetIsEmpty);
                if (viewModelPresetIsEmpty != null) {
                    viewModelPresetIsEmptyGet = viewModelPresetIsEmpty.get();
                }
                if ((4640 & dirtyFlags) != 0) {
                    if (viewModelPresetIsEmptyGet) {
                        dirtyFlags = dirtyFlags | 4194304 | FileUtils.ONE_TB;
                    } else {
                        dirtyFlags = dirtyFlags | 2097152 | 549755813888L;
                    }
                }
                viewModelPresetIsEmptyBooleanFalseBooleanTrue = !viewModelPresetIsEmptyGet;
                viewModelPresetIsEmptyFloat05fFloat1f = viewModelPresetIsEmptyGet ? 0.5f : 1.0f;
            }
            if ((4612 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelShowSpotifyWarning = viewModel.showSpotifyWarning;
                }
                updateRegistration(2, (Observable) viewModelShowSpotifyWarning);
                if (viewModelShowSpotifyWarning != null) {
                    viewModelShowSpotifyWarningGet = viewModelShowSpotifyWarning.get();
                }
                if ((4612 & dirtyFlags) != 0) {
                    if (viewModelShowSpotifyWarningGet) {
                        dirtyFlags |= 268435456;
                    } else {
                        dirtyFlags |= 134217728;
                    }
                }
                viewModelShowSpotifyWarningViewVISIBLEViewGONE = viewModelShowSpotifyWarningGet ? 0 : 8;
            }
            if ((4616 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsPlayButtonVisible = viewModel.isPlayButtonVisible;
                }
                updateRegistration(3, (Observable) viewModelIsPlayButtonVisible);
                if (viewModelIsPlayButtonVisible != null) {
                    viewModelIsPlayButtonVisibleGet = viewModelIsPlayButtonVisible.get();
                }
                if ((4616 & dirtyFlags) != 0) {
                    if (viewModelIsPlayButtonVisibleGet) {
                        dirtyFlags |= FileUtils.ONE_GB;
                    } else {
                        dirtyFlags |= 536870912;
                    }
                }
                viewModelIsPlayButtonVisibleViewVISIBLEViewGONE = viewModelIsPlayButtonVisibleGet ? 0 : 8;
            }
            if ((4624 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsPresetable = viewModel.isPresetable;
                }
                updateRegistration(4, (Observable) viewModelIsPresetable);
                if (viewModelIsPresetable != null) {
                    viewModelIsPresetableGet = viewModelIsPresetable.get();
                }
                if ((4624 & dirtyFlags) != 0) {
                    if (viewModelIsPresetableGet) {
                        dirtyFlags |= 67108864;
                    } else {
                        dirtyFlags |= 33554432;
                    }
                }
                if (viewModelIsPresetableGet) {
                    viewModelIsPresetableAddPresetButtonAndroidDrawableIcAddPresetAddPresetButtonAndroidDrawableIcInfo = getDrawableFromResource(this.addPresetButton, R.drawable.ic_add_preset);
                } else {
                    viewModelIsPresetableAddPresetButtonAndroidDrawableIcAddPresetAddPresetButtonAndroidDrawableIcInfo = getDrawableFromResource(this.addPresetButton, R.drawable.ic_info);
                }
            }
            if ((4672 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelName = viewModel.name;
                }
                updateRegistration(6, (Observable) viewModelName);
                if (viewModelName != null) {
                    viewModelNameGet = viewModelName.get();
                }
            }
            if ((4736 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsStopButtonVisible = viewModel.isStopButtonVisible;
                }
                updateRegistration(7, (Observable) viewModelIsStopButtonVisible);
                if (viewModelIsStopButtonVisible != null) {
                    viewModelIsStopButtonVisibleGet = viewModelIsStopButtonVisible.get();
                }
                if ((4736 & dirtyFlags) != 0) {
                    if (viewModelIsStopButtonVisibleGet) {
                        dirtyFlags |= 274877906944L;
                    } else {
                        dirtyFlags |= 137438953472L;
                    }
                }
                viewModelIsStopButtonVisibleViewVISIBLEViewGONE = viewModelIsStopButtonVisibleGet ? 0 : 8;
            }
            if ((5002 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsBuffering = viewModel.isBuffering;
                }
                updateRegistration(8, (Observable) viewModelIsBuffering);
                if (viewModelIsBuffering != null) {
                    viewModelIsBufferingGet = viewModelIsBuffering.get();
                }
                if ((5002 & dirtyFlags) != 0) {
                    if (viewModelIsBufferingGet) {
                        dirtyFlags |= PlaybackStateCompat.ACTION_SET_REPEAT_MODE;
                    } else {
                        dirtyFlags |= PlaybackStateCompat.ACTION_PREPARE_FROM_URI;
                    }
                }
                if ((4864 & dirtyFlags) != 0) {
                    if (viewModelIsBufferingGet) {
                        dirtyFlags |= 16777216;
                    } else {
                        dirtyFlags |= 8388608;
                    }
                }
                if ((4864 & dirtyFlags) != 0) {
                    viewModelIsBufferingViewVISIBLEViewINVISIBLE = viewModelIsBufferingGet ? 0 : 4;
                }
            }
            if ((5632 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelArtwork = viewModel.artwork;
                }
                updateRegistration(10, (Observable) viewModelArtwork);
                if (viewModelArtwork != null) {
                    viewModelArtworkGet = viewModelArtwork.get();
                }
            }
            if ((6656 & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelType = viewModel.type;
                }
                updateRegistration(11, (Observable) viewModelType);
                if (viewModelType != null) {
                    viewModelTypeGet = viewModelType.get();
                }
            }
        }
        if ((PlaybackStateCompat.ACTION_PREPARE_FROM_URI & dirtyFlags) != 0) {
            if (viewModel != null) {
                viewModelIsPauseButtonVisible = viewModel.isPauseButtonVisible;
            }
            updateRegistration(1, (Observable) viewModelIsPauseButtonVisible);
            if (viewModelIsPauseButtonVisible != null) {
                viewModelIsPauseButtonVisibleGet = viewModelIsPauseButtonVisible.get();
            }
            if ((4610 & dirtyFlags) != 0) {
                if (viewModelIsPauseButtonVisibleGet) {
                    dirtyFlags |= PlaybackStateCompat.ACTION_PREPARE_FROM_SEARCH;
                } else {
                    dirtyFlags |= PlaybackStateCompat.ACTION_PREPARE_FROM_MEDIA_ID;
                }
            }
            if ((PlaybackStateCompat.ACTION_PREPARE_FROM_URI & dirtyFlags) != 0) {
                if (viewModelIsPauseButtonVisibleGet) {
                    dirtyFlags |= 17179869184L;
                } else {
                    dirtyFlags |= 8589934592L;
                }
            }
        }
        if ((8589934592L & dirtyFlags) != 0) {
            if (viewModel != null) {
                viewModelIsPlayButtonVisible = viewModel.isPlayButtonVisible;
            }
            updateRegistration(3, (Observable) viewModelIsPlayButtonVisible);
            if (viewModelIsPlayButtonVisible != null) {
                viewModelIsPlayButtonVisibleGet = viewModelIsPlayButtonVisible.get();
            }
            if ((4616 & dirtyFlags) != 0) {
                if (viewModelIsPlayButtonVisibleGet) {
                    dirtyFlags |= FileUtils.ONE_GB;
                } else {
                    dirtyFlags |= 536870912;
                }
            }
        }
        if ((PlaybackStateCompat.ACTION_PREPARE_FROM_URI & dirtyFlags) != 0) {
            if (viewModelIsPauseButtonVisibleGet) {
                viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisible = true;
            } else {
                viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisible = viewModelIsPlayButtonVisibleGet;
            }
            if ((PlaybackStateCompat.ACTION_PREPARE_FROM_URI & dirtyFlags) != 0) {
                if (viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisible) {
                    dirtyFlags |= PlaybackStateCompat.ACTION_PREPARE;
                } else {
                    dirtyFlags |= PlaybackStateCompat.ACTION_PLAY_FROM_URI;
                }
            }
        }
        if ((PlaybackStateCompat.ACTION_PLAY_FROM_URI & dirtyFlags) != 0) {
            if (viewModel != null) {
                viewModelIsStopButtonVisible = viewModel.isStopButtonVisible;
            }
            updateRegistration(7, (Observable) viewModelIsStopButtonVisible);
            if (viewModelIsStopButtonVisible != null) {
                viewModelIsStopButtonVisibleGet = viewModelIsStopButtonVisible.get();
            }
            if ((4736 & dirtyFlags) != 0) {
                if (viewModelIsStopButtonVisibleGet) {
                    dirtyFlags |= 274877906944L;
                } else {
                    dirtyFlags |= 137438953472L;
                }
            }
        }
        if ((PlaybackStateCompat.ACTION_PREPARE_FROM_URI & dirtyFlags) != 0) {
            if (viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisible) {
                viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisible = true;
            } else {
                viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisible = viewModelIsStopButtonVisibleGet;
            }
            if ((PlaybackStateCompat.ACTION_PREPARE_FROM_URI & dirtyFlags) != 0) {
                if (viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisible) {
                    dirtyFlags |= 68719476736L;
                } else {
                    dirtyFlags |= 34359738368L;
                }
            }
            viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisibleViewVISIBLEViewINVISIBLE = viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisible ? 0 : 4;
        }
        if ((5002 & dirtyFlags) != 0) {
            if (viewModelIsBufferingGet) {
                viewModelIsBufferingViewINVISIBLEViewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisibleViewVISIBLEViewINVISIBLE = 4;
            } else {
                viewModelIsBufferingViewINVISIBLEViewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisibleViewVISIBLEViewINVISIBLE = viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisibleViewVISIBLEViewINVISIBLE;
            }
        }
        if ((4608 & dirtyFlags) != 0) {
            this.addPresetButton.setOnClickListener(onClickListenerImpl62);
            this.pauseButton.setOnClickListener(onClickListenerImpl42);
            this.redoDeletePresetButton.setOnClickListener(onClickListenerImpl32);
            this.spotifyAuthenticationRequiredNote.setOnClickListener(onClickListenerImpl52);
            this.stopButton.setOnClickListener(onClickListenerImpl42);
            this.undoAddPresetButton.setOnClickListener(onClickListenerImpl7);
        }
        if ((4624 & dirtyFlags) != 0) {
            ImageViewBindingAdapter.setImageDrawable(this.addPresetButton, viewModelIsPresetableAddPresetButtonAndroidDrawableIcAddPresetAddPresetButtonAndroidDrawableIcInfo);
        }
        if ((5632 & dirtyFlags) != 0) {
            ImageViewBindingAdapter.setImageDrawable(this.artworkImageView, viewModelArtworkGet);
            ImageViewBindingAdapter.setImageDrawable(this.mboundView1, viewModelArtworkGet);
        }
        if ((4640 & dirtyFlags) != 0) {
            if (getBuildSdkInt() >= 11) {
                this.deletePresetButton.setAlpha(viewModelPresetIsEmptyFloat05fFloat1f);
                this.mboundView13.setAlpha(viewModelPresetIsEmptyFloat05fFloat1f);
                this.playButton.setAlpha(viewModelPresetIsEmptyFloat05fFloat1f);
            }
            ViewBindingAdapter.setOnClick(this.deletePresetButton, onClickListenerImpl22, viewModelPresetIsEmptyBooleanFalseBooleanTrue);
            ViewBindingAdapter.setOnClick(this.playButton, onClickListenerImpl12, viewModelPresetIsEmptyBooleanFalseBooleanTrue);
        }
        if ((5002 & dirtyFlags) != 0) {
            this.mboundView13.setVisibility(viewModelIsBufferingViewINVISIBLEViewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisibleViewVISIBLEViewINVISIBLE);
        }
        if ((4864 & dirtyFlags) != 0) {
            this.mboundView16.setVisibility(viewModelIsBufferingViewVISIBLEViewINVISIBLE);
        }
        if ((4609 & dirtyFlags) != 0) {
            this.mboundView6.setVisibility(viewModelIsSpotifyViewVISIBLEViewGONE);
            this.presetSourceText.setVisibility(viewModelIsSpotifyViewGONEViewVISIBLE);
        }
        if ((4610 & dirtyFlags) != 0) {
            this.pauseButton.setVisibility(viewModelIsPauseButtonVisibleViewVISIBLEViewGONE);
        }
        if ((4616 & dirtyFlags) != 0) {
            this.playButton.setVisibility(viewModelIsPlayButtonVisibleViewVISIBLEViewGONE);
        }
        if ((4672 & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.presetName, viewModelNameGet);
        }
        if ((6656 & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.presetSourceText, viewModelTypeGet);
        }
        if ((4612 & dirtyFlags) != 0) {
            this.spotifyAuthenticationRequiredNoteContainer.setVisibility(viewModelShowSpotifyWarningViewVISIBLEViewGONE);
        }
        if ((4736 & dirtyFlags) != 0) {
            this.stopButton.setVisibility(viewModelIsStopButtonVisibleViewVISIBLEViewGONE);
        }
    }

    public static class OnClickListenerImpl implements View.OnClickListener {
        private PresetSourceViewModel value;

        public OnClickListenerImpl setValue(PresetSourceViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onUndoButtonPressed(arg0);
        }
    }

    public static class OnClickListenerImpl1 implements View.OnClickListener {
        private PresetSourceViewModel value;

        public OnClickListenerImpl1 setValue(PresetSourceViewModel value2) {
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

    public static class OnClickListenerImpl2 implements View.OnClickListener {
        private PresetSourceViewModel value;

        public OnClickListenerImpl2 setValue(PresetSourceViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onDeletePreset(arg0);
        }
    }

    public static class OnClickListenerImpl3 implements View.OnClickListener {
        private PresetSourceViewModel value;

        public OnClickListenerImpl3 setValue(PresetSourceViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onRedoButtonPressed(arg0);
        }
    }

    public static class OnClickListenerImpl4 implements View.OnClickListener {
        private PresetSourceViewModel value;

        public OnClickListenerImpl4 setValue(PresetSourceViewModel value2) {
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

    public static class OnClickListenerImpl5 implements View.OnClickListener {
        private PresetSourceViewModel value;

        public OnClickListenerImpl5 setValue(PresetSourceViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.logInToSpotify(arg0);
        }
    }

    public static class OnClickListenerImpl6 implements View.OnClickListener {
        private PresetSourceViewModel value;

        public OnClickListenerImpl6 setValue(PresetSourceViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onAddPresetClicked(arg0);
        }
    }

    @NonNull
    public static FragmentSourcePresetBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentSourcePresetBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (FragmentSourcePresetBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_source_preset, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static FragmentSourcePresetBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentSourcePresetBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.fragment_source_preset, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static FragmentSourcePresetBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentSourcePresetBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/fragment_source_preset_0".equals(view.getTag())) {
            return new FragmentSourcePresetBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
