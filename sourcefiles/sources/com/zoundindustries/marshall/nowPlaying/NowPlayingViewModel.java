package com.zoundindustries.marshall.nowPlaying;

import android.app.Activity;
import android.databinding.Observable;
import android.databinding.ObservableBoolean;
import android.databinding.ObservableField;
import android.databinding.ObservableInt;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.connection.ConnectionManager;
import com.apps_lib.multiroom.nowPlaying.AlbumCoverDownloader;
import com.apps_lib.multiroom.nowPlaying.IAlbumCoverListener;
import com.apps_lib.multiroom.nowPlaying.NowPlayingManager;
import com.apps_lib.multiroom.util.BlurBuilder;
import com.apps_lib.multiroom.util.DisposableTimerTask;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomGroupState;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.components.common.ExternalAppsOpener;
import com.frontier_silicon.components.common.GuiUtils;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.browse_ir.BrowseIRActivity;
import com.zoundindustries.marshall.databinding.FragmentNowPlayingBinding;
import com.zoundindustries.marshall.presets.replacePresets.ReplacePresetsActivity;
import java.util.Timer;

public class NowPlayingViewModel extends NowPlayingFooterViewModel implements IAlbumCoverListener {
    private static final long PROGRESS_UPDATE_TIME_MS = 1000;
    public ObservableBoolean addAsPresetIsVisible = new ObservableBoolean(false);
    public ObservableField<Drawable> artwork = new ObservableField<>();
    public ObservableBoolean auxLayoutIsVisible = new ObservableBoolean(false);
    public ObservableBoolean bluetoothLayoutIsVisible = new ObservableBoolean(false);
    public ObservableField<Drawable> blurredBackground = new ObservableField<>();
    public ObservableBoolean browseStationsIsVisible = new ObservableBoolean(false);
    public ObservableBoolean buttonsAreVisible = new ObservableBoolean(true);
    public ObservableField<String> castingAppName = new ObservableField<>();
    public ObservableBoolean castingAppNameIsVisible = new ObservableBoolean(false);
    public ObservableInt elapsedTime = new ObservableInt();
    public ObservableField<String> friendlyDuration = new ObservableField<>();
    public ObservableField<String> friendlyElapsedTime = new ObservableField<>();
    public ObservableBoolean isElapsedTimeVisible = new ObservableBoolean(false);
    public ObservableBoolean isInMultiMode = new ObservableBoolean(false);
    public ObservableBoolean isNextButtonVisible = new ObservableBoolean(false);
    public ObservableBoolean isPlayPauseStopButtonEnabled = new ObservableBoolean(true);
    public ObservableBoolean isPrevButtonVisible = new ObservableBoolean(false);
    public ObservableBoolean isProgressBarVisible = new ObservableBoolean(false);
    public ObservableBoolean isRepeatChecked = new ObservableBoolean(false);
    public ObservableBoolean isRepeatVisible = new ObservableBoolean(false);
    public ObservableBoolean isSeekBarBarVisible = new ObservableBoolean(false);
    public ObservableBoolean isShuffleChecked = new ObservableBoolean(false);
    public ObservableBoolean isShuffleVisible = new ObservableBoolean(false);
    private FragmentNowPlayingBinding mBinding;
    /* access modifiers changed from: private */
    public Handler mImageDownloaderTask = null;
    /* access modifiers changed from: private */
    public volatile boolean mIsUpdatable = true;
    private volatile boolean mIsUpdatedByUser = false;
    /* access modifiers changed from: private */
    public boolean mNextPreviousButtonClicked = false;
    private BitmapDrawable mNoArtworkDrawable;
    private Observable.OnPropertyChangedCallback mNowPlayingPropertyChangedCallback;
    private Timer mProgressTimer;
    private ProgressTimerTask mProgressTimerTask;
    public ObservableBoolean rcaLayoutIsVisible = new ObservableBoolean(false);

