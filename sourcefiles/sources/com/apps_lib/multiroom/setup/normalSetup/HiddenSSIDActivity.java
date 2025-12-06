package com.apps_lib.multiroom.setup.normalSetup;

import android.content.Intent;
import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.R;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.databinding.ActivityHiddenSsidBinding;
import com.apps_lib.multiroom.widgets.EditTextWithBackEvent;

public class HiddenSSIDActivity extends UEActivityBase implements EditTextWithBackEvent.EditTextImeBackListener, View.OnFocusChangeListener, IConfigNetworkListener {
    public static final int REQUEST_CODE_AUTH = 43534;
    public static final int REQUEST_CODE_ENC = 5435;
    /* access modifiers changed from: private */
    public ActivityHiddenSsidBinding mBinding;
    private HiddenSSIDViewModel viewModel;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View rootView = LayoutInflater.from(this).inflate(R.layout.activity_hidden_ssid, (ViewGroup) null);
        this.mBinding = (ActivityHiddenSsidBinding) DataBindingUtil.bind(rootView);
        setContentView(rootView);
        setupAppBar();
        enableUpNavigation();
        setTitle(R.string.ssid_other_network);
        this.viewModel = new HiddenSSIDViewModel(this, this.mBinding);
        this.mBinding.setViewModel(this.viewModel);
        initCallbacks();
    }

    /* access modifiers changed from: protected */
    public void onResume() {
        super.onResume();
        if (this.mBinding != null) {
            this.mBinding.buttonConnect.setVisibility(0);
            this.mBinding.focusableLayout.requestFocus();
        }
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case 16908332:
                super.onBackPressed();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    /* access modifiers changed from: package-private */
    public void initCallbacks() {
        this.mBinding.titleTextView.setOnFocusChangeListener(this);
        this.mBinding.networkName.setOnEditTextImeBackListener(this);
        this.mBinding.networkName.setOnFocusChangeListener(this);
        this.mBinding.authType.setOnEditTextImeBackListener(this);
        this.mBinding.authType.setOnFocusChangeListener(this);
        this.mBinding.encType.setOnEditTextImeBackListener(this);
        this.mBinding.encType.setOnFocusChangeListener(this);
        this.mBinding.passwordText.setOnEditTextImeBackListener(this);
        this.mBinding.passwordText.setOnFocusChangeListener(this);
        this.mBinding.ipAddress.setOnFocusChangeListener(this);
        this.mBinding.ipAddress.setOnEditTextImeBackListener(this);
        this.mBinding.subnetMask.setOnFocusChangeListener(this);
        this.mBinding.subnetMask.setOnEditTextImeBackListener(this);
        this.mBinding.gatewayAddress.setOnFocusChangeListener(this);
        this.mBinding.gatewayAddress.setOnEditTextImeBackListener(this);
        this.mBinding.primaryAddress.setOnFocusChangeListener(this);
        this.mBinding.primaryAddress.setOnEditTextImeBackListener(this);
        this.mBinding.secondaryAddress.setOnFocusChangeListener(this);
        this.mBinding.secondaryAddress.setOnEditTextImeBackListener(this);
        TextView.OnEditorActionListener editorActionListener = new TextView.OnEditorActionListener() {
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (event != null) {
                    return false;
                }
                if (v.getId() == HiddenSSIDActivity.this.mBinding.ipAddress.getId()) {
                    HiddenSSIDActivity.this.mBinding.subnetMask.requestFocus();
                    HiddenSSIDActivity.this.mBinding.subnetMask.setSelection(HiddenSSIDActivity.this.mBinding.subnetMask.getText().length());
                } else if (v.getId() == HiddenSSIDActivity.this.mBinding.subnetMask.getId()) {
                    HiddenSSIDActivity.this.mBinding.gatewayAddress.requestFocus();
                    HiddenSSIDActivity.this.mBinding.gatewayAddress.setSelection(HiddenSSIDActivity.this.mBinding.gatewayAddress.getText().length());
                } else if (v.getId() == HiddenSSIDActivity.this.mBinding.gatewayAddress.getId()) {
                    HiddenSSIDActivity.this.mBinding.primaryAddress.requestFocus();
                    HiddenSSIDActivity.this.mBinding.primaryAddress.setSelection(HiddenSSIDActivity.this.mBinding.primaryAddress.getText().length());
                } else if (v.getId() == HiddenSSIDActivity.this.mBinding.primaryAddress.getId()) {
                    HiddenSSIDActivity.this.mBinding.secondaryAddress.requestFocus();
                    HiddenSSIDActivity.this.mBinding.secondaryAddress.setSelection(HiddenSSIDActivity.this.mBinding.secondaryAddress.getText().length());
                } else {
                    HiddenSSIDActivity.this.mBinding.buttonConnect.setVisibility(0);
                    HiddenSSIDActivity.this.mBinding.focusableLayout.requestFocus();
                    ((InputMethodManager) HiddenSSIDActivity.this.getSystemService("input_method")).hideSoftInputFromWindow(v.getWindowToken(), 0);
                }
                return true;
            }
        };
        this.mBinding.networkName.setOnEditorActionListener(editorActionListener);
        this.mBinding.passwordText.setOnEditorActionListener(editorActionListener);
        this.mBinding.ipAddress.setOnEditorActionListener(editorActionListener);
        this.mBinding.subnetMask.setOnEditorActionListener(editorActionListener);
        this.mBinding.gatewayAddress.setOnEditorActionListener(editorActionListener);
        this.mBinding.primaryAddress.setOnEditorActionListener(editorActionListener);
        this.mBinding.secondaryAddress.setOnEditorActionListener(editorActionListener);
    }

    public void onImeBack(EditTextWithBackEvent ctrl, String text) {
        this.mBinding.focusableLayout.requestFocus();
    }

    public void onFocusChange(View view, boolean hasFocus) {
        int viewId = view.getId();
        int networkNameId = this.mBinding.networkName.getId();
        int authenticationTypeId = this.mBinding.authType.getId();
        int encodingTypeId = this.mBinding.encType.getId();
        int passwordTextId = this.mBinding.passwordText.getId();
        int ipAddressTextId = this.mBinding.ipAddress.getId();
        int subnetMaskTextId = this.mBinding.subnetMask.getId();
        int gatewayAddressTextId = this.mBinding.gatewayAddress.getId();
        int primaryAddressTextId = this.mBinding.primaryAddress.getId();
        int secondaryAddressTextId = this.mBinding.secondaryAddress.getId();
        if (viewId != networkNameId && viewId != authenticationTypeId && viewId != passwordTextId && viewId != encodingTypeId && viewId != ipAddressTextId && viewId != subnetMaskTextId && viewId != gatewayAddressTextId && viewId != primaryAddressTextId && viewId != secondaryAddressTextId) {
            return;
        }
        if (hasFocus) {
            this.mBinding.buttonConnect.setVisibility(8);
        } else {
            this.mBinding.buttonConnect.setVisibility(0);
        }
    }

    /* access modifiers changed from: protected */
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == 43534) {
            handleAuthRespons(resultCode, data);
        } else if (requestCode == 5435) {
            handleEncResponse(resultCode, data);
        }
    }

    private void handleAuthRespons(int resultCode, Intent data) {
        if (resultCode == -1) {
            this.viewModel.mAuthType.set(data.getStringExtra("AUTH_TYPE_AS_STRING"));
        }
    }

    private void handleEncResponse(int resultCode, Intent data) {
        if (resultCode == -1) {
            this.viewModel.mEncType.set(data.getStringExtra("ENC_TYPE_AS_STRING"));
        }
    }

    public void onSubmitFriendlyName() {
    }

    public void onConfigReadyToCommit() {
        goToFinalisingPage();
    }

    private void goToFinalisingPage() {
        NavigationHelper.goToActivity(this, SetupFinalizingActivity.class, NavigationHelper.AnimationType.SlideToLeft);
    }
}
