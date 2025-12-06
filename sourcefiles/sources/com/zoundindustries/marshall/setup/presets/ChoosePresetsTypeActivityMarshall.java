package com.zoundindustries.marshall.setup.presets;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.CompoundButton;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.factory.ActivityFactory;
import com.apps_lib.multiroom.myHome.SpeakersDiscoveryManager;
import com.apps_lib.multiroom.presets.ESetupPresetsType;
import com.apps_lib.multiroom.presets.PresetsManager;
import com.apps_lib.multiroom.presets.spotify.AuthenticationScope;
import com.apps_lib.multiroom.presets.spotify.ISpotifyRefreshAuthorizationListener;
import com.apps_lib.multiroom.presets.spotify.SpotifyManager;
import com.frontier_silicon.components.common.ExternalAppsOpener;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivitySetupPresetsChooseTypeMarshallBinding;

public class ChoosePresetsTypeActivityMarshall extends UEActivityBase {
    private ActivitySetupPresetsChooseTypeMarshallBinding mBinding;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mBinding = (ActivitySetupPresetsChooseTypeMarshallBinding) DataBindingUtil.setContentView(this, R.layout.activity_setup_presets_choose_type_marshall);
        setupAppBar();
        setTitle((int) R.string.adding_presets_title);
        setupControls();
        SpeakersDiscoveryManager.getInstance().tryStartDiscovery();
    }

    private void setupControls() {
        this.mBinding.spotifyToggleButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                ChoosePresetsTypeActivityMarshall.this.updateStateOfSelectButton();
            }
        });
        this.mBinding.internetRadioToggleButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                ChoosePresetsTypeActivityMarshall.this.updateStateOfSelectButton();
            }
        });
        this.mBinding.buttonSelect.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                ChoosePresetsTypeActivityMarshall.this.onSelectButtonClicked();
            }
        });
        this.mBinding.buttonSkip.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                NavigationHelper.goToActivity(ChoosePresetsTypeActivityMarshall.this, AllFinishedActivity.class, NavigationHelper.AnimationType.SlideToLeft);
            }
        });
        this.mBinding.signUpSpotify.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                ExternalAppsOpener.openSpotify(ChoosePresetsTypeActivityMarshall.this);
            }
        });
    }

    /* access modifiers changed from: private */
    public void updateStateOfSelectButton() {
        this.mBinding.buttonSelect.setEnabled(this.mBinding.spotifyToggleButton.isChecked() || this.mBinding.internetRadioToggleButton.isChecked());
    }

    /* access modifiers changed from: private */
    public void onSelectButtonClicked() {
        decideTheTypeOfPresetsToUpload();
        goToNextActivity();
    }

    private void decideTheTypeOfPresetsToUpload() {
        if (!this.mBinding.spotifyToggleButton.isChecked()) {
            PresetsManager.getInstance().setupPresetsType = ESetupPresetsType.IR;
        } else if (this.mBinding.internetRadioToggleButton.isChecked()) {
            PresetsManager.getInstance().setupPresetsType = ESetupPresetsType.Mixed;
        } else {
            PresetsManager.getInstance().setupPresetsType = ESetupPresetsType.Spotify;
        }
    }

    private void goToNextActivity() {
        if (!isSpotifyPlaylistsSelected()) {
            getPresets();
        } else if (!isSpotifyAccountLinked()) {
            linkToSpotifyAccount();
        } else if (isSpotifyRefreshTokenAlive()) {
            getPresets();
        } else {
            SpotifyManager.getInstance().getSpotifyAuthenticator().refreshToken(new ISpotifyRefreshAuthorizationListener() {
                public void onAccessTokenRefreshed(boolean refreshed) {
                    if (refreshed) {
                        ChoosePresetsTypeActivityMarshall.this.getPresets();
                    } else {
                        ChoosePresetsTypeActivityMarshall.this.linkToSpotifyAccount();
                    }
                }
            });
        }
    }

    /* access modifiers changed from: private */
    public void linkToSpotifyAccount() {
        NavigationHelper.goToActivity(this, SpotifyAuthenticationActivity.class, NavigationHelper.AnimationType.SlideToLeft, false, getExtraForSportify());
    }

    /* access modifiers changed from: private */
    public void getPresets() {
        NavigationHelper.goToActivity(this, ActivityFactory.getActivityFactory().getSetPresetsActivity(), NavigationHelper.AnimationType.SlideToLeft);
    }

    private boolean isSpotifyPlaylistsSelected() {
        ESetupPresetsType setupPresetsType = PresetsManager.getInstance().setupPresetsType;
        return setupPresetsType == ESetupPresetsType.Spotify || setupPresetsType == ESetupPresetsType.Mixed;
    }

    private boolean isSpotifyAccountLinked() {
        return SpotifyManager.getInstance().getSpotifyAuthenticator().isSpotifyLinked();
    }

    private boolean isSpotifyRefreshTokenAlive() {
        return !SpotifyManager.getInstance().getSpotifyAuthenticator().isSpotifyAccountExpired();
    }

    public void onBackPressed() {
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case 16908332:
                NavigationHelper.goToHomeAndClearActivityStack(this);
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    private Bundle getExtraForSportify() {
        Bundle bundle = new Bundle();
        bundle.putInt("SCOPE", AuthenticationScope.AUTHENTICATION_AT_THE_BEGINNING.ordinal());
        return bundle;
    }
}
