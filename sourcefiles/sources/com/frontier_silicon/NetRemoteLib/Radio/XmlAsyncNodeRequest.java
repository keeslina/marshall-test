package com.frontier_silicon.NetRemoteLib.Radio;

import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Radio.TransportErrorDetail;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.io.IOException;
import java.net.SocketTimeoutException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Request;
import okhttp3.Response;
import org.w3c.dom.Document;

class XmlAsyncNodeRequest {
    XmlAsyncNodeRequest() {
    }

    /* access modifiers changed from: package-private */
    public void enqueue(String requestURL, boolean connectionRequest, RadioHttp radioHttp, IXmlAsyncNodeResponse callback) {
        final String str = requestURL;
        final boolean z = connectionRequest;
        final RadioHttp radioHttp2 = radioHttp;
        final IXmlAsyncNodeResponse iXmlAsyncNodeResponse = callback;
        NetRemote.getOkHttpClient().newCall(new Request.Builder().url(requestURL).build()).enqueue(new Callback() {
            public void onFailure(Call call, IOException e) {
                ErrorResponse errorResponse;
                ThrowableExtension.printStackTrace(e);
                NetRemote.log(LogLevel.Error, "Request error: " + e + " " + str);
                if (e instanceof SocketTimeoutException) {
                    errorResponse = RadioHttpUtil.getTimeoutError(z, radioHttp2);
                } else {
                    errorResponse = RadioHttpUtil.getGenericError(z);
                }
                iXmlAsyncNodeResponse.onErrorResponse(errorResponse);
            }

            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String content = response.body().string();
                    response.close();
                    RadioHttpUtil.sendToLog(str, content);
                    Document document = RadioHttpUtil.getDocument(content);
                    if (document != null) {
                        iXmlAsyncNodeResponse.onResponse(document);
                    } else {
                        iXmlAsyncNodeResponse.onErrorResponse(RadioHttpUtil.getParseError(z));
                    }
                } else {
                    int code = response.code();
                    NetRemote.log(LogLevel.Error, "Request error for " + str + ", code " + code);
                    ErrorResponse errorResponse = RadioHttpUtil.getErrorBasedOnHttpCode(code, z);
                    if (errorResponse.Transport.Error == TransportErrorDetail.ErrorCode.PinError) {
                        radioHttp2.setInvalidPIN(true);
                    }
                    iXmlAsyncNodeResponse.onErrorResponse(errorResponse);
                }
            }
        });
    }
}
