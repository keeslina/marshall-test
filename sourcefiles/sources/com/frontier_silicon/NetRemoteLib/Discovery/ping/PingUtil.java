package com.frontier_silicon.NetRemoteLib.Discovery.ping;

import com.frontier_silicon.NetRemoteLib.Discovery.DeviceRecord;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Node.NodeDefs;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysNetWlanMacAddress;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.NetRemoteLib.Radio.RadioHttp;
import com.frontier_silicon.NetRemoteLib.Radio.RadioHttpUtil;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import io.fabric.sdk.android.services.network.HttpRequest;
import java.io.IOException;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.MalformedURLException;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.URL;

public class PingUtil {
    private static final int RADIO_PING_RETRIES = 2;
    private static final int RADIO_PING_TIMEOUT_MS = 4000;
    private static final int RADIO_SECOND_PING_TIMEOUT_MS = 10000;

    public boolean isRadioAvailable(Radio radio) {
        return isLocationAvailable(radio.getDDXMLLocation());
    }

    public boolean isRadioAvailable(DeviceRecord record) {
        return isLocationAvailable(record.deviceInfoLocation);
    }

    public boolean isLocationAvailable(String url) {
        for (int i = 0; i < 2; i++) {
            if (i == 0 && pingSocket(url, RADIO_PING_TIMEOUT_MS)) {
                return true;
            }
            if (i == 1 && pingSocket(url, 10000)) {
                return true;
            }
        }
        return false;
    }

    private boolean pingSocket(String url, int timeout) {
        URL urlToPing = null;
        try {
            urlToPing = new URL(url);
        } catch (MalformedURLException e) {
            ThrowableExtension.printStackTrace(e);
        }
        int port = (urlToPing == null || urlToPing.getPort() == -1) ? 8080 : urlToPing.getPort();
        try {
            NetRemote.log(LogLevel.Info, "PingUtil: pinging " + urlToPing.getHost() + ":" + port);
            Socket socket = new Socket();
            socket.connect(new InetSocketAddress(urlToPing.getHost(), port), timeout);
            socket.close();
            return true;
        } catch (IOException e2) {
            ThrowableExtension.printStackTrace(e2);
            NetRemote.log(LogLevel.Info, "PingUtil: pinging " + urlToPing.getHost() + ":" + port + " not reachable");
            return false;
        }
    }

    public boolean ping(String url) {
        IOException e;
        NetRemote.log(1, LogLevel.Info, "PingUtil: pinging at " + url);
        try {
            HttpURLConnection httpConn = (HttpURLConnection) new URL(url).openConnection();
            try {
                httpConn.setConnectTimeout(RADIO_PING_TIMEOUT_MS);
                httpConn.setReadTimeout(RADIO_PING_TIMEOUT_MS);
                httpConn.setRequestProperty("Connection", "close");
                httpConn.setRequestMethod(HttpRequest.METHOD_HEAD);
                httpConn.connect();
                NetRemote.log(1, LogLevel.Info, "PingUtil: Response for " + url + " " + httpConn.getResponseCode());
                httpConn.disconnect();
                return true;
            } catch (SocketTimeoutException e2) {
                e = e2;
                NetRemote.log(1, LogLevel.Warning, "PingUtil: Failed PING at " + url + " - " + e.toString());
                httpConn.disconnect();
                return false;
            } catch (ConnectException e3) {
                e = e3;
                NetRemote.log(1, LogLevel.Warning, "PingUtil: Failed PING at " + url + " - " + e.toString());
                httpConn.disconnect();
                return false;
            } catch (IOException e4) {
                NetRemote.log(1, LogLevel.Warning, "PingUtil: Expected error when pinging IR speaker at " + url + " - " + e4.toString());
                httpConn.disconnect();
                return true;
            } catch (Exception e5) {
                NetRemote.log(1, LogLevel.Warning, "PingUtil: Failed to retrieve dd.xml for " + url + " - " + e5.toString());
                httpConn.disconnect();
                return false;
            } catch (Throwable th) {
                httpConn.disconnect();
                throw th;
            }
        } catch (Exception e6) {
            NetRemote.log(1, LogLevel.Warning, "PingUtil: Failed to open connection to dd.xml for " + url + " - " + e6.toString());
            return false;
        }
    }

    private String getNodeAdressForPing(Radio radio) {
        return RadioHttpUtil.formAccessUrl(((RadioHttp) radio).getApiBase(), radio.getPIN(), "GET/" + NodeDefs.Instance().GetNodeName(NodeSysNetWlanMacAddress.class), (String) null);
    }
}
