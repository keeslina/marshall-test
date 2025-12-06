package com.apps_lib.multiroom.setup.normalSetup;

import android.app.Activity;
import android.databinding.ObservableField;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.R;
import com.apps_lib.multiroom.databinding.ActivityHiddenSsidBinding;
import com.frontier_silicon.components.setup.RadioNetworkConfig.EConnectionType;
import com.frontier_silicon.components.setup.RadioNetworkConfig.RadioNetworkConfigParams;
import com.frontier_silicon.components.setup.RadioNetworkConfig.StaticIPAddressesParam;
import java.util.ArrayList;
import java.util.Arrays;
import org.xbill.DNS.WKSRecord;

public class HiddenSSIDViewModel {
    private Activity mActivity;
    public ObservableField<String> mAuthType;
    private ActivityHiddenSsidBinding mBinding;
    public ObservableField<String> mEncType;
    private StaticIPAddressesParam mStaticIPAddresses = null;
    private boolean mUseManualSetup = false;

    HiddenSSIDViewModel(Activity activity, ActivityHiddenSsidBinding binding) {
        this.mActivity = activity;
        this.mBinding = binding;
        this.mAuthType = new ObservableField<>(this.mActivity.getResources().getStringArray(R.array.auth_types_array)[0]);
        this.mEncType = new ObservableField<>(this.mActivity.getResources().getStringArray(R.array.enc_types_array)[0]);
    }

    public void onConnectClick(View view) {
        RadioNetworkConfigParams configParams = new RadioNetworkConfigParams();
        configParams.mConnectionType = EConnectionType.WiFi;
        configParams.mSSID = this.mBinding.networkName.getText().toString();
        configParams.mWiFiPasscode = this.mBinding.passwordText.getText().toString();
        configParams.mAuthType = getSelectedAuthType();
        configParams.mEncryptionType = getSelectedEncType();
        if (!this.mUseManualSetup) {
            configParams.mUseDhcp = true;
        } else if (extractStaticIPs()) {
            Toast.makeText(this.mActivity, "Mandatory data is missing!", 0).show();
            return;
        } else {
            configParams.mUseDhcp = false;
            configParams.mStaticIPAdresses = this.mStaticIPAddresses;
        }
        SetupManager.getInstance().setNetworkConfigParams(configParams);
        notifyOnConfigReadyToCommit();
    }

    private long getSelectedAuthType() {
        return (long) new ArrayList<>(Arrays.asList(this.mActivity.getResources().getStringArray(R.array.auth_types_array))).indexOf(this.mAuthType.get());
    }

    private long getSelectedEncType() {
        return (long) new ArrayList<>(Arrays.asList(this.mActivity.getResources().getStringArray(R.array.enc_types_array))).indexOf(this.mEncType.get());
    }

    private void notifyOnConfigReadyToCommit() {
        try {
            ((IConfigNetworkListener) this.mActivity).onConfigReadyToCommit();
        } catch (ClassCastException e) {
            throw new ClassCastException(this.mActivity.toString() + " must implement IConfigNetworkListener");
        }
    }

    public void onOpenAuthTypeChooserActivityClicked(View view) {
        NavigationHelper.goToActivityForResult(this.mActivity, HiddenSSIDAuthTypeChooserActivity.class, NavigationHelper.AnimationType.SlideToLeft, (Bundle) null, HiddenSSIDActivity.REQUEST_CODE_AUTH);
    }

    public void onOpenEncTypeChooserActivityClicked(View view) {
        NavigationHelper.goToActivityForResult(this.mActivity, HiddenSSIDEncTypeChooserActivity.class, NavigationHelper.AnimationType.SlideToLeft, (Bundle) null, HiddenSSIDActivity.REQUEST_CODE_ENC);
    }

    public void onShowPasswordClicked(View view) {
        if (view.getId() == this.mBinding.showPasswordLabel.getId()) {
            if (this.mBinding.showPasswordCheckBox.isChecked()) {
                this.mBinding.showPasswordCheckBox.setChecked(false);
            } else {
                this.mBinding.showPasswordCheckBox.setChecked(true);
            }
        }
        if (this.mBinding.showPasswordCheckBox.isChecked()) {
            this.mBinding.passwordText.setInputType(145);
        } else {
            this.mBinding.passwordText.setInputType(WKSRecord.Service.PWDGEN);
        }
        this.mBinding.passwordText.setSelection(this.mBinding.passwordText.getText().length());
    }

    public void onUseDhcpClicked(View view) {
        if (view.getId() == this.mBinding.useDhcpLabel.getId()) {
            if (this.mBinding.useDhcpCheckBox.isChecked()) {
                this.mBinding.useDhcpCheckBox.setChecked(false);
            } else {
                this.mBinding.useDhcpCheckBox.setChecked(true);
            }
        }
        if (this.mBinding.useDhcpCheckBox.isChecked()) {
            this.mBinding.dhcpLayout.setVisibility(8);
            this.mUseManualSetup = false;
            return;
        }
        this.mBinding.dhcpLayout.setVisibility(0);
        this.mUseManualSetup = true;
    }

    private boolean extractStaticIPs() {
        String ip = this.mBinding.ipAddress.getText().toString();
        String gateway = this.mBinding.gatewayAddress.getText().toString();
        String subnet = this.mBinding.subnetMask.getText().toString();
        String dns1 = this.mBinding.primaryAddress.getText().toString();
        String dns2 = this.mBinding.secondaryAddress.getText().toString();
        boolean isMissingMandatoryIP = TextUtils.isEmpty(ip) || TextUtils.isEmpty(gateway) || TextUtils.isEmpty(subnet);
        if (!isMissingMandatoryIP) {
            this.mStaticIPAddresses = new StaticIPAddressesParam();
            this.mStaticIPAddresses.mIPAdress = ip;
            this.mStaticIPAddresses.mGatewayAdress = gateway;
            this.mStaticIPAddresses.mSubnetMask = subnet;
            this.mStaticIPAddresses.mPrimaryDNSAdress = dns1;
            this.mStaticIPAddresses.mSecondaryDNSAdress = dns2;
        }
        return isMissingMandatoryIP;
    }
}
