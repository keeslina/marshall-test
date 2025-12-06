package com.zoundindustries.marshall.nowPlaying;

import android.app.Activity;
import android.databinding.Observable;
import android.databinding.ObservableBoolean;
import android.databinding.ObservableField;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.view.View;
import com.apps_lib.multiroom.connection.ConnectionManager;
import com.apps_lib.multiroom.nowPlaying.NowPlayingDataModel;
import com.apps_lib.multiroom.nowPlaying.NowPlayingManager;
import com.apps_lib.multiroom.presets.PresetTypeNames;
import com.frontier_silicon.NetRemoteLib.Node.BaseMultiroomGroupState;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.zoundindustries.marshall.R;

public class NowPlayingFooterViewModel {
    public ObservableField<String> firstLine = new ObservableField<>();
    public ObservableBoolean footerIsVisible = new ObservableBoolean(false);
    public ObservableBoolean isBuffering = new ObservableBoolean();
    public ObservableBoolean isPauseButtonVisible = new ObservableBoolean(false);
    public ObservableBoolean isPlayButtonVisible = new ObservableBoolean(false);
    public ObservableBoolean isPlaying = new ObservableBoolean(false);
    public ObservableBoolean isSmallSpotifyLogoVisible = new ObservableBoolean(false);
    public ObservableBoolean isStopButtonVisible = new ObservableBoolean(false);
    protected Activity mActivity;
    boolean mActivityIsPaused = false;
    NowPlayingDataModel mNowPlayingDataModel;
    private Observable.OnPropertyChangedCallback mPropertyChangedCallback;
    protected Radio mRadio;
    public ObservableField<String> multiOrSpeakerName = new ObservableField<>();
    public ObservableField<String> nowPlayingContent = new ObservableField<>();
    public ObservableBoolean playPauseButtonsLayoutVisible = new ObservableBoolean(false);
    public ObservableBoolean presetIsSelected = new ObservableBoolean(false);
    public ObservableField<String> presetNumber = new ObservableField<>();
    public ObservableField<String> secondLine = new ObservableField<>();
    public ObservableField<Drawable> sourceImage = new ObservableField<>();
    public ObservableBoolean sourceIsSelected = new ObservableBoolean(false);

    public void init(Radio radio, Activity activity) {
        this.mActivity = activity;
        this.mRadio = radio;
        this.mNowPlayingDataModel = NowPlayingManager.getInstance().getNowPlayingDataModel();
        addListeners();
        updateAllObservables();
    }

    /* access modifiers changed from: protected */
    public void addListeners() {
        this.mPropertyChangedCallback = new Observable.OnPropertyChangedCallback() {
            public void onPropertyChanged(Observable observable, int i) {
                if (observable == NowPlayingFooterViewModel.this.mNowPlayingDataModel.indexOfCurrentlyPlayingPreset || observable == NowPlayingFooterViewModel.this.mNowPlayingDataModel.currentMode || observable == NowPlayingFooterViewModel.this.mNowPlayingDataModel.playCaps) {
                    NowPlayingFooterViewModel.this.updateAllObservables();
                } else if (observable == NowPlayingFooterViewModel.this.mNowPlayingDataModel.playStatus) {
                    NowPlayingFooterViewModel.this.updateFooterIsVisible();
                    NowPlayingFooterViewModel.this.updateIsBuffering();
                    NowPlayingFooterViewModel.this.updateControlButtonsVisibility();
                } else if (observable == NowPlayingFooterViewModel.this.mNowPlayingDataModel.playInfoName) {
                    NowPlayingFooterViewModel.this.updateFirstLine();
                } else if (observable == NowPlayingFooterViewModel.this.mNowPlayingDataModel.playInfoText || observable == NowPlayingFooterViewModel.this.mNowPlayingDataModel.album || observable == NowPlayingFooterViewModel.this.mNowPlayingDataModel.artist) {
                    NowPlayingFooterViewModel.this.updateSecondLine();
                    NowPlayingFooterViewModel.this.updateNowPlayingContent();
                } else if (observable == NowPlayingFooterViewModel.this.mNowPlayingDataModel.multiState) {
                    NowPlayingFooterViewModel.this.updateSpeakerName(NowPlayingFooterViewModel.this.mNowPlayingDataModel.multiState.get());
                }
            }
        };
        this.mNowPlayingDataModel.indexOfCurrentlyPlayingPreset.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mNowPlayingDataModel.currentMode.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mNowPlayingDataModel.playCaps.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mNowPlayingDataModel.playStatus.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mNowPlayingDataModel.playInfoName.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mNowPlayingDataModel.playInfoText.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mNowPlayingDataModel.album.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mNowPlayingDataModel.artist.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mNowPlayingDataModel.multiState.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
    }

