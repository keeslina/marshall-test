package com.zoundindustries.marshall.connection;

import android.app.Activity;
import android.content.Intent;
import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.apps_lib.multiroom.IUEChildFragment;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.factory.EHomeFragmentTag;
import com.frontier_silicon.components.connection.ConnectionState;
import com.frontier_silicon.components.connection.ConnectionStateUtil;
import com.frontier_silicon.components.connection.IConnectionStateListener;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.FragmentNoWifiBinding;

public class NoWiFiFragment extends Fragment implements IUEChildFragment, IConnectionStateListener {
    private FragmentNoWifiBinding mBinding;

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.mBinding = (FragmentNoWifiBinding) DataBindingUtil.inflate(inflater, R.layout.fragment_no_wifi, container, false);
        return this.mBinding.getRoot();
    }

    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        this.mBinding.goToWiFiSettingsButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                NoWiFiFragment.this.openWiFiSettings();
            }
        });
    }

    public void onResume() {
        super.onResume();
        if (ConnectionStateUtil.getInstance().getConnectionState() != ConnectionState.NO_WIFI_OR_ETHERNET) {
            goToHomeFragment();
        }
        ConnectionStateUtil.getInstance().addListener(this, true);
    }

    public void onPause() {
        super.onPause();
        ConnectionStateUtil.getInstance().removeListener(this);
    }

    private void goToHomeFragment() {
        NavigationHelper.goToFragment(getActivity(), EHomeFragmentTag.ScanExistingSpeakers);
    }

    /* access modifiers changed from: private */
    public void openWiFiSettings() {
        Activity parentActivity = getActivity();
        if (parentActivity != null) {
            parentActivity.startActivity(new Intent("android.settings.WIFI_SETTINGS"));
        }
    }

    public EHomeFragmentTag getStaticTag() {
        return EHomeFragmentTag.NoWiFiFragment;
    }

    public void onStateUpdate(ConnectionState newState) {
        if (newState != ConnectionState.NO_WIFI_OR_ETHERNET) {
            goToHomeFragment();
        }
    }
}