    public void init(Activity activity, Radio radio, FragmentNowPlayingBinding binding) {
        super.init(radio, activity);
        this.mBinding = binding;
        Bitmap bitmapNoArtwork = BitmapFactory.decodeResource(activity.getResources(), R.drawable.artwork_placeholder_black_empty);
        this.mNoArtworkDrawable = new BitmapDrawable(activity.getResources(), bitmapNoArtwork);
        NodeSysCapsValidModes.Mode currentMode = NowPlayingManager.getInstance().getNowPlayingDataModel().currentMode.get();
        if (currentMode == NodeSysCapsValidModes.Mode.IR || currentMode == NodeSysCapsValidModes.Mode.Spotify) {
            Bitmap theAlbumCover = NowPlayingManager.getInstance().getNowPlayingDataModel().getAlbumCover();
            if (theAlbumCover != null) {
                setArtworkBitmap(theAlbumCover);
            } else {
                setArtworkBitmap(bitmapNoArtwork);
            }
        } else if (currentMode == NodeSysCapsValidModes.Mode.Standby || currentMode == NodeSysCapsValidModes.Mode.Audsync || currentMode == NodeSysCapsValidModes.Mode.None || currentMode == NodeSysCapsValidModes.Mode.UnknownMode) {
            setArtworkBitmap(bitmapNoArtwork);
        }
        this.isInMultiMode.set(ConnectionManager.getInstance().isInMultiMode());
    }

    private void setArtworkBitmap(Bitmap bitmap) {
        Bitmap blurredBitmap = BlurBuilder.getInstance().blurImage(0.2f, bitmap, 15);
        if (blurredBitmap == null) {
            blurredBitmap = bitmap;
        }
        this.artwork.set(new BitmapDrawable(this.mActivity.getResources(), bitmap));
        this.blurredBackground.set(new BitmapDrawable(this.mActivity.getResources(), blurredBitmap));
    }

    public void hideLayoutButtonsIfNeeded() {
        this.buttonsAreVisible.set(false);
    }

    /* access modifiers changed from: protected */
    public void addListeners() {
        super.addListeners();
        this.mNowPlayingPropertyChangedCallback = new Observable.OnPropertyChangedCallback() {
            public void onPropertyChanged(Observable observable, int i) {
                if (!NowPlayingViewModel.this.mIsUpdatable) {
                    return;
                }
                if (observable == NowPlayingViewModel.this.mNowPlayingDataModel.playInfoText) {
                    NowPlayingViewModel.this.updateProgressTimer();
                } else if (observable == NowPlayingViewModel.this.mNowPlayingDataModel.album) {
                    NowPlayingViewModel.this.updateProgressTimer();
                    NowPlayingViewModel.this.updateAlbumCover();
                } else if (observable == NowPlayingViewModel.this.mNowPlayingDataModel.artist) {
                    NowPlayingViewModel.this.updateProgressTimer();
                } else if (observable == NowPlayingViewModel.this.mNowPlayingDataModel.duration) {
                    NowPlayingViewModel.this.updateDuration();
                } else if (observable == NowPlayingViewModel.this.mNowPlayingDataModel.playPosition) {
                    NowPlayingViewModel.this.updateElapsedTime();
                } else if (observable == NowPlayingViewModel.this.mNowPlayingDataModel.isRepeat) {
                    NowPlayingViewModel.this.updateRepeatButton();
                } else if (observable == NowPlayingViewModel.this.mNowPlayingDataModel.isShuffle) {
                    NowPlayingViewModel.this.updateShuffleButton();
                } else if (observable == NowPlayingViewModel.this.mNowPlayingDataModel.playCaps) {
                    NowPlayingViewModel.this.updatePreviousButton();
                    NowPlayingViewModel.this.updateNextButton();
                    NowPlayingViewModel.this.updateSeekBarVisibility();
                    NowPlayingViewModel.this.updateProgressBarVisibility();
                    NowPlayingViewModel.this.updateAlbumCover();
                } else if (observable == NowPlayingViewModel.this.mNowPlayingDataModel.spotifyPlaylistName) {
                    NowPlayingViewModel.this.updateAlbumCover();
                } else if (observable == NowPlayingViewModel.this.mNowPlayingDataModel.currentMode) {
                    NowPlayingViewModel.this.fadeOutControlsIfCasting();
                } else if (observable == NowPlayingViewModel.this.mNowPlayingDataModel.playInfoName) {
                    NowPlayingViewModel.this.updateAlbumCover();
                } else if (observable == NowPlayingViewModel.this.mNowPlayingDataModel.multiState) {
                    NowPlayingViewModel.this.updateSpeakerName(NowPlayingViewModel.this.mNowPlayingDataModel.multiState.get());
                }
            }
        };
        this.mNowPlayingDataModel.playInfoText.addOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingDataModel.album.addOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingDataModel.artist.addOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingDataModel.playStatus.addOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingDataModel.duration.addOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingDataModel.isRepeat.addOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingDataModel.isShuffle.addOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingDataModel.playCaps.addOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingDataModel.playPosition.addOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingDataModel.spotifyPlaylistName.addOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingDataModel.currentMode.addOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingDataModel.multiState.addOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
    }