    /* access modifiers changed from: protected */
    public void updateAllObservables() {
        updateSelectedSource();
        updateFooterIsVisible();
        updateFirstLine();
        updateSecondLine();
        updatePlayPauseButtonsLayoutVisibility();
        updateNowPlayingContent();
        updateMultiOrSpeakerName();
        updateControlButtonsVisibility();
    }

    /* access modifiers changed from: private */
    public void updateIsBuffering() {
        this.isBuffering.set(this.mNowPlayingDataModel.isBuffering());
    }

    private void updatePlayPauseButtonsLayoutVisibility() {
        NodeSysCapsValidModes.Mode mode = this.mNowPlayingDataModel.currentMode.get();
        this.playPauseButtonsLayoutVisible.set(mode != NodeSysCapsValidModes.Mode.AuxIn && modeIsSelected(mode));
    }

    /* access modifiers changed from: private */
    public void updateSecondLine() {
        String infoText;
        NodeSysCapsValidModes.Mode mode = this.mNowPlayingDataModel.currentMode.get();
        if (mode == NodeSysCapsValidModes.Mode.AuxIn) {
            infoText = this.mActivity.getResources().getString(R.string.f3carouselaux_audio_active);
        } else if (mode == NodeSysCapsValidModes.Mode.Bluetooth) {
            infoText = this.mNowPlayingDataModel.artist.get();
        } else if (!TextUtils.isEmpty(this.mNowPlayingDataModel.artist.get())) {
            infoText = this.mNowPlayingDataModel.artist.get();
        } else {
            infoText = this.mNowPlayingDataModel.playInfoText.get();
        }
        this.secondLine.set(infoText);
    }

    /* access modifiers changed from: private */
    public void updateFirstLine() {
        String infoName;
        if (this.mNowPlayingDataModel.currentMode.get() == NodeSysCapsValidModes.Mode.AuxIn) {
            infoName = this.mActivity.getString(R.string.f4carouselaux_caps);
        } else {
            infoName = this.mNowPlayingDataModel.playInfoName.get();
        }
        this.firstLine.set(infoName);
    }

    /* access modifiers changed from: private */
    public void updateNowPlayingContent() {
        String infoText;
        NodeSysCapsValidModes.Mode mode = this.mNowPlayingDataModel.currentMode.get();
        String infoText2 = "";
        if (mode == NodeSysCapsValidModes.Mode.AuxIn) {
            infoText = this.mActivity.getResources().getString(R.string.f3carouselaux_audio_active);
        } else if (mode == NodeSysCapsValidModes.Mode.Bluetooth) {
            infoText = this.mNowPlayingDataModel.artist.get();
        } else {
            if (!TextUtils.isEmpty(this.mNowPlayingDataModel.playInfoName.get())) {
                infoText2 = this.mNowPlayingDataModel.playInfoName.get();
                if (!TextUtils.isEmpty(this.mNowPlayingDataModel.artist.get())) {
                    infoText2 = infoText2 + " - ";
                }
            }
            if (!TextUtils.isEmpty(this.mNowPlayingDataModel.artist.get())) {
                infoText = infoText2 + this.mNowPlayingDataModel.artist.get();
            } else {
                infoText = infoText2 + this.mNowPlayingDataModel.playInfoText.get();
            }
        }
        this.nowPlayingContent.set(infoText);
    }

