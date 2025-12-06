package com.zoundindustries.marshall.source;

import android.databinding.DataBindingUtil;
import android.os.Bundle;
import android.support.v7.widget.helper.ItemTouchHelper;
import android.util.DisplayMetrics;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import com.apps_lib.multiroom.NavigationHelper;
import com.apps_lib.multiroom.UEActivityBase;
import com.apps_lib.multiroom.nowPlaying.NowPlayingManager;
import com.apps_lib.multiroom.presets.DownloadPresetsEvent;
import com.apps_lib.multiroom.source.ISourcesListener;
import com.apps_lib.multiroom.source.SourceTab;
import com.apps_lib.multiroom.source.SourcesManager;
import com.apps_lib.multiroom.source.SourcesRegistry;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysCapsValidModes;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.components.connection.ConnectionState;
import com.frontier_silicon.components.connection.ConnectionStateUtil;
import com.frontier_silicon.components.connection.IConnectionStateListener;
import com.sothree.slidinguppanel.SlidingUpPanelLayout;
import com.zoundindustries.marshall.R;
import com.zoundindustries.marshall.databinding.ActivitySourcesBinding;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

public class SourcesActivity extends UEActivityBase implements IConnectionStateListener, ISourcesListener {
    public static final String SPEAKER_JUST_CONNECTED = "SPEAKER_JUST_CONNECTED";
    public ActivitySourcesBinding mBinding;
    private boolean mIsPaused = false;
    private int mSourcesIndex = 0;
    private SourcesViewModel mSourcesViewModel;
    private int mTabsIndex = 0;