    /* access modifiers changed from: private */
    public void fadeOutControlsIfCasting() {
        boolean isCasting;
        boolean z = true;
        if (this.mNowPlayingDataModel.currentMode.get() == NodeSysCapsValidModes.Mode.Cast) {
            isCasting = true;
        } else {
            isCasting = false;
        }
        ObservableBoolean observableBoolean = this.isPlayPauseStopButtonEnabled;
        if (isCasting) {
            z = false;
        }
        observableBoolean.set(z);
        if (!isCasting) {
            updateShuffleButton();
            updateRepeatButton();
            return;
        }
        this.isShuffleVisible.set(false);
        this.isRepeatVisible.set(false);
    }

    /* access modifiers changed from: private */
    public void updateSpeakerName(BaseMultiroomGroupState.Ord multiState) {
        if (multiState == BaseMultiroomGroupState.Ord.NO_GROUP) {
            this.isInMultiMode.set(false);
        } else {
            this.isInMultiMode.set(true);
        }
    }

    /* access modifiers changed from: package-private */
    public void updateSeekBarPositionForSpotify() {
        if (NowPlayingManager.getInstance().getNowPlayingDataModel().currentMode.get() == NodeSysCapsValidModes.Mode.Spotify) {
            NowPlayingManager.getInstance().updatePlayPositionAsync();
        }
    }

    /* access modifiers changed from: private */
    public void updateElapsedTime() {
        if (this.mIsUpdatable) {
            long elapsedTimeValue = this.mNowPlayingDataModel.playPosition.get();
            this.friendlyElapsedTime.set(GuiUtils.getMilisecAsTimeString(elapsedTimeValue));
            updateProgressBar(elapsedTimeValue);
            updateProgressBarVisibility();
        }
    }

    private void updateProgressBar(long elapsedTimeValue) {
        if (!this.mIsUpdatedByUser && this.mIsUpdatable) {
            this.elapsedTime.set(getProgressPercent(elapsedTimeValue, this.mNowPlayingDataModel.duration.get()));
        }
    }

    private int getProgressPercent(long position, long duration) {
        float posNorm = 0.0f;
        if (duration > 0) {
            posNorm = ((float) position) / ((float) duration);
        }
        return (int) (100.0f * posNorm);
    }

    /* access modifiers changed from: private */
    public void updateDuration() {
        long durationValue = this.mNowPlayingDataModel.duration.get();
        this.friendlyDuration.set(GuiUtils.getMilisecAsTimeString(durationValue));
        this.isElapsedTimeVisible.set(durationValue > 0);
    }

    /* access modifiers changed from: protected */
    public void updateAllObservables() {
        if (this.mIsUpdatable) {
            super.updateAllObservables();
            updateDuration();
            updateElapsedTime();
            updateAlbumCover();
            updateRepeatButton();
            updateShuffleButton();
            updatePreviousButton();
            updateNextButton();
            updateSeekBarVisibility();
            updateProgressBarVisibility();
            updateSeekBarPositionForSpotify();
            updateAddAsPresetIsVisible();
            fadeOutControlsIfCasting();
        }
    }

