package com.zoundindustries.marshall.source;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.FragmentSourceAuxinBinding;

public class AuxinSourceFragment extends SimpleSourceFragment {
    private FragmentSourceAuxinBinding mBinding;
    private AuxinSourceViewModel mViewModel;

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.mBinding = (FragmentSourceAuxinBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_source_auxin, container, false);
        this.mViewModel = new AuxinSourceViewModel(this);
        this.mViewModel.init();
        this.mBinding.setViewModel(this.mViewModel);
        return this.mBinding.getRoot();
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
