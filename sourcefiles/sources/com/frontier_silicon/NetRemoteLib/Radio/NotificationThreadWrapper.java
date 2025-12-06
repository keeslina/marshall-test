package com.frontier_silicon.NetRemoteLib.Radio;

import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Node.NodeDefs;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.utils.MutableBoolean;
import com.frontier_silicon.loggerlib.LogLevel;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

class NotificationThreadWrapper implements Runnable {
    private boolean Aborted = false;
    private Thread OurThread = null;
    private MutableBoolean Paused = new MutableBoolean(false);
    private final String mApiBase;
    private final String mPIN;
    private RadioHttp mRadio = null;
    private final String mSessionId;

    public synchronized void Cancel() {
        this.Aborted = true;
        if (this.OurThread != null) {
            NetRemote.log(8, LogLevel.Info, "Cancelling NetRemoteLib Notification Monitor.");
            this.Aborted = true;
            Resume();
            this.OurThread.interrupt();
            this.OurThread = null;
        }
    }

    public void Pause() {
        NetRemote.log(8, "Notification monitor pausing.");
        synchronized (this.Paused) {
            NetRemote.log(8, "Notification monitor paused.");
            this.Paused.setTrue();
            this.Paused.notify();
            NetRemote.log(8, "Notification monitor really paused.");
        }
    }

    public void Resume() {
        NetRemote.log(8, "Notification monitor resuming.");
        synchronized (this.Paused) {
            NetRemote.log(8, "Notification monitor resumed.");
            this.Paused.setFalse();
            this.Paused.notify();
            NetRemote.log(8, "Notification monitor really resumed.");
        }
    }

    private void CheckPaused() {
        synchronized (this.Paused) {
            while (this.Paused.getValue().booleanValue()) {
                try {
                    this.Paused.wait();
                } catch (InterruptedException e) {
                }
            }
        }
    }

    public NotificationThreadWrapper(RadioHttp radio) {
        this.mRadio = radio;
        this.mApiBase = radio.getApiBase();
        this.mPIN = radio.getPIN();
        this.mSessionId = radio.getSessionId();
        this.OurThread = new Thread(this, "NetRemoteLib Notification Monitor");
        this.OurThread.start();
    }

