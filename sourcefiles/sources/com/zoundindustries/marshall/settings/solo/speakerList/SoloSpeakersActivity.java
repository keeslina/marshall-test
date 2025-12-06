package com.zoundindustries.marshall.settings.solo.speakerList;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.view.MenuItem;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.factory.ActivityFactory;
import com.apps_lib.multiroom.myHome.SpeakersDiscoveryManager;
import com.apps_lib.multiroom.settings.solo.speakerList.RadioSelectedEvent;
import com.apps_lib.multiroom.speakerImages.ESpeakerModelType;
import com.apps_lib.multiroom.speakerImages.SpeakerTypeDecoder;
import com.frontier_silicon.NetRemoteLib.Discovery.IRadioDiscoveryListener;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivitySettingsSpeakerListBinding;
import java.util.ArrayList;
import java.util.List;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

public class SoloSpeakersActivity extends UEActivityBase implements IRadioDiscoveryListener {
    /* access modifiers changed from: private */
    public SoloSpeakersAdapter mAdapter;
    private ActivitySettingsSpeakerListBinding mBinding;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mBinding = (ActivitySettingsSpeakerListBinding) DataBindingUtil.setContentView(this, R.layout.activity_settings_speaker_list);
        setupAppBar();
        enableUpNavigation();
        setTitle((int) R.string.solo_speakers_activity_title);
        setupControls();
    }

    private void setupControls() {
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        this.mAdapter = new SoloSpeakersAdapter(this);
        this.mBinding.listOfSpeakers.setHasFixedSize(true);
        this.mBinding.listOfSpeakers.setLayoutManager(layoutManager);
        this.mBinding.listOfSpeakers.setAdapter(this.mAdapter);
    }

    /* access modifiers changed from: protected */
    public void onResume() {
        NetRemoteManager.getInstance().addRadioDiscoveryListener(this);
        SpeakersDiscoveryManager.getInstance().tryStartDiscovery();
        updateAdapter();
        EventBus.getDefault().register(this);
        super.onResume();
    }

    /* access modifiers changed from: protected */
    public void onPause() {
        super.onPause();
        NetRemoteManager.getInstance().removeRadioDiscoveryListener(this);
        EventBus.getDefault().unregister(this);
    }

    private void updateAdapter() {
        List<Radio> radios = NetRemoteManager.getInstance().getRadios();
        List<Radio> theFinalList = new ArrayList<>();
        for (Radio radio : radios) {
            if (SpeakerTypeDecoder.getMarshallSpeakerModel(radio.getModelName()) != ESpeakerModelType.Unknown) {
                theFinalList.add(radio);
            }
        }
        this.mAdapter.mSortedRadios.beginBatchedUpdates();
        this.mAdapter.mSortedRadios.clear();
        this.mAdapter.mSortedRadios.addAll(theFinalList);
        this.mAdapter.mSortedRadios.endBatchedUpdates();
    }

    public void onRadioFound(final Radio radio) {
        if (!isFinishing()) {
            runOnUiThread(new Runnable() {
                public void run() {
                    if (SpeakerTypeDecoder.getMarshallSpeakerModel(radio.getModelName()) != ESpeakerModelType.Unknown) {
                        SoloSpeakersActivity.this.mAdapter.mSortedRadios.add(radio);
                    }
                }
            });
        }
    }

    public void onRadioLost(final Radio radio) {
        if (!isFinishing()) {
            runOnUiThread(new Runnable() {
                public void run() {
                    SoloSpeakersActivity.this.mAdapter.mSortedRadios.remove(radio);
                }
            });
        }
    }

    public void onRadioUpdated(final Radio radio) {
        if (!isFinishing()) {
            runOnUiThread(new Runnable() {
                public void run() {
                    int position = SoloSpeakersActivity.this.mAdapter.mSortedRadios.indexOf(radio);
                    if (position != -1) {
                        SoloSpeakersActivity.this.mAdapter.mSortedRadios.updateItemAt(position, radio);
                    }
                }
            });
        }
    }

    @Subscribe
    public void onSpeakerClicked(RadioSelectedEvent event) {
        if (event.radio != null) {
            Bundle bundle = new Bundle();
            bundle.putString(NavigationHelper.RADIO_UDN_ARG, event.radio.getUDN());
            NavigationHelper.goToActivity(this, ActivityFactory.getActivityFactory().getSettingsActivity(), NavigationHelper.AnimationType.SlideToLeft, false, bundle);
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
}
