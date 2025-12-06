package com.zoundindustries.marshall.setup.presets;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.factory.ActivityFactory;
import com.apps_lib.multiroom.presets.DownloadPresetsEvent;
import com.apps_lib.multiroom.presets.spotify.AuthenticationScope;
import com.apps_lib.multiroom.presets.spotify.ISpotifyAccountListener;
import com.apps_lib.multiroom.presets.spotify.ISpotifyRefreshAuthorizationListener;
import com.apps_lib.multiroom.presets.spotify.SpotifyManager;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivitySetupSpotifyAuthenticationBinding;
import com.zoundindustries.marshall.presets.spotify.SpotifyErrorDialog;
import org.greenrobot.eventbus.EventBus;

public class SpotifyAuthenticationActivity extends UEActivityBase implements ISpotifyAccountListener, ISpotifyRefreshAuthorizationListener {
    private ActivitySetupSpotifyAuthenticationBinding mBinding;
    private boolean mIsOpenedFromNormalApp;
    private AuthenticationScope mScope;
    /* access modifiers changed from: private */
    public SpotifyManager mSpotifyManager;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mBinding = (ActivitySetupSpotifyAuthenticationBinding) DataBindingUtil.setContentView(this, R.layout.activity_setup_spotify_authentication);
        this.mScope = AuthenticationScope.values()[getIntent().getIntExtra("SCOPE", 0)];
        setupAppBar();
        enableUpNavigation();
        extractBundleInfo();
        setupControls();
    }

    private void extractBundleInfo() {
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            this.mIsOpenedFromNormalApp = bundle.getBoolean(NavigationHelper.EXTERNAL_SPOTIFY_LINKING);
        }
    }

    private void setupControls() {
        this.mSpotifyManager = SpotifyManager.getInstance();
        this.mBinding.buttonConnect.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                SpotifyAuthenticationActivity.this.mSpotifyManager.getSpotifyAuthenticator().loginSpotify(SpotifyAuthenticationActivity.this);
            }
        });
    }

    /* access modifiers changed from: protected */
    public void onActivityResult(int requestCode, int resultCode, Intent intent) {
        super.onActivityResult(requestCode, resultCode, intent);
        this.mSpotifyManager.getSpotifyAuthenticator().onSpotifyAuthenticationResponseReceived(requestCode, resultCode, intent, this);
    }

    public void onUserAccountRetrieved(boolean result, boolean hasUserPremiumAccount) {
        if (!result) {
            showError();
        } else if (hasUserPremiumAccount) {
            Bundle bundle = null;
            if (this.mIsOpenedFromNormalApp) {
                bundle = new Bundle();
                bundle.putBoolean(NavigationHelper.EXTERNAL_SPOTIFY_LINKING, true);
            }
            if (this.mScope == AuthenticationScope.AUTHENTICATION_AT_THE_BEGINNING) {
                NavigationHelper.goToActivity(this, ActivityFactory.getActivityFactory().getSpotifyLinkingSuccessActivity(), NavigationHelper.AnimationType.SlideToLeft, false, bundle);
                return;
            }
            finish();
            EventBus.getDefault().post(new DownloadPresetsEvent());
        } else {
            noPremiumAccountAlertDialog();
        }
    }

    public void onAccessTokenRefreshed(boolean result) {
        if (result) {
            this.mSpotifyManager.getCurrentSpotifyUserInfo(this);
        } else {
            showError();
        }
    }

    public void noPremiumAccountAlertDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setPositiveButton(17039370, (DialogInterface.OnClickListener) null);
        if (this.mSpotifyManager.checkIfSpotifyAppIsInstalled(this)) {
            builder.setMessage(getString(R.string.only_premium_accout_spotify_not_installed));
        } else {
            builder.setMessage(getString(R.string.only_premium_account));
        }
        builder.create().show();
    }

    private void showError() {
        SpotifyErrorDialog.newInstance(this.mScope).show(getSupportFragmentManager(), "SpotifyErrorDialog");
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case 16908332:
                onBackPressed();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }
}
