package com.zoundindustries.marshall.source;

import android.app.Activity;
import android.databinding.Observable;
import android.graphics.Bitmap;
import com.apps_lib.multiroom.nowPlaying.AlbumCoverDownloader;
import com.apps_lib.multiroom.nowPlaying.IAlbumCoverListener;
import com.apps_lib.multiroom.nowPlaying.NowPlayingDataModel;
import com.apps_lib.multiroom.nowPlaying.NowPlayingManager;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;

class SourcesViewModel implements IAlbumCoverListener {
    private Activity mActivity;
    private Observable.OnPropertyChangedCallback mNowPlayingPropertyChangedCallback;

    SourcesViewModel() {
    }

    public void init(Activity activity) {
        this.mActivity = activity;
        addListeners();
        updateAlbumCover();
    }

    private void addListeners() {
        final NowPlayingDataModel nowPlayingDataModel = NowPlayingManager.getInstance().getNowPlayingDataModel();
        this.mNowPlayingPropertyChangedCallback = new Observable.OnPropertyChangedCallback() {
            public void onPropertyChanged(Observable sender, int propertyId) {
                if (sender == nowPlayingDataModel.playInfoText || sender == nowPlayingDataModel.album || sender == nowPlayingDataModel.artist || sender == nowPlayingDataModel.playStatus) {
                    SourcesViewModel.this.updateAlbumCover();
                }
            }
        };
        nowPlayingDataModel.playInfoText.addOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        nowPlayingDataModel.album.addOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        nowPlayingDataModel.artist.addOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        nowPlayingDataModel.playStatus.addOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
    }

    /* access modifiers changed from: private */
    public void updateAlbumCover() {
        Radio radio = NetRemoteManager.getInstance().getCurrentRadio();
        if (radio != null && canGetAlbumCover()) {
            new AlbumCoverDownloader().getAlbumArtwork(radio, this, this.mActivity.getApplicationContext());
        }
    }

    private boolean canGetAlbumCover() {
        boolean result;
        boolean z = false;
        NowPlayingDataModel nowPlayingDataModel = NowPlayingManager.getInstance().getNowPlayingDataModel();
        if (nowPlayingDataModel.isError() || nowPlayingDataModel.currentMode.get() == NodeSysCapsValidModes.Mode.AuxIn) {
            result = false;
        } else {
            result = true;
        }
        if (nowPlayingDataModel.isPlaying() || nowPlayingDataModel.isPaused() || nowPlayingDataModel.isBuffering() || nowPlayingDataModel.isStopped()) {
            z = true;
        }
        return result & z;
    }

    public void onAlbumCoverUpdate(Bitmap albumCover) {
    }

    public void dispose() {
        this.mActivity = null;
        removeListeners();
    }

    private void removeListeners() {
        NowPlayingDataModel nowPlayingDataModel = NowPlayingManager.getInstance().getNowPlayingDataModel();
        nowPlayingDataModel.playInfoText.removeOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        nowPlayingDataModel.album.removeOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        nowPlayingDataModel.artist.removeOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        nowPlayingDataModel.playStatus.removeOnPropertyChangedCallback(this.mNowPlayingPropertyChangedCallback);
        this.mNowPlayingPropertyChangedCallback = null;
    }
}
