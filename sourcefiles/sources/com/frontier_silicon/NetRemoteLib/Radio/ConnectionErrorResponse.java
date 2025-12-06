package com.frontier_silicon.NetRemoteLib.Radio;

import com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse;

public class ConnectionErrorResponse extends ErrorResponse {
    public ConnectionErrorResponse(boolean success, ErrorResponse.ErrorCode error, ErrorResponse.FSStatusCode fsStatus, TransportErrorDetail transport) {
        super(success, fsStatus, transport);
        this.Error = error;
    }

    public ConnectionErrorResponse(boolean success, ErrorResponse.ErrorCode error, TransportErrorDetail transport) {
        super(success, transport);
        this.Error = error;
    }

    public boolean getOverallSuccess() {
        return this.Error == ErrorResponse.ErrorCode.OK;
    }

    public ErrorResponse.ErrorCode getErrorCode() {
        return this.Error;
    }
}
