package com.zoundindustries.marshall.browse_ir;

import android.app.Activity;
import android.databinding.ObservableBoolean;
import com.apps_lib.multiroom.browse_ir.BrowseIRAdapter;
import com.apps_lib.multiroom.browse_ir.events.NavigationResultEvent;
import com.apps_lib.multiroom.browse_ir.events.ShowLoadingProgressEvent;
import com.apps_lib.multiroom.browse_ir.model.BrowseIRManager;
import com.apps_lib.multiroom.browse_ir.model.EIRNavigationResult;
import com.apps_lib.multiroom.browse_ir.model.IIRNavigationListener;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

public class BrowseIRViewModel implements IIRNavigationListener {
    public ObservableBoolean backButtonIsEnabled = new ObservableBoolean(false);
    private Activity mActivity;
    private BrowseIRAdapter mAdapter;
    private volatile boolean mIsSearching = false;
    public ObservableBoolean showError = new ObservableBoolean(false);
    public ObservableBoolean showList = new ObservableBoolean(false);
    public ObservableBoolean showLoadingProgress = new ObservableBoolean(false);

    public BrowseIRViewModel(Activity activity) {
        this.mActivity = activity;
    }

    public void onStart(BrowseIRAdapter adapter) {
        this.mAdapter = adapter;
        EventBus.getDefault().register(this);
        BrowseIRManager.getInstance().navigateToCurrentList(this);
    }

    public void onStop() {
        EventBus.getDefault().unregister(this);
    }

    public boolean tryNavigateUp() {
        if (BrowseIRManager.getInstance().getNavDepth() <= 0) {
            return false;
        }
        BrowseIRManager.getInstance().navigateUp(this);
        return true;
    }

    public void onSearchInitiated() {
        this.showList.set(false);
    }

    public void onSearchCancelled() {
        this.showList.set(true);
    }

    public void search(String searchText) {
        this.mIsSearching = true;
        BrowseIRManager.getInstance().search(searchText, this);
    }

    public void dispose() {
        this.mActivity = null;
    }

    public void onNavigationCompleted(final EIRNavigationResult result) {
        if (this.mActivity != null && !this.mActivity.isFinishing()) {
            this.mActivity.runOnUiThread(new Runnable() {
                public void run() {
                    BrowseIRViewModel.this.onNavigationImpl(result);
                }
            });
        }
        this.mIsSearching = false;
    }

    /* access modifiers changed from: private */
    public void onNavigationImpl(EIRNavigationResult result) {
        this.showLoadingProgress.set(false);
        this.backButtonIsEnabled.set(true);
        if (result == EIRNavigationResult.Success) {
            this.showList.set(true);
            this.showError.set(false);
            this.mAdapter.notifyDataSetChanged();
            return;
        }
        this.showList.set(false);
        this.showError.set(true);
    }

    @Subscribe
    public void onShowLoadingProgress(ShowLoadingProgressEvent event) {
        if (this.mActivity != null && !this.mActivity.isFinishing()) {
            this.mActivity.runOnUiThread(new Runnable() {
                public void run() {
                    BrowseIRViewModel.this.showLoadingScreen();
                }
            });
        }
    }

    @Subscribe
    public void onNavigatioResult(final NavigationResultEvent event) {
        if (this.mActivity != null && !this.mActivity.isFinishing()) {
            this.mActivity.runOnUiThread(new Runnable() {
                public void run() {
                    BrowseIRViewModel.this.onNavigationImpl(event.result);
                }
            });
        }
    }

    /* access modifiers changed from: private */
    public void showLoadingScreen() {
        this.showLoadingProgress.set(true);
        this.backButtonIsEnabled.set(false);
        this.showList.set(false);
        this.showError.set(false);
    }

    public boolean isSearchRunning() {
        return this.mIsSearching;
    }
}
