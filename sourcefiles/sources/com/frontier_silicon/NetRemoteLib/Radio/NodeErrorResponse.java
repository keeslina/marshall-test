package com.frontier_silicon.NetRemoteLib.Radio;

import com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse;

public class NodeErrorResponse extends ErrorResponse {
    public NodeErrorResponse(boolean success, ErrorResponse.ErrorCode error, ErrorResponse.FSStatusCode fsStatus, TransportErrorDetail transport) {
        super(success, fsStatus, transport);
        this.Error = error;
    }

    public boolean getOverallSuccess() {
        return this.Error == ErrorResponse.ErrorCode.OK;
    }

    public ErrorResponse.ErrorCode getErrorCode() {
        return this.Error;
    }
}
