package com.apps_lib.multiroom.browse_ir.model;

import com.frontier_silicon.NetRemoteLib.Node.BaseNavList;
import com.frontier_silicon.NetRemoteLib.Node.BaseNavStatus;
import com.frontier_silicon.NetRemoteLib.Node.NodeNavStatus;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.RadioNavigationUtil;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import java.util.ArrayList;
import java.util.List;

class NavPageRetrieverRunnable implements Runnable {
    private INavPageRetrieverListener mListener;
    private Radio mRadio;
    private int mStartIndex;

    interface INavPageRetrieverListener {
        void onNavPageRetrieved(List<BaseNavList.ListItem> list);
    }

    NavPageRetrieverRunnable(int startIndex, Radio radio, INavPageRetrieverListener listener) {
        this.mStartIndex = startIndex;
        this.mRadio = radio;
        this.mListener = listener;
    }

    public void run() {
        FsLogger.log("navigation runnable started " + this.mStartIndex, LogLevel.Info);
        ArrayList<BaseNavList.ListItem> navList = new ArrayList<>();
        NodeNavStatus statusNode = RadioNavigationUtil.enableNavigation(this.mRadio);
        if (statusNode == null || statusNode.getValueEnum() == BaseNavStatus.Ord.FAIL || statusNode.getValueEnum() == BaseNavStatus.Ord.FATAL_ERR) {
            sendNavListToListener(navList);
            dispose();
            return;
        }
        List<BaseNavList.ListItem> returnedNavList = RadioNavigationUtil.getInstance().getNavList(this.mRadio, "" + this.mStartIndex, true);
        if (returnedNavList != null) {
            navList.addAll(returnedNavList);
        }
        sendNavListToListener(navList);
        dispose();
    }

    private void sendNavListToListener(List<BaseNavList.ListItem> listItems) {
        if (this.mListener != null) {
            this.mListener.onNavPageRetrieved(listItems);
        }
    }

    private void dispose() {
        this.mRadio = null;
        this.mListener = null;
    }
}
