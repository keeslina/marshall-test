package com.zoundindustries.marshall.source;

import android.app.Activity;
import android.content.Context;
import android.databinding.BaseObservable;
import android.databinding.Observable;
import android.databinding.ObservableBoolean;
import android.databinding.ObservableField;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.v4.app.DialogFragment;
import android.support.v4.app.FragmentActivity;
import android.support.v4.content.ContextCompat;
import android.text.TextUtils;
import android.view.View;
import android.view.animation.Animation;
import android.webkit.URLUtil;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.connection.ConnectionManager;
import com.apps_lib.multiroom.factory.ActivityFactory;
import com.apps_lib.multiroom.nowPlaying.NowPlayingDataModel;
import com.apps_lib.multiroom.nowPlaying.NowPlayingManager;
import com.apps_lib.multiroom.presets.IPresetAnimationHandler;
import com.apps_lib.multiroom.presets.PresetItemModel;
import com.apps_lib.multiroom.presets.PresetSubType;
import com.apps_lib.multiroom.presets.PresetTypeNames;
import com.apps_lib.multiroom.presets.PresetsManager;
import com.apps_lib.multiroom.presets.spotify.AuthenticationScope;
import com.apps_lib.multiroom.presets.spotify.ISpotifyRefreshAuthorizationListener;
import com.apps_lib.multiroom.presets.spotify.SpotifyAuthenticator;
import com.apps_lib.multiroom.presets.spotify.SpotifyManager;
import com.apps_lib.multiroom.source.IPresetStatus;
import com.apps_lib.multiroom.source.IRotationHandler;
import com.apps_lib.multiroom.source.SourcesManager;
import com.apps_lib.multiroom.util.ui.AnimationEndListener;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.GlideDrawable;
import com.bumptech.glide.request.animation.GlideAnimation;
import com.bumptech.glide.request.target.SimpleTarget;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavPresetUploadArtworkUrl;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavPresetUploadBlob;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavPresetUploadName;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavPresetUploadType;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavPresetUploadUpload;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayAddPresetStatus;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes;
import com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.INodeNotificationCallback;
import com.frontier_silicon.NetRemoteLib.Radio.ISetNodesCallback;
import com.frontier_silicon.NetRemoteLib.Radio.NodeResponse;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.presets.AddingPresetFailedFragment;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

public class PresetSourceViewModel extends BaseObservable implements INodeNotificationCallback {
    public ObservableField<Drawable> artwork = new ObservableField<>();
    private DialogFragment fragment;
    public ObservableBoolean isBuffering = new ObservableBoolean(false);
    public ObservableBoolean isPauseButtonVisible = new ObservableBoolean(false);
    public ObservableBoolean isPlayButtonVisible = new ObservableBoolean(false);
    public ObservableBoolean isPresetable = new ObservableBoolean(false);
    public ObservableBoolean isSpotify = new ObservableBoolean(false);
    public ObservableBoolean isStopButtonVisible = new ObservableBoolean(false);
    /* access modifiers changed from: private */
    public Activity mActivity;
    private Context mApplicationContext;
    private int mCountOfPendingAnimations = 0;
    private boolean mDeleteButtonPressed = false;
    /* access modifiers changed from: private */
    public IPresetAnimationHandler mPresetAnimationHandler;
    /* access modifiers changed from: private */
    public PresetItemModel mPresetItemModel;
    /* access modifiers changed from: private */
    public Observable.OnPropertyChangedCallback mPropertyChangedCallback;
    private boolean mRedoButtonPressed = false;
    /* access modifiers changed from: private */
    public Timer mRedoTimer;
    /* access modifiers changed from: private */
    public IRotationHandler mRotationHandler;
    private boolean mRotationIsInverted = false;
    /* access modifiers changed from: private */
    public PresetSourceModelCopy mTheRedoCopy = null;
    private PresetSourceModelCopy mTheUndoCopy = null;
    private boolean mUndoButtonPressed = false;
    /* access modifiers changed from: private */
    public Timer mUndoTimer;
    public ObservableField<String> name = new ObservableField<>();
    public ObservableBoolean presetIsEmpty = new ObservableBoolean(false);
    public ObservableBoolean showSpotifyWarning = new ObservableBoolean(false);
    public ObservableField<String> type = new ObservableField<>();

    private class PresetSourceModelCopy {
        Drawable mArtwork;
        String mArtworkUrl;
        String mBlob;
        int mIndexOfCurrentlyPlayingPreset;
        boolean mIsPauseButtonVisible;
        boolean mIsPlayButtonVisible;
        boolean mIsStopButtonVisible;
        String mPlaylistUrl;
        int mPresetIndex;
        String mPresetName;
        PresetSubType mPresetSubType;
        String mPresetType;