    /* access modifiers changed from: package-private */
    public void setIsUpdatedByUser(boolean isUpdatedByUser) {
        this.mIsUpdatedByUser = isUpdatedByUser;
    }

    /* access modifiers changed from: private */
    public void updateSeekBarVisibility() {
        this.isSeekBarBarVisible.set(this.mNowPlayingDataModel.isSeekBarAvailable() && this.isElapsedTimeVisible.get());
    }

    /* access modifiers changed from: private */
    public void updateProgressBarVisibility() {
        this.isProgressBarVisible.set(!this.mNowPlayingDataModel.isSeekBarAvailable() && this.isElapsedTimeVisible.get());
    }

    /* access modifiers changed from: private */
    public void updateNextButton() {
        this.isNextButtonVisible.set(this.mNowPlayingDataModel.isNextButtonAvailable());
    }

    /* access modifiers changed from: private */
    public void updatePreviousButton() {
        this.isPrevButtonVisible.set(this.mNowPlayingDataModel.isPrevButtonAvailable());
    }

    /* access modifiers changed from: private */
    public void updateRepeatButton() {
        this.isRepeatVisible.set(this.mNowPlayingDataModel.isRepeatAvailable());
        this.isRepeatChecked.set(this.mNowPlayingDataModel.isRepeat.get());
    }

    /* access modifiers changed from: private */
    public void updateShuffleButton() {
        this.isShuffleVisible.set(this.mNowPlayingDataModel.isShuffleAvailable());
        this.isShuffleChecked.set(this.mNowPlayingDataModel.isShuffle.get());
    }

    /* access modifiers changed from: protected */
    public void updateSelectedSource() {
        if (this.mIsUpdatable) {
            super.updateSelectedSource();
            updateLayoutVisibility();
            updateBrowseStationsVisibility();
            updateAddAsPresetIsVisible();
            updateCastingAppName();
        }
    }

    private void updateCastingAppName() {
        if (this.mIsUpdatable) {
            NodeSysCapsValidModes.Mode mode = this.mNowPlayingDataModel.currentMode.get();
            if (mode == null || mode == NodeSysCapsValidModes.Mode.Cast || mode == NodeSysCapsValidModes.Mode.UnknownMode) {
                this.castingAppName.set(this.mNowPlayingDataModel.castingApp.get());
                this.castingAppNameIsVisible.set(true);
                this.isSmallSpotifyLogoVisible.set(false);
            } else if (mode == NodeSysCapsValidModes.Mode.Spotify) {
                this.isSmallSpotifyLogoVisible.set(true);
                this.castingAppName.set(null);
                this.castingAppNameIsVisible.set(false);
            } else {
                this.castingAppName.set(getModeForUEApp(mode));
                this.castingAppNameIsVisible.set(true);
                this.isSmallSpotifyLogoVisible.set(false);
            }
        }
    }

    private String getModeForUEApp(NodeSysCapsValidModes.Mode mode) {
        switch (mode) {
            case AuxIn:
                return this.mActivity.getString(R.string.f4carouselaux_caps);
            case IR:
                return this.mActivity.getString(R.string.update_fragment2_internet_radio);
            default:
                return mode.toString();
        }
    }

    private void updateAddAsPresetIsVisible() {
        if (this.mIsUpdatable) {
            this.addAsPresetIsVisible.set((this.mNowPlayingDataModel.isInternetRadioMode() || this.mNowPlayingDataModel.isSpotifyMode()) && ((this.firstLine.get() != null && ((String) this.firstLine.get()).length() > 0) || (this.secondLine.get() != null && ((String) this.secondLine.get()).length() > 0)));
        }
    }

    private void updateBrowseStationsVisibility() {
        if (this.mIsUpdatable) {
            this.browseStationsIsVisible.set(this.mNowPlayingDataModel.isInternetRadioMode());
        }
    }