    private void updateMultiOrSpeakerName() {
        this.multiOrSpeakerName.set(ConnectionManager.getInstance().isInMultiMode() ? this.mActivity.getResources().getString(R.string.multi_caps) : this.mRadio != null ? this.mRadio.getFriendlyName().toUpperCase() : "");
    }

    /* access modifiers changed from: private */
    public void updateSpeakerName(BaseMultiroomGroupState.Ord multiState) {
        if (multiState == BaseMultiroomGroupState.Ord.NO_GROUP) {
            this.multiOrSpeakerName.set(this.mRadio != null ? this.mRadio.getFriendlyName().toUpperCase() : "");
        } else {
            this.multiOrSpeakerName.set(this.mActivity.getResources().getString(R.string.multi_caps));
        }
    }

    /* access modifiers changed from: private */
    public void updateFooterIsVisible() {
        this.footerIsVisible.set(!this.mNowPlayingDataModel.isIdle() || modeIsSelected(this.mNowPlayingDataModel.currentMode.get()));
    }

    private boolean modeIsSelected(NodeSysCapsValidModes.Mode mode) {
        return (mode == null || mode == NodeSysCapsValidModes.Mode.UnknownMode || mode == NodeSysCapsValidModes.Mode.None) ? false : true;
    }

    /* access modifiers changed from: protected */
    public void updateSelectedSource() {
        boolean z = true;
        NodeSysCapsValidModes.Mode currentMode = this.mNowPlayingDataModel.currentMode.get();
        this.presetIsSelected.set(this.mNowPlayingDataModel.indexOfCurrentlyPlayingPreset.get() >= 0 && (currentMode == NodeSysCapsValidModes.Mode.Spotify || currentMode == NodeSysCapsValidModes.Mode.IR));
        ObservableBoolean observableBoolean = this.sourceIsSelected;
        if (this.presetIsSelected.get()) {
            z = false;
        }
        observableBoolean.set(z);
        if (this.presetIsSelected.get()) {
            this.presetNumber.set(String.valueOf(this.mNowPlayingDataModel.indexOfCurrentlyPlayingPreset.get() + 1));
        }
        updateSourceImage(this.presetIsSelected.get());
        updateSpotifyLogo();
    }

    private void updateSpotifyLogo() {
        NodeSysCapsValidModes.Mode mode = this.mNowPlayingDataModel.currentMode.get();
        if (mode != null) {
            this.isSmallSpotifyLogoVisible.set(mode == NodeSysCapsValidModes.Mode.Spotify || (mode == NodeSysCapsValidModes.Mode.Cast && this.mNowPlayingDataModel.castingApp.get() != null && this.mNowPlayingDataModel.castingApp.get().equals(PresetTypeNames.Spotify)));
        }
    }