        PresetSourceModelCopy(PresetSourceViewModel model) {
            if (model.mPresetItemModel != null) {
                this.mBlob = model.mPresetItemModel.blob;
                this.mPlaylistUrl = model.mPresetItemModel.playlistUrl;
                this.mPresetName = model.mPresetItemModel.presetName.get();
                this.mPresetType = model.mPresetItemModel.presetType.get();
                this.mArtworkUrl = model.mPresetItemModel.artworkUrl.get();
                this.mPresetIndex = model.mPresetItemModel.presetIndex;
                this.mPresetSubType = model.mPresetItemModel.presetSubType.get();
                this.mIsPlayButtonVisible = model.isPlayButtonVisible.get();
                this.mIsPauseButtonVisible = model.isPauseButtonVisible.get();
                this.mIsStopButtonVisible = model.isStopButtonVisible.get();
                this.mIndexOfCurrentlyPlayingPreset = NowPlayingManager.getInstance().getNowPlayingDataModel().indexOfCurrentlyPlayingPreset.get();
                this.mArtwork = model.artwork.get();
            }
        }

        /* access modifiers changed from: package-private */
        public boolean undoRedoIsSupported() {
            return (this.mBlob != null && this.mBlob.length() > 0) || (this.mPlaylistUrl != null && this.mPlaylistUrl.length() > 0);
        }
    }

    public void onNodeUpdated(NodeInfo node) {
        if ((node instanceof NodePlayAddPresetStatus) && this.mPresetItemModel != null && this.mPresetItemModel.presetIndex == PresetsManager.getInstance().getCurrentTabIndex()) {
            this.mActivity.runOnUiThread(new Runnable() {
                public void run() {
                }
            });
        }
    }

    public void init(Activity activity, int mPresetIndex, IPresetAnimationHandler animationHandler, IRotationHandler rotationHandler) {
        this.mActivity = activity;
        this.mApplicationContext = activity.getApplicationContext();
        this.mPresetAnimationHandler = animationHandler;
        this.mRotationHandler = rotationHandler;
        this.mPresetItemModel = SourcesManager.getInstance().getPresetAtPosition(mPresetIndex);
        checkSpotify();
        updateAll();
        addListenersToPresetItemModel();
        registerForNodeNotificationCallback();
    }

    private void registerForNodeNotificationCallback() {
        Radio radio = ConnectionManager.getInstance().getSelectedRadio();
        if (radio != null) {
            radio.addNotificationListener(this);
        }
    }

    private void removeNodeNotificationCallbackListener() {
        Radio radio = ConnectionManager.getInstance().getSelectedRadio();
        if (radio != null) {
            radio.removeNotificationListener(this);
        }
    }

    private void updateAll() {
        updateName();
        updatePresetPresence();
        retrieveArtwork(false);
        updatePresetType();
        updateIsPresetable();
        updateSpeakerIsBuffering();
        updateControlButtonsVisibility();
    }

    /* access modifiers changed from: private */
    public void updateSpeakerIsBuffering() {
        this.isBuffering.set(NowPlayingManager.getInstance().getNowPlayingDataModel().indexOfCurrentlyPlayingPreset.get() == this.mPresetItemModel.presetIndex && NowPlayingManager.getInstance().getNowPlayingDataModel().isBuffering());
    }

    /* access modifiers changed from: private */
    public void updateIsPresetable() {
        this.isPresetable.set(NowPlayingManager.getInstance().getNowPlayingDataModel().addToPresetIsAllowed());
    }

    /* access modifiers changed from: private */
    public void updateName() {
        String presetName = this.mPresetItemModel.presetName.get();
        if (TextUtils.isEmpty(presetName)) {
            this.name.set(this.mActivity.getString(R.string.empty_preset));
            return;
        }
        this.name.set(presetName);
        setPlayButtonVisible();
    }

    /* access modifiers changed from: private */
    public void updatePresetPresence() {
        if (TextUtils.isEmpty(this.mPresetItemModel.presetName.get())) {
            this.presetIsEmpty.set(true);
        } else {
            this.presetIsEmpty.set(false);
        }
    }

    /* access modifiers changed from: private */
    public void updatePresetType() {
        String presetType = this.mPresetItemModel.presetType.get();
        if (TextUtils.isEmpty(presetType) || !presetType.contentEquals(PresetTypeNames.Spotify)) {
            this.isSpotify.set(false);
            updatePresetSubType();
            return;
        }
        this.isSpotify.set(true);
    }

    /* access modifiers changed from: private */
    public void updatePresetSubType() {
        if (this.mPresetItemModel.presetSubType != null) {
            this.type.set(PresetSubType.getFriendlyNameFromSubType(this.mPresetItemModel.presetSubType.get(), this.mActivity));
        }
    }