    private void updateLayoutVisibility() {
        if (this.mIsUpdatable) {
            this.auxLayoutIsVisible.set(this.mNowPlayingDataModel.isAuxInMode());
            this.rcaLayoutIsVisible.set(this.mNowPlayingDataModel.isRCAMode());
            this.bluetoothLayoutIsVisible.set(this.mNowPlayingDataModel.isBluetoothMode());
        }
    }

    /* access modifiers changed from: private */
    public void updateAlbumCover() {
        if (this.mIsUpdatable && this.mImageDownloaderTask == null) {
            this.mImageDownloaderTask = new Handler(Looper.getMainLooper());
            this.mImageDownloaderTask.postDelayed(new Runnable() {
                public void run() {
                    Radio radio = NetRemoteManager.getInstance().getCurrentRadio();
                    if (!NowPlayingViewModel.this.canGetAlbumCover() || radio == null) {
                        NowPlayingViewModel.this.onAlbumCoverUpdate((Bitmap) null);
                    } else {
                        new AlbumCoverDownloader().getAlbumArtwork(radio, NowPlayingViewModel.this, NowPlayingViewModel.this.mActivity.getApplicationContext());
                    }
                    Handler unused = NowPlayingViewModel.this.mImageDownloaderTask = null;
                }
            }, 100);
        }
    }

    /* access modifiers changed from: private */
    public boolean canGetAlbumCover() {
        boolean result;
        boolean z = false;
        if (this.mNowPlayingDataModel == null) {
            return false;
        }
        if (this.mNowPlayingDataModel.isError() || this.mNowPlayingDataModel.currentMode.get() == NodeSysCapsValidModes.Mode.AuxIn || this.mNowPlayingDataModel.currentMode.get() == NodeSysCapsValidModes.Mode.RCA) {
            result = false;
        } else {
            result = true;
        }
        if (this.mNowPlayingDataModel.isPlaying() || this.mNowPlayingDataModel.isPaused() || this.mNowPlayingDataModel.isBuffering() || this.mNowPlayingDataModel.isStopped()) {
            z = true;
        }
        return result & z;
    }

    public void onAlbumCoverUpdate(Bitmap albumCover) {
        NodeSysCapsValidModes.Mode currentMode;
        if (this.mActivity != null && this.mIsUpdatable && (currentMode = NowPlayingManager.getInstance().getNowPlayingDataModel().currentMode.get()) != NodeSysCapsValidModes.Mode.RCA && currentMode != NodeSysCapsValidModes.Mode.AuxIn && currentMode != NodeSysCapsValidModes.Mode.Bluetooth) {
            BitmapDrawable drawable = (BitmapDrawable) this.artwork.get();
            Bitmap previousBitmap = drawable != null ? drawable.getBitmap() : null;
            if (albumCover == null && previousBitmap != null) {
                return;
            }
            if (albumCover == null) {
                if (drawable != this.mNoArtworkDrawable) {
                    setImageAnimatedOnMainThread(this.mBinding.artworkImageView, this.artwork, this.mNoArtworkDrawable);
                    setBackgroundBlurredArtwork(this.mNoArtworkDrawable.getBitmap());
                    FsLogger.log("setting empty artwork", LogLevel.Error);
                    return;
                }
                FsLogger.log("empty artwork already set", LogLevel.Error);
            } else if (previousBitmap != albumCover) {
                setImageAnimatedOnMainThread(this.mBinding.artworkImageView, this.artwork, new BitmapDrawable(this.mActivity.getResources(), albumCover));
                setBackgroundBlurredArtwork(albumCover);
                FsLogger.log("setting new artwork", LogLevel.Error);
            }
        }
    }

    private void setBackgroundBlurredArtwork(Bitmap albumCover) {
        if (albumCover != null) {
            Bitmap blurAlbumArt = BlurBuilder.getInstance().blurImage(0.2f, albumCover, 15);
            if (blurAlbumArt == null || this.mActivity == null) {
                setImageAnimatedOnMainThread(this.mBinding.blurredBackground, this.blurredBackground, (BitmapDrawable) null);
            } else {
                setImageAnimatedOnMainThread(this.mBinding.blurredBackground, this.blurredBackground, new BitmapDrawable(this.mActivity.getResources(), blurAlbumArt));
            }
        } else {
            setImageAnimatedOnMainThread(this.mBinding.blurredBackground, this.blurredBackground, (BitmapDrawable) null);
        }
    }