    /* JADX WARNING: type inference failed for: r10v31, types: [com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse] */
    /* JADX WARNING: Multi-variable type inference failed */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public void run() {
        /*
            r16 = this;
            java.lang.Thread r10 = java.lang.Thread.currentThread()
            java.lang.String r11 = "NetRemoteLib Notification Monitor"
            r10.setName(r11)
            r10 = 8
            java.lang.String r11 = "Notification monitor started."
            com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r10, (java.lang.String) r11)
        L_0x0010:
            r0 = r16
            boolean r10 = r0.Aborted
            if (r10 != 0) goto L_0x0083
            r16.CheckPaused()
            r0 = r16
            java.lang.String r10 = r0.mApiBase
            r0 = r16
            java.lang.String r11 = r0.mPIN
            java.lang.String r12 = "GET_NOTIFIES"
            r0 = r16
            java.lang.String r13 = r0.mSessionId
            java.lang.String r9 = com.frontier_silicon.NetRemoteLib.Radio.RadioHttpUtil.formAccessUrl(r10, r11, r12, r13)
            com.frontier_silicon.loggerlib.LogLevel r10 = com.frontier_silicon.loggerlib.LogLevel.Info
            java.lang.StringBuilder r11 = new java.lang.StringBuilder
            r11.<init>()
            java.lang.String r12 = ">>>>> START NOTIF URL: "
            java.lang.StringBuilder r11 = r11.append(r12)
            java.lang.StringBuilder r11 = r11.append(r9)
            java.lang.String r11 = r11.toString()
            com.frontier_silicon.NetRemoteLib.NetRemote.log((com.frontier_silicon.loggerlib.LogLevel) r10, (java.lang.String) r11)
            okhttp3.Request$Builder r10 = new okhttp3.Request$Builder
            r10.<init>()
            okhttp3.Request$Builder r10 = r10.url((java.lang.String) r9)
            okhttp3.Request r6 = r10.build()
            r2 = 0
            r4 = 0
            okhttp3.OkHttpClient r10 = com.frontier_silicon.NetRemoteLib.NetRemote.getOkHttpClientForNotifications()     // Catch:{ SocketTimeoutException -> 0x00b1, IOException -> 0x00ec }
            okhttp3.Call r10 = r10.newCall(r6)     // Catch:{ SocketTimeoutException -> 0x00b1, IOException -> 0x00ec }
            okhttp3.Response r7 = r10.execute()     // Catch:{ SocketTimeoutException -> 0x00b1, IOException -> 0x00ec }
            boolean r10 = r7.isSuccessful()     // Catch:{ SocketTimeoutException -> 0x00b1, IOException -> 0x00ec }
            if (r10 == 0) goto L_0x008b
            okhttp3.ResponseBody r10 = r7.body()     // Catch:{ SocketTimeoutException -> 0x00b1, IOException -> 0x00ec }
            java.lang.String r5 = r10.string()     // Catch:{ SocketTimeoutException -> 0x00b1, IOException -> 0x00ec }
            r7.close()     // Catch:{ SocketTimeoutException -> 0x00b1, IOException -> 0x00ec }
            com.frontier_silicon.NetRemoteLib.Radio.RadioHttpUtil.sendToLog(r9, r5)     // Catch:{ SocketTimeoutException -> 0x00b1, IOException -> 0x00ec }
            org.w3c.dom.Document r2 = com.frontier_silicon.NetRemoteLib.Radio.RadioHttpUtil.getDocument((java.lang.String) r5)     // Catch:{ SocketTimeoutException -> 0x00b1, IOException -> 0x00ec }
        L_0x0076:
            r0 = r16
            boolean r10 = r0.Aborted
            if (r10 == 0) goto L_0x00f9
            r10 = 8
            java.lang.String r11 = "Notification handler cancelled."
            com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r10, (java.lang.String) r11)
        L_0x0083:
            r10 = 8
            java.lang.String r11 = "Notification monitor ended."
            com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r10, (java.lang.String) r11)
            return
        L_0x008b:
            int r1 = r7.code()     // Catch:{ SocketTimeoutException -> 0x00b1, IOException -> 0x00ec }
            com.frontier_silicon.loggerlib.LogLevel r10 = com.frontier_silicon.loggerlib.LogLevel.Error     // Catch:{ SocketTimeoutException -> 0x00b1, IOException -> 0x00ec }
            java.lang.StringBuilder r11 = new java.lang.StringBuilder     // Catch:{ SocketTimeoutException -> 0x00b1, IOException -> 0x00ec }
            r11.<init>()     // Catch:{ SocketTimeoutException -> 0x00b1, IOException -> 0x00ec }
            java.lang.String r12 = "Notification error, code "
            java.lang.StringBuilder r11 = r11.append(r12)     // Catch:{ SocketTimeoutException -> 0x00b1, IOException -> 0x00ec }
            java.lang.StringBuilder r11 = r11.append(r1)     // Catch:{ SocketTimeoutException -> 0x00b1, IOException -> 0x00ec }
            java.lang.String r11 = r11.toString()     // Catch:{ SocketTimeoutException -> 0x00b1, IOException -> 0x00ec }
            com.frontier_silicon.NetRemoteLib.NetRemote.log((com.frontier_silicon.loggerlib.LogLevel) r10, (java.lang.String) r11)     // Catch:{ SocketTimeoutException -> 0x00b1, IOException -> 0x00ec }
            r10 = 1
            com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse r10 = com.frontier_silicon.NetRemoteLib.Radio.RadioHttpUtil.getErrorBasedOnHttpCode(r1, r10)     // Catch:{ SocketTimeoutException -> 0x00b1, IOException -> 0x00ec }
            r0 = r10
            com.frontier_silicon.NetRemoteLib.Radio.ConnectionErrorResponse r0 = (com.frontier_silicon.NetRemoteLib.Radio.ConnectionErrorResponse) r0     // Catch:{ SocketTimeoutException -> 0x00b1, IOException -> 0x00ec }
            r4 = r0
            goto L_0x0076
        L_0x00b1:
            r3 = move-exception
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r3)
            com.frontier_silicon.NetRemoteLib.Discovery.ping.PingUtil r10 = new com.frontier_silicon.NetRemoteLib.Discovery.ping.PingUtil
            r10.<init>()
            r0 = r16
            java.lang.String r11 = r0.mApiBase
            boolean r10 = r10.isLocationAvailable(r11)
            if (r10 == 0) goto L_0x00d3
            r10 = 8
            java.lang.String r11 = "Node timeout. Retry ping success."
            com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r10, (java.lang.String) r11)
            r0 = r16
            com.frontier_silicon.NetRemoteLib.Radio.RadioHttp r10 = r0.mRadio
            r10.setDeviceIsAlive()
            goto L_0x0076
        L_0x00d3:
            r10 = 8
            java.lang.String r11 = "Node timeout. Retry ping failed"
            com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r10, (java.lang.String) r11)
            com.frontier_silicon.NetRemoteLib.Radio.ConnectionErrorResponse r4 = new com.frontier_silicon.NetRemoteLib.Radio.ConnectionErrorResponse
            r10 = 0
            com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse$ErrorCode r11 = com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse.ErrorCode.NetworkTimeout
            r12 = 0
            com.frontier_silicon.NetRemoteLib.Radio.TransportErrorDetail r13 = new com.frontier_silicon.NetRemoteLib.Radio.TransportErrorDetail
            com.frontier_silicon.NetRemoteLib.Radio.TransportErrorDetail$ErrorCode r14 = com.frontier_silicon.NetRemoteLib.Radio.TransportErrorDetail.ErrorCode.NotificationTimeout
            r15 = 1
            r13.<init>(r14, r15)
            r4.<init>(r10, r11, r12, r13)
            goto L_0x0076
        L_0x00ec:
            r3 = move-exception
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r3)
            r10 = 1
            com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse r4 = com.frontier_silicon.NetRemoteLib.Radio.RadioHttpUtil.getGenericError(r10)
            com.frontier_silicon.NetRemoteLib.Radio.ConnectionErrorResponse r4 = (com.frontier_silicon.NetRemoteLib.Radio.ConnectionErrorResponse) r4
            goto L_0x0076
        L_0x00f9:
            r16.CheckPaused()
            if (r2 == 0) goto L_0x0140
            r10 = 1
            java.lang.Boolean r10 = java.lang.Boolean.valueOf(r10)
            com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse$FSStatusCode r8 = com.frontier_silicon.NetRemoteLib.Radio.RadioHttpUtil.getStatus(r2, r10)
            com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse$FSStatusCode r10 = com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse.FSStatusCode.FS_OK
            if (r8 != r10) goto L_0x0119
            r0 = r16
            r0.notifyNodeListeners(r2)
            r0 = r16
            com.frontier_silicon.NetRemoteLib.Radio.RadioHttp r10 = r0.mRadio
            r10.setDeviceIsAlive()
            goto L_0x0010
        L_0x0119:
            com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse$FSStatusCode r10 = com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse.FSStatusCode.FS_TIMEOUT
            if (r8 != r10) goto L_0x0126
            r0 = r16
            com.frontier_silicon.NetRemoteLib.Radio.RadioHttp r10 = r0.mRadio
            r10.setDeviceIsAlive()
            goto L_0x0010
        L_0x0126:
            com.frontier_silicon.loggerlib.LogLevel r10 = com.frontier_silicon.loggerlib.LogLevel.Error
            java.lang.StringBuilder r11 = new java.lang.StringBuilder
            r11.<init>()
            java.lang.String r12 = "Notification received status that was not OK? "
            java.lang.StringBuilder r11 = r11.append(r12)
            java.lang.StringBuilder r11 = r11.append(r8)
            java.lang.String r11 = r11.toString()
            com.frontier_silicon.NetRemoteLib.NetRemote.log((com.frontier_silicon.loggerlib.LogLevel) r10, (java.lang.String) r11)
            goto L_0x0010
        L_0x0140:
            if (r4 == 0) goto L_0x0010
            r10 = 8
            com.frontier_silicon.loggerlib.LogLevel r11 = com.frontier_silicon.loggerlib.LogLevel.Warning
            java.lang.String r12 = "Notification handler failed due to socket timeout, so stopping."
            com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r10, (com.frontier_silicon.loggerlib.LogLevel) r11, (java.lang.String) r12)
            r0 = r16
            com.frontier_silicon.NetRemoteLib.Radio.RadioHttp r10 = r0.mRadio
            r10.handleLostConnection(r4)
            goto L_0x0083
        */
        throw new UnsupportedOperationException("Method not decompiled: com.frontier_silicon.NetRemoteLib.Radio.NotificationThreadWrapper.run():void");
    }

