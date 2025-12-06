package com.zoundindustries.marshall.source;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.apps_lib.multiroom.NavigationHelper;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.FragmentSourceCloudBinding;
import com.zoundindustries.marshall.source.apps.AirplayAppActivity;
import com.zoundindustries.marshall.source.apps.GoogleCastAppActivity;
import com.zoundindustries.marshall.source.apps.SpotifyAppActivity;

public class CloudSourceFragment extends SimpleSourceFragment {
    /* access modifiers changed from: private */
    public FragmentSourceCloudBinding mBinding;
    private CloudSourceViewModel mViewModel;

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.mBinding = (FragmentSourceCloudBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_source_cloud, container, false);
        this.mViewModel = new CloudSourceViewModel(this);
        this.mBinding.setViewModel(this.mViewModel);
        return this.mBinding.getRoot();
    }

    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        setupControls();
    }

    public void onResume() {
        super.onResume();
        this.mViewModel.init(getActivity());
    }

    private void setupControls() {
        this.mBinding.buttonActivateIR.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (CloudSourceFragment.this.isActive()) {
                    CloudSourceFragment.this.mBinding.getViewModel().onActivateClicked(v);
                }
            }
        });
        this.mBinding.buttonSpotifyConnect.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (CloudSourceFragment.this.isActive()) {
                    NavigationHelper.goToActivity(CloudSourceFragment.this.getActivity(), SpotifyAppActivity.class, NavigationHelper.AnimationType.SlideToLeft);
                }
            }
        });
        this.mBinding.buttonGoogleCast.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (CloudSourceFragment.this.isActive()) {
                    NavigationHelper.goToActivity(CloudSourceFragment.this.getActivity(), GoogleCastAppActivity.class, NavigationHelper.AnimationType.SlideToLeft);
                }
            }
        });
        this.mBinding.buttonAirplay.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (CloudSourceFragment.this.isActive()) {
                    NavigationHelper.goToActivity(CloudSourceFragment.this.getActivity(), AirplayAppActivity.class, NavigationHelper.AnimationType.SlideToLeft);
                }
            }
        });
    }

    public void onPause() {
        this.mViewModel.dispose();
        super.onPause();
    }

    /* access modifiers changed from: protected */
    public void setViewClickable(boolean clickable) {
        this.mViewModel.setViewClickable(clickable);
    }
}
