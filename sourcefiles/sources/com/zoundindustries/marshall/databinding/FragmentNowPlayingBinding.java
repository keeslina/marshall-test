package com.zoundindustries.marshall.databinding;

import android.databinding.DataBindingComponent;
import android.databinding.DataBindingUtil;
import android.databinding.Observable;
import android.databinding.ObservableBoolean;
import android.databinding.ObservableField;
import android.databinding.ObservableInt;
import android.databinding.ViewDataBinding;
import android.databinding.adapters.CompoundButtonBindingAdapter;
import android.databinding.adapters.ImageViewBindingAdapter;
import android.databinding.adapters.SeekBarBindingAdapter;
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
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.ToggleButton;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.nowPlaying.NowPlayingViewModel;
import org.apache.commons.io.FileUtils;

public class FragmentNowPlayingBinding extends ViewDataBinding {
    @Nullable
    private static final ViewDataBinding.IncludedLayouts sIncludes = null;
    @Nullable
    private static final SparseIntArray sViewsWithIds = new SparseIntArray();
    @NonNull
    public final RelativeLayout actionBar;
    @NonNull
    public final ImageView artworkImageView;
    @NonNull
    public final FrameLayout auxinLayout;
    @NonNull
    public final FrameLayout bluetoothLayout;
    @NonNull
    public final ImageView blurredBackground;
    @NonNull
    public final Button buttonAddAsPreset;
    @NonNull
    public final Button buttonBrowseStations;
    @NonNull
    public final FrameLayout buttonDown;
    @NonNull
    public final ImageButton buttonNext;
    @NonNull
    public final ImageButton buttonPrev;
    @NonNull
    public final ImageButton buttonVolume;
    @NonNull
    public final ImageView imageSource;
    private long mDirtyFlags = -1;
    private long mDirtyFlags_1 = -1;
    @Nullable
    private NowPlayingViewModel mViewModel;
    private OnClickListenerImpl6 mViewModelOnAddAsPresetClickedAndroidViewViewOnClickListener;
    private OnClickListenerImpl8 mViewModelOnBrowseStationsClickedAndroidViewViewOnClickListener;
    private OnClickListenerImpl mViewModelOnNextClickedAndroidViewViewOnClickListener;
    private OnClickListenerImpl5 mViewModelOnPauseClickedAndroidViewViewOnClickListener;
    private OnClickListenerImpl3 mViewModelOnPlayClickedAndroidViewViewOnClickListener;
    private OnClickListenerImpl2 mViewModelOnPreviousClickedAndroidViewViewOnClickListener;
    private OnClickListenerImpl1 mViewModelOnRepeatClickedAndroidViewViewOnClickListener;
    private OnClickListenerImpl7 mViewModelOnShuffleClickedAndroidViewViewOnClickListener;
    private OnClickListenerImpl4 mViewModelOnSpotifyLogoClickedAndroidViewViewOnClickListener;
    @NonNull
    private final RelativeLayout mboundView0;
    @NonNull
    private final ProgressBar mboundView19;
    @NonNull
    private final ImageView mboundView20;
    @NonNull
    private final LinearLayout mboundView26;
    @NonNull
    private final TextView mboundView29;
    @NonNull
    private final TextView mboundView5;
    @NonNull
    private final PercentRelativeLayout mboundView9;
    @NonNull
    public final TextView multiOrSpeakerName;
    @NonNull
    public final TextView nowPlayingContent;
    @NonNull
    public final ImageButton pauseButton;
    @NonNull
    public final ImageButton playButton;
    @NonNull
    public final FrameLayout playButtonsLayout;
    @NonNull
    public final LinearLayout playShuffleButtonsLayout;
    @NonNull
    public final TextView preset;
    @NonNull
    public final ProgressBar progressBarPlayPosition;
    @NonNull
    public final FrameLayout rcaLayout;
    @NonNull
    public final SeekBar seekBarPlayPosition;
    @NonNull
    public final FrameLayout sourceLayout;
    @NonNull
    public final ImageView spotifyLogo;
    @NonNull
    public final ImageButton stopButton;
    @NonNull
    public final TextView textTrackDuration;
    @NonNull
    public final TextView textTrackElapsed;
    @NonNull
    public final TextView titleTextView;
    @NonNull
    public final ToggleButton toggleRepeat;
    @NonNull
    public final ToggleButton toggleShuffle;

    static {
        sViewsWithIds.put(R.id.actionBar, 31);
        sViewsWithIds.put(R.id.sourceLayout, 32);
        sViewsWithIds.put(R.id.buttonVolume, 33);
        sViewsWithIds.put(R.id.playShuffleButtonsLayout, 34);
        sViewsWithIds.put(R.id.playButtonsLayout, 35);
        sViewsWithIds.put(R.id.buttonDown, 36);
    }

    public FragmentNowPlayingBinding(@NonNull DataBindingComponent bindingComponent, @NonNull View root) {
        super(bindingComponent, root, 35);
        Object[] bindings = mapBindings(bindingComponent, root, 37, sIncludes, sViewsWithIds);
        this.actionBar = (RelativeLayout) bindings[31];
        this.artworkImageView = (ImageView) bindings[10];
        this.artworkImageView.setTag((Object) null);
        this.auxinLayout = (FrameLayout) bindings[6];
        this.auxinLayout.setTag((Object) null);
        this.bluetoothLayout = (FrameLayout) bindings[8];
        this.bluetoothLayout.setTag((Object) null);
        this.blurredBackground = (ImageView) bindings[1];
        this.blurredBackground.setTag((Object) null);
        this.buttonAddAsPreset = (Button) bindings[27];
        this.buttonAddAsPreset.setTag((Object) null);
        this.buttonBrowseStations = (Button) bindings[28];
        this.buttonBrowseStations.setTag((Object) null);
        this.buttonDown = (FrameLayout) bindings[36];
        this.buttonNext = (ImageButton) bindings[24];
        this.buttonNext.setTag((Object) null);
        this.buttonPrev = (ImageButton) bindings[18];
        this.buttonPrev.setTag((Object) null);
        this.buttonVolume = (ImageButton) bindings[33];
        this.imageSource = (ImageView) bindings[2];
        this.imageSource.setTag((Object) null);
        this.mboundView0 = (RelativeLayout) bindings[0];
        this.mboundView0.setTag((Object) null);
        this.mboundView19 = (ProgressBar) bindings[19];
        this.mboundView19.setTag((Object) null);
        this.mboundView20 = (ImageView) bindings[20];
        this.mboundView20.setTag((Object) null);
        this.mboundView26 = (LinearLayout) bindings[26];
        this.mboundView26.setTag((Object) null);
        this.mboundView29 = (TextView) bindings[29];
        this.mboundView29.setTag((Object) null);
        this.mboundView5 = (TextView) bindings[5];
        this.mboundView5.setTag((Object) null);
        this.mboundView9 = (PercentRelativeLayout) bindings[9];
        this.mboundView9.setTag((Object) null);
        this.multiOrSpeakerName = (TextView) bindings[15];
        this.multiOrSpeakerName.setTag((Object) null);
        this.nowPlayingContent = (TextView) bindings[16];
        this.nowPlayingContent.setTag((Object) null);
        this.pauseButton = (ImageButton) bindings[22];
        this.pauseButton.setTag((Object) null);
        this.playButton = (ImageButton) bindings[21];
        this.playButton.setTag((Object) null);
        this.playButtonsLayout = (FrameLayout) bindings[35];
        this.playShuffleButtonsLayout = (LinearLayout) bindings[34];
        this.preset = (TextView) bindings[3];
        this.preset.setTag((Object) null);
        this.progressBarPlayPosition = (ProgressBar) bindings[13];
        this.progressBarPlayPosition.setTag((Object) null);
        this.rcaLayout = (FrameLayout) bindings[7];
        this.rcaLayout.setTag((Object) null);
        this.seekBarPlayPosition = (SeekBar) bindings[14];
        this.seekBarPlayPosition.setTag((Object) null);
        this.sourceLayout = (FrameLayout) bindings[32];
        this.spotifyLogo = (ImageView) bindings[4];
        this.spotifyLogo.setTag((Object) null);
        this.stopButton = (ImageButton) bindings[23];
        this.stopButton.setTag((Object) null);
        this.textTrackDuration = (TextView) bindings[12];
        this.textTrackDuration.setTag((Object) null);
        this.textTrackElapsed = (TextView) bindings[11];
        this.textTrackElapsed.setTag((Object) null);
        this.titleTextView = (TextView) bindings[30];
        this.titleTextView.setTag((Object) null);
        this.toggleRepeat = (ToggleButton) bindings[25];
        this.toggleRepeat.setTag((Object) null);
        this.toggleShuffle = (ToggleButton) bindings[17];
        this.toggleShuffle.setTag((Object) null);
        setRootTag(root);
        invalidateAll();
    }

    public void invalidateAll() {
        synchronized (this) {
            this.mDirtyFlags = 68719476736L;
            this.mDirtyFlags_1 = 0;
        }
        requestRebind();
    }