    private void notifyNodeListeners(Document doc) {
        List<NodeInfo> nodeInfoList = new ArrayList<>();
        NodeList nodes = doc.getElementsByTagName("notify");
        for (int loop = 0; loop < nodes.getLength(); loop++) {
            Node notifyNode = nodes.item(loop);
            Node nameNode = notifyNode.getAttributes().getNamedItem("node");
            if (nameNode != null) {
                String name = nameNode.getNodeValue();
                NetRemote.assertTrue(Boolean.valueOf(name != null));
                Class nodeType = NodeDefs.Instance().GetNodeClass(name);
                if (nodeType != null) {
                    Node valueNode = notifyNode.getFirstChild();
                    if (valueNode == null || !valueNode.getNodeName().equals("value")) {
                        NetRemote.log(LogLevel.Error, "Notification received corrupted message (no value node inside notify node).");
                    } else {
                        NodeInfo result = NodeDefs.GetNodeFromXml(nodeType, valueNode);
                        if (result != null) {
                            this.mRadio.updateNodeCache(result);
                            nodeInfoList.add(result);
                        } else {
                            NetRemote.log(LogLevel.Error, "Notification received corrupted message - could not parse node value for node with name = " + name + ".");
                        }
                    }
                } else {
                    NetRemote.log(LogLevel.Error, "Notification received message for unknown node (" + name + ").");
                }
            } else {
                NetRemote.log(LogLevel.Error, "Notification received corrupted message (no node name attribute).");
            }
        }
        for (int i = 0; i < nodeInfoList.size(); i++) {
            this.mRadio.notifyOnNodeUpdated(nodeInfoList.get(i));
        }
        nodeInfoList.clear();
    }
}
