package com.apps_lib.multiroom.browse_ir.model;

import com.apps_lib.multiroom.browse_ir.model.NavPageRetrieverRunnable;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Node.BaseNavList;
import com.frontier_silicon.NetRemoteLib.Node.NodeListItem;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.NetRemoteManager;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;

public class NavigationPageModel {
    public List<BrowseIRItemModel> browseIRItemModels;
    /* access modifiers changed from: private */
    public boolean isDisposed = false;
    private boolean itemsWereRetrieved = false;
    private ExecutorService mExecutorService;
    private final Object mLock = new Object();
    private final int maxNumberOfRetries = 2;
    private int numberOfRetries = 0;
    private Queue<BrowseItemWaitingInfo> queueOfListeners = new ConcurrentLinkedQueue();
    public boolean searchItemWasFound = false;
    public int startIndex;

    public NavigationPageModel(int key, ExecutorService executorService) {
        this.startIndex = key;
        this.mExecutorService = executorService;
        this.browseIRItemModels = new ArrayList();
        startRetrievingNavigationPage();
    }

    public NavigationPageModel(int key, List<BaseNavList.ListItem> listItems, ExecutorService executorService) {
        this.startIndex = key;
        this.mExecutorService = executorService;
        this.browseIRItemModels = new ArrayList();
        parseNavList(listItems);
    }

    public void getBrowseItemModelAsync(int position, IBrowseItemModelRetrieveListener listener) {
        if (!this.itemsWereRetrieved) {
            addListenerToQueue(position, listener);
        } else if (position < this.browseIRItemModels.size()) {
            listener.onBrowseItemModelRetrieved(this.browseIRItemModels.get(position));
        } else if (this.numberOfRetries < 2) {
            FsLogger.log("Requested BrowseItem is not existent. page " + this.startIndex + ", position. Restarting retrieval" + position, LogLevel.Error);
            addListenerToQueue(position, listener);
            this.numberOfRetries++;
            startRetrievingNavigationPage();
        } else {
            listener.onBrowseItemModelRetrieved((BrowseIRItemModel) null);
        }
    }

    public void dispose() {
        synchronized (this.mLock) {
            this.isDisposed = true;
            this.queueOfListeners.clear();
            this.browseIRItemModels.clear();
            this.mExecutorService = null;
        }
    }

    private void addListenerToQueue(int position, IBrowseItemModelRetrieveListener listener) {
        BrowseItemWaitingInfo browseItemWaitingInfo = new BrowseItemWaitingInfo(position, listener);
        synchronized (this.mLock) {
            this.queueOfListeners.add(browseItemWaitingInfo);
        }
    }

    private void startRetrievingNavigationPage() {
        Radio radio = NetRemoteManager.getInstance().getCurrentRadio();
        if (radio != null) {
            NavPageRetrieverRunnable runnable = new NavPageRetrieverRunnable(this.startIndex, radio, new NavPageRetrieverRunnable.INavPageRetrieverListener() {
                public void onNavPageRetrieved(final List<BaseNavList.ListItem> listItems) {
                    NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                        public void run() {
                            if (!NavigationPageModel.this.isDisposed) {
                                NavigationPageModel.this.parseNavList(listItems);
                            }
                        }
                    }, true);
                }
            });
            FsLogger.log("adding navigation runnable " + this.startIndex, LogLevel.Info);
            this.mExecutorService.submit(runnable);
        }
    }

    /* access modifiers changed from: private */
    public void parseNavList(List<BaseNavList.ListItem> navList) {
        for (BaseNavList.ListItem listItem : navList) {
            if (listItem.getType() == NodeListItem.FieldType.SearchDirectory) {
                this.searchItemWasFound = true;
            } else {
                this.browseIRItemModels.add(new BrowseIRItemModel(listItem));
            }
        }
        this.itemsWereRetrieved = true;
        notifyAllListenersFromQueue();
    }

    private void notifyAllListenersFromQueue() {
        synchronized (this.mLock) {
            while (this.queueOfListeners.peek() != null) {
                BrowseItemWaitingInfo waitingInfo = this.queueOfListeners.poll();
                getBrowseItemModelAsync(waitingInfo.position, waitingInfo.listener);
                waitingInfo.listener = null;
            }
        }
    }

    private class BrowseItemWaitingInfo {
        IBrowseItemModelRetrieveListener listener;
        int position;

        BrowseItemWaitingInfo(int position2, IBrowseItemModelRetrieveListener listener2) {
            this.position = position2;
            this.listener = listener2;
        }
    }
}