    private void addListenersToPresetItemModel() {
        if (this.mPresetItemModel != null && this.mActivity != null) {
            this.mActivity.runOnUiThread(new Runnable() {
                public void run() {
                    Observable.OnPropertyChangedCallback unused = PresetSourceViewModel.this.mPropertyChangedCallback = new Observable.OnPropertyChangedCallback() {
                        public void onPropertyChanged(Observable observable, int i) {
                            if (observable.equals(PresetSourceViewModel.this.mPresetItemModel.presetName)) {
                                PresetSourceViewModel.this.updateName();
                                PresetSourceViewModel.this.updateControlButtonsVisibility();
                            } else if (observable.equals(PresetSourceViewModel.this.mPresetItemModel.presetType)) {
                                PresetSourceViewModel.this.updatePresetType();
                                PresetSourceViewModel.this.checkSpotify();
                            } else if (observable.equals(PresetSourceViewModel.this.mPresetItemModel.presetSubType)) {
                                PresetSourceViewModel.this.updatePresetSubType();
                            } else if (observable.equals(PresetSourceViewModel.this.mPresetItemModel.artworkUrl)) {
                                PresetSourceViewModel.this.retrieveArtworkAsync(true);
                                if (((SourcesActivity) PresetSourceViewModel.this.mActivity).isPaused()) {
                                    PresetSourceViewModel.this.updatePresetPresence();
                                    PresetSourceViewModel.this.updateControlButtonsVisibility();
                                    PresetSourceViewModel.this.updateIsPresetable();
                                }
                            } else if (observable.equals(NowPlayingManager.getInstance().getNowPlayingDataModel().indexOfCurrentlyPlayingPreset) || observable.equals(NowPlayingManager.getInstance().getNowPlayingDataModel().playStatus)) {
                                PresetSourceViewModel.this.updateSpeakerIsBuffering();
                                PresetSourceViewModel.this.updateControlButtonsVisibility();
                            } else if (observable.equals(NowPlayingManager.getInstance().getNowPlayingDataModel().playCaps)) {
                                PresetSourceViewModel.this.updateIsPresetable();
                            }
                        }
                    };
                }
            });
            this.mPresetItemModel.presetName.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
            this.mPresetItemModel.presetType.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
            this.mPresetItemModel.presetSubType.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
            this.mPresetItemModel.artworkUrl.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
            this.mPresetItemModel.isLoading.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
            NowPlayingDataModel nowPlayingDataModel = NowPlayingManager.getInstance().getNowPlayingDataModel();
            nowPlayingDataModel.indexOfCurrentlyPlayingPreset.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
            nowPlayingDataModel.playStatus.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
            nowPlayingDataModel.playCaps.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
        }
    }

    /* access modifiers changed from: private */
    public void retrieveArtworkAsync(final boolean enableAnimation) {
        if (this.mActivity != null) {
            this.mActivity.runOnUiThread(new Runnable() {
                public void run() {
                    if (PresetSourceViewModel.this.mActivity != null) {
                        PresetSourceViewModel.this.retrieveArtwork(enableAnimation);
                    }
                }
            });
        }
    }

    /* access modifiers changed from: private */
    public void retrieveArtwork(boolean enableAnimation) {
        String url = this.mPresetItemModel.artworkUrl.get();
        if (URLUtil.isValidUrl(url)) {
            retrieveArtworkFromUrl(url, enableAnimation);
            this.showSpotifyWarning.set(false);
            return;
        }
        setDrawable(enableAnimation, getPlaceholderDrawable());
        this.mPresetItemModel.artworkUrl.set("");
    }

    private void retrieveArtworkFromUrl(final String artworkUrl, final boolean enableRotation) {
        FsLogger.log("Retrieving :" + artworkUrl + " hash: " + hashCode(), LogLevel.Info);
        Glide.with(this.mApplicationContext).load(artworkUrl).fallback(getPlaceholderDrawableId()).into(new SimpleTarget<GlideDrawable>() {
            public void onResourceReady(GlideDrawable resource, GlideAnimation<? super GlideDrawable> glideAnimation) {
                FsLogger.log("Retrieved :" + artworkUrl + " hash: " + PresetSourceViewModel.this.hashCode(), LogLevel.Info);
                if (PresetSourceViewModel.this.mActivity == null || PresetSourceViewModel.this.mActivity.isFinishing()) {
                    FsLogger.log("Problem with activity for :" + artworkUrl, LogLevel.Info);
                } else if (PresetSourceViewModel.this.artwork.get() == null || resource == null) {
                    PresetSourceViewModel.this.setDrawable(enableRotation, resource);
                } else if (!PresetSourceViewModel.this.artwork.get().getConstantState().equals(resource.getConstantState())) {
                    PresetSourceViewModel.this.setDrawable(enableRotation, resource);
                }
            }

            public void onLoadFailed(Exception e, Drawable errorDrawable) {
                if (PresetSourceViewModel.this.mActivity != null && !PresetSourceViewModel.this.mActivity.isFinishing()) {
                    PresetSourceViewModel.this.setDrawable(enableRotation, PresetSourceViewModel.this.getPlaceholderDrawable());
                    PresetSourceViewModel.this.mPresetItemModel.artworkUrl.set("");
                }
            }
        });
    }

