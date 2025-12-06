package com.frontier_silicon.NetRemoteLib.Radio;

import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Radio.TransportErrorDetail;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.io.IOException;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import okhttp3.Request;
import okhttp3.Response;

class XmlSyncNodeRequest {
    XmlSyncNodeRequest() {
    }

    /* access modifiers changed from: package-private */
    public XmlSyncNodeResponse doRequest(String requestURL, boolean connectionRequest, RadioHttp radioHttp) {
        XmlSyncNodeResponse xmlSyncNodeResponse = new XmlSyncNodeResponse();
        try {
            Response response = NetRemote.getOkHttpClient().newCall(new Request.Builder().url(requestURL).build()).execute();
            if (response.isSuccessful()) {
                String content = response.body().string();
                response.close();
                RadioHttpUtil.sendToLog(requestURL, content);
                xmlSyncNodeResponse.document = RadioHttpUtil.getDocument(content);
                if (xmlSyncNodeResponse.document == null) {
                    xmlSyncNodeResponse.errorResponse = RadioHttpUtil.getParseError(connectionRequest);
                }
            } else {
                int code = response.code();
                NetRemote.log(LogLevel.Error, "Request error for " + requestURL + ", code " + code);
                xmlSyncNodeResponse.errorResponse = RadioHttpUtil.getErrorBasedOnHttpCode(code, connectionRequest);
                if (xmlSyncNodeResponse.errorResponse.Transport.Error == TransportErrorDetail.ErrorCode.PinError) {
                    radioHttp.setInvalidPIN(true);
                }
            }
        } catch (SocketTimeoutException e) {
            ThrowableExtension.printStackTrace(e);
            NetRemote.log(LogLevel.Error, "Request error: " + e + " " + requestURL);
            xmlSyncNodeResponse.errorResponse = RadioHttpUtil.getTimeoutError(connectionRequest, radioHttp);
        } catch (SocketException e2) {
            ThrowableExtension.printStackTrace(e2);
            NetRemote.log(LogLevel.Error, "Request error: " + e2 + " " + requestURL);
            xmlSyncNodeResponse.errorResponse = RadioHttpUtil.getNetworkError(connectionRequest, radioHttp);
        } catch (IOException e3) {
            ThrowableExtension.printStackTrace(e3);
            NetRemote.log(LogLevel.Error, "Request error: " + e3 + " " + requestURL);
            xmlSyncNodeResponse.errorResponse = RadioHttpUtil.getGenericError(connectionRequest);
        }
        return xmlSyncNodeResponse;
    }
}