    private void setImageAnimatedOnMainThread(final ImageView imageView, final ObservableField<Drawable> imageField, final BitmapDrawable newBitmapDrawable) {
        this.mActivity.runOnUiThread(new Runnable() {
            public void run() {
                NowPlayingViewModel.this.setImageAnimated(imageView, imageField, newBitmapDrawable);
            }
        });
    }

    /* access modifiers changed from: private */
    public void setImageAnimated(ImageView imageView, ObservableField<Drawable> imageField, BitmapDrawable newBitmapDrawable) {
        Bitmap oldBitmap;
        if (newBitmapDrawable != null) {
            BitmapDrawable oldBitmapDrawable = (BitmapDrawable) imageField.get();
            if (oldBitmapDrawable == null || (oldBitmap = oldBitmapDrawable.getBitmap()) == null || !oldBitmap.sameAs(newBitmapDrawable.getBitmap())) {
                Animation anim_out = AnimationUtils.loadAnimation(this.mActivity, 17432577);
                anim_out.setAnimationListener(new NowPlayingViewModel$$Lambda$0(imageField, newBitmapDrawable, imageView, AnimationUtils.loadAnimation(this.mActivity, 17432576)));
                imageView.startAnimation(anim_out);
            }
        }
    }

    static final /* synthetic */ void lambda$setImageAnimated$0$NowPlayingViewModel(ObservableField imageField, BitmapDrawable newBitmapDrawable, ImageView imageView, Animation anim_in, Animation animation) {
        imageField.set(newBitmapDrawable);
        imageView.startAnimation(anim_in);
    }

    /* access modifiers changed from: package-private */
    public void updateProgressTimer() {
        if (!this.mActivityIsPaused) {
            if (isProgressTimerVisible()) {
                startProgressTimer();
            } else {
                stopProgressTimer();
            }
        }
    }

    private synchronized void startProgressTimer() {
        if (this.mProgressTimer == null) {
            stopProgressTimer();
            this.mProgressTimer = new Timer();
            this.mProgressTimerTask = new ProgressTimerTask();
            this.mProgressTimer.schedule(this.mProgressTimerTask, PROGRESS_UPDATE_TIME_MS, PROGRESS_UPDATE_TIME_MS);
        }
    }

    /* access modifiers changed from: package-private */
    public void stopProgressTimer() {
        if (this.mProgressTimer != null) {
            this.mProgressTimer.cancel();
            this.mProgressTimer.purge();
            this.mProgressTimer = null;
        }
        if (this.mProgressTimerTask != null) {
            this.mProgressTimerTask.cancel();
            this.mProgressTimerTask.dispose();
            this.mProgressTimerTask = null;
        }
    }

    /* access modifiers changed from: package-private */
    public void seekPlaybackToPos(int progress) {
        if (this.mIsUpdatable) {
            stopProgressTimer();
            long seekPos = getPositionMilisec(progress, this.mNowPlayingDataModel.duration.get());
            NowPlayingManager.getInstance().seek(seekPos);
            this.mNowPlayingDataModel.playPosition.set(seekPos);
            startProgressTimer();
        }
    }

    private long getPositionMilisec(int percent, long duration) {
        return (long) ((((float) percent) * ((float) duration)) / 100.0f);
    }

    private class ProgressTimerTask extends DisposableTimerTask {
        private static final int MAX_FAKE_UPDATE = 3;
        private int mNumFakeUpdateIncrement;

        private ProgressTimerTask() {
            this.mNumFakeUpdateIncrement = 0;
        }

