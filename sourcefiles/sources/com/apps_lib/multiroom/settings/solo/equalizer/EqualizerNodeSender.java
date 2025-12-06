package com.apps_lib.multiroom.settings.solo.equalizer;

import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.RadioNodeUtil;

public class EqualizerNodeSender {
    /* access modifiers changed from: private */
    public boolean mIsSendingNode;
    /* access modifiers changed from: private */
    public NodeInfo mNode;
    /* access modifiers changed from: private */
    public Radio mRadio;

    public void sendNode(Radio radio, NodeInfo nodeInfo) {
        if (this.mIsSendingNode) {
            this.mNode = nodeInfo;
            this.mRadio = radio;
            return;
        }
        this.mNode = null;
        this.mRadio = null;
        this.mIsSendingNode = true;
        RadioNodeUtil.setNodeToRadioAsync(radio, nodeInfo, new RadioNodeUtil.INodeSetResultListener() {
            public void onNodeSetResult(boolean success) {
                boolean unused = EqualizerNodeSender.this.mIsSendingNode = false;
                if (EqualizerNodeSender.this.mNode != null) {
                    EqualizerNodeSender.this.sendNode(EqualizerNodeSender.this.mRadio, EqualizerNodeSender.this.mNode);
                }
            }
        });
    }
}
