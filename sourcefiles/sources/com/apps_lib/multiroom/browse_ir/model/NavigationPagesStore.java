package com.apps_lib.multiroom.browse_ir.model;

import com.frontier_silicon.NetRemoteLib.Node.BaseNavList;
import com.frontier_silicon.components.common.FsComponentsConfig;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class NavigationPagesStore {
    public static final int DEFAULT_START_KEY_ID = -1;
    private final int KEEP_ALIVE_TIME = 1;
    private final TimeUnit KEEP_ALIVE_TIME_UNIT = TimeUnit.SECONDS;
    private final int corePoolSize = 0;
    private BlockingQueue<Runnable> mNavigationRunnablesQueue = new LinkedBlockingQueue(1000);
    private Map<Integer, NavigationPageModel> mPagesMap = new HashMap();
    private Boolean mSearchItemWasFound = null;
    private ExecutorService mThreadPoolExecutor = new ThreadPoolExecutor(0, 1, 1, this.KEEP_ALIVE_TIME_UNIT, this.mNavigationRunnablesQueue, new RejectedExecutionHandler() {
        public void rejectedExecution(Runnable runnable, ThreadPoolExecutor threadPoolExecutor) {
            FsLogger.log("NavigationPagesStore: thread execution was rejected", LogLevel.Error);
        }
    });
    private final int maxPoolSize = 1;

    NavigationPagesStore() {
    }

    public void getBrowseItemModelAsync(int browsePosition, IBrowseItemModelRetrieveListener listener) {
        NavigationPageModel pageModel;
        int positionOfNavigationPage = getPositionOfNavigationPage(browsePosition);
        int positionOfBrowseItemInNavigationPage = getPositionOfBrowseItemInNavigationPage(browsePosition);
        synchronized (this) {
            if (!this.mPagesMap.containsKey(Integer.valueOf(positionOfNavigationPage))) {
                this.mPagesMap.put(Integer.valueOf(positionOfNavigationPage), new NavigationPageModel(browsePosition - 1, this.mThreadPoolExecutor));
            }
            pageModel = this.mPagesMap.get(Integer.valueOf(positionOfNavigationPage));
        }
        pageModel.getBrowseItemModelAsync(positionOfBrowseItemInNavigationPage, listener);
    }

    public void addNavListToStore(int pagePosition, List<BaseNavList.ListItem> listItems) {
        NavigationPageModel pageModel = new NavigationPageModel(pagePosition - 1, listItems, this.mThreadPoolExecutor);
        synchronized (this) {
            this.mPagesMap.put(Integer.valueOf(pagePosition), pageModel);
        }
    }

    public boolean searchItemWasFound() {
        NavigationPageModel navigationPageModel;
        if (this.mSearchItemWasFound != null) {
            return this.mSearchItemWasFound.booleanValue();
        }
        synchronized (this) {
            navigationPageModel = this.mPagesMap.get(0);
        }
        if (navigationPageModel != null) {
            this.mSearchItemWasFound = Boolean.valueOf(navigationPageModel.searchItemWasFound);
        }
        if (this.mSearchItemWasFound != null) {
            return this.mSearchItemWasFound.booleanValue();
        }
        return false;
    }

    public synchronized void clear() {
        for (Integer key : this.mPagesMap.keySet()) {
            this.mPagesMap.get(key).dispose();
        }
        this.mPagesMap.clear();
        this.mNavigationRunnablesQueue.clear();
        this.mSearchItemWasFound = null;
    }

    private int getPositionOfNavigationPage(int browseItemPosition) {
        int pagePosition = (int) Math.floor((double) (getBrowseItemPositionIncludingSearchPresence(browseItemPosition) / FsComponentsConfig.MAX_NAV_LIST_ITEMS));
        FsLogger.log("Page position " + pagePosition + " for browse item " + browseItemPosition, LogLevel.Info);
        return pagePosition;
    }

    private int getPositionOfBrowseItemInNavigationPage(int browseItemPosition) {
        int positionOfBrowseItemInNavigationPage = getBrowseItemPositionIncludingSearchPresence(browseItemPosition) % FsComponentsConfig.MAX_NAV_LIST_ITEMS;
        FsLogger.log("Adjusted item position " + positionOfBrowseItemInNavigationPage + " for browse item " + browseItemPosition, LogLevel.Info);
        return positionOfBrowseItemInNavigationPage;
    }

    private int getBrowseItemPositionIncludingSearchPresence(int browseItemPosition) {
        if (!searchItemWasFound() || browseItemPosition <= FsComponentsConfig.MAX_NAV_LIST_ITEMS - 2) {
            return browseItemPosition;
        }
        return browseItemPosition + 1;
    }

    public synchronized boolean isEmpty() {
        return this.mPagesMap.isEmpty();
    }
}
