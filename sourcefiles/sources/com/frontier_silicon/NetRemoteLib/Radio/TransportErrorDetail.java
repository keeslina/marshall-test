package com.frontier_silicon.NetRemoteLib.Radio;

public class TransportErrorDetail {
    ErrorCode Error = null;
    boolean UnderlyingConnectionFatallyErrored = false;

    public enum ErrorCode {
        ConnectionError,
        ProtocolError,
        ParseError,
        PinError,
        IOProblem,
        InvalidSession,
        NotificationTimeout
    }

    public ErrorCode getErrorCode() {
        return this.Error;
    }

    public boolean isUnderlyingConnectionFatallyErrored() {
        return this.UnderlyingConnectionFatallyErrored;
    }

    TransportErrorDetail(ErrorCode errorCode, boolean fatal) {
        this.Error = errorCode;
        this.UnderlyingConnectionFatallyErrored = fatal;
    }

    public String toString() {
        String result = "" + "UnderlyingConnectionFatallyErrored = " + (isUnderlyingConnectionFatallyErrored() ? "true" : "false");
        if (getErrorCode() == null) {
            return result;
        }
        if (result.length() > 0) {
            result = result + ", ";
        }
        return result + "ErrorCode = " + getErrorCode().toString();
    }
}