    /* access modifiers changed from: private */
    public void setDrawable(boolean enableAnimation, Drawable drawable) {
        if (!enableAnimation || this.mPresetItemModel.presetIndex != PresetsManager.getInstance().getCurrentTabIndex()) {
            this.artwork.set(drawable);
        } else {
            if (this.mRotationIsInverted) {
                this.mRotationIsInverted = false;
                this.mRotationHandler.startRightToLeftRotation(drawable);
            } else {
                this.mRotationHandler.startLeftToRightRotation(drawable);
            }
            if (this.mDeleteButtonPressed && this.mTheRedoCopy != null) {
                if (this.mTheRedoCopy.mPresetSubType == PresetSubType.SpotifyAlbum || this.mTheRedoCopy.mPresetSubType == PresetSubType.SpotifyPlaylist || this.mTheRedoCopy.mPresetSubType == PresetSubType.SpotifyArtist) {
                    this.mPresetAnimationHandler.startAnimationForPresetPlaylistDelete((AnimationEndListener) null);
                }
                if (this.mTheRedoCopy.mPresetSubType == PresetSubType.InternetRadio) {
                    this.mPresetAnimationHandler.startAnimationForPresetRadioStationDelete((AnimationEndListener) null);
                }
                this.mDeleteButtonPressed = false;
            } else if (!this.mRedoButtonPressed && !this.mUndoButtonPressed) {
                startPresetAnimation(NowPlayingManager.getInstance().getNowPlayingDataModel().currentMode.get(), true);
            }
        }
        updatePresetPresence();
    }

    /* access modifiers changed from: private */
    public boolean isSpotifyAlbum() {
        return this.mPresetItemModel != null && this.mPresetItemModel.presetSubType.get() == PresetSubType.SpotifyAlbum;
    }

    public void onAddPresetClicked(View view) {
        this.mCountOfPendingAnimations++;
        tryAddingCurrentlyPlayingSourceToPreset();
    }

    public void onPlayClicked(View view) {
        NowPlayingManager.getInstance().getNowPlayingDataModel().setAlbumCover((Bitmap) null);
        if (TextUtils.isEmpty(this.mPresetItemModel.presetName.get())) {
            this.mPresetAnimationHandler.startAnimationForPlayingEmptyPreset((AnimationEndListener) null);
        } else if (NowPlayingManager.getInstance().getNowPlayingDataModel().indexOfCurrentlyPlayingPreset.get() == this.mPresetItemModel.presetIndex) {
            NowPlayingManager.getInstance().play();
        } else {
            if (!(this.mPresetItemModel.presetSubType.get() == PresetSubType.InternetRadio || this.mPresetItemModel.presetSubType.get() == PresetSubType.Empty)) {
                checkSpotify();
            }
            play();
        }
    }

    /* access modifiers changed from: private */
    public void checkSpotify() {
        if (this.mPresetItemModel != null) {
            String presetType = this.mPresetItemModel.presetType.get();
            if (!TextUtils.isEmpty(presetType) && presetType.contentEquals(PresetTypeNames.Spotify)) {
                SpotifyAuthenticator spotifyAuthenticator = SpotifyManager.getInstance().getSpotifyAuthenticator();
                if (!isSpotifyLinked()) {
                    this.showSpotifyWarning.set(true);
                } else if (spotifyAuthenticator.isSpotifyAccountExpired()) {
                    spotifyAuthenticator.refreshToken(new ISpotifyRefreshAuthorizationListener() {
                        public void onAccessTokenRefreshed(boolean result) {
                            if (PresetSourceViewModel.this.isSpotifyAlbum()) {
                                PresetSourceViewModel.this.showSpotifyWarning.set(!result);
                            }
                        }
                    });
                }
            }
        }
    }

    private void play() {
        SourcesManager.getInstance().selectPresetAsync(this.mPresetItemModel.presetIndex, new RadioNodeUtil.INodeSetResultListener() {
            public void onNodeSetResult(boolean success) {
            }
        });
    }

    private Bundle getExtraForSportify() {
        Bundle bundle = new Bundle();
        bundle.putInt("SCOPE", AuthenticationScope.AUTHENTICATION_AT_THE_END.ordinal());
        return bundle;
    }

