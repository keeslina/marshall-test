package com.apps_lib.multiroom.browse_ir.model;

import android.text.TextUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

class BreadcrumbsKeeper {
    private Stack<Long> mBreadCrumbs = new Stack<>();
    private Long[] mSearchNavigationPath = {2L, 2L};
    private String mSearchText = null;

    BreadcrumbsKeeper() {
    }

    /* access modifiers changed from: package-private */
    public synchronized List<Long> getBreadCrumbs() {
        return new ArrayList(this.mBreadCrumbs);
    }

    /* access modifiers changed from: package-private */
    public synchronized void addToBreadcrumbs(long key) {
        this.mBreadCrumbs.push(Long.valueOf(key));
    }

    /* access modifiers changed from: package-private */
    public synchronized void pop() {
        if (this.mBreadCrumbs.size() > 0) {
            this.mBreadCrumbs.pop();
        }
    }

    /* access modifiers changed from: package-private */
    public synchronized int size() {
        int size;
        if (hasSearch()) {
            size = 1;
        } else {
            size = this.mBreadCrumbs.size();
        }
        return size;
    }

    public synchronized void clear() {
        this.mBreadCrumbs.clear();
        this.mSearchText = null;
    }

    /* access modifiers changed from: package-private */
    public Long[] getSearchNavigationPath() {
        return this.mSearchNavigationPath;
    }

    /* access modifiers changed from: package-private */
    public void setSearchText(String searchText) {
        this.mSearchText = searchText;
    }

    /* access modifiers changed from: package-private */
    public String getSearchText() {
        return this.mSearchText;
    }

    /* access modifiers changed from: package-private */
    public void clearSearchText() {
        this.mSearchText = null;
    }

    /* access modifiers changed from: package-private */
    public boolean hasSearch() {
        return !TextUtils.isEmpty(this.mSearchText);
    }
}