        public void run() {
            if (this.mIsDisposed) {
                cancel();
            } else if (NowPlayingViewModel.this.mNextPreviousButtonClicked) {
                NowPlayingViewModel.this.updatePositionFake(0);
                boolean unused = NowPlayingViewModel.this.mNextPreviousButtonClicked = false;
                NowPlayingManager.getInstance().updatePlayPositionAsync();
                this.mNumFakeUpdateIncrement = 0;
                FsLogger.log("Next or Prev button was pressed", LogLevel.Info);
            } else if (canIncrementFakePosition()) {
                showNextFakeTime();
            } else {
                showNextFakeTime();
                NowPlayingManager.getInstance().updatePlayPositionAsync();
                this.mNumFakeUpdateIncrement = 0;
                FsLogger.log("reset", LogLevel.Info);
            }
        }

        private void showNextFakeTime() {
            this.mNumFakeUpdateIncrement++;
            if (NowPlayingViewModel.this.mNowPlayingDataModel.isPlaying() && NowPlayingViewModel.this.playPositionIsSmallerThanDuration()) {
                NowPlayingViewModel.this.updatePositionFake(NowPlayingViewModel.PROGRESS_UPDATE_TIME_MS * ((long) this.mNumFakeUpdateIncrement));
            }
            boolean unused = NowPlayingViewModel.this.mNextPreviousButtonClicked = false;
        }

        private boolean canIncrementFakePosition() {
            return this.mNumFakeUpdateIncrement < 3;
        }
    }

    /* access modifiers changed from: private */
    public void updatePositionFake(long incrementMs) {
        if (this.mIsUpdatable) {
            long position = this.mNowPlayingDataModel.playPosition.get() + incrementMs;
            this.friendlyElapsedTime.set(GuiUtils.getMilisecAsTimeString(position));
            updateProgressBar(position);
            FsLogger.log(this.friendlyElapsedTime.get(), LogLevel.Error);
        }
    }

    /* access modifiers changed from: private */
    public boolean playPositionIsSmallerThanDuration() {
        return this.mNowPlayingDataModel.playPosition.get() < this.mNowPlayingDataModel.duration.get();
    }

    private boolean isProgressTimerVisible() {
        return this.isElapsedTimeVisible.get();
    }

    public void onBrowseStationsClicked(View view) {
        NavigationHelper.goToActivity(this.mActivity, BrowseIRActivity.class, NavigationHelper.AnimationType.SlideUp);
    }

    public void onAddAsPresetClicked(View view) {
        NavigationHelper.goToActivity(this.mActivity, ReplacePresetsActivity.class, NavigationHelper.AnimationType.SlideToLeft);
    }

    public void onRepeatClicked(View view) {
        NowPlayingManager.getInstance().setRepeat(!this.mNowPlayingDataModel.isRepeat.get());
    }

    public void onShuffleClicked(View view) {
        NowPlayingManager.getInstance().setShuffle(!this.mNowPlayingDataModel.isShuffle.get());
    }

    public void onPreviousClicked(View view) {
        this.mNextPreviousButtonClicked = true;
        NowPlayingManager.getInstance().previous();
    }

    public void onNextClicked(View view) {
        this.mNextPreviousButtonClicked = true;
        NowPlayingManager.getInstance().next();
    }

    public void onSpotifyLogoClicked(View view) {
        ExternalAppsOpener.openSpotify(this.mActivity);
    }

    /* access modifiers changed from: package-private */
    public void setUpdatable(boolean updatable) {
        if (this.mNowPlayingDataModel != null && this.mIsUpdatable != updatable) {
            this.mIsUpdatable = updatable;
            if (updatable) {
                updateAllObservables();
            }
        }
    }

    public void dispose() {
        this.mNowPlayingDataModel.playStatus.removeOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingDataModel.playInfoText.removeOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingDataModel.album.removeOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingDataModel.artist.removeOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingDataModel.duration.removeOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingDataModel.isRepeat.removeOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingDataModel.isShuffle.removeOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingDataModel.playCaps.removeOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingDataModel.playPosition.removeOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingDataModel.spotifyPlaylistName.removeOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingDataModel.currentMode.removeOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingDataModel.multiState.removeOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingPropertyChangedCallback = null;
        this.mBinding = null;
        stopProgressTimer();
        super.dispose();
    }
}
