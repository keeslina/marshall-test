package com.zoundindustries.marshall.connection;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.apps_lib.multiroom.IUEChildFragment;
import com.apps_lib.multiroom.factory.EHomeFragmentTag;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.FragmentNoConnectionBinding;

public class ConnectionLostFragment extends Fragment implements IUEChildFragment {
    private FragmentNoConnectionBinding mBinding;
    private ConnectionLostViewModel mViewModel;

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        if (this.mViewModel == null) {
            this.mViewModel = new ConnectionLostViewModel();
        }
        this.mBinding = (FragmentNoConnectionBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_no_connection, container, false);
        this.mBinding.setViewModel(this.mViewModel);
        return this.mBinding.getRoot();
    }

    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        setHasOptionsMenu(true);
    }

    public void onResume() {
        super.onResume();
        this.mViewModel.init(getActivity());
    }

    public void onPause() {
        this.mViewModel.clear();
        super.onPause();
    }

    public void onDestroyView() {
        if (!(this.mBinding == null || this.mBinding.getViewModel() == null)) {
            this.mBinding.getViewModel().dispose();
            this.mBinding.setViewModel((ConnectionLostViewModel) null);
        }
        super.onDestroyView();
    }

    public EHomeFragmentTag getStaticTag() {
        return EHomeFragmentTag.ConnectionLostFragment;
    }
}
