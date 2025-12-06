package com.apps_lib.multiroom.browse_ir.model;

import android.text.TextUtils;
import com.apps_lib.multiroom.browse_ir.events.NavigationResultEvent;
import com.apps_lib.multiroom.browse_ir.events.PlayStationEvent;
import com.apps_lib.multiroom.browse_ir.events.ShowLoadingProgressEvent;
import com.apps_lib.multiroom.browse_ir.model.NavPageRetrieverRunnable;
import com.apps_lib.multiroom.nowPlaying.ModeChangedEvent;
import com.frontier_silicon.NetRemoteLib.Node.BaseNavList;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavActionSelectItem;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavNumItems;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.components.common.RadioNavigationUtil;
import com.frontier_silicon.components.common.RadioNodeUtil;
import com.frontier_silicon.components.connection.ConnectionState;
import com.frontier_silicon.components.connection.ConnectionStateUtil;
import com.frontier_silicon.components.connection.IConnectionStateListener;
import java.util.List;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

public class BrowseIRManager implements IConnectionStateListener {
    private static BrowseIRManager mInstance;
    /* access modifiers changed from: private */
    public BreadcrumbsKeeper mBreadcrumbsKeeper = new BreadcrumbsKeeper();
    private ResetNavigationToCurrentListThread mNavigateToCurrentListThread;
    private NavigationPagesStore mNavigationPagesStore = new NavigationPagesStore();
    private int mTotalCountForCurrentList = 0;
    private String mUdnOfLastConnectedDevice = "";

    public static BrowseIRManager getInstance() {
        if (mInstance == null) {
            mInstance = new BrowseIRManager();
        }
        return mInstance;
    }

    public static void reset() {
        mInstance.mBreadcrumbsKeeper.clear();
        mInstance.mNavigationPagesStore.clear();
        if (mInstance.mNavigateToCurrentListThread != null) {
            mInstance.mNavigateToCurrentListThread.cancel();
            mInstance.mNavigateToCurrentListThread = null;
        }
    }

    private BrowseIRManager() {
        Radio radio = NetRemoteManager.getInstance().getCurrentRadio();
        if (radio != null) {
            this.mUdnOfLastConnectedDevice = radio.getUDN();
        }
        EventBus.getDefault().register(this);
        ConnectionStateUtil.getInstance().addListener(this, false);
    }

    public int getTotalCountForCurrentList() {
        if (!this.mNavigationPagesStore.searchItemWasFound()) {
            return this.mTotalCountForCurrentList;
        }
        if (this.mTotalCountForCurrentList > 0) {
            return this.mTotalCountForCurrentList - 1;
        }
        return 0;
    }

    public void navigateToCurrentList(IIRNavigationListener listener) {
        Radio radio = NetRemoteManager.getInstance().getCurrentRadio();
        if (validateNavigation(radio, listener)) {
            prepareNavigation();
            this.mNavigateToCurrentListThread = new ResetNavigationToCurrentListThread(this.mBreadcrumbsKeeper, radio, listener);
            this.mNavigateToCurrentListThread.start();
        }
    }

    private boolean validateNavigation(Radio radio, IIRNavigationListener listener) {
        if (radio == null) {
            if (listener == null) {
                return false;
            }
            listener.onNavigationCompleted(EIRNavigationResult.NavigationFailed);
            return false;
        } else if (this.mNavigateToCurrentListThread != null && this.mNavigateToCurrentListThread.isAlive()) {
            sendLoadingEvent();
            return false;
        } else if (TextUtils.isEmpty(this.mUdnOfLastConnectedDevice) || !TextUtils.equals(this.mUdnOfLastConnectedDevice, radio.getUDN())) {
            this.mUdnOfLastConnectedDevice = radio.getUDN();
            return true;
        } else if (this.mBreadcrumbsKeeper.hasSearch()) {
            return true;
        } else {
            if (this.mTotalCountForCurrentList == 0) {
                return true;
            }
            if (this.mNavigationPagesStore.isEmpty()) {
                return true;
            }
            EventBus.getDefault().post(new NavigationResultEvent(EIRNavigationResult.Success));
            return false;
        }
    }

    public void search(String searchText, IIRNavigationListener listener) {
        this.mBreadcrumbsKeeper.setSearchText(searchText);
        navigateToCurrentList(listener);
    }

    public void getBrowseItemModelAsync(int position, IBrowseItemModelRetrieveListener listener) {
        this.mNavigationPagesStore.getBrowseItemModelAsync(position, listener);
    }

    public void navigateToBrowseItem(BrowseIRItemModel browseIRItemModel) {
        if (browseIRItemModel != null) {
            if (browseIRItemModel.isDirectory()) {
                navigateToDirectory(browseIRItemModel.getKey());
            } else if (browseIRItemModel.isPlayable()) {
                playNavItemKey(browseIRItemModel.getKey());
            }
        }
    }

    public void navigateUp(IIRNavigationListener listener) {
        if (this.mBreadcrumbsKeeper.hasSearch()) {
            this.mBreadcrumbsKeeper.clearSearchText();
            this.mNavigationPagesStore.clear();
            clearTotalCountForCurrentList();
            navigateToCurrentList(listener);
            return;
        }
        navigateToDirectory(RadioNavigationUtil.INVALID_INT32_KEY);
    }

    public int getNavDepth() {
        return this.mBreadcrumbsKeeper.size();
    }

