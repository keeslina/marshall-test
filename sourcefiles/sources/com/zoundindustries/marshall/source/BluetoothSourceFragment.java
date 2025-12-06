package com.zoundindustries.marshall.source;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.FragmentSourceBluetoothBinding;

public class BluetoothSourceFragment extends SimpleSourceFragment {
    private FragmentSourceBluetoothBinding mBinding;
    private BluetoothSourceViewModel mViewModel;

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.mBinding = (FragmentSourceBluetoothBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_source_bluetooth, container, false);
        this.mViewModel = new BluetoothSourceViewModel(getActivity(), this);
        this.mViewModel.init();
        this.mBinding.setViewModel(this.mViewModel);
        return this.mBinding.getRoot();
    }

    public void onResume() {
        super.onResume();
        if (this.mBinding != null && this.mBinding.getViewModel() != null) {
            this.mBinding.getViewModel().onResume();
        }
    }

    public void onDestroyView() {
        if (this.mBinding != null) {
            if (this.mBinding.getViewModel() != null) {
                this.mBinding.getViewModel().dispose();
            }
            this.mBinding = null;
        }
        super.onDestroyView();
    }

    /* access modifiers changed from: protected */
    public void setViewClickable(boolean clickable) {
        this.mViewModel.setViewClickable(clickable);
    }
}
