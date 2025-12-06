package com.frontier_silicon.NetRemoteLib.Discovery.scanner;

import com.frontier_silicon.NetRemoteLib.Discovery.DeviceRecord;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Radio.RadioHttpUtil;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.io.IOException;
import java.net.SocketTimeoutException;
import okhttp3.Request;
import okhttp3.Response;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

class FsapiLocationRetrieverRunnable implements Runnable {
    private DeviceRecord mDeviceRecord;
    private String mDeviceUrl;
    private IFsapiLocationRetrieverListener mListener;

    FsapiLocationRetrieverRunnable(String deviceUrl, DeviceRecord deviceRecord, IFsapiLocationRetrieverListener listener) {
        this.mDeviceUrl = deviceUrl;
        this.mDeviceRecord = deviceRecord;
        this.mListener = listener;
    }

    public void run() {
        if (this.mDeviceRecord.fsApiLocation != null) {
            dispose();
            return;
        }
        Document document = getResponse();
        if (this.mDeviceRecord.fsApiLocation != null) {
            dispose();
            return;
        }
        parse(document);
        dispose();
    }

    private void parse(Document document) {
        if (document == null) {
            dispose();
            return;
        }
        NodeList nodes = document.getElementsByTagName("webfsapi");
        if (nodes.getLength() > 0) {
            this.mDeviceRecord.fsApiLocation = nodes.item(0).getTextContent();
            if (this.mListener != null) {
                this.mListener.onFsapiLocationRetrieved(this.mDeviceRecord);
            }
        }
    }

    private Document getResponse() {
        NetRemote.log(LogLevel.Info, "Requesting: " + this.mDeviceUrl);
        try {
            Response response = NetRemote.getOkHttpClient().newCall(new Request.Builder().url(this.mDeviceUrl).build()).execute();
            if (response.isSuccessful()) {
                NetRemote.log(LogLevel.Info, "Response from " + this.mDeviceUrl);
                Document document = RadioHttpUtil.getDocument(response.body().byteStream());
                response.close();
                return document;
            }
            NetRemote.log(LogLevel.Error, "Request error at: " + this.mDeviceUrl + ", code :" + response.code());
            return null;
        } catch (SocketTimeoutException e) {
            ThrowableExtension.printStackTrace(e);
            NetRemote.log(LogLevel.Error, "Request error: " + e + " " + this.mDeviceUrl);
            return null;
        } catch (IOException e2) {
            ThrowableExtension.printStackTrace(e2);
            NetRemote.log(LogLevel.Error, "Request error: " + e2 + " " + this.mDeviceUrl);
            return null;
        }
    }

    /* access modifiers changed from: package-private */
    public void dispose() {
        this.mDeviceUrl = null;
        this.mDeviceRecord = null;
        this.mListener = null;
    }
}
