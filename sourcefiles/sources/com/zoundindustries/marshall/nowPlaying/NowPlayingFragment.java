package com.zoundindustries.marshall.nowPlaying;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.connection.ConnectionManager;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.components.connection.ConnectionState;
import com.frontier_silicon.components.connection.ConnectionStateUtil;
import com.frontier_silicon.components.connection.IConnectionStateListener;
import com.sothree.slidinguppanel.SlidingUpPanelLayout;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.FragmentNowPlayingBinding;
import com.zoundindustries.marshall.source.SourcesActivity;

public class NowPlayingFragment extends Fragment implements IConnectionStateListener {
    /* access modifiers changed from: private */
    public FragmentNowPlayingBinding mBinding;
    private boolean mHideButtonsLayout;
    /* access modifiers changed from: private */
    public NowPlayingViewModel mViewModel;

    public final void hideButtonsLayout() {
        this.mHideButtonsLayout = true;
    }

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mBinding = (FragmentNowPlayingBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_now_playing, container, false);
        Radio radio = NetRemoteManager.getInstance().getCurrentRadio();
        this.mViewModel = new NowPlayingViewModel();
        this.mViewModel.init(getActivity(), radio, this.mBinding);
        if (this.mHideButtonsLayout) {
            this.mViewModel.hideLayoutButtonsIfNeeded();
        }
        this.mBinding.setViewModel(this.mViewModel);
        setTitle();
        setupControls();
        this.mBinding.nowPlayingContent.setEnabled(true);
        this.mBinding.getRoot().setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View v, MotionEvent event) {
                return true;
            }
        });
        return this.mBinding.getRoot();
    }

    public void onResume() {
        super.onResume();
        ConnectionStateUtil.getInstance().addListener(this, true);
        this.mViewModel.updateSeekBarPositionForSpotify();
        this.mViewModel.setPaused(false);
        this.mViewModel.updateProgressTimer();
    }

    public void onPause() {
        super.onPause();
        ConnectionStateUtil.getInstance().removeListener(this);
        this.mBinding.getViewModel().setPaused(true);
        this.mBinding.getViewModel().stopProgressTimer();
    }

    public void onDestroy() {
        this.mBinding.getViewModel().dispose();
        this.mBinding.setViewModel((NowPlayingViewModel) null);
        this.mBinding.buttonDown.setOnClickListener((View.OnClickListener) null);
        this.mBinding.seekBarPlayPosition.setOnSeekBarChangeListener((SeekBar.OnSeekBarChangeListener) null);
        super.onDestroy();
    }

    private void setupControls() {
        this.mBinding.buttonDown.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (NowPlayingFragment.this.getActivity() != null) {
                    if (NowPlayingFragment.this.getActivity() instanceof NowPlayingGuestSpeakers) {
                        NowPlayingFragment.this.getActivity().onBackPressed();
                    } else if (NowPlayingFragment.this.getActivity() instanceof SourcesActivity) {
                        ((SourcesActivity) NowPlayingFragment.this.getActivity()).mBinding.slidingLayout.setPanelState(SlidingUpPanelLayout.PanelState.COLLAPSED);
                    }
                }
            }
        });
        this.mBinding.seekBarPlayPosition.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
            }

            public void onStartTrackingTouch(SeekBar seekBar) {
                NowPlayingFragment.this.mViewModel.setIsUpdatedByUser(true);
            }

            public void onStopTrackingTouch(SeekBar seekBar) {
                NowPlayingFragment.this.mViewModel.setIsUpdatedByUser(false);
                NowPlayingFragment.this.mBinding.getViewModel().seekPlaybackToPos(seekBar.getProgress());
            }
        });
        this.mBinding.buttonVolume.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                NavigationHelper.goToVolumeActivity(NowPlayingFragment.this.getActivity());
            }
        });
        View.OnClickListener onClickListener = new View.OnClickListener() {
            public void onClick(View v) {
                NowPlayingFragment.this.getActivity().onBackPressed();
            }
        };
        this.mBinding.sourceLayout.setOnClickListener(onClickListener);
        this.mBinding.imageSource.setOnClickListener(onClickListener);
    }

    private void setTitle() {
        this.mBinding.titleTextView.setText(ConnectionManager.getInstance().getNameOfSelectedSpeakerUpperCase());
    }

    public void onStateUpdate(ConnectionState newState) {
        switch (newState) {
            case DISCONNECTED:
            case INVALID_SESSION:
            case NOT_CONNECTED_TO_RADIO:
            case NO_WIFI_OR_ETHERNET:
                NavigationHelper.goToHome(getActivity());
                getActivity().finish();
                return;
            default:
                return;
        }
    }
}