    /* JADX WARNING: Code restructure failed: missing block: B:10:0x003e, code lost:
        if (r7 == false) goto L_0x0040;
     */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    private void updateSourceImage(boolean r7) {
        /*
            r6 = this;
            com.apps_lib.multiroom.nowPlaying.NowPlayingDataModel r4 = r6.mNowPlayingDataModel
            android.databinding.ObservableField<com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes$Mode> r4 = r4.currentMode
            java.lang.Object r3 = r4.get()
            com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes$Mode r3 = (com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes.Mode) r3
            if (r3 != 0) goto L_0x000d
        L_0x000c:
            return
        L_0x000d:
            r2 = -1
            int[] r4 = com.zoundindustries.marshall.nowPlaying.NowPlayingFooterViewModel.AnonymousClass2.$SwitchMap$com$frontier_silicon$NetRemoteLib$Node$NodeSysCapsValidModes$Mode
            int r5 = r3.ordinal()
            r4 = r4[r5]
            switch(r4) {
                case 1: goto L_0x0038;
                case 2: goto L_0x003e;
                case 3: goto L_0x0040;
                case 4: goto L_0x0040;
                case 5: goto L_0x0044;
                case 6: goto L_0x0048;
                case 7: goto L_0x004c;
                default: goto L_0x0019;
            }
        L_0x0019:
            r1 = 0
            r4 = -1
            if (r2 == r4) goto L_0x0032
            android.app.Activity r4 = r6.mActivity
            android.content.res.Resources r4 = r4.getResources()
            android.graphics.Bitmap r0 = android.graphics.BitmapFactory.decodeResource(r4, r2)
            android.graphics.drawable.BitmapDrawable r1 = new android.graphics.drawable.BitmapDrawable
            android.app.Activity r4 = r6.mActivity
            android.content.res.Resources r4 = r4.getResources()
            r1.<init>(r4, r0)
        L_0x0032:
            android.databinding.ObservableField<android.graphics.drawable.Drawable> r4 = r6.sourceImage
            r4.set(r1)
            goto L_0x000c
        L_0x0038:
            if (r7 == 0) goto L_0x003e
            r2 = 2131230963(0x7f0800f3, float:1.8077994E38)
            goto L_0x0019
        L_0x003e:
            if (r7 != 0) goto L_0x0019
        L_0x0040:
            r2 = 2131230933(0x7f0800d5, float:1.8077933E38)
            goto L_0x0019
        L_0x0044:
            r2 = 2131230931(0x7f0800d3, float:1.8077929E38)
            goto L_0x0019
        L_0x0048:
            r2 = 2131230930(0x7f0800d2, float:1.8077927E38)
            goto L_0x0019
        L_0x004c:
            r2 = 2131230932(0x7f0800d4, float:1.807793E38)
            goto L_0x0019
        */
        throw new UnsupportedOperationException("Method not decompiled: com.zoundindustries.marshall.nowPlaying.NowPlayingFooterViewModel.updateSourceImage(boolean):void");
    }

    public void onPlayClicked(View view) {
        this.mNowPlayingDataModel.setAlbumCover((Bitmap) null);
        NowPlayingManager.getInstance().play();
    }

    public void onPauseClicked(View view) {
        NowPlayingManager.getInstance().pause();
    }

    public void dispose() {
        this.mActivity = null;
        this.mRadio = null;
        this.mNowPlayingDataModel.indexOfCurrentlyPlayingPreset.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mNowPlayingDataModel.currentMode.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mNowPlayingDataModel.playCaps.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mNowPlayingDataModel.playStatus.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mNowPlayingDataModel.playInfoName.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mNowPlayingDataModel.playInfoText.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mNowPlayingDataModel.album.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mNowPlayingDataModel.artist.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mNowPlayingDataModel.multiState.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
        this.mNowPlayingDataModel = null;
        this.mPropertyChangedCallback = null;
    }

    /* access modifiers changed from: package-private */
    public void setPaused(boolean activityIsPaused) {
        this.mActivityIsPaused = activityIsPaused;
    }

    /* access modifiers changed from: private */
    public void updateControlButtonsVisibility() {
        NodeSysCapsValidModes.Mode currentMode = this.mNowPlayingDataModel.currentMode.get();
        if (this.mNowPlayingDataModel.isPlaying()) {
            if (currentMode == NodeSysCapsValidModes.Mode.IR) {
                setStopButtonVisible();
            } else if (currentMode == NodeSysCapsValidModes.Mode.AuxIn || currentMode == NodeSysCapsValidModes.Mode.RCA || currentMode == NodeSysCapsValidModes.Mode.Cast) {
                hidePlayPauseStopButtons();
            } else {
                setPauseButtonVisible();
            }
        } else if (currentMode != NodeSysCapsValidModes.Mode.AuxIn && currentMode != NodeSysCapsValidModes.Mode.RCA && currentMode != NodeSysCapsValidModes.Mode.Cast && currentMode != NodeSysCapsValidModes.Mode.Standby) {
            setPlayButtonVisible();
        }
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

    private void setPauseButtonVisible() {
        this.isPlayButtonVisible.set(false);
        this.isPauseButtonVisible.set(true);
        this.isStopButtonVisible.set(false);
    }

    /* access modifiers changed from: protected */
    public void hidePlayPauseStopButtons() {
        this.isPlayButtonVisible.set(false);
        this.isPauseButtonVisible.set(false);
        this.isStopButtonVisible.set(false);
    }
}
