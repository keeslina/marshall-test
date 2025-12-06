package com.apps_lib.multiroom.setup.normalSetup;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.TextView;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.R;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.databinding.ActivitySetupWifiPasswordBinding;
import com.apps_lib.multiroom.widgets.EditTextWithBackEvent;
import com.frontier_silicon.components.common.GuiUtils;
import com.frontier_silicon.components.setup.RadioNetworkConfig.RadioNetworkConfigParams;
import org.xbill.DNS.WKSRecord;

public class ConfigureWiFiPasswordActivity extends UEActivityBase {
    private final int WPA_PASSWORD_MINIMUM_LENGTH = 8;
    private final int WPA_PASSWORD_MINIMUM_LENGTH_TO_SHOW_WORNING = 6;
    /* access modifiers changed from: private */
    public ActivitySetupWifiPasswordBinding mBinding;
    private SetupConnectionStateMediator mSetupConnectionStateMediator;
    private SetupManager mSetupManager;
    /* access modifiers changed from: private */
    public boolean passwordIsTooShort = true;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View view = LayoutInflater.from(this).inflate(R.layout.activity_setup_wifi_password, (ViewGroup) null);
        this.mBinding = (ActivitySetupWifiPasswordBinding) DataBindingUtil.bind(view);
        setContentView(view);
        setupAppBar();
        enableUpNavigation();
        setTitle(R.string.setup_android_wifi_password_title);
        this.mSetupConnectionStateMediator = new SetupConnectionStateMediator(this);
        setupControls();
    }

    /* access modifiers changed from: protected */
    public void onResume() {
        super.onResume();
        this.mSetupConnectionStateMediator.onResume(this);
    }

    /* access modifiers changed from: protected */
    public void onPause() {
        super.onPause();
        this.mSetupConnectionStateMediator.onPause();
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case 16908332:
                NavigationHelper.goToHomeAndReconnectToInitialWiFi(this);
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    private void setupControls() {
        this.mSetupManager = SetupManager.getInstance();
        RadioNetworkConfigParams configParams = this.mSetupManager.getConfigParams();
        if (configParams != null) {
            this.mBinding.nameOfWiFiTextView.setText(configParams.mSSID);
            this.mBinding.checkBoxShowPassword.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    if (isChecked) {
                        ConfigureWiFiPasswordActivity.this.mBinding.passwordEditText.setInputType(145);
                    } else {
                        ConfigureWiFiPasswordActivity.this.mBinding.passwordEditText.setInputType(WKSRecord.Service.PWDGEN);
                    }
                    int textEndPos = ConfigureWiFiPasswordActivity.this.mBinding.passwordEditText.getText().length();
                    ConfigureWiFiPasswordActivity.this.mBinding.passwordEditText.setSelection(textEndPos, textEndPos);
                }
            });
            this.mBinding.checkBoxShowPassword.setChecked(false);
            this.mBinding.passwordEditText.setInputType(WKSRecord.Service.PWDGEN);
            this.mBinding.buttonNext.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    ConfigureWiFiPasswordActivity.this.savePasswordInConfigParams();
                    ConfigureWiFiPasswordActivity.this.goToFinalizingPage();
                }
            });
            this.mBinding.passwordEditText.setOnEditorActionListener(new TextView.OnEditorActionListener() {
                public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                    GuiUtils.hideKeyboard(ConfigureWiFiPasswordActivity.this.mBinding.passwordEditText, ConfigureWiFiPasswordActivity.this);
                    if (ConfigureWiFiPasswordActivity.this.mBinding.passwordEditText.getText().toString().length() < 8) {
                        ConfigureWiFiPasswordActivity.this.mBinding.passwordEditText.setError(ConfigureWiFiPasswordActivity.this.getString(R.string.wifi_password_too_short));
                        return false;
                    } else if (actionId != 6 || ConfigureWiFiPasswordActivity.this.passwordIsTooShort) {
                        return false;
                    } else {
                        GuiUtils.hideKeyboard(ConfigureWiFiPasswordActivity.this.mBinding.passwordEditText, ConfigureWiFiPasswordActivity.this);
                        ConfigureWiFiPasswordActivity.this.savePasswordInConfigParams();
                        ConfigureWiFiPasswordActivity.this.goToFinalizingPage();
                        return false;
                    }
                }
            });
            this.mBinding.passwordEditText.requestFocus();
            this.mBinding.passwordEditText.setOnEditTextImeBackListener(new EditTextWithBackEvent.EditTextImeBackListener() {
                public void onImeBack(EditTextWithBackEvent ctrl, String text) {
                    if (ConfigureWiFiPasswordActivity.this.mBinding.passwordEditText.getText().toString().length() < 8) {
                        ConfigureWiFiPasswordActivity.this.mBinding.passwordEditText.setError(ConfigureWiFiPasswordActivity.this.getString(R.string.wifi_password_too_short));
                    }
                    ConfigureWiFiPasswordActivity.this.mBinding.focusableLayout.requestFocus();
                }
            });
            addTextWatcher(this.mBinding.passwordEditText);
        }
    }

    /* access modifiers changed from: private */
    public void savePasswordInConfigParams() {
        this.mSetupManager.getConfigParams().mWiFiPasscode = this.mBinding.passwordEditText.getText().toString();
    }

    private void addTextWatcher(final EditText editText) {
        editText.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            public void afterTextChanged(Editable s) {
                if (editText.getText().toString().trim().length() < 8) {
                    ConfigureWiFiPasswordActivity.this.enableNextButton(false);
                    return;
                }
                boolean unused = ConfigureWiFiPasswordActivity.this.passwordIsTooShort = false;
                ConfigureWiFiPasswordActivity.this.enableNextButton(true);
            }
        });
    }

    /* access modifiers changed from: private */
    public void goToFinalizingPage() {
        NavigationHelper.goToActivity(this, SetupFinalizingActivity.class, NavigationHelper.AnimationType.SlideToLeft);
    }

    /* access modifiers changed from: private */
    public void enableNextButton(boolean isEnabled) {
        this.mBinding.buttonNext.setVisibility(isEnabled ? 0 : 4);
        this.mBinding.buttonNext.setEnabled(isEnabled);
    }
}
