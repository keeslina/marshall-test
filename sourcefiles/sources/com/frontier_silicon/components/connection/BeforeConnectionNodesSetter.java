package com.frontier_silicon.components.connection;

import android.os.Build;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysInfoControllerName;
import com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.ISetNodeCallback;
import com.frontier_silicon.NetRemoteLib.Radio.NodeErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.RadioNodeUtil;

public class BeforeConnectionNodesSetter {
    public void setNeededNodes(Radio radio, boolean synchronous, final RadioNodeUtil.INodeSetResultListener listener) {
        radio.setNode(new NodeSysInfoControllerName(getNameOfCurrentPhone()), synchronous, new ISetNodeCallback() {
            public void setNodeSuccess(NodeInfo node) {
                BeforeConnectionNodesSetter.this.callListener(listener, true);
            }

            public void setNodeError(NodeInfo node, NodeErrorResponse error) {
                BeforeConnectionNodesSetter.this.callListener(listener, error.getErrorCode() != ErrorResponse.ErrorCode.NetworkTimeout);
            }
        });
    }

    private String getNameOfCurrentPhone() {
        String nameOfPhone = Build.MODEL;
        if (nameOfPhone == null || nameOfPhone.length() < 128) {
            return nameOfPhone;
        }
        return nameOfPhone.substring(0, 126);
    }

    /* access modifiers changed from: package-private */
    public void callListener(RadioNodeUtil.INodeSetResultListener listener, boolean result) {
        if (listener != null) {
            listener.onNodeSetResult(result);
        }
    }
}
