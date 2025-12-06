package com.zoundindustries.marshall.source.apps;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.connection.ConnectionManager;
import com.apps_lib.multiroom.presets.spotify.SpotifyManager;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.ExternalAppsOpener;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivityAppsSpotifyBinding;

public class SpotifyAppActivity extends UEActivityBase {
    ActivityAppsSpotifyBinding mBinding;
    private SpotifyManager mSpotifyManager;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mBinding = (ActivityAppsSpotifyBinding) DataBindingUtil.setContentView(this, R.layout.activity_apps_spotify);
        setupAppBar();
        setTitle((CharSequence) getString(R.string.empty_string));
    }

    /* access modifiers changed from: protected */
    public void onResume() {
        super.onResume();
        attachActivityToVolumePopup();
        setupControls();
    }

    private void setupControls() {
        this.mSpotifyManager = SpotifyManager.getInstance();
        if (this.mSpotifyManager.checkIfSpotifyAppIsInstalled(this)) {
            this.mBinding.buttonOpenSpotify.setVisibility(0);
            this.mBinding.buttonGetSpotify.setVisibility(8);
        } else {
            this.mBinding.buttonOpenSpotify.setVisibility(8);
            this.mBinding.buttonGetSpotify.setVisibility(0);
        }
        this.mBinding.buttonOpenSpotify.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                ExternalAppsOpener.openSpotify(SpotifyAppActivity.this);
                SpotifyAppActivity.this.finish();
            }
        });
        this.mBinding.buttonGetSpotify.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                ExternalAppsOpener.openSpotifyInStore(SpotifyAppActivity.this);
            }
        });
        this.mBinding.buttonCancel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                SpotifyAppActivity.this.onBackPressed();
            }
        });
        setupSpotifyPresentationText();
    }

    private void setupSpotifyPresentationText() {
        String selectedSpeakerName = "";
        Radio selectedRadio = ConnectionManager.getInstance().getSelectedRadio();
        if (selectedRadio != null) {
            selectedSpeakerName = selectedRadio.getFriendlyName();
        }
        this.mBinding.textViewSpotifyPresentation.setText(getString(R.string.f16carouselspotify_presentation, new Object[]{selectedSpeakerName}));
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
}