    public void logInToSpotify(View view) {
        NavigationHelper.goToActivity(this.mActivity, ActivityFactory.getActivityFactory().getSpotifyAuthenticationActivity(), NavigationHelper.AnimationType.SlideToLeft, false, getExtraForSportify());
    }

    public void onPauseClicked(View view) {
        NowPlayingManager.getInstance().pause();
    }

    public void onDeletePreset(View view) {
        if (!TextUtils.isEmpty(this.mPresetItemModel.presetName.get()) && !TextUtils.isEmpty(this.mPresetItemModel.presetType.get())) {
            this.mCountOfPendingAnimations++;
            this.mDeleteButtonPressed = true;
            deletePreset();
        }
    }

    private void tryAddingCurrentlyPlayingSourceToPreset() {
        if (this.isPresetable.get()) {
            addCurrentlyPlayingSourceToPreset(this.mPresetItemModel);
        } else {
            showInfoDialog();
        }
    }

    private void deletePreset() {
        this.mPresetItemModel.presetSubType.set(PresetSubType.Empty);
        SourcesManager.getInstance().deletePresetAtPositionAsyncWithListener(this.mPresetItemModel.presetIndex, new RadioNodeUtil.INodeSetResultListener() {
            public void onNodeSetResult(final boolean success) {
                if (PresetSourceViewModel.this.mActivity != null) {
                    PresetSourceViewModel.this.mActivity.runOnUiThread(new Runnable() {
                        public void run() {
                            if (success) {
                                PresetSourceModelCopy unused = PresetSourceViewModel.this.mTheRedoCopy = new PresetSourceModelCopy(PresetSourceViewModel.this);
                                String type = PresetSourceViewModel.this.mPresetItemModel.presetType.get();
                                if (type.equals(PresetTypeNames.Spotify)) {
                                    PresetSourceViewModel.this.mPresetAnimationHandler.startAnimationForPresetPlaylistDelete((AnimationEndListener) null);
                                } else if (type.equals(PresetTypeNames.IR)) {
                                    PresetSourceViewModel.this.mPresetAnimationHandler.startAnimationForPresetRadioStationDelete((AnimationEndListener) null);
                                }
                            }
                        }
                    });
                }
            }
        });
        this.showSpotifyWarning.set(false);
    }

    private void restorePresetAsync(final PresetSourceModelCopy copy) {
        new AsyncTask() {
            /* access modifiers changed from: protected */
            public Object doInBackground(Object[] params) {
                PresetSourceViewModel.this.restorePreset(copy);
                return null;
            }

            /* access modifiers changed from: protected */
            public void onPostExecute(Object o) {
                PresetSourceViewModel.this.mPresetItemModel.blob = copy.mBlob;
                PresetSourceViewModel.this.mPresetItemModel.playlistUrl = copy.mPlaylistUrl;
                PresetSourceViewModel.this.mPresetItemModel.presetName.set(copy.mPresetName);
                PresetSourceViewModel.this.mPresetItemModel.presetType.set(copy.mPresetType);
                PresetSourceViewModel.this.mPresetItemModel.artworkUrl.set(copy.mArtworkUrl);
                PresetSourceViewModel.this.mPresetItemModel.presetSubType.set(copy.mPresetSubType);
                NowPlayingManager.getInstance().getNowPlayingDataModel().indexOfCurrentlyPlayingPreset.set(copy.mIndexOfCurrentlyPlayingPreset);
            }
        }.execute(new Object[0]);
    }

    /* access modifiers changed from: private */
    public void restorePreset(PresetSourceModelCopy copy) {
        if (copy != null) {
            setNodesInfo(NetRemoteManager.getInstance().getRadioFromSN(ConnectionManager.getInstance().getLastSelectedDeviceSN()), new NodeInfo[]{new NodeNavPresetUploadBlob(copy.mBlob), new NodeNavPresetUploadName(copy.mPresetName), new NodeNavPresetUploadType(copy.mPresetType), new NodeNavPresetUploadArtworkUrl(copy.mArtworkUrl), new NodeNavPresetUploadUpload(Long.valueOf((long) copy.mPresetIndex))}, true, copy);
        }
    }