    /* access modifiers changed from: protected */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mBinding = (ActivitySourcesBinding) DataBindingUtil.setContentView(this, R.layout.activity_sources);
        this.mSourcesViewModel = new SourcesViewModel();
        setupAppBar();
        enableUpNavigation();
        setupControls();
        SourcesManager.getInstance().setListener(this);
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
    }

    /* access modifiers changed from: protected */
    public void onResume() {
        super.onResume();
        setViewPagersCurrentPage();
        this.mSourcesViewModel.init(this);
        attachActivityToVolumePopup();
        ConnectionStateUtil.getInstance().addListener(this, true);
        this.mIsPaused = false;
    }

    public boolean isPaused() {
        return this.mIsPaused;
    }

    @Subscribe
    public void onSpotifyTokenRetrieved(DownloadPresetsEvent event) {
        SourcesManager.getInstance().updateListOfPresets();
    }

    /* access modifiers changed from: protected */
    public void onPause() {
        super.onPause();
        getCurrentIndexesFromViewPagers();
        this.mSourcesViewModel.dispose();
        ConnectionStateUtil.getInstance().removeListener(this);
        this.mIsPaused = true;
    }

    /* access modifiers changed from: package-private */
    public void setViewPagersCurrentPage() {
        this.mBinding.sourcesViewPager.setCurrentItem(this.mSourcesIndex);
        this.mBinding.sourceTabsViewPager.setCurrentItem(this.mTabsIndex);
    }

    private void getCurrentIndexesFromViewPagers() {
        this.mSourcesIndex = this.mBinding.sourcesViewPager.getCurrentItem();
        this.mTabsIndex = this.mBinding.sourceTabsViewPager.getCurrentItem();
    }

    private void setupControls() {
        setTitleForCurrentRadio();
        setupViewPagers();
        makeTabsFromAroundCurrentTabVisible();
        setupVolumeButton();
        this.mBinding.slidingLayout.addPanelSlideListener(new SlidingUpPanelLayout.PanelSlideListener() {
            public void onPanelSlide(View panel, float slideOffset) {
                SourcesActivity.this.mBinding.footerFragmentContainer.setAlpha(1.0f - slideOffset);
                SourcesActivity.this.mBinding.nowPlayingContainer.setAlpha(slideOffset);
                if (slideOffset == 1.0f) {
                    SourcesActivity.this.mBinding.footerFragmentContainer.setVisibility(8);
                } else if (slideOffset == 0.0f) {
                    SourcesActivity.this.mBinding.nowPlayingContainer.setVisibility(8);
                } else {
                    SourcesActivity.this.mBinding.footerFragmentContainer.setVisibility(0);
                    SourcesActivity.this.mBinding.nowPlayingContainer.setVisibility(0);
                }
            }

            public void onPanelStateChanged(View panel, SlidingUpPanelLayout.PanelState previousState, SlidingUpPanelLayout.PanelState newState) {
            }
        });
    }

    private void setTitleForCurrentRadio() {
        Radio radio = NetRemoteManager.getInstance().getCurrentRadio();
        if (radio != null) {
            setTitle((CharSequence) radio.getFriendlyName());
        }
    }

    private void setupVolumeButton() {
        ((ImageButton) findViewById(R.id.buttonVolume)).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                NavigationHelper.goToVolumeActivity(SourcesActivity.this);
            }
        });
    }

    private void setupViewPagers() {
        this.mBinding.sourcesViewPager.setOffscreenPageLimit(3);
        this.mBinding.sourcesViewPager.setPageMargin(getPageMarginInPixel());
        this.mBinding.sourcesViewPager.setClipToPadding(false);
        initSourcesRegistry();
        SourcesAdapter mAdapter = new SourcesAdapter(getSupportFragmentManager());
        this.mBinding.sourcesViewPager.setAdapter(mAdapter);
        this.mBinding.sourcesViewPager.addOnPageChangeListener(new SourcesPageChangeListener(this, mAdapter, (TextView) findViewById(R.id.titleTextView)));
        SourcesInteractionHandler interactionHandler = new SourcesInteractionHandler(this.mBinding.sourcesViewPager, mAdapter);
        this.mBinding.sourcesViewPager.addOnPageChangeListener(interactionHandler);
        this.mBinding.sourcesViewPager.setOnTouchListener(interactionHandler);
        SourceTabsAdapter tabsAdapter = new SourceTabsAdapter(this);
        this.mBinding.sourceTabsViewPager.setAdapter(tabsAdapter);
        this.mBinding.sourcesViewPager.addOnPageChangeListener(tabsAdapter);
        this.mBinding.sourceTabsViewPager.setBottomViewPager(this.mBinding.sourcesViewPager);
        this.mBinding.sourcesViewPager.setCurrentItem(SourcesRegistry.getInstance().getFirstPage());
        this.mBinding.sourceTabsViewPager.setCurrentItem(SourcesRegistry.getInstance().getFirstPage());
        this.mSourcesIndex = getAdapterPosition();
        this.mTabsIndex = this.mSourcesIndex;
    }

    private void initSourcesRegistry() {
        SourcesRegistry.init();
        SourcesRegistry.getInstance().register(SourceTab.PresetTab, (int) R.drawable.ic_1_small);
        SourcesRegistry.getInstance().register(SourceTab.PresetTab, (int) R.drawable.ic_2_small);
        SourcesRegistry.getInstance().register(SourceTab.PresetTab, (int) R.drawable.ic_3_small);
        SourcesRegistry.getInstance().register(SourceTab.PresetTab, (int) R.drawable.ic_4_small);
        SourcesRegistry.getInstance().register(SourceTab.PresetTab, (int) R.drawable.ic_5_small);
        SourcesRegistry.getInstance().register(SourceTab.PresetTab, (int) R.drawable.ic_6_small);
        SourcesRegistry.getInstance().register(SourceTab.PresetTab, (int) R.drawable.ic_7_small);
        boolean isRCAPresent = false;
        if (SourcesManager.getInstance().getSpeakerModes() != null) {
            for (BaseSysCapsValidModes.ListItem item : SourcesManager.getInstance().getSpeakerModes().getEntries()) {
                if (NodeSysCapsValidModes.ConvertIdToEnum(item.getId()) == NodeSysCapsValidModes.Mode.RCA) {
                    isRCAPresent = true;
                }
            }
        } else {
            NavigationHelper.goToHomeAndClearActivityStack(this);
        }
        if (isRCAPresent) {
            SourcesRegistry.getInstance().register(SourceTab.AuxinTab, (int) R.drawable.ic_aux_small);
            SourcesRegistry.getInstance().register(SourceTab.RCATab, (int) R.drawable.ic_rca_small);
            SourcesRegistry.getInstance().register(SourceTab.BluetoothTab, (int) R.drawable.ic_bluetooth_small);
            SourcesRegistry.getInstance().register(SourceTab.CloudTab, (int) R.drawable.ic_wifi_small);
        } else {
            SourcesRegistry.getInstance().register(SourceTab.AuxinTab, (int) R.drawable.ic_aux_small);
            SourcesRegistry.getInstance().register(SourceTab.BluetoothTab, (int) R.drawable.ic_bluetooth_small);
            SourcesRegistry.getInstance().register(SourceTab.CloudTab, (int) R.drawable.ic_wifi_small);
        }
        SourcesRegistry.getInstance().defineCarouselSize();
    }

    private int getPageMarginInPixel() {
        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(metrics);
        int retValue = Math.round((getResources().getDisplayMetrics().xdpi / 160.0f) * 0.41f * (((float) metrics.widthPixels) / metrics.density)) * -1;
        int diff = Math.abs(metrics.densityDpi + retValue);
        if (diff > 400) {
            return retValue + ItemTouchHelper.Callback.DEFAULT_DRAG_ANIMATION_DURATION;
        }
        if (diff > 350) {
            return retValue + 150;
        }
        if (diff > 250) {
            return retValue + 100;
        }
        if (diff > 150) {
            return retValue + 50;
        }
        if (diff > 75) {
            return retValue + 60;
        }
        return retValue + 40;
    }

    private void makeTabsFromAroundCurrentTabVisible() {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int padding = (int) (((double) displayMetrics.widthPixels) / 2.65d);
        this.mBinding.sourceTabsViewPager.setPadding(padding, 0, padding, 0);
        this.mBinding.sourceTabsViewPager.requestLayout();
    }

    /* access modifiers changed from: protected */
    public void onDestroy() {
        this.mBinding.sourceTabsViewPager.dispose();
        EventBus.getDefault().unregister(this);
        super.onDestroy();
    }

    public void onStateUpdate(ConnectionState newState) {
        switch (newState) {
            case DISCONNECTED:
            case INVALID_SESSION:
            case NOT_CONNECTED_TO_RADIO:
            case NO_WIFI_OR_ETHERNET:
                NavigationHelper.goToHome(this);
                finish();
                return;
            default:
                return;
        }
    }

    public void spotifyAccountNeeded() {
    }

    private int getAdapterPosition() {
        long lastKnownPresetIndex;
        Bundle bundle = getIntent().getExtras();
        if (bundle == null || !bundle.getBoolean("SPEAKER_JUST_CONNECTED", false)) {
            lastKnownPresetIndex = (long) SourcesRegistry.getInstance().getFirstPage();
        } else {
            lastKnownPresetIndex = (long) calculateAdapterPositionBasedOnPresetIndexAndMode();
        }
        return (int) lastKnownPresetIndex;
    }

    private int calculateAdapterPositionBasedOnPresetIndexAndMode() {
        NodeSysCapsValidModes.Mode currentMode = NowPlayingManager.getInstance().getNowPlayingDataModel().currentMode.get();
        int indexOfCurrentlyPlayingPreset = NowPlayingManager.getInstance().getNowPlayingDataModel().indexOfCurrentlyPlayingPreset.get();
        if (currentMode == null) {
            return SourcesRegistry.getInstance().getFirstPage();
        }
        switch (currentMode) {
            case AuxIn:
                return SourcesRegistry.getInstance().getFirstPage() + SourceTab.getValue(SourceTab.AuxinTab);
            case Bluetooth:
                return SourcesRegistry.getInstance().getFirstPage() + SourceTab.getValue(SourceTab.BluetoothTab);
            case RCA:
                return SourcesRegistry.getInstance().getFirstPage() + SourceTab.getValue(SourceTab.RCATab);
            default:
                return SourcesRegistry.getInstance().getFirstPage() + indexOfCurrentlyPlayingPreset;
        }
    }

    public final void onFooterClicked() {
        if (!this.mBinding.slidingLayout.isOverlayed()) {
            this.mBinding.slidingLayout.setPanelState(SlidingUpPanelLayout.PanelState.EXPANDED);
        }
    }

    public void onBackPressed() {
        if (this.mBinding.slidingLayout.getPanelState() == SlidingUpPanelLayout.PanelState.EXPANDED) {
            this.mBinding.slidingLayout.setPanelState(SlidingUpPanelLayout.PanelState.COLLAPSED);
        } else {
            super.onBackPressed();
        }
    }
}
