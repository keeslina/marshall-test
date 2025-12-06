package com.zoundindustries.marshall.volume;

import android.databinding.DataBindingUtil;
import android.databinding.Observable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.support.v4.content.ContextCompat;
import android.view.View;
import android.widget.CompoundButton;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.util.ScreenshootManager;
import com.apps_lib.multiroom.volume.VolumesManager;
import com.frontier_silicon.components.connection.ConnectionState;
import com.frontier_silicon.components.connection.ConnectionStateUtil;
import com.frontier_silicon.components.connection.IConnectionStateListener;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivityVolumeBinding;

public class VolumeActivity extends UEActivityBase implements IConnectionStateListener {
    /* access modifiers changed from: private */
    public ActivityVolumeBinding mBinding;
    private Observable.OnPropertyChangedCallback mPropertyChangedCallback;
    private VolumeSpeakersMediator mVolumeSpeakersMediator;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(1);
        getWindow().setFlags(1024, 1024);
        this.mBinding = (ActivityVolumeBinding) DataBindingUtil.setContentView(this, R.layout.activity_volume);
        setupControls();
    }

    private void setupControls() {
        Drawable backgroundDrawable = ScreenshootManager.getLastScreenshoot();
        if (backgroundDrawable == null) {
            backgroundDrawable = ContextCompat.getDrawable(this, R.drawable.bg_volume_window);
        }
        if (Build.VERSION.SDK_INT >= 16) {
            this.mBinding.rootView.setBackground(backgroundDrawable);
        } else {
            this.mBinding.rootView.setBackgroundDrawable(backgroundDrawable);
        }
        this.mBinding.upButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                VolumeActivity.this.onBackPressed();
            }
        });
        this.mBinding.muteAllToggleButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton compoundButton, boolean checked) {
                VolumesManager.getInstance().toggleMuteAll(checked);
            }
        });
        this.mPropertyChangedCallback = new Observable.OnPropertyChangedCallback() {
            public void onPropertyChanged(Observable observable, int i) {
                if (observable == VolumesManager.getInstance().allSpeakersMuted) {
                    VolumeActivity.this.updateMuteAllButton();
                }
            }
        };
        updateMuteAllButton();
        attachActivityToVolumePopup();
    }

    /* access modifiers changed from: private */
    public void updateMuteAllButton() {
        runOnUiThread(new Runnable() {
            public void run() {
                VolumeActivity.this.mBinding.muteAllToggleButton.setChecked(VolumesManager.getInstance().allSpeakersMuted.get());
            }
        });
    }

    public void onStart() {
        super.onStart();
        this.mVolumeSpeakersMediator = new VolumeSpeakersMediator();
        this.mVolumeSpeakersMediator.init(this, this.mBinding.listVolume);
    }

    public void onResume() {
        super.onResume();
        this.mVolumeSpeakersMediator.attachToDiscovery();
        ConnectionStateUtil.getInstance().addListener(this, true);
        VolumesManager.getInstance().startVolumeTimer();
        VolumesManager.getInstance().allSpeakersMuted.addOnPropertyChangedCallback(this.mPropertyChangedCallback);
    }

    public void onPause() {
        super.onPause();
        this.mVolumeSpeakersMediator.detachFromDiscovery();
        ConnectionStateUtil.getInstance().removeListener(this);
        VolumesManager.getInstance().stopVolumeTimer();
        VolumesManager.getInstance().allSpeakersMuted.removeOnPropertyChangedCallback(this.mPropertyChangedCallback);
    }

    public void onStop() {
        super.onStop();
        this.mVolumeSpeakersMediator.dispose();
        this.mVolumeSpeakersMediator = null;
    }

    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(0, R.anim.slide_out_up);
    }

    public void onStateUpdate(final ConnectionState newState) {
        if (isFinishing()) {
            runOnUiThread(new Runnable() {
                public void run() {
                    if (!VolumeActivity.this.isFinishing()) {
                        switch (AnonymousClass6.$SwitchMap$com$frontier_silicon$components$connection$ConnectionState[newState.ordinal()]) {
                            case 1:
                                VolumeActivity.this.onBackPressed();
                                return;
                            default:
                                return;
                        }
                    }
                }
            });
        }
    }

    /* renamed from: com.zoundindustries.marshall.volume.VolumeActivity$6  reason: invalid class name */
    static /* synthetic */ class AnonymousClass6 {
        static final /* synthetic */ int[] $SwitchMap$com$frontier_silicon$components$connection$ConnectionState = new int[ConnectionState.values().length];

        static {
            try {
                $SwitchMap$com$frontier_silicon$components$connection$ConnectionState[ConnectionState.NO_WIFI_OR_ETHERNET.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
        }
    }
}