    private void setNodesInfo(Radio radio, NodeInfo[] nodes, boolean blocking, final PresetSourceModelCopy copy) {
        try {
            radio.setNodes(nodes, blocking, new ISetNodesCallback() {
                public void onResult(Map<Class, NodeResponse> nodeResponses) {
                    boolean success = true;
                    for (NodeResponse nodeResp : nodeResponses.values()) {
                        if (nodeResp.mType == NodeResponse.NodeResponseType.NODE) {
                            FsLogger.log("SetNodesSuccess: " + nodeResp.mNodeInfo.getName() + " value= " + nodeResp.mNodeInfo.toString());
                            PresetSourceViewModel.this.isPlayButtonVisible.set(copy.mIsPlayButtonVisible);
                            PresetSourceViewModel.this.isPauseButtonVisible.set(copy.mIsPauseButtonVisible);
                            PresetSourceViewModel.this.isStopButtonVisible.set(copy.mIsStopButtonVisible);
                        } else if (nodeResp.mError.getErrorCode() == ErrorResponse.ErrorCode.NetworkProblem || nodeResp.mError.getErrorCode() == ErrorResponse.ErrorCode.Error || nodeResp.mError.getErrorCode() == ErrorResponse.ErrorCode.NetworkTimeout) {
                            FsLogger.log("SetNodesError: " + nodeResp.mError.toString(), LogLevel.Error);
                            success = false;
                        }
                    }
                    if (PresetSourceViewModel.this.mActivity != null && copy.mArtwork.getConstantState() != PresetSourceViewModel.this.getPlaceholderDrawable().getConstantState()) {
                        PresetSourceViewModel.this.startUndoRedoAnimation(success);
                        if (success) {
                            PresetSourceViewModel.this.mActivity.runOnUiThread(new Runnable() {
                                public void run() {
                                    PresetSourceViewModel.this.mRotationHandler.startRightToLeftRotation(copy.mArtwork);
                                }
                            });
                        }
                    }
                }
            });
        } catch (NullPointerException e) {
            FsLogger.log("setNodesInfo: " + e, LogLevel.Error);
        }
    }

    /* access modifiers changed from: private */
    public void startUndoRedoAnimation(boolean success) {
        if (this.mCountOfPendingAnimations != 0) {
            this.mCountOfPendingAnimations--;
            this.mActivity.runOnUiThread(new PresetSourceViewModel$$Lambda$0(this, success));
        }
    }

    /* access modifiers changed from: package-private */
    public final /* synthetic */ void lambda$startUndoRedoAnimation$2$PresetSourceViewModel(boolean success) {
        if (this.mUndoButtonPressed) {
            this.mPresetAnimationHandler.startAnimationForUndo(new PresetSourceViewModel$$Lambda$1(this), success);
            retrieveArtworkAsync(true);
        }
        if (this.mRedoButtonPressed) {
            this.mPresetAnimationHandler.startAnimationForRedo(new PresetSourceViewModel$$Lambda$2(this), success);
        }
    }

    /* access modifiers changed from: package-private */
    public final /* synthetic */ void lambda$null$0$PresetSourceViewModel(Animation animation) {
        this.mUndoButtonPressed = false;
        this.mRotationIsInverted = true;
    }

    /* access modifiers changed from: package-private */
    public final /* synthetic */ void lambda$null$1$PresetSourceViewModel(Animation animation) {
        this.mUndoButtonPressed = false;
        this.mRotationIsInverted = true;
    }

    private void addCurrentlyPlayingSourceToPreset(PresetItemModel presetItemModel) {
        final NodeSysCapsValidModes.Mode currentMode = NowPlayingManager.getInstance().getNowPlayingDataModel().currentMode.get();
        SourcesManager.getInstance().setPresetStatusListener(new IPresetStatus() {
            public void onPresetResponse(final boolean success) {
                if (PresetSourceViewModel.this.mActivity != null) {
                    PresetSourceViewModel.this.mActivity.runOnUiThread(new Runnable() {
                        public void run() {
                            if (PresetSourceViewModel.this.mActivity == null) {
                                SourcesManager.getInstance().setPresetStatusListener((IPresetStatus) null);
                                return;
                            }
                            if (!success) {
                                PresetSourceViewModel.this.startPresetAnimation(currentMode, false);
                            }
                            if (success) {
                                PresetSourceModelCopy unused = PresetSourceViewModel.this.mTheRedoCopy = new PresetSourceModelCopy(PresetSourceViewModel.this);
                                PresetSourceViewModel.this.presetIsEmpty.set(false);
                            }
                            SourcesManager.getInstance().setPresetStatusListener((IPresetStatus) null);
                        }
                    });
                }
            }
        });
        SourcesManager.getInstance().addCurrentlyPlayingSourceToPreset(presetItemModel.presetIndex, new RadioNodeUtil.INodeSetResultListener() {
            public void onNodeSetResult(boolean success) {
                if (!success) {
                    PresetSourceViewModel.this.startPresetAnimation(currentMode, false);
                } else if (PresetSourceViewModel.this.mActivity != null) {
                    PresetSourceViewModel.this.mActivity.runOnUiThread(new Runnable() {
                        public void run() {
                            PresetSourceModelCopy unused = PresetSourceViewModel.this.mTheRedoCopy = new PresetSourceModelCopy(PresetSourceViewModel.this);
                            if (!PresetSourceViewModel.this.isSpotifyLinked() && currentMode == NodeSysCapsValidModes.Mode.Spotify) {
                                PresetSourceViewModel.this.setDrawable(true, PresetSourceViewModel.this.getPlaceholderDrawable());
                                PresetSourceViewModel.this.mPresetItemModel.artworkUrl.set("");
                            }
                        }
                    });
                } else {
                    return;
                }
                if (PresetSourceViewModel.this.mActivity != null) {
                    PresetSourceViewModel.this.mActivity.runOnUiThread(new Runnable() {
                        public void run() {
                            if (!PresetSourceViewModel.this.isSpotifyLinked() && currentMode == NodeSysCapsValidModes.Mode.Spotify) {
                                PresetSourceViewModel.this.showSpotifyWarning.set(true);
                            }
                        }
                    });
                }
            }
        });
    }

