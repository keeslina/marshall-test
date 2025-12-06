package com.apps_lib.multiroom.browse_ir.model;

import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.RadioNavigationUtil;

public class NavigateRunnable implements Runnable {
    private long mKey;
    private IIRNavigationListener mListener;
    private Radio mRadio;

    public NavigateRunnable(long key, Radio radio, IIRNavigationListener listener) {
        this.mKey = key;
        this.mRadio = radio;
        this.mListener = listener;
    }

    public void run() {
        boolean result;
        if (this.mKey == RadioNavigationUtil.INVALID_INT32_KEY.longValue()) {
            result = RadioNavigationUtil.getInstance().navigateUp(this.mRadio);
        } else {
            result = RadioNavigationUtil.getInstance().navigateNavItem(this.mRadio, this.mKey);
        }
        if (!result) {
            notifyError();
        }
        BrowseIRManager.getInstance().retrieveFirstPageSync(this.mRadio);
        boolean result2 = BrowseIRManager.getInstance().retrieveTotalNumberOfItemsFromCurrentListSync(this.mRadio);
        if (this.mListener != null) {
            this.mListener.onNavigationCompleted(result2 ? EIRNavigationResult.Success : EIRNavigationResult.TotalItemsNotRetrieved);
        }
        dispose();
    }

    private void dispose() {
        this.mRadio = null;
        this.mListener = null;
    }

    private void notifyError() {
        if (this.mListener != null) {
            this.mListener.onNavigationCompleted(EIRNavigationResult.NavigationFailed);
        }
    }
}