    public boolean hasPendingBindings() {
        synchronized (this) {
            if (this.mDirtyFlags == 0 && this.mDirtyFlags_1 == 0) {
                return false;
            }
            return true;
        }
    }

    public boolean setVariable(int variableId, @Nullable Object variable) {
        if (4 != variableId) {
            return false;
        }
        setViewModel((NowPlayingViewModel) variable);
        return true;
    }

    public void setViewModel(@Nullable NowPlayingViewModel ViewModel) {
        this.mViewModel = ViewModel;
        synchronized (this) {
            this.mDirtyFlags |= 34359738368L;
        }
        notifyPropertyChanged(4);
        super.requestRebind();
    }

    @Nullable
    public NowPlayingViewModel getViewModel() {
        return this.mViewModel;
    }

    /* access modifiers changed from: protected */
    public boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
            case 0:
                return onChangeViewModelSourceImage((ObservableField) object, fieldId);
            case 1:
                return onChangeViewModelIsRepeatVisible((ObservableBoolean) object, fieldId);
            case 2:
                return onChangeViewModelAuxLayoutIsVisible((ObservableBoolean) object, fieldId);
            case 3:
                return onChangeViewModelIsShuffleChecked((ObservableBoolean) object, fieldId);
            case 4:
                return onChangeViewModelSourceIsSelected((ObservableBoolean) object, fieldId);
            case 5:
                return onChangeViewModelIsStopButtonVisible((ObservableBoolean) object, fieldId);
            case 6:
                return onChangeViewModelIsPrevButtonVisible((ObservableBoolean) object, fieldId);
            case 7:
                return onChangeViewModelPresetIsSelected((ObservableBoolean) object, fieldId);
            case 8:
                return onChangeViewModelFriendlyDuration((ObservableField) object, fieldId);
            case 9:
                return onChangeViewModelCastingAppName((ObservableField) object, fieldId);
            case 10:
                return onChangeViewModelBlurredBackground((ObservableField) object, fieldId);
            case 11:
                return onChangeViewModelArtwork((ObservableField) object, fieldId);
            case 12:
                return onChangeViewModelIsPauseButtonVisible((ObservableBoolean) object, fieldId);
            case 13:
                return onChangeViewModelFirstLine((ObservableField) object, fieldId);
            case 14:
                return onChangeViewModelIsShuffleVisible((ObservableBoolean) object, fieldId);
            case 15:
                return onChangeViewModelIsProgressBarVisible((ObservableBoolean) object, fieldId);
            case 16:
                return onChangeViewModelIsNextButtonVisible((ObservableBoolean) object, fieldId);
            case 17:
                return onChangeViewModelIsPlayButtonVisible((ObservableBoolean) object, fieldId);
            case 18:
                return onChangeViewModelBrowseStationsIsVisible((ObservableBoolean) object, fieldId);
            case 19:
                return onChangeViewModelIsPlayPauseStopButtonEnabled((ObservableBoolean) object, fieldId);
            case 20:
                return onChangeViewModelCastingAppNameIsVisible((ObservableBoolean) object, fieldId);
            case 21:
                return onChangeViewModelBluetoothLayoutIsVisible((ObservableBoolean) object, fieldId);
            case 22:
                return onChangeViewModelIsRepeatChecked((ObservableBoolean) object, fieldId);
            case 23:
                return onChangeViewModelButtonsAreVisible((ObservableBoolean) object, fieldId);
            case 24:
                return onChangeViewModelIsSmallSpotifyLogoVisible((ObservableBoolean) object, fieldId);
            case 25:
                return onChangeViewModelFriendlyElapsedTime((ObservableField) object, fieldId);
            case 26:
                return onChangeViewModelAddAsPresetIsVisible((ObservableBoolean) object, fieldId);
            case 27:
                return onChangeViewModelElapsedTime((ObservableInt) object, fieldId);
            case 28:
                return onChangeViewModelIsSeekBarBarVisible((ObservableBoolean) object, fieldId);
            case 29:
                return onChangeViewModelSecondLine((ObservableField) object, fieldId);
            case 30:
                return onChangeViewModelIsBuffering((ObservableBoolean) object, fieldId);
            case 31:
                return onChangeViewModelIsElapsedTimeVisible((ObservableBoolean) object, fieldId);
            case 32:
                return onChangeViewModelIsInMultiMode((ObservableBoolean) object, fieldId);
            case 33:
                return onChangeViewModelPresetNumber((ObservableField) object, fieldId);
            case 34:
                return onChangeViewModelRcaLayoutIsVisible((ObservableBoolean) object, fieldId);
            default:
                return false;
        }
    }

    private boolean onChangeViewModelSourceImage(ObservableField<Drawable> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1;
        }
        return true;
    }

    private boolean onChangeViewModelIsRepeatVisible(ObservableBoolean ViewModelIsRepeatVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 2;
        }
        return true;
    }

    private boolean onChangeViewModelAuxLayoutIsVisible(ObservableBoolean ViewModelAuxLayoutIsVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 4;
        }
        return true;
    }

    private boolean onChangeViewModelIsShuffleChecked(ObservableBoolean ViewModelIsShuffleChecked, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 8;
        }
        return true;
    }

    private boolean onChangeViewModelSourceIsSelected(ObservableBoolean ViewModelSourceIsSelected, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 16;
        }
        return true;
    }

    private boolean onChangeViewModelIsStopButtonVisible(ObservableBoolean ViewModelIsStopButtonVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 32;
        }
        return true;
    }

    private boolean onChangeViewModelIsPrevButtonVisible(ObservableBoolean ViewModelIsPrevButtonVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 64;
        }
        return true;
    }

    private boolean onChangeViewModelPresetIsSelected(ObservableBoolean ViewModelPresetIsSelected, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 128;
        }
        return true;
    }

    private boolean onChangeViewModelFriendlyDuration(ObservableField<String> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 256;
        }
        return true;
    }

    private boolean onChangeViewModelCastingAppName(ObservableField<String> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 512;
        }
        return true;
    }

    private boolean onChangeViewModelBlurredBackground(ObservableField<Drawable> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1024;
        }
        return true;
    }

    private boolean onChangeViewModelArtwork(ObservableField<Drawable> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= PlaybackStateCompat.ACTION_PLAY_FROM_SEARCH;
        }
        return true;
    }

    private boolean onChangeViewModelIsPauseButtonVisible(ObservableBoolean ViewModelIsPauseButtonVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= PlaybackStateCompat.ACTION_SKIP_TO_QUEUE_ITEM;
        }
        return true;
    }

    private boolean onChangeViewModelFirstLine(ObservableField<String> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= PlaybackStateCompat.ACTION_PLAY_FROM_URI;
        }
        return true;
    }

    private boolean onChangeViewModelIsShuffleVisible(ObservableBoolean ViewModelIsShuffleVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= PlaybackStateCompat.ACTION_PREPARE;
        }
        return true;
    }

    private boolean onChangeViewModelIsProgressBarVisible(ObservableBoolean ViewModelIsProgressBarVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= PlaybackStateCompat.ACTION_PREPARE_FROM_MEDIA_ID;
        }
        return true;
    }

    private boolean onChangeViewModelIsNextButtonVisible(ObservableBoolean ViewModelIsNextButtonVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= PlaybackStateCompat.ACTION_PREPARE_FROM_SEARCH;
        }
        return true;
    }

    private boolean onChangeViewModelIsPlayButtonVisible(ObservableBoolean ViewModelIsPlayButtonVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= PlaybackStateCompat.ACTION_PREPARE_FROM_URI;
        }
        return true;
    }

    private boolean onChangeViewModelBrowseStationsIsVisible(ObservableBoolean ViewModelBrowseStationsIsVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= PlaybackStateCompat.ACTION_SET_REPEAT_MODE;
        }
        return true;
    }

    private boolean onChangeViewModelIsPlayPauseStopButtonEnabled(ObservableBoolean ViewModelIsPlayPauseStopButtonEnabled, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= PlaybackStateCompat.ACTION_SET_SHUFFLE_MODE_ENABLED;
        }
        return true;
    }

    private boolean onChangeViewModelCastingAppNameIsVisible(ObservableBoolean ViewModelCastingAppNameIsVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 1048576;
        }
        return true;
    }

    private boolean onChangeViewModelBluetoothLayoutIsVisible(ObservableBoolean ViewModelBluetoothLayoutIsVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 2097152;
        }
        return true;
    }

    private boolean onChangeViewModelIsRepeatChecked(ObservableBoolean ViewModelIsRepeatChecked, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 4194304;
        }
        return true;
    }

    private boolean onChangeViewModelButtonsAreVisible(ObservableBoolean ViewModelButtonsAreVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 8388608;
        }
        return true;
    }

    private boolean onChangeViewModelIsSmallSpotifyLogoVisible(ObservableBoolean ViewModelIsSmallSpotifyLogoVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 16777216;
        }
        return true;
    }

    private boolean onChangeViewModelFriendlyElapsedTime(ObservableField<String> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 33554432;
        }
        return true;
    }

    private boolean onChangeViewModelAddAsPresetIsVisible(ObservableBoolean ViewModelAddAsPresetIsVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 67108864;
        }
        return true;
    }

    private boolean onChangeViewModelElapsedTime(ObservableInt ViewModelElapsedTime, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 134217728;
        }
        return true;
    }

    private boolean onChangeViewModelIsSeekBarBarVisible(ObservableBoolean ViewModelIsSeekBarBarVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 268435456;
        }
        return true;
    }

    private boolean onChangeViewModelSecondLine(ObservableField<String> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 536870912;
        }
        return true;
    }

    private boolean onChangeViewModelIsBuffering(ObservableBoolean ViewModelIsBuffering, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= FileUtils.ONE_GB;
        }
        return true;
    }

    private boolean onChangeViewModelIsElapsedTimeVisible(ObservableBoolean ViewModelIsElapsedTimeVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 2147483648L;
        }
        return true;
    }

    private boolean onChangeViewModelIsInMultiMode(ObservableBoolean ViewModelIsInMultiMode, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 4294967296L;
        }
        return true;
    }

    private boolean onChangeViewModelPresetNumber(ObservableField<String> observableField, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 8589934592L;
        }
        return true;
    }

    private boolean onChangeViewModelRcaLayoutIsVisible(ObservableBoolean ViewModelRcaLayoutIsVisible, int fieldId) {
        if (fieldId != 0) {
            return false;
        }
        synchronized (this) {
            this.mDirtyFlags |= 17179869184L;
        }
        return true;
    }

    /* access modifiers changed from: protected */
    public void executeBindings() {
        long dirtyFlags;
        long dirtyFlags_1;
        boolean viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisible;
        boolean viewModelBluetoothLayoutIsVisibleBooleanTrueViewModelRcaLayoutIsVisible;
        OnClickListenerImpl3 onClickListenerImpl3;
        OnClickListenerImpl5 onClickListenerImpl5;
        OnClickListenerImpl onClickListenerImpl;
        OnClickListenerImpl1 onClickListenerImpl1;
        OnClickListenerImpl2 onClickListenerImpl2;
        OnClickListenerImpl4 onClickListenerImpl4;
        OnClickListenerImpl6 onClickListenerImpl6;
        OnClickListenerImpl7 onClickListenerImpl7;
        OnClickListenerImpl8 onClickListenerImpl8;
        synchronized (this) {
            dirtyFlags = this.mDirtyFlags;
            this.mDirtyFlags = 0;
            dirtyFlags_1 = this.mDirtyFlags_1;
            this.mDirtyFlags_1 = 0;
        }
        String viewModelCastingAppNameGet = null;
        boolean viewModelIsNextButtonVisibleGet = false;
        int viewModelIsBufferingViewINVISIBLEViewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisibleViewVISIBLEViewINVISIBLE = 0;
        boolean viewModelIsPlayButtonVisibleGet = false;
        ObservableField<Drawable> viewModelSourceImage = null;
        boolean viewModelSourceIsSelectedGet = false;
        String viewModelSecondLineGet = null;
        String viewModelPresetNumberGet = null;
        int viewModelIsPlayButtonVisibleViewVISIBLEViewGONE = 0;
        ObservableBoolean viewModelIsRepeatVisible = null;
        int viewModelPresetIsSelectedViewVISIBLEViewGONE = 0;
        ObservableBoolean viewModelAuxLayoutIsVisible = null;
        boolean viewModelIsShuffleCheckedGet = false;
        boolean viewModelIsSmallSpotifyLogoVisibleGet = false;
        String viewModelFriendlyDurationGet = null;
        ObservableBoolean viewModelIsShuffleChecked = null;
        OnClickListenerImpl onClickListenerImpl9 = null;
        ObservableBoolean viewModelSourceIsSelected = null;
        int viewModelBluetoothLayoutIsVisibleViewVISIBLEViewGONE = 0;
        int viewModelBrowseStationsIsVisibleViewVISIBLEViewGONE = 0;
        ObservableBoolean viewModelIsStopButtonVisible = null;
        boolean viewModelIsPauseButtonVisibleGet = false;
        boolean viewModelBluetoothLayoutIsVisibleGet = false;
        int viewModelCastingAppNameIsVisibleViewVISIBLEViewGONE = 0;
        int viewModelIsNextButtonVisibleViewVISIBLEViewGONE = 0;
        int viewModelIsInMultiModeViewVISIBLEViewGONE = 0;
        boolean viewModelIsShuffleVisibleGet = false;
        int viewModelIsShuffleVisibleViewVISIBLEViewGONE = 0;
        boolean viewModelIsStopButtonVisibleGet = false;
        int viewModelIsBufferingViewVISIBLEViewGONE = 0;
        boolean viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisible = false;
        boolean viewModelIsProgressBarVisibleGet = false;
        int viewModelSourceIsSelectedViewVISIBLEViewGONE = 0;
        boolean viewModelIsInMultiModeGet = false;
        ObservableBoolean viewModelIsPrevButtonVisible = null;
        ObservableBoolean viewModelPresetIsSelected = null;
        boolean viewModelIsSeekBarBarVisibleGet = false;
        ObservableField<String> viewModelFriendlyDuration = null;
        ObservableField<String> viewModelCastingAppName = null;
        ObservableField<Drawable> viewModelBlurredBackground = null;
        int viewModelAuxLayoutIsVisibleViewGONEViewVISIBLE = 0;
        int viewModelAddAsPresetIsVisibleViewVISIBLEViewGONE = 0;
        int viewModelIsSeekBarBarVisibleViewVISIBLEViewGONE = 0;
        int viewModelIsStopButtonVisibleViewVISIBLEViewGONE = 0;
        int viewModelRcaLayoutIsVisibleViewVISIBLEViewGONE = 0;
        boolean viewModelIsRepeatVisibleGet = false;
        boolean viewModelAddAsPresetIsVisibleGet = false;
        boolean viewModelButtonsAreVisibleGet = false;
        NowPlayingViewModel viewModel = this.mViewModel;
        OnClickListenerImpl1 onClickListenerImpl12 = null;
        ObservableField<Drawable> viewModelArtwork = null;
        int viewModelIsPauseButtonVisibleViewVISIBLEViewGONE = 0;
        ObservableBoolean viewModelIsPauseButtonVisible = null;
        String viewModelFirstLineGet = null;
        OnClickListenerImpl2 onClickListenerImpl22 = null;
        boolean viewModelIsRepeatCheckedGet = false;
        OnClickListenerImpl3 onClickListenerImpl32 = null;
        ObservableField<String> viewModelFirstLine = null;
        ObservableBoolean viewModelIsShuffleVisible = null;
        int viewModelBluetoothLayoutIsVisibleBooleanTrueViewModelRcaLayoutIsVisibleViewINVISIBLEViewVISIBLE = 0;
        ObservableBoolean viewModelIsProgressBarVisible = null;
        ObservableBoolean viewModelIsNextButtonVisible = null;
        boolean viewModelPresetIsSelectedGet = false;
        ObservableBoolean viewModelIsPlayButtonVisible = null;
        ObservableBoolean viewModelBrowseStationsIsVisible = null;
        boolean viewModelIsPrevButtonVisibleGet = false;
        String viewModelFriendlyElapsedTimeGet = null;
        int viewModelIsSmallSpotifyLogoVisibleViewVISIBLEViewGONE = 0;
        ObservableBoolean viewModelIsPlayPauseStopButtonEnabled = null;
        ObservableBoolean viewModelCastingAppNameIsVisible = null;
        ObservableBoolean viewModelBluetoothLayoutIsVisible = null;
        boolean viewModelCastingAppNameIsVisibleGet = false;
        ObservableBoolean viewModelIsRepeatChecked = null;
        int viewModelIsInMultiModeViewGONEViewVISIBLE = 0;
        float viewModelIsPlayPauseStopButtonEnabledFloat10fFloat03f = 0.0f;
        int viewModelIsProgressBarVisibleViewVISIBLEViewGONE = 0;
        OnClickListenerImpl4 onClickListenerImpl42 = null;
        boolean viewModelIsElapsedTimeVisibleGet = false;
        int viewModelElapsedTimeGet = 0;
        OnClickListenerImpl5 onClickListenerImpl52 = null;
        boolean viewModelIsPlayPauseStopButtonEnabledGet = false;
        Drawable viewModelSourceImageGet = null;
        int viewModelIsRepeatVisibleViewVISIBLEViewGONE = 0;
        int viewModelAuxLayoutIsVisibleViewVISIBLEViewGONE = 0;
        int viewModelIsPrevButtonVisibleViewVISIBLEViewGONE = 0;
        ObservableBoolean viewModelButtonsAreVisible = null;
        int viewModelButtonsAreVisibleViewVISIBLEViewGONE = 0;
        Drawable viewModelArtworkGet = null;
        boolean viewModelAuxLayoutIsVisibleGet = false;
        ObservableBoolean viewModelIsSmallSpotifyLogoVisible = null;
        boolean viewModelBrowseStationsIsVisibleGet = false;
        ObservableField<String> viewModelFriendlyElapsedTime = null;
        ObservableBoolean viewModelAddAsPresetIsVisible = null;
        ObservableInt viewModelElapsedTime = null;
        boolean viewModelIsBufferingGet = false;
        int viewModelIsElapsedTimeVisibleViewVISIBLEViewGONE = 0;
        OnClickListenerImpl6 onClickListenerImpl62 = null;
        ObservableBoolean viewModelIsSeekBarBarVisible = null;
        boolean viewModelRcaLayoutIsVisibleGet = false;
        int viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisibleViewVISIBLEViewINVISIBLE = 0;
        Drawable viewModelBlurredBackgroundGet = null;
        ObservableField<String> viewModelSecondLine = null;
        OnClickListenerImpl7 onClickListenerImpl72 = null;
        ObservableBoolean viewModelIsBuffering = null;
        ObservableBoolean viewModelIsElapsedTimeVisible = null;
        ObservableBoolean viewModelIsInMultiMode = null;
        ObservableField<String> viewModelPresetNumber = null;
        OnClickListenerImpl8 onClickListenerImpl82 = null;
        ObservableBoolean viewModelRcaLayoutIsVisible = null;
        if ((137438953471L & dirtyFlags) != 0) {
            if ((103079215105L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelSourceImage = viewModel.sourceImage;
                }
                updateRegistration(0, (Observable) viewModelSourceImage);
                if (viewModelSourceImage != null) {
                    viewModelSourceImageGet = viewModelSourceImage.get();
                }
            }
            if ((103079215106L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsRepeatVisible = viewModel.isRepeatVisible;
                }
                updateRegistration(1, (Observable) viewModelIsRepeatVisible);
                if (viewModelIsRepeatVisible != null) {
                    viewModelIsRepeatVisibleGet = viewModelIsRepeatVisible.get();
                }
                if ((103079215106L & dirtyFlags) != 0) {
                    if (viewModelIsRepeatVisibleGet) {
                        dirtyFlags_1 |= 16777216;
                    } else {
                        dirtyFlags_1 |= 8388608;
                    }
                }
                viewModelIsRepeatVisibleViewVISIBLEViewGONE = viewModelIsRepeatVisibleGet ? 0 : 8;
            }
            if ((103079215108L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelAuxLayoutIsVisible = viewModel.auxLayoutIsVisible;
                }
                updateRegistration(2, (Observable) viewModelAuxLayoutIsVisible);
                if (viewModelAuxLayoutIsVisible != null) {
                    viewModelAuxLayoutIsVisibleGet = viewModelAuxLayoutIsVisible.get();
                }
                if ((103079215108L & dirtyFlags) != 0) {
                    if (viewModelAuxLayoutIsVisibleGet) {
                        dirtyFlags_1 = dirtyFlags_1 | 4 | 67108864;
                    } else {
                        dirtyFlags_1 = dirtyFlags_1 | 2 | 33554432;
                    }
                }
                viewModelAuxLayoutIsVisibleViewGONEViewVISIBLE = viewModelAuxLayoutIsVisibleGet ? 8 : 0;
                viewModelAuxLayoutIsVisibleViewVISIBLEViewGONE = viewModelAuxLayoutIsVisibleGet ? 0 : 8;
            }
            if ((103079215112L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsShuffleChecked = viewModel.isShuffleChecked;
                }
                updateRegistration(3, (Observable) viewModelIsShuffleChecked);
                if (viewModelIsShuffleChecked != null) {
                    viewModelIsShuffleCheckedGet = viewModelIsShuffleChecked.get();
                }
            }
            if (!((103079215104L & dirtyFlags) == 0 || viewModel == null)) {
                if (this.mViewModelOnNextClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl = new OnClickListenerImpl();
                    this.mViewModelOnNextClickedAndroidViewViewOnClickListener = onClickListenerImpl;
                } else {
                    onClickListenerImpl = this.mViewModelOnNextClickedAndroidViewViewOnClickListener;
                }
                onClickListenerImpl9 = onClickListenerImpl.setValue(viewModel);
                if (this.mViewModelOnRepeatClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl1 = new OnClickListenerImpl1();
                    this.mViewModelOnRepeatClickedAndroidViewViewOnClickListener = onClickListenerImpl1;
                } else {
                    onClickListenerImpl1 = this.mViewModelOnRepeatClickedAndroidViewViewOnClickListener;
                }
                onClickListenerImpl12 = onClickListenerImpl1.setValue(viewModel);
                if (this.mViewModelOnPreviousClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl2 = new OnClickListenerImpl2();
                    this.mViewModelOnPreviousClickedAndroidViewViewOnClickListener = onClickListenerImpl2;
                } else {
                    onClickListenerImpl2 = this.mViewModelOnPreviousClickedAndroidViewViewOnClickListener;
                }
                onClickListenerImpl22 = onClickListenerImpl2.setValue(viewModel);
                if (this.mViewModelOnSpotifyLogoClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl4 = new OnClickListenerImpl4();
                    this.mViewModelOnSpotifyLogoClickedAndroidViewViewOnClickListener = onClickListenerImpl4;
                } else {
                    onClickListenerImpl4 = this.mViewModelOnSpotifyLogoClickedAndroidViewViewOnClickListener;
                }
                onClickListenerImpl42 = onClickListenerImpl4.setValue(viewModel);
                if (this.mViewModelOnAddAsPresetClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl6 = new OnClickListenerImpl6();
                    this.mViewModelOnAddAsPresetClickedAndroidViewViewOnClickListener = onClickListenerImpl6;
                } else {
                    onClickListenerImpl6 = this.mViewModelOnAddAsPresetClickedAndroidViewViewOnClickListener;
                }
                onClickListenerImpl62 = onClickListenerImpl6.setValue(viewModel);
                if (this.mViewModelOnShuffleClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl7 = new OnClickListenerImpl7();
                    this.mViewModelOnShuffleClickedAndroidViewViewOnClickListener = onClickListenerImpl7;
                } else {
                    onClickListenerImpl7 = this.mViewModelOnShuffleClickedAndroidViewViewOnClickListener;
                }
                onClickListenerImpl72 = onClickListenerImpl7.setValue(viewModel);
                if (this.mViewModelOnBrowseStationsClickedAndroidViewViewOnClickListener == null) {
                    onClickListenerImpl8 = new OnClickListenerImpl8();
                    this.mViewModelOnBrowseStationsClickedAndroidViewViewOnClickListener = onClickListenerImpl8;
                } else {
                    onClickListenerImpl8 = this.mViewModelOnBrowseStationsClickedAndroidViewViewOnClickListener;
                }
                onClickListenerImpl82 = onClickListenerImpl8.setValue(viewModel);
            }
            if ((103079215120L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelSourceIsSelected = viewModel.sourceIsSelected;
                }
                updateRegistration(4, (Observable) viewModelSourceIsSelected);
                if (viewModelSourceIsSelected != null) {
                    viewModelSourceIsSelectedGet = viewModelSourceIsSelected.get();
                }
                if ((103079215120L & dirtyFlags) != 0) {
                    if (viewModelSourceIsSelectedGet) {
                        dirtyFlags_1 |= 1;
                    } else {
                        dirtyFlags |= Long.MIN_VALUE;
                    }
                }
                viewModelSourceIsSelectedViewVISIBLEViewGONE = viewModelSourceIsSelectedGet ? 0 : 8;
            }
            if ((103079215136L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsStopButtonVisible = viewModel.isStopButtonVisible;
                }
                updateRegistration(5, (Observable) viewModelIsStopButtonVisible);
                if (viewModelIsStopButtonVisible != null) {
                    viewModelIsStopButtonVisibleGet = viewModelIsStopButtonVisible.get();
                }
                if ((103079215136L & dirtyFlags) != 0) {
                    if (viewModelIsStopButtonVisibleGet) {
                        dirtyFlags_1 |= 256;
                    } else {
                        dirtyFlags_1 |= 128;
                    }
                }
                viewModelIsStopButtonVisibleViewVISIBLEViewGONE = viewModelIsStopButtonVisibleGet ? 0 : 8;
            }
            if ((103079215168L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsPrevButtonVisible = viewModel.isPrevButtonVisible;
                }
                updateRegistration(6, (Observable) viewModelIsPrevButtonVisible);
                if (viewModelIsPrevButtonVisible != null) {
                    viewModelIsPrevButtonVisibleGet = viewModelIsPrevButtonVisible.get();
                }
                if ((103079215168L & dirtyFlags) != 0) {
                    if (viewModelIsPrevButtonVisibleGet) {
                        dirtyFlags_1 |= 268435456;
                    } else {
                        dirtyFlags_1 |= 134217728;
                    }
                }
                viewModelIsPrevButtonVisibleViewVISIBLEViewGONE = viewModelIsPrevButtonVisibleGet ? 0 : 8;
            }
            if ((103079215232L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelPresetIsSelected = viewModel.presetIsSelected;
                }
                updateRegistration(7, (Observable) viewModelPresetIsSelected);
                if (viewModelPresetIsSelected != null) {
                    viewModelPresetIsSelectedGet = viewModelPresetIsSelected.get();
                }
                if ((103079215232L & dirtyFlags) != 0) {
                    if (viewModelPresetIsSelectedGet) {
                        dirtyFlags |= 70368744177664L;
                    } else {
                        dirtyFlags |= 35184372088832L;
                    }
                }
                viewModelPresetIsSelectedViewVISIBLEViewGONE = viewModelPresetIsSelectedGet ? 0 : 8;
            }
            if ((103079215360L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelFriendlyDuration = viewModel.friendlyDuration;
                }
                updateRegistration(8, (Observable) viewModelFriendlyDuration);
                if (viewModelFriendlyDuration != null) {
                    viewModelFriendlyDurationGet = viewModelFriendlyDuration.get();
                }
            }
            if ((103079215616L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelCastingAppName = viewModel.castingAppName;
                }
                updateRegistration(9, (Observable) viewModelCastingAppName);
                if (viewModelCastingAppName != null) {
                    viewModelCastingAppNameGet = viewModelCastingAppName.get();
                }
            }
            if ((103079216128L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelBlurredBackground = viewModel.blurredBackground;
                }
                updateRegistration(10, (Observable) viewModelBlurredBackground);
                if (viewModelBlurredBackground != null) {
                    viewModelBlurredBackgroundGet = viewModelBlurredBackground.get();
                }
            }
            if ((103079217152L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelArtwork = viewModel.artwork;
                }
                updateRegistration(11, (Observable) viewModelArtwork);
                if (viewModelArtwork != null) {
                    viewModelArtworkGet = viewModelArtwork.get();
                }
            }
            if ((103079219200L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsPauseButtonVisible = viewModel.isPauseButtonVisible;
                }
                updateRegistration(12, (Observable) viewModelIsPauseButtonVisible);
                if (viewModelIsPauseButtonVisible != null) {
                    viewModelIsPauseButtonVisibleGet = viewModelIsPauseButtonVisible.get();
                }
                if ((549755813888L & dirtyFlags) != 0) {
                    if (viewModelIsPauseButtonVisibleGet) {
                        dirtyFlags |= 4611686018427387904L;
                    } else {
                        dirtyFlags |= 2305843009213693952L;
                    }
                }
                if ((103079219200L & dirtyFlags) != 0) {
                    if (viewModelIsPauseButtonVisibleGet) {
                        dirtyFlags_1 |= PlaybackStateCompat.ACTION_SKIP_TO_QUEUE_ITEM;
                    } else {
                        dirtyFlags_1 |= PlaybackStateCompat.ACTION_PLAY_FROM_SEARCH;
                    }
                }
                viewModelIsPauseButtonVisibleViewVISIBLEViewGONE = viewModelIsPauseButtonVisibleGet ? 0 : 8;
            }
            if ((103079739392L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    if (this.mViewModelOnPlayClickedAndroidViewViewOnClickListener == null) {
                        onClickListenerImpl3 = new OnClickListenerImpl3();
                        this.mViewModelOnPlayClickedAndroidViewViewOnClickListener = onClickListenerImpl3;
                    } else {
                        onClickListenerImpl3 = this.mViewModelOnPlayClickedAndroidViewViewOnClickListener;
                    }
                    onClickListenerImpl32 = onClickListenerImpl3.setValue(viewModel);
                    viewModelIsPlayPauseStopButtonEnabled = viewModel.isPlayPauseStopButtonEnabled;
                    if (this.mViewModelOnPauseClickedAndroidViewViewOnClickListener == null) {
                        onClickListenerImpl5 = new OnClickListenerImpl5();
                        this.mViewModelOnPauseClickedAndroidViewViewOnClickListener = onClickListenerImpl5;
                    } else {
                        onClickListenerImpl5 = this.mViewModelOnPauseClickedAndroidViewViewOnClickListener;
                    }
                    onClickListenerImpl52 = onClickListenerImpl5.setValue(viewModel);
                }
                updateRegistration(19, (Observable) viewModelIsPlayPauseStopButtonEnabled);
                if (viewModelIsPlayPauseStopButtonEnabled != null) {
                    viewModelIsPlayPauseStopButtonEnabledGet = viewModelIsPlayPauseStopButtonEnabled.get();
                }
                if ((103079739392L & dirtyFlags) != 0) {
                    if (viewModelIsPlayPauseStopButtonEnabledGet) {
                        dirtyFlags_1 |= 1048576;
                    } else {
                        dirtyFlags_1 |= PlaybackStateCompat.ACTION_SET_SHUFFLE_MODE_ENABLED;
                    }
                }
                viewModelIsPlayPauseStopButtonEnabledFloat10fFloat03f = viewModelIsPlayPauseStopButtonEnabledGet ? 1.0f : 0.3f;
            }
            if ((103079223296L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelFirstLine = viewModel.firstLine;
                }
                updateRegistration(13, (Observable) viewModelFirstLine);
                if (viewModelFirstLine != null) {
                    viewModelFirstLineGet = viewModelFirstLine.get();
                }
            }
            if ((103079231488L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsShuffleVisible = viewModel.isShuffleVisible;
                }
                updateRegistration(14, (Observable) viewModelIsShuffleVisible);
                if (viewModelIsShuffleVisible != null) {
                    viewModelIsShuffleVisibleGet = viewModelIsShuffleVisible.get();
                }
                if ((103079231488L & dirtyFlags) != 0) {
                    if (viewModelIsShuffleVisibleGet) {
                        dirtyFlags |= 288230376151711744L;
                    } else {
                        dirtyFlags |= 144115188075855872L;
                    }
                }
                viewModelIsShuffleVisibleViewVISIBLEViewGONE = viewModelIsShuffleVisibleGet ? 0 : 8;
            }
            if ((103079247872L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsProgressBarVisible = viewModel.isProgressBarVisible;
                }
                updateRegistration(15, (Observable) viewModelIsProgressBarVisible);
                if (viewModelIsProgressBarVisible != null) {
                    viewModelIsProgressBarVisibleGet = viewModelIsProgressBarVisible.get();
                }
                if ((103079247872L & dirtyFlags) != 0) {
                    if (viewModelIsProgressBarVisibleGet) {
                        dirtyFlags_1 |= 4194304;
                    } else {
                        dirtyFlags_1 |= 2097152;
                    }
                }
                viewModelIsProgressBarVisibleViewVISIBLEViewGONE = viewModelIsProgressBarVisibleGet ? 0 : 8;
            }
            if ((103079280640L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsNextButtonVisible = viewModel.isNextButtonVisible;
                }
                updateRegistration(16, (Observable) viewModelIsNextButtonVisible);
                if (viewModelIsNextButtonVisible != null) {
                    viewModelIsNextButtonVisibleGet = viewModelIsNextButtonVisible.get();
                }
                if ((103079280640L & dirtyFlags) != 0) {
                    if (viewModelIsNextButtonVisibleGet) {
                        dirtyFlags |= 18014398509481984L;
                    } else {
                        dirtyFlags |= 9007199254740992L;
                    }
                }
                viewModelIsNextButtonVisibleViewVISIBLEViewGONE = viewModelIsNextButtonVisibleGet ? 0 : 8;
            }
            if ((103079346176L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsPlayButtonVisible = viewModel.isPlayButtonVisible;
                }
                updateRegistration(17, (Observable) viewModelIsPlayButtonVisible);
                if (viewModelIsPlayButtonVisible != null) {
                    viewModelIsPlayButtonVisibleGet = viewModelIsPlayButtonVisible.get();
                }
                if ((103079346176L & dirtyFlags) != 0) {
                    if (viewModelIsPlayButtonVisibleGet) {
                        dirtyFlags |= 17592186044416L;
                    } else {
                        dirtyFlags |= 8796093022208L;
                    }
                }
                viewModelIsPlayButtonVisibleViewVISIBLEViewGONE = viewModelIsPlayButtonVisibleGet ? 0 : 8;
            }
            if ((103079477248L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelBrowseStationsIsVisible = viewModel.browseStationsIsVisible;
                }
                updateRegistration(18, (Observable) viewModelBrowseStationsIsVisible);
                if (viewModelBrowseStationsIsVisible != null) {
                    viewModelBrowseStationsIsVisibleGet = viewModelBrowseStationsIsVisible.get();
                }
                if ((103079477248L & dirtyFlags) != 0) {
                    if (viewModelBrowseStationsIsVisibleGet) {
                        dirtyFlags |= FileUtils.ONE_PB;
                    } else {
                        dirtyFlags |= 562949953421312L;
                    }
                }
                viewModelBrowseStationsIsVisibleViewVISIBLEViewGONE = viewModelBrowseStationsIsVisibleGet ? 0 : 8;
            }
            if ((103080263680L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelCastingAppNameIsVisible = viewModel.castingAppNameIsVisible;
                }
                updateRegistration(20, (Observable) viewModelCastingAppNameIsVisible);
                if (viewModelCastingAppNameIsVisible != null) {
                    viewModelCastingAppNameIsVisibleGet = viewModelCastingAppNameIsVisible.get();
                }
                if ((103080263680L & dirtyFlags) != 0) {
                    if (viewModelCastingAppNameIsVisibleGet) {
                        dirtyFlags |= 4503599627370496L;
                    } else {
                        dirtyFlags |= 2251799813685248L;
                    }
                }
                viewModelCastingAppNameIsVisibleViewVISIBLEViewGONE = viewModelCastingAppNameIsVisibleGet ? 0 : 8;
            }
            if ((120261181440L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelBluetoothLayoutIsVisible = viewModel.bluetoothLayoutIsVisible;
                }
                updateRegistration(21, (Observable) viewModelBluetoothLayoutIsVisible);
                if (viewModelBluetoothLayoutIsVisible != null) {
                    viewModelBluetoothLayoutIsVisibleGet = viewModelBluetoothLayoutIsVisible.get();
                }
                if ((120261181440L & dirtyFlags) != 0) {
                    if (viewModelBluetoothLayoutIsVisibleGet) {
                        dirtyFlags |= 4398046511104L;
                    } else {
                        dirtyFlags |= 2199023255552L;
                    }
                }
                if ((103081312256L & dirtyFlags) != 0) {
                    if (viewModelBluetoothLayoutIsVisibleGet) {
                        dirtyFlags |= 281474976710656L;
                    } else {
                        dirtyFlags |= 140737488355328L;
                    }
                }
                if ((103081312256L & dirtyFlags) != 0) {
                    viewModelBluetoothLayoutIsVisibleViewVISIBLEViewGONE = viewModelBluetoothLayoutIsVisibleGet ? 0 : 8;
                }
            }
            if ((103083409408L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsRepeatChecked = viewModel.isRepeatChecked;
                }
                updateRegistration(22, (Observable) viewModelIsRepeatChecked);
                if (viewModelIsRepeatChecked != null) {
                    viewModelIsRepeatCheckedGet = viewModelIsRepeatChecked.get();
                }
            }
            if ((103087603712L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelButtonsAreVisible = viewModel.buttonsAreVisible;
                }
                updateRegistration(23, (Observable) viewModelButtonsAreVisible);
                if (viewModelButtonsAreVisible != null) {
                    viewModelButtonsAreVisibleGet = viewModelButtonsAreVisible.get();
                }
                if ((103087603712L & dirtyFlags) != 0) {
                    if (viewModelButtonsAreVisibleGet) {
                        dirtyFlags_1 |= FileUtils.ONE_GB;
                    } else {
                        dirtyFlags_1 |= 536870912;
                    }
                }
                viewModelButtonsAreVisibleViewVISIBLEViewGONE = viewModelButtonsAreVisibleGet ? 0 : 8;
            }
            if ((103095992320L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsSmallSpotifyLogoVisible = viewModel.isSmallSpotifyLogoVisible;
                }
                updateRegistration(24, (Observable) viewModelIsSmallSpotifyLogoVisible);
                if (viewModelIsSmallSpotifyLogoVisible != null) {
                    viewModelIsSmallSpotifyLogoVisibleGet = viewModelIsSmallSpotifyLogoVisible.get();
                }
                if ((103095992320L & dirtyFlags) != 0) {
                    if (viewModelIsSmallSpotifyLogoVisibleGet) {
                        dirtyFlags_1 |= PlaybackStateCompat.ACTION_PREPARE_FROM_SEARCH;
                    } else {
                        dirtyFlags_1 |= PlaybackStateCompat.ACTION_PREPARE_FROM_MEDIA_ID;
                    }
                }
                viewModelIsSmallSpotifyLogoVisibleViewVISIBLEViewGONE = viewModelIsSmallSpotifyLogoVisibleGet ? 0 : 8;
            }
            if ((103112769536L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelFriendlyElapsedTime = viewModel.friendlyElapsedTime;
                }
                updateRegistration(25, (Observable) viewModelFriendlyElapsedTime);
                if (viewModelFriendlyElapsedTime != null) {
                    viewModelFriendlyElapsedTimeGet = viewModelFriendlyElapsedTime.get();
                }
            }
            if ((103146323968L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelAddAsPresetIsVisible = viewModel.addAsPresetIsVisible;
                }
                updateRegistration(26, (Observable) viewModelAddAsPresetIsVisible);
                if (viewModelAddAsPresetIsVisible != null) {
                    viewModelAddAsPresetIsVisibleGet = viewModelAddAsPresetIsVisible.get();
                }
                if ((103146323968L & dirtyFlags) != 0) {
                    if (viewModelAddAsPresetIsVisibleGet) {
                        dirtyFlags_1 |= 16;
                    } else {
                        dirtyFlags_1 |= 8;
                    }
                }
                viewModelAddAsPresetIsVisibleViewVISIBLEViewGONE = viewModelAddAsPresetIsVisibleGet ? 0 : 8;
            }
            if ((103213432832L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelElapsedTime = viewModel.elapsedTime;
                }
                updateRegistration(27, (Observable) viewModelElapsedTime);
                if (viewModelElapsedTime != null) {
                    viewModelElapsedTimeGet = viewModelElapsedTime.get();
                }
            }
            if ((103347650560L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsSeekBarBarVisible = viewModel.isSeekBarBarVisible;
                }
                updateRegistration(28, (Observable) viewModelIsSeekBarBarVisible);
                if (viewModelIsSeekBarBarVisible != null) {
                    viewModelIsSeekBarBarVisibleGet = viewModelIsSeekBarBarVisible.get();
                }
                if ((103347650560L & dirtyFlags) != 0) {
                    if (viewModelIsSeekBarBarVisibleGet) {
                        dirtyFlags_1 |= 64;
                    } else {
                        dirtyFlags_1 |= 32;
                    }
                }
                viewModelIsSeekBarBarVisibleViewVISIBLEViewGONE = viewModelIsSeekBarBarVisibleGet ? 0 : 8;
            }
            if ((103616086016L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelSecondLine = viewModel.secondLine;
                }
                updateRegistration(29, (Observable) viewModelSecondLine);
                if (viewModelSecondLine != null) {
                    viewModelSecondLineGet = viewModelSecondLine.get();
                }
            }
            if ((104153092128L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsBuffering = viewModel.isBuffering;
                }
                updateRegistration(30, (Observable) viewModelIsBuffering);
                if (viewModelIsBuffering != null) {
                    viewModelIsBufferingGet = viewModelIsBuffering.get();
                }
                if ((104153092128L & dirtyFlags) != 0) {
                    if (viewModelIsBufferingGet) {
                        dirtyFlags |= FileUtils.ONE_TB;
                    } else {
                        dirtyFlags |= 549755813888L;
                    }
                }
                if ((104152956928L & dirtyFlags) != 0) {
                    if (viewModelIsBufferingGet) {
                        dirtyFlags |= FileUtils.ONE_EB;
                    } else {
                        dirtyFlags |= 576460752303423488L;
                    }
                }
                if ((104152956928L & dirtyFlags) != 0) {
                    viewModelIsBufferingViewVISIBLEViewGONE = viewModelIsBufferingGet ? 0 : 8;
                }
            }
            if ((105226698752L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsElapsedTimeVisible = viewModel.isElapsedTimeVisible;
                }
                updateRegistration(31, (Observable) viewModelIsElapsedTimeVisible);
                if (viewModelIsElapsedTimeVisible != null) {
                    viewModelIsElapsedTimeVisibleGet = viewModelIsElapsedTimeVisible.get();
                }
                if ((105226698752L & dirtyFlags) != 0) {
                    if (viewModelIsElapsedTimeVisibleGet) {
                        dirtyFlags_1 |= 4294967296L;
                    } else {
                        dirtyFlags_1 |= 2147483648L;
                    }
                }
                viewModelIsElapsedTimeVisibleViewVISIBLEViewGONE = viewModelIsElapsedTimeVisibleGet ? 0 : 8;
            }
            if ((107374182400L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsInMultiMode = viewModel.isInMultiMode;
                }
                updateRegistration(32, (Observable) viewModelIsInMultiMode);
                if (viewModelIsInMultiMode != null) {
                    viewModelIsInMultiModeGet = viewModelIsInMultiMode.get();
                }
                if ((107374182400L & dirtyFlags) != 0) {
                    if (viewModelIsInMultiModeGet) {
                        dirtyFlags |= 72057594037927936L;
                        dirtyFlags_1 |= PlaybackStateCompat.ACTION_SET_REPEAT_MODE;
                    } else {
                        dirtyFlags |= 36028797018963968L;
                        dirtyFlags_1 |= PlaybackStateCompat.ACTION_PREPARE_FROM_URI;
                    }
                }
                viewModelIsInMultiModeViewVISIBLEViewGONE = viewModelIsInMultiModeGet ? 0 : 8;
                viewModelIsInMultiModeViewGONEViewVISIBLE = viewModelIsInMultiModeGet ? 8 : 0;
            }
            if ((111669149696L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelPresetNumber = viewModel.presetNumber;
                }
                updateRegistration(33, (Observable) viewModelPresetNumber);
                if (viewModelPresetNumber != null) {
                    viewModelPresetNumberGet = viewModelPresetNumber.get();
                }
            }
            if ((120259084288L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelRcaLayoutIsVisible = viewModel.rcaLayoutIsVisible;
                }
                updateRegistration(34, (Observable) viewModelRcaLayoutIsVisible);
                if (viewModelRcaLayoutIsVisible != null) {
                    viewModelRcaLayoutIsVisibleGet = viewModelRcaLayoutIsVisible.get();
                }
                if ((120259084288L & dirtyFlags) != 0) {
                    if (viewModelRcaLayoutIsVisibleGet) {
                        dirtyFlags_1 |= 1024;
                    } else {
                        dirtyFlags_1 |= 512;
                    }
                }
                viewModelRcaLayoutIsVisibleViewVISIBLEViewGONE = viewModelRcaLayoutIsVisibleGet ? 0 : 8;
            }
        }
        if ((2748779069440L & dirtyFlags) != 0) {
            if ((549755813888L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelIsPauseButtonVisible = viewModel.isPauseButtonVisible;
                }
                updateRegistration(12, (Observable) viewModelIsPauseButtonVisible);
                if (viewModelIsPauseButtonVisible != null) {
                    viewModelIsPauseButtonVisibleGet = viewModelIsPauseButtonVisible.get();
                }
                if ((549755813888L & dirtyFlags) != 0) {
                    if (viewModelIsPauseButtonVisibleGet) {
                        dirtyFlags |= 4611686018427387904L;
                    } else {
                        dirtyFlags |= 2305843009213693952L;
                    }
                }
                if ((103079219200L & dirtyFlags) != 0) {
                    if (viewModelIsPauseButtonVisibleGet) {
                        dirtyFlags_1 |= PlaybackStateCompat.ACTION_SKIP_TO_QUEUE_ITEM;
                    } else {
                        dirtyFlags_1 |= PlaybackStateCompat.ACTION_PLAY_FROM_SEARCH;
                    }
                }
            }
            if ((2199023255552L & dirtyFlags) != 0) {
                if (viewModel != null) {
                    viewModelRcaLayoutIsVisible = viewModel.rcaLayoutIsVisible;
                }
                updateRegistration(34, (Observable) viewModelRcaLayoutIsVisible);
                if (viewModelRcaLayoutIsVisible != null) {
                    viewModelRcaLayoutIsVisibleGet = viewModelRcaLayoutIsVisible.get();
                }
                if ((120259084288L & dirtyFlags) != 0) {
                    if (viewModelRcaLayoutIsVisibleGet) {
                        dirtyFlags_1 |= 1024;
                    } else {
                        dirtyFlags_1 |= 512;
                    }
                }
            }
        }
        if ((120261181440L & dirtyFlags) != 0) {
            if (viewModelBluetoothLayoutIsVisibleGet) {
                viewModelBluetoothLayoutIsVisibleBooleanTrueViewModelRcaLayoutIsVisible = true;
            } else {
                viewModelBluetoothLayoutIsVisibleBooleanTrueViewModelRcaLayoutIsVisible = viewModelRcaLayoutIsVisibleGet;
            }
            if ((120261181440L & dirtyFlags) != 0) {
                if (viewModelBluetoothLayoutIsVisibleBooleanTrueViewModelRcaLayoutIsVisible) {
                    dirtyFlags_1 |= PlaybackStateCompat.ACTION_PREPARE;
                } else {
                    dirtyFlags_1 |= PlaybackStateCompat.ACTION_PLAY_FROM_URI;
                }
            }
            viewModelBluetoothLayoutIsVisibleBooleanTrueViewModelRcaLayoutIsVisibleViewINVISIBLEViewVISIBLE = viewModelBluetoothLayoutIsVisibleBooleanTrueViewModelRcaLayoutIsVisible ? 4 : 0;
        }
        if ((2305843009213693952L & dirtyFlags) != 0) {
            if (viewModel != null) {
                viewModelIsPlayButtonVisible = viewModel.isPlayButtonVisible;
            }
            updateRegistration(17, (Observable) viewModelIsPlayButtonVisible);
            if (viewModelIsPlayButtonVisible != null) {
                viewModelIsPlayButtonVisibleGet = viewModelIsPlayButtonVisible.get();
            }
            if ((103079346176L & dirtyFlags) != 0) {
                if (viewModelIsPlayButtonVisibleGet) {
                    dirtyFlags |= 17592186044416L;
                } else {
                    dirtyFlags |= 8796093022208L;
                }
            }
        }
        if ((549755813888L & dirtyFlags) != 0) {
            if (viewModelIsPauseButtonVisibleGet) {
                viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisible = true;
            } else {
                viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisible = viewModelIsPlayButtonVisibleGet;
            }
            if ((549755813888L & dirtyFlags) != 0) {
                if (viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisible) {
                    dirtyFlags |= 274877906944L;
                } else {
                    dirtyFlags |= 137438953472L;
                }
            }
        }
        if ((137438953472L & dirtyFlags) != 0) {
            if (viewModel != null) {
                viewModelIsStopButtonVisible = viewModel.isStopButtonVisible;
            }
            updateRegistration(5, (Observable) viewModelIsStopButtonVisible);
            if (viewModelIsStopButtonVisible != null) {
                viewModelIsStopButtonVisibleGet = viewModelIsStopButtonVisible.get();
            }
            if ((103079215136L & dirtyFlags) != 0) {
                if (viewModelIsStopButtonVisibleGet) {
                    dirtyFlags_1 |= 256;
                } else {
                    dirtyFlags_1 |= 128;
                }
            }
        }
        if ((549755813888L & dirtyFlags) != 0) {
            if (viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisible) {
                viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisible = true;
            } else {
                viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisible = viewModelIsStopButtonVisibleGet;
            }
            if ((549755813888L & dirtyFlags) != 0) {
                if (viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisible) {
                    long dirtyFlags_12 = dirtyFlags_1 | 17179869184L;
                } else {
                    long dirtyFlags_13 = dirtyFlags_1 | 8589934592L;
                }
            }
            viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisibleViewVISIBLEViewINVISIBLE = viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisible ? 0 : 4;
        }
        if ((104153092128L & dirtyFlags) != 0) {
            if (viewModelIsBufferingGet) {
                viewModelIsBufferingViewINVISIBLEViewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisibleViewVISIBLEViewINVISIBLE = 4;
            } else {
                viewModelIsBufferingViewINVISIBLEViewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisibleViewVISIBLEViewINVISIBLE = viewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisibleViewVISIBLEViewINVISIBLE;
            }
        }
        if ((103079217152L & dirtyFlags) != 0) {
            ImageViewBindingAdapter.setImageDrawable(this.artworkImageView, viewModelArtworkGet);
        }
        if ((120261181440L & dirtyFlags) != 0) {
            this.artworkImageView.setVisibility(viewModelBluetoothLayoutIsVisibleBooleanTrueViewModelRcaLayoutIsVisibleViewINVISIBLEViewVISIBLE);
        }
        if ((103079215108L & dirtyFlags) != 0) {
            this.auxinLayout.setVisibility(viewModelAuxLayoutIsVisibleViewVISIBLEViewGONE);
            this.mboundView9.setVisibility(viewModelAuxLayoutIsVisibleViewGONEViewVISIBLE);
        }
        if ((103081312256L & dirtyFlags) != 0) {
            this.bluetoothLayout.setVisibility(viewModelBluetoothLayoutIsVisibleViewVISIBLEViewGONE);
        }
        if ((103079216128L & dirtyFlags) != 0) {
            ImageViewBindingAdapter.setImageDrawable(this.blurredBackground, viewModelBlurredBackgroundGet);
        }
        if ((103079215104L & dirtyFlags) != 0) {
            this.buttonAddAsPreset.setOnClickListener(onClickListenerImpl62);
            this.buttonBrowseStations.setOnClickListener(onClickListenerImpl82);
            this.buttonNext.setOnClickListener(onClickListenerImpl9);
            this.buttonPrev.setOnClickListener(onClickListenerImpl22);
            this.spotifyLogo.setOnClickListener(onClickListenerImpl42);
            this.toggleRepeat.setOnClickListener(onClickListenerImpl12);
            this.toggleShuffle.setOnClickListener(onClickListenerImpl72);
        }
        if ((103146323968L & dirtyFlags) != 0) {
            this.buttonAddAsPreset.setVisibility(viewModelAddAsPresetIsVisibleViewVISIBLEViewGONE);
        }
        if ((103079477248L & dirtyFlags) != 0) {
            this.buttonBrowseStations.setVisibility(viewModelBrowseStationsIsVisibleViewVISIBLEViewGONE);
        }
        if ((103079280640L & dirtyFlags) != 0) {
            this.buttonNext.setVisibility(viewModelIsNextButtonVisibleViewVISIBLEViewGONE);
        }
        if ((103079215168L & dirtyFlags) != 0) {
            this.buttonPrev.setVisibility(viewModelIsPrevButtonVisibleViewVISIBLEViewGONE);
        }
        if ((103079215105L & dirtyFlags) != 0) {
            ImageViewBindingAdapter.setImageDrawable(this.imageSource, viewModelSourceImageGet);
        }
        if ((103079215120L & dirtyFlags) != 0) {
            this.imageSource.setVisibility(viewModelSourceIsSelectedViewVISIBLEViewGONE);
        }
        if ((103079739392L & dirtyFlags) != 0) {
            if (getBuildSdkInt() >= 11) {
                this.mboundView19.setAlpha(viewModelIsPlayPauseStopButtonEnabledFloat10fFloat03f);
                this.pauseButton.setAlpha(viewModelIsPlayPauseStopButtonEnabledFloat10fFloat03f);
                this.playButton.setAlpha(viewModelIsPlayPauseStopButtonEnabledFloat10fFloat03f);
                this.stopButton.setAlpha(viewModelIsPlayPauseStopButtonEnabledFloat10fFloat03f);
            }
            this.pauseButton.setEnabled(viewModelIsPlayPauseStopButtonEnabledGet);
            ViewBindingAdapter.setOnClick(this.pauseButton, onClickListenerImpl52, viewModelIsPlayPauseStopButtonEnabledGet);
            this.playButton.setEnabled(viewModelIsPlayPauseStopButtonEnabledGet);
            ViewBindingAdapter.setOnClick(this.playButton, onClickListenerImpl32, viewModelIsPlayPauseStopButtonEnabledGet);
            this.stopButton.setEnabled(viewModelIsPlayPauseStopButtonEnabledGet);
            ViewBindingAdapter.setOnClick(this.stopButton, onClickListenerImpl52, viewModelIsPlayPauseStopButtonEnabledGet);
        }
        if ((104152956928L & dirtyFlags) != 0) {
            this.mboundView19.setVisibility(viewModelIsBufferingViewVISIBLEViewGONE);
        }
        if ((104153092128L & dirtyFlags) != 0) {
            this.mboundView20.setVisibility(viewModelIsBufferingViewINVISIBLEViewModelIsPauseButtonVisibleBooleanTrueViewModelIsPlayButtonVisibleBooleanTrueViewModelIsStopButtonVisibleViewVISIBLEViewINVISIBLE);
        }
        if ((103087603712L & dirtyFlags) != 0) {
            this.mboundView26.setVisibility(viewModelButtonsAreVisibleViewVISIBLEViewGONE);
        }
        if ((107374182400L & dirtyFlags) != 0) {
            this.mboundView29.setVisibility(viewModelIsInMultiModeViewVISIBLEViewGONE);
            this.titleTextView.setVisibility(viewModelIsInMultiModeViewGONEViewVISIBLE);
        }
        if ((103079215616L & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.mboundView5, viewModelCastingAppNameGet);
        }
        if ((103080263680L & dirtyFlags) != 0) {
            this.mboundView5.setVisibility(viewModelCastingAppNameIsVisibleViewVISIBLEViewGONE);
        }
        if ((103616086016L & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.multiOrSpeakerName, viewModelSecondLineGet);
        }
        if ((103079223296L & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.nowPlayingContent, viewModelFirstLineGet);
        }
        if ((103079219200L & dirtyFlags) != 0) {
            this.pauseButton.setVisibility(viewModelIsPauseButtonVisibleViewVISIBLEViewGONE);
        }
        if ((103079346176L & dirtyFlags) != 0) {
            this.playButton.setVisibility(viewModelIsPlayButtonVisibleViewVISIBLEViewGONE);
        }
        if ((111669149696L & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.preset, viewModelPresetNumberGet);
        }
        if ((103079215232L & dirtyFlags) != 0) {
            this.preset.setVisibility(viewModelPresetIsSelectedViewVISIBLEViewGONE);
        }
        if ((103213432832L & dirtyFlags) != 0) {
            this.progressBarPlayPosition.setProgress(viewModelElapsedTimeGet);
            SeekBarBindingAdapter.setProgress(this.seekBarPlayPosition, viewModelElapsedTimeGet);
        }
        if ((103079247872L & dirtyFlags) != 0) {
            this.progressBarPlayPosition.setVisibility(viewModelIsProgressBarVisibleViewVISIBLEViewGONE);
        }
        if ((120259084288L & dirtyFlags) != 0) {
            this.rcaLayout.setVisibility(viewModelRcaLayoutIsVisibleViewVISIBLEViewGONE);
        }
        if ((103347650560L & dirtyFlags) != 0) {
            this.seekBarPlayPosition.setVisibility(viewModelIsSeekBarBarVisibleViewVISIBLEViewGONE);
        }
        if ((103095992320L & dirtyFlags) != 0) {
            this.spotifyLogo.setVisibility(viewModelIsSmallSpotifyLogoVisibleViewVISIBLEViewGONE);
        }
        if ((103079215136L & dirtyFlags) != 0) {
            this.stopButton.setVisibility(viewModelIsStopButtonVisibleViewVISIBLEViewGONE);
        }
        if ((103079215360L & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.textTrackDuration, viewModelFriendlyDurationGet);
        }
        if ((105226698752L & dirtyFlags) != 0) {
            this.textTrackDuration.setVisibility(viewModelIsElapsedTimeVisibleViewVISIBLEViewGONE);
            this.textTrackElapsed.setVisibility(viewModelIsElapsedTimeVisibleViewVISIBLEViewGONE);
        }
        if ((103112769536L & dirtyFlags) != 0) {
            TextViewBindingAdapter.setText(this.textTrackElapsed, viewModelFriendlyElapsedTimeGet);
        }
        if ((103083409408L & dirtyFlags) != 0) {
            CompoundButtonBindingAdapter.setChecked(this.toggleRepeat, viewModelIsRepeatCheckedGet);
        }
        if ((103079215106L & dirtyFlags) != 0) {
            this.toggleRepeat.setVisibility(viewModelIsRepeatVisibleViewVISIBLEViewGONE);
        }
        if ((103079215112L & dirtyFlags) != 0) {
            CompoundButtonBindingAdapter.setChecked(this.toggleShuffle, viewModelIsShuffleCheckedGet);
        }
        if ((103079231488L & dirtyFlags) != 0) {
            this.toggleShuffle.setVisibility(viewModelIsShuffleVisibleViewVISIBLEViewGONE);
        }
    }

    public static class OnClickListenerImpl implements View.OnClickListener {
        private NowPlayingViewModel value;

        public OnClickListenerImpl setValue(NowPlayingViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onNextClicked(arg0);
        }
    }

    public static class OnClickListenerImpl1 implements View.OnClickListener {
        private NowPlayingViewModel value;

        public OnClickListenerImpl1 setValue(NowPlayingViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onRepeatClicked(arg0);
        }
    }

    public static class OnClickListenerImpl2 implements View.OnClickListener {
        private NowPlayingViewModel value;

        public OnClickListenerImpl2 setValue(NowPlayingViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onPreviousClicked(arg0);
        }
    }

    public static class OnClickListenerImpl3 implements View.OnClickListener {
        private NowPlayingViewModel value;

        public OnClickListenerImpl3 setValue(NowPlayingViewModel value2) {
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

    public static class OnClickListenerImpl4 implements View.OnClickListener {
        private NowPlayingViewModel value;

        public OnClickListenerImpl4 setValue(NowPlayingViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onSpotifyLogoClicked(arg0);
        }
    }

    public static class OnClickListenerImpl5 implements View.OnClickListener {
        private NowPlayingViewModel value;

        public OnClickListenerImpl5 setValue(NowPlayingViewModel value2) {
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

    public static class OnClickListenerImpl6 implements View.OnClickListener {
        private NowPlayingViewModel value;

        public OnClickListenerImpl6 setValue(NowPlayingViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onAddAsPresetClicked(arg0);
        }
    }

    public static class OnClickListenerImpl7 implements View.OnClickListener {
        private NowPlayingViewModel value;

        public OnClickListenerImpl7 setValue(NowPlayingViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onShuffleClicked(arg0);
        }
    }

    public static class OnClickListenerImpl8 implements View.OnClickListener {
        private NowPlayingViewModel value;

        public OnClickListenerImpl8 setValue(NowPlayingViewModel value2) {
            this.value = value2;
            if (value2 == null) {
                return null;
            }
            return this;
        }

        public void onClick(View arg0) {
            this.value.onBrowseStationsClicked(arg0);
        }
    }

    @NonNull
    public static FragmentNowPlayingBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot) {
        return inflate(inflater, root, attachToRoot, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentNowPlayingBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup root, boolean attachToRoot, @Nullable DataBindingComponent bindingComponent) {
        return (FragmentNowPlayingBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_now_playing, root, attachToRoot, bindingComponent);
    }

    @NonNull
    public static FragmentNowPlayingBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentNowPlayingBinding inflate(@NonNull LayoutInflater inflater, @Nullable DataBindingComponent bindingComponent) {
        return bind(inflater.inflate(R.layout.fragment_now_playing, (ViewGroup) null, false), bindingComponent);
    }

    @NonNull
    public static FragmentNowPlayingBinding bind(@NonNull View view) {
        return bind(view, DataBindingUtil.getDefaultComponent());
    }

    @NonNull
    public static FragmentNowPlayingBinding bind(@NonNull View view, @Nullable DataBindingComponent bindingComponent) {
        if ("layout/fragment_now_playing_0".equals(view.getTag())) {
            return new FragmentNowPlayingBinding(bindingComponent, view);
        }
        throw new RuntimeException("view tag isn't correct on view:" + view.getTag());
    }
}
