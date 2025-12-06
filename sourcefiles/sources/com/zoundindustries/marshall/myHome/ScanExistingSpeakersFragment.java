package com.zoundindustries.marshall.myHome;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.apps_lib.multiroom.IUEChildFragment;
import com.apps_lib.multiroom.factory.EHomeFragmentTag;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.FragmentScanExistingSpeakersBinding;

public class ScanExistingSpeakersFragment extends Fragment implements IUEChildFragment {
    private FragmentScanExistingSpeakersBinding mBinding;
    private ScanExistingSpeakersViewModel mViewModel;

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.mBinding = (FragmentScanExistingSpeakersBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_scan_existing_speakers, container, false);
        return this.mBinding.getRoot();
    }

    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        setupControls();
    }

    private void setupControls() {
        if (this.mViewModel == null) {
            this.mViewModel = new ScanExistingSpeakersViewModel(getActivity());
        }
        this.mBinding.setScanExistingSpeakersVM(this.mViewModel);
    }

    public void onResume() {
        super.onResume();
        this.mViewModel.onResume();
    }

    public void onPause() {
        super.onPause();
        this.mViewModel.onPause();
    }

    public void onDestroyView() {
        if (this.mViewModel != null) {
            this.mViewModel.dispose();
            this.mViewModel = null;
        }
        super.onDestroyView();
    }

    public EHomeFragmentTag getStaticTag() {
        return EHomeFragmentTag.ScanExistingSpeakers;
    }
}
