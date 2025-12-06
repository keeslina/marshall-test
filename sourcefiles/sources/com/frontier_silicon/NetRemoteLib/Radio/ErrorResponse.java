package com.frontier_silicon.NetRemoteLib.Radio;

public class ErrorResponse {
    ErrorCode Error;
    FSStatusCode FSStatus = null;
    boolean Success = false;
    TransportErrorDetail Transport = null;

    public enum ErrorCode {
        OK,
        NetworkTimeout,
        InvalidSession,
        UnsupportedOperation,
        Error,
        NodeIsReadOnly,
        InvalidValue,
        NotConnected,
        NetworkProblem,
        ParseError,
        EndOfList,
        FS_Error,
        AlreadyConnected
    }

    public enum FSStatusCode {
        FS_OK,
        FS_FAIL,
        FS_PACKET_BAD,
        FS_NODE_DOES_NOT_EXIST,
        FS_ITEM_DOES_NOT_EXIST,
        FS_TIMEOUT,
        FS_LIST_END,
        FS_NODE_BLOCKED,
        FS_PARSE_FAIL
    }

    public boolean getOverallSuccess() {
        return this.Success;
    }

    public FSStatusCode getFSStatus() {
        return this.FSStatus;
    }

    public TransportErrorDetail getTransportDetail() {
        return this.Transport;
    }

    public boolean isUnderlyingConnectionFatallyErrored() {
        return this.Transport != null && this.Transport.isUnderlyingConnectionFatallyErrored();
    }

    public ErrorResponse(boolean success, FSStatusCode fsStatus, TransportErrorDetail transport) {
        this.Success = success;
        this.FSStatus = fsStatus;
        this.Transport = transport;
    }

    public ErrorResponse(boolean success, TransportErrorDetail transport) {
        this.Success = success;
        this.Transport = transport;
    }

    public String toString() {
        if (this.Success) {
            return "Operation Successful";
        }
        String result = "" + "OverallSuccess = " + getOverallSuccess();
        if (this.FSStatus != null) {
            if (result.length() > 0) {
                result = result + ", ";
            }
            result = result + "FSStatus = " + this.FSStatus.toString();
        }
        if (this.Transport != null) {
            if (result.length() > 0) {
                result = result + ", ";
            }
            result = result + "Transport status = " + this.Transport.toString();
        }
        return "Error (" + result + ")";
    }
}