    /* access modifiers changed from: private */
    public void startPresetAnimation(NodeSysCapsValidModes.Mode currentMode, boolean success) {
        if (this.mCountOfPendingAnimations != 0) {
            this.mCountOfPendingAnimations--;
            if (currentMode.compareTo(NodeSysCapsValidModes.Mode.IR) == 0) {
                this.mPresetAnimationHandler.startAnimationForPresetRadioStationAdded((AnimationEndListener) null, success);
            } else if (currentMode.compareTo(NodeSysCapsValidModes.Mode.Spotify) == 0) {
                this.mPresetAnimationHandler.startAnimationForPresetPlaylistAdded((AnimationEndListener) null, success);
            }
        }
    }

    private void showInfoDialog() {
        if (this.fragment == null || !this.fragment.isVisible()) {
            this.fragment = AddingPresetFailedFragment.newInstance();
            this.fragment.show(((FragmentActivity) this.mActivity).getSupportFragmentManager(), "dialog");
        }
    }

    /* access modifiers changed from: private */
    public void updateControlButtonsVisibility() {
        NowPlayingDataModel nowPlayingDataModel = NowPlayingManager.getInstance().getNowPlayingDataModel();
        int indexOfCurrentlySelectedPreset = NowPlayingManager.getInstance().getNowPlayingDataModel().indexOfCurrentlyPlayingPreset.get();
        hidePlayPauseStopButtons();
        if (!nowPlayingDataModel.isPlaying()) {
            setPlayButtonVisible();
        } else if (indexOfCurrentlySelectedPreset != this.mPresetItemModel.presetIndex) {
            setPlayButtonVisible();
        } else if (nowPlayingDataModel.currentMode.get() == NodeSysCapsValidModes.Mode.IR) {
            setStopButtonVisible();
        } else if (nowPlayingDataModel.currentMode.get() == NodeSysCapsValidModes.Mode.Spotify) {
            setPauseButtonVisible();
        }
    }

    private void setPauseButtonVisible() {
        this.isPlayButtonVisible.set(false);
        this.isPauseButtonVisible.set(true);
        this.isStopButtonVisible.set(false);
    }

    private void setPlayButtonVisible() {
        this.isPlayButtonVisible.set(true);
        this.isPauseButtonVisible.set(false);
        this.isStopButtonVisible.set(false);
    }

    private void setStopButtonVisible() {
        this.isPlayButtonVisible.set(false);
        this.isPauseButtonVisible.set(false);
        this.isStopButtonVisible.set(true);
    }

    private void hidePlayPauseStopButtons() {
        this.isPlayButtonVisible.set(false);
        this.isPauseButtonVisible.set(false);
        this.isStopButtonVisible.set(false);
    }

    /* access modifiers changed from: private */
    public Drawable getPlaceholderDrawable() {
        return ContextCompat.getDrawable(this.mActivity, R.drawable.artwork_placeholder_black_empty);
    }

    private int getPlaceholderDrawableId() {
        if (isSpotifyLinked()) {
            return R.drawable.artwork_placeholder_black_empty;
        }
        return R.drawable.artwork_placeholder_black_no_spotify;
    }

    /* access modifiers changed from: private */
    public boolean isSpotifyLinked() {
        return SpotifyManager.getInstance().getSpotifyAuthenticator().isSpotifyLinked();
    }

    private void enableUndoButtonIfPossible() {
        hideRedoButtonIfNeeded();
        if (this.mTheUndoCopy != null && this.mTheUndoCopy.mBlob.compareTo(this.mPresetItemModel.blob) != 0) {
            this.mTheUndoCopy = new PresetSourceModelCopy(this);
        } else if (this.mTheUndoCopy == null) {
            this.mTheUndoCopy = new PresetSourceModelCopy(this);
        }
        if (undoRedoIsSupported()) {
            this.mPresetAnimationHandler.showUndoButton();
            this.mUndoTimer = new Timer();
            this.mUndoTimer.schedule(new TimerTask() {
                public void run() {
                    if (PresetSourceViewModel.this.mActivity != null) {
                        PresetSourceViewModel.this.mActivity.runOnUiThread(new Runnable() {
                            public void run() {
                                PresetSourceViewModel.this.mPresetAnimationHandler.hideUndoButton();
                                Timer unused = PresetSourceViewModel.this.mUndoTimer = null;
                            }
                        });
                    }
                }
            }, 5250);
        }
    }

