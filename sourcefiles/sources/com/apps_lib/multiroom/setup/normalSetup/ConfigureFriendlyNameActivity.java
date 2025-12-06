package com.apps_lib.multiroom.setup.normalSetup;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.R;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.databinding.ActivitySetupFriendlyNameBinding;
import com.apps_lib.multiroom.setup.normalSetup.SetupManager;
import com.apps_lib.multiroom.speakerImages.ESpeakerImageSizeType;
import com.apps_lib.multiroom.speakerImages.SpeakerManager;
import com.apps_lib.multiroom.util.MessageHandlerUtil;
import com.apps_lib.multiroom.widgets.EditTextWithBackEvent;
import com.frontier_silicon.components.common.ErrorSanitizerMessageType;
import com.frontier_silicon.components.common.FriendlyNameSanitizer;
import com.frontier_silicon.components.common.FsComponentsConfig;
import com.frontier_silicon.components.common.GuiUtils;

public class ConfigureFriendlyNameActivity extends UEActivityBase {
    /* access modifiers changed from: private */
    public boolean isActivityRestarted = false;
    /* access modifiers changed from: private */
    public ActivitySetupFriendlyNameBinding mBinding;
    private FriendlyNameSanitizer mFriendlyNameSanitizer;
    private SetupConnectionStateMediator mSetupConnectionStateMediator;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View rootView = LayoutInflater.from(this).inflate(R.layout.activity_setup_friendly_name, (ViewGroup) null);
        setContentView(rootView);
        this.mBinding = (ActivitySetupFriendlyNameBinding) DataBindingUtil.bind(rootView);
        setupAppBar();
        setTitle(R.string.setup_android_friendly_name_title);
        enableUpNavigation();
        SetupManager.getInstance().resetStateOfSetup();
        setupControls();
    }

    /* access modifiers changed from: protected */
    public void onStart() {
        this.mSetupConnectionStateMediator = new SetupConnectionStateMediator(this);
        super.onStart();
    }

    /* access modifiers changed from: protected */
    public void onRestart() {
        super.onRestart();
        this.isActivityRestarted = true;
    }

    /* access modifiers changed from: protected */
    public void onResume() {
        initEditText();
        this.mSetupConnectionStateMediator.onResume(this);
        super.onResume();
    }

    /* access modifiers changed from: protected */
    public void onPause() {
        this.mSetupConnectionStateMediator.onPause();
        super.onPause();
    }

    /* access modifiers changed from: protected */
    public void onStop() {
        if (this.mFriendlyNameSanitizer != null) {
            this.mFriendlyNameSanitizer.hideError();
        }
        super.onStop();
    }

    /* access modifiers changed from: protected */
    public void onDestroy() {
        if (this.mFriendlyNameSanitizer != null) {
            this.mFriendlyNameSanitizer.dispose();
            this.mFriendlyNameSanitizer = null;
        }
        super.onDestroy();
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
        Display display = getWindowManager().getDefaultDisplay();
        DisplayMetrics displayMetrics = new DisplayMetrics();
        display.getMetrics(displayMetrics);
        if (displayMetrics.ydpi < 225.0f) {
            this.mBinding.editTextFriendlyName.setInputType(540816);
        } else {
            this.mBinding.editTextFriendlyName.setInputType(540672);
        }
        this.mBinding.editTextFriendlyName.setSaveEnabled(false);
        this.mFriendlyNameSanitizer = new FriendlyNameSanitizer(FsComponentsConfig.MAX_LENGTH_OF_FRIENDLY_NAME_WHEN_GOOGLE_CAST_IS_PRESENT);
        this.mFriendlyNameSanitizer.appendSanitizerToEditText(this.mBinding.editTextFriendlyName, this, new FriendlyNameSanitizer.IFriendlyNameSanitizerListener() {
            public void onSubmitFriendlyName(String friendlyName) {
                ConfigureFriendlyNameActivity.this.goToNextPage();
            }

            public void onNewFriendlyName(String friendlyName) {
                SetupManager.getInstance().setFriendlyName(friendlyName);
            }

            public void onBadFriendlyName(ErrorSanitizerMessageType errorMessageType) {
                MessageHandlerUtil.handleMessageErrorType(ConfigureFriendlyNameActivity.this, errorMessageType, ConfigureFriendlyNameActivity.this.mBinding.editTextFriendlyName);
            }
        });
        this.mBinding.buttonNext.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                ConfigureFriendlyNameActivity.this.goToNextPage();
            }
        });
        this.mBinding.speakerImageView.setImageResource(SpeakerManager.getInstance().getImageIdForSSID(SetupManager.getInstance().getSSIDOfConfiguredRadio(), ESpeakerImageSizeType.Large));
    }

    private void initEditText() {
        if (this.mBinding.editTextFriendlyName.length() > 0) {
            this.mFriendlyNameSanitizer.mIsManualChange = true;
            this.mBinding.editTextFriendlyName.setText("");
        }
        this.mBinding.editTextFriendlyName.setEnabled(false);
        this.mBinding.progressBarRetrievingFriendlyName.setVisibility(0);
        this.mBinding.textViewRetrievingFriendlyName.setVisibility(0);
        this.mBinding.buttonNext.setVisibility(8);
        SetupManager.getInstance().getRadioFriendlyNameAsync(new SetupManager.IGetFriendlyNameAsync() {
            public void onFriendlyNameRetrieved(String friendlyName) {
                ConfigureFriendlyNameActivity.this.setFriendlyName(friendlyName);
                ConfigureFriendlyNameActivity.this.mBinding.editTextFriendlyName.setEnabled(true);
                ConfigureFriendlyNameActivity.this.mBinding.editTextFriendlyName.requestFocus();
                ConfigureFriendlyNameActivity.this.mBinding.editTextFriendlyName.selectAll();
                ConfigureFriendlyNameActivity.this.mBinding.editTextFriendlyName.setOnEditTextImeBackListener(new EditTextWithBackEvent.EditTextImeBackListener() {
                    public void onImeBack(EditTextWithBackEvent ctrl, String text) {
                        ConfigureFriendlyNameActivity.this.mBinding.focusableLayout.requestFocus();
                    }
                });
                ConfigureFriendlyNameActivity.this.mBinding.editTextFriendlyName.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                    public void onFocusChange(View view, boolean hasFocus) {
                        if (view.getId() == ConfigureFriendlyNameActivity.this.mBinding.editTextFriendlyName.getId()) {
                            ConfigureFriendlyNameActivity.this.updateNextButtonState(hasFocus);
                        }
                    }
                });
                ConfigureFriendlyNameActivity.this.mBinding.progressBarRetrievingFriendlyName.setVisibility(8);
                ConfigureFriendlyNameActivity.this.mBinding.textViewRetrievingFriendlyName.setVisibility(8);
                if (ConfigureFriendlyNameActivity.this.isActivityRestarted) {
                    ConfigureFriendlyNameActivity.this.mBinding.focusableLayout.requestFocus();
                } else {
                    GuiUtils.showKeyboardForGivenEditText(ConfigureFriendlyNameActivity.this.mBinding.editTextFriendlyName, ConfigureFriendlyNameActivity.this);
                }
            }
        });
    }

    /* access modifiers changed from: private */
    public void setFriendlyName(String friendlyName) {
        String[] array = friendlyName.split(" ");
        if (array.length != 3 || !array[1].equalsIgnoreCase("Gold") || !array[2].equalsIgnoreCase("Fish")) {
            this.mBinding.editTextFriendlyName.setText(friendlyName);
            return;
        }
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(array[0]).append(" ").append(array[1]).append(array[2].toLowerCase());
        this.mBinding.editTextFriendlyName.setText(stringBuilder.toString());
    }

    /* access modifiers changed from: private */
    public void updateNextButtonState(boolean hasFocus) {
        boolean enableNavigation;
        int i = 0;
        if (!TextUtils.isEmpty(this.mBinding.editTextFriendlyName.getText().toString().trim())) {
            enableNavigation = true;
        } else {
            enableNavigation = false;
        }
        Button button = this.mBinding.buttonNext;
        if (!enableNavigation || hasFocus) {
            i = 8;
        }
        button.setVisibility(i);
    }

    /* access modifiers changed from: private */
    public void goToNextPage() {
        this.mBinding.focusableLayout.requestFocus();
        NavigationHelper.goToActivity(this, ConfigureWiFiActivity.class, NavigationHelper.AnimationType.SlideToLeft);
    }
}
