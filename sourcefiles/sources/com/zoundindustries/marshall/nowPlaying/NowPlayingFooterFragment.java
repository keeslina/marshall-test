package com.zoundindustries.marshall.nowPlaying;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.frontier_silicon.components.NetRemoteManager;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.FragmentNowPlayingFooterBinding;
import com.zoundindustries.marshall.source.SourcesActivity;

public class NowPlayingFooterFragment extends Fragment {
    private FragmentNowPlayingFooterBinding mBinding;

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.mBinding = (FragmentNowPlayingFooterBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_now_playing_footer, container, false);
        this.mBinding.setViewModel(new NowPlayingFooterViewModel());
        this.mBinding.getViewModel().init(NetRemoteManager.getInstance().getCurrentRadio(), getActivity());
        setupControls();
        return this.mBinding.getRoot();
    }

    public void onDestroyView() {
        if (this.mBinding != null) {
            this.mBinding.getViewModel().dispose();
            this.mBinding.setViewModel((NowPlayingFooterViewModel) null);
            this.mBinding = null;
        }
        super.onDestroyView();
    }

    private void setupControls() {
        this.mBinding.nowPlayingFooterLayout.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                ((SourcesActivity) NowPlayingFooterFragment.this.getActivity()).onFooterClicked();
            }
        });
        this.mBinding.nowPlayingContent.setSelected(true);
    }
}
