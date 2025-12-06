package com.frontier_silicon.components.common.nodeCommunication;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeList;
import com.frontier_silicon.NetRemoteLib.Node.NodeListItem;
import com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.IGetNodeCallback;
import com.frontier_silicon.NetRemoteLib.Radio.NodeErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import java.util.ArrayList;
import java.util.List;

public class ListNodeCallback implements IGetNodeCallback {
    private static final int MAX_GET_LIST_NODE_ITEMS = 30;
    private static final int MAX_NAV_STACK_DEPTH = 20;
    private static final int NUM_ALL_LIST_ITEMS = -1;
    private NodeList listNode;
    private int mCurrentStackDepth = 0;
    private boolean mIsListComplete = false;
    private IListNodeListener mListener;
    private int mMaxItems;
    private Class mNodeClass;
    private Radio mRadio;
    private List<NodeListItem> mResultList = new ArrayList();
    private int mStartKey;
    private boolean mSynchronous;

    public ListNodeCallback(Radio radio, Class nodeClass, int startKey, int maxItems, boolean synchronous, IListNodeListener listener) {
        this.mRadio = radio;
        this.mNodeClass = nodeClass;
        this.mStartKey = startKey;
        this.mMaxItems = maxItems;
        this.mSynchronous = synchronous;
        this.mListener = listener;
    }

    public void startRetrieve() {
        String startKey = Integer.toString(this.mStartKey);
        int maxItemsToGetPerRequest = 30;
        if (this.mMaxItems < 30) {
            maxItemsToGetPerRequest = this.mMaxItems;
        }
        this.mRadio.getListNode(this.mNodeClass, startKey, maxItemsToGetPerRequest, this.mSynchronous, this);
        if (this.mSynchronous) {
            while (!this.mIsListComplete && this.mRadio != null) {
                this.mRadio.getListNodeNext(this.listNode, 30, this.mSynchronous, this);
            }
        }
    }

    public void getNodeResult(NodeInfo node) {
        this.listNode = (NodeList) node;
        if (this.listNode != null) {
            this.mResultList.addAll(this.listNode.getItems());
        }
        this.mCurrentStackDepth++;
        if (this.listNode == null || this.listNode.IsEndOfList() || this.listNode.Size() == 0 || ((this.mResultList.size() >= this.mMaxItems && this.mMaxItems != -1) || this.mCurrentStackDepth >= 20)) {
            this.mIsListComplete = this.listNode == null || this.listNode.IsEndOfList() || this.listNode.Size() == 0;
            notifyListenerOnComplete(true, this.mIsListComplete);
            dispose();
        } else if (!this.mSynchronous) {
            this.mRadio.getListNodeNext(this.listNode, 30, this.mSynchronous, this);
        }
    }

    public void getNodeError(Class nodeType, NodeErrorResponse error) {
        boolean success = false;
        if (error.getFSStatus() == ErrorResponse.FSStatusCode.FS_LIST_END) {
            success = true;
        }
        notifyListenerOnComplete(success, false);
        dispose();
    }

    private void notifyListenerOnComplete(boolean success, boolean isListComplete) {
        if (this.mListener == null) {
            return;
        }
        if (success) {
            this.mListener.onListNodeResult(this.mResultList, isListComplete);
        } else {
            this.mListener.onListNodeResult((List) null, isListComplete);
        }
    }

    private void dispose() {
        this.mRadio = null;
        this.mResultList = null;
        this.mListener = null;
    }
}