    private boolean undoRedoIsSupported() {
        NowPlayingDataModel nowPlayingDataModel = NowPlayingManager.getInstance().getNowPlayingDataModel();
        if ((this.mTheUndoCopy != null && !this.mTheUndoCopy.undoRedoIsSupported()) || nowPlayingDataModel.playInfoName.get().equals(this.mPresetItemModel.presetName.get()) || nowPlayingDataModel.spotifyPlaylistName.get().equals(this.mPresetItemModel.presetName.get())) {
            return false;
        }
        if (nowPlayingDataModel.currentMode.get() != NodeSysCapsValidModes.Mode.IR || !nowPlayingDataModel.isStopped()) {
            return true;
        }
        return false;
    }

    private void hideRedoButtonIfNeeded() {
        if (this.mRedoTimer != null) {
            this.mRedoTimer.cancel();
            this.mRedoTimer = null;
            this.mPresetAnimationHandler.hideRedoButton();
            this.mTheRedoCopy = null;
        }
    }

    private void enableRedoButtonIfPossible() {
        hideUndoButtonIfNeeded();
        if (this.mTheRedoCopy != null && this.mTheRedoCopy.mBlob.compareTo(this.mPresetItemModel.blob) != 0) {
            this.mTheRedoCopy = new PresetSourceModelCopy(this);
        } else if (this.mTheRedoCopy == null) {
            this.mTheRedoCopy = new PresetSourceModelCopy(this);
        }
        if (this.mTheRedoCopy.undoRedoIsSupported()) {
            this.mPresetAnimationHandler.showRedoButton();
            this.mRedoTimer = new Timer();
            this.mRedoTimer.schedule(new TimerTask() {
                public void run() {
                    if (PresetSourceViewModel.this.mActivity != null) {
                        PresetSourceViewModel.this.mActivity.runOnUiThread(new Runnable() {
                            public void run() {
                                PresetSourceViewModel.this.mPresetAnimationHandler.hideRedoButton();
                                PresetSourceViewModel.this.updatePresetPresence();
                                Timer unused = PresetSourceViewModel.this.mRedoTimer = null;
                            }
                        });
                    }
                }
            }, 5250);
        }
    }

    private void hideUndoButtonIfNeeded() {
        if (this.mUndoTimer != null) {
            this.mUndoTimer.cancel();
            this.mUndoTimer.purge();
            this.mUndoTimer = null;
            this.mPresetAnimationHandler.hideUndoButton();
            this.mTheUndoCopy = null;
        }
    }

    public void onUndoButtonPressed(View view) {
        this.mCountOfPendingAnimations++;
        this.mUndoButtonPressed = true;
        if (this.mUndoTimer != null) {
            this.mUndoTimer.cancel();
            this.mUndoTimer = null;
        }
        this.mPresetAnimationHandler.hideUndoButton();
        if (this.mTheUndoCopy != null) {
            restorePresetAsync(this.mTheUndoCopy);
            this.mTheUndoCopy = null;
        }
    }

    public void onRedoButtonPressed(View view) {
        this.mCountOfPendingAnimations++;
        this.mRedoButtonPressed = true;
        if (this.mRedoTimer != null) {
            this.mRedoTimer.cancel();
            this.mRedoTimer = null;
        }
        this.mPresetAnimationHandler.hideRedoButton();
        if (!isSpotifyLinked() && this.mTheRedoCopy.mPresetType.equals(PresetTypeNames.Spotify)) {
            this.showSpotifyWarning.set(true);
        }
        if (this.mTheRedoCopy != null) {
            restorePresetAsync(this.mTheRedoCopy);
            this.mTheRedoCopy = null;
        }
    }

    public void dispose() {
        this.mApplicationContext = null;
        this.mActivity = null;
        this.mPresetItemModel.presetName.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mPresetItemModel.presetType.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mPresetItemModel.presetSubType.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mPresetItemModel.artworkUrl.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mPresetItemModel.isLoading.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
        NowPlayingDataModel nowPlayingDataModel = NowPlayingManager.getInstance().getNowPlayingDataModel();
        nowPlayingDataModel.indexOfCurrentlyPlayingPreset.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
        nowPlayingDataModel.playStatus.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
        nowPlayingDataModel.playCaps.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mPresetItemModel = null;
        this.mPropertyChangedCallback = null;
        removeNodeNotificationCallbackListener();
    }
}