    private void prepareNavigation() {
        sendLoadingEvent();
        this.mNavigationPagesStore.clear();
    }

    private void sendLoadingEvent() {
        EventBus.getDefault().post(new ShowLoadingProgressEvent());
    }

    private void navigateToDirectory(final Long key) {
        Radio radio = NetRemoteManager.getInstance().getCurrentRadio();
        if (radio != null) {
            prepareNavigation();
            new Thread(new NavigateRunnable(key.longValue(), radio, new IIRNavigationListener() {
                public void onNavigationCompleted(EIRNavigationResult result) {
                    switch (AnonymousClass4.$SwitchMap$com$apps_lib$multiroom$browse_ir$model$EIRNavigationResult[result.ordinal()]) {
                        case 1:
                        case 2:
                            if (!key.equals(RadioNavigationUtil.INVALID_INT32_KEY)) {
                                BrowseIRManager.this.mBreadcrumbsKeeper.addToBreadcrumbs(key.longValue());
                                break;
                            } else {
                                BrowseIRManager.this.mBreadcrumbsKeeper.pop();
                                break;
                            }
                    }
                    EventBus.getDefault().post(new NavigationResultEvent(result));
                }
            })).start();
        }
    }

    private void playNavItemKey(Long key) {
        Radio radio = NetRemoteManager.getInstance().getCurrentRadio();
        if (radio != null) {
            RadioNodeUtil.setNodeToRadioAsync(radio, new NodeNavActionSelectItem(key), new RadioNodeUtil.INodeSetResultListener() {
                public void onNodeSetResult(boolean success) {
                    if (success) {
                        EventBus.getDefault().post(new PlayStationEvent());
                    }
                }
            });
        }
    }

    /* access modifiers changed from: package-private */
    public void retrieveFirstPageSync(Radio radio) {
        new NavPageRetrieverRunnable(-1, radio, new NavPageRetrieverRunnable.INavPageRetrieverListener() {
            public void onNavPageRetrieved(List<BaseNavList.ListItem> listItems) {
                BrowseIRManager.this.addNavListToStore(0, listItems);
            }
        }).run();
    }

    /* access modifiers changed from: package-private */
    public boolean retrieveTotalNumberOfItemsFromCurrentListSync(Radio radio) {
        NodeNavNumItems nodeNumItems = (NodeNavNumItems) radio.getNodeSyncGetter(NodeNavNumItems.class).get();
        if (nodeNumItems == null) {
            clearTotalCountForCurrentList();
            return false;
        }
        int totalNumber = nodeNumItems.getValue().intValue();
        if (totalNumber == -1) {
            clearTotalCountForCurrentList();
            return false;
        }
        this.mTotalCountForCurrentList = totalNumber;
        return true;
    }

    public void onSpeakerConnected(Radio radio) {
        String udn = radio.getUDN();
        if (!udn.equals(this.mUdnOfLastConnectedDevice)) {
            this.mBreadcrumbsKeeper.clear();
            this.mUdnOfLastConnectedDevice = udn;
        }
    }

    /* access modifiers changed from: private */
    public void addNavListToStore(int pagePosition, List<BaseNavList.ListItem> listItems) {
        this.mNavigationPagesStore.addNavListToStore(pagePosition, listItems);
    }

    @Subscribe
    public void onModeChanged(ModeChangedEvent event) {
        this.mNavigationPagesStore.clear();
        this.mBreadcrumbsKeeper.clear();
    }

    /* renamed from: com.apps_lib.multiroom.browse_ir.model.BrowseIRManager$4  reason: invalid class name */
    static /* synthetic */ class AnonymousClass4 {
        static final /* synthetic */ int[] $SwitchMap$com$apps_lib$multiroom$browse_ir$model$EIRNavigationResult = new int[EIRNavigationResult.values().length];

        static {
            $SwitchMap$com$frontier_silicon$components$connection$ConnectionState = new int[ConnectionState.values().length];
            try {
                $SwitchMap$com$frontier_silicon$components$connection$ConnectionState[ConnectionState.DISCONNECTED.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$com$frontier_silicon$components$connection$ConnectionState[ConnectionState.INVALID_SESSION.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$com$frontier_silicon$components$connection$ConnectionState[ConnectionState.NO_WIFI_OR_ETHERNET.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                $SwitchMap$com$frontier_silicon$components$connection$ConnectionState[ConnectionState.CONNECTED_TO_RADIO.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
            try {
                $SwitchMap$com$apps_lib$multiroom$browse_ir$model$EIRNavigationResult[EIRNavigationResult.Success.ordinal()] = 1;
            } catch (NoSuchFieldError e5) {
            }
            try {
                $SwitchMap$com$apps_lib$multiroom$browse_ir$model$EIRNavigationResult[EIRNavigationResult.TotalItemsNotRetrieved.ordinal()] = 2;
            } catch (NoSuchFieldError e6) {
            }
        }
    }

    public void onStateUpdate(ConnectionState newState) {
        switch (newState) {
            case DISCONNECTED:
            case INVALID_SESSION:
            case NO_WIFI_OR_ETHERNET:
            case CONNECTED_TO_RADIO:
                this.mNavigationPagesStore.clear();
                return;
            default:
                return;
        }
    }

    private void clearTotalCountForCurrentList() {
        this.mTotalCountForCurrentList = 0;
    }
}
