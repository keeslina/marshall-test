package com.frontier_silicon.NetRemoteLib.Radio;

import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayInfoName;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayInfoText;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayRepeat;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayShuffle;
import com.frontier_silicon.NetRemoteLib.Node.NodePlayStatus;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysAudioMute;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysAudioVolume;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsEqPresets;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsValidModes;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsVolumeSteps;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysMode;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysPower;
import java.util.Map;

class GatherInitialData implements IGetNodeCallback {
    /* access modifiers changed from: private */
    public IConnectionCallback Callback;
    private boolean mIsOnMainThread = false;
    /* access modifiers changed from: private */
    public Radio mRadio;
    /* access modifiers changed from: private */
    public boolean mSynchronous = false;

    GatherInitialData(Radio radio, boolean synchronous, boolean isOnMainThread, IConnectionCallback callback) {
        this.mRadio = radio;
        this.mSynchronous = synchronous;
        this.mIsOnMainThread = isOnMainThread;
        this.Callback = callback;
    }

    /* access modifiers changed from: package-private */
    public void Begin() {
        this.mRadio.getListNode(NodeSysCapsValidModes.class, "-1", 65536, this.mSynchronous, true, this);
    }

    /* access modifiers changed from: private */
    public void Finished(NodeErrorResponse error) {
        if (error == null || error.getOverallSuccess()) {
            this.mRadio.HaveWorkingConnection = true;
            NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                public void run() {
                    GatherInitialData.this.Callback.onConnectionSuccess(GatherInitialData.this.mRadio);
                }
            }, this.mIsOnMainThread);
            return;
        }
        this.mRadio.close();
        NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
            public void run() {
                GatherInitialData.this.Callback.onConnectionError(GatherInitialData.this.mRadio, (ConnectionErrorResponse) RadioHttpUtil.getGenericError(true));
            }
        }, this.mIsOnMainThread);
    }

    public void getNodeResult(NodeInfo node) {
        if (node.getClass().equals(NodeSysCapsValidModes.class)) {
            this.mRadio.mValidModes = (NodeSysCapsValidModes) node;
            this.mRadio.getListNode(NodeSysCapsEqPresets.class, this.mSynchronous, (IGetNodeCallback) this);
        } else if (node.getClass().equals(NodeSysCapsEqPresets.class)) {
            this.mRadio.getNodes(new Class[]{NodeSysPower.class}, this.mSynchronous, new IGetNodesCallback() {
                public void onResult(Map<Class, NodeResponse> map) {
                    GatherInitialData.this.mRadio.getNodes(new Class[]{NodeSysMode.class, NodePlayInfoName.class, NodePlayInfoText.class, NodePlayStatus.class, NodePlayRepeat.class, NodePlayShuffle.class, NodeSysCapsVolumeSteps.class, NodeSysAudioVolume.class, NodeSysAudioMute.class}, GatherInitialData.this.mSynchronous, true, new IGetNodesCallback() {
                        public void onResult(Map<Class, NodeResponse> map) {
                            GatherInitialData.this.Finished((NodeErrorResponse) null);
                        }
                    });
                }
            });
        }
    }

    /* JADX WARNING: No exception handlers in catch block: Catch:{  } */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public void getNodeError(java.lang.Class r13, com.frontier_silicon.NetRemoteLib.Radio.NodeErrorResponse r14) {
        /*
            r12 = this;
            r7 = 0
            javax.xml.parsers.DocumentBuilderFactory r5 = javax.xml.parsers.DocumentBuilderFactory.newInstance()     // Catch:{ Exception -> 0x0125 }
            javax.xml.parsers.DocumentBuilder r4 = r5.newDocumentBuilder()     // Catch:{ Exception -> 0x0125 }
            java.io.ByteArrayInputStream r9 = new java.io.ByteArrayInputStream     // Catch:{ Exception -> 0x0125 }
            java.lang.String r10 = "<fakeXml/>"
            java.lang.String r11 = "UTF-8"
            byte[] r10 = r10.getBytes(r11)     // Catch:{ Exception -> 0x0125 }
            r9.<init>(r10)     // Catch:{ Exception -> 0x0125 }
            org.w3c.dom.Document r6 = r4.parse(r9)     // Catch:{ Exception -> 0x0125 }
            org.w3c.dom.Node r7 = r6.getFirstChild()     // Catch:{ Exception -> 0x0125 }
        L_0x001e:
            if (r14 == 0) goto L_0x00be
            com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse$FSStatusCode r9 = r14.getFSStatus()     // Catch:{ NodeParseErrorException -> 0x0056 }
            com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse$FSStatusCode r10 = com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse.FSStatusCode.FS_NODE_DOES_NOT_EXIST     // Catch:{ NodeParseErrorException -> 0x0056 }
            if (r9 != r10) goto L_0x00be
            java.lang.Class<com.frontier_silicon.NetRemoteLib.Node.NodePlayFrequency> r9 = com.frontier_silicon.NetRemoteLib.Node.NodePlayFrequency.class
            boolean r9 = r13.equals(r9)     // Catch:{ NodeParseErrorException -> 0x0056 }
            if (r9 == 0) goto L_0x003f
            com.frontier_silicon.NetRemoteLib.Node.NodePlayFrequency r9 = new com.frontier_silicon.NetRemoteLib.Node.NodePlayFrequency     // Catch:{ NodeParseErrorException -> 0x0056 }
            r10 = 0
            java.lang.Long r10 = java.lang.Long.valueOf(r10)     // Catch:{ NodeParseErrorException -> 0x0056 }
            r9.<init>(r10)     // Catch:{ NodeParseErrorException -> 0x0056 }
            r12.getNodeResult(r9)     // Catch:{ NodeParseErrorException -> 0x0056 }
        L_0x003e:
            return
        L_0x003f:
            java.lang.Class<com.frontier_silicon.NetRemoteLib.Node.NodePlayServiceIdsFmRdsPi> r9 = com.frontier_silicon.NetRemoteLib.Node.NodePlayServiceIdsFmRdsPi.class
            boolean r9 = r13.equals(r9)     // Catch:{ NodeParseErrorException -> 0x0056 }
            if (r9 == 0) goto L_0x005b
            com.frontier_silicon.NetRemoteLib.Node.NodePlayServiceIdsFmRdsPi r9 = new com.frontier_silicon.NetRemoteLib.Node.NodePlayServiceIdsFmRdsPi     // Catch:{ NodeParseErrorException -> 0x0056 }
            r10 = 0
            java.lang.Long r10 = java.lang.Long.valueOf(r10)     // Catch:{ NodeParseErrorException -> 0x0056 }
            r9.<init>(r10)     // Catch:{ NodeParseErrorException -> 0x0056 }
            r12.getNodeResult(r9)     // Catch:{ NodeParseErrorException -> 0x0056 }
            goto L_0x003e
        L_0x0056:
            r9 = move-exception
        L_0x0057:
            r12.Finished(r14)
            goto L_0x003e
        L_0x005b:
            java.lang.Class<com.frontier_silicon.NetRemoteLib.Node.NodePlayScrobble> r9 = com.frontier_silicon.NetRemoteLib.Node.NodePlayScrobble.class
            boolean r9 = r13.equals(r9)     // Catch:{ NodeParseErrorException -> 0x0056 }
            if (r9 == 0) goto L_0x0072
            com.frontier_silicon.NetRemoteLib.Node.NodePlayScrobble r9 = new com.frontier_silicon.NetRemoteLib.Node.NodePlayScrobble     // Catch:{ NodeParseErrorException -> 0x0056 }
            r10 = 0
            java.lang.Long r10 = java.lang.Long.valueOf(r10)     // Catch:{ NodeParseErrorException -> 0x0056 }
            r9.<init>((java.lang.Long) r10)     // Catch:{ NodeParseErrorException -> 0x0056 }
            r12.getNodeResult(r9)     // Catch:{ NodeParseErrorException -> 0x0056 }
            goto L_0x003e
        L_0x0072:
            java.lang.Class<com.frontier_silicon.NetRemoteLib.Node.NodeSysInfoFriendlyName> r9 = com.frontier_silicon.NetRemoteLib.Node.NodeSysInfoFriendlyName.class
            boolean r9 = r13.equals(r9)     // Catch:{ NodeParseErrorException -> 0x0056 }
            if (r9 == 0) goto L_0x0085
            com.frontier_silicon.NetRemoteLib.Node.NodeSysInfoFriendlyName r9 = new com.frontier_silicon.NetRemoteLib.Node.NodeSysInfoFriendlyName     // Catch:{ NodeParseErrorException -> 0x0056 }
            java.lang.String r10 = ""
            r9.<init>(r10)     // Catch:{ NodeParseErrorException -> 0x0056 }
            r12.getNodeResult(r9)     // Catch:{ NodeParseErrorException -> 0x0056 }
            goto L_0x003e
        L_0x0085:
            java.lang.Class<com.frontier_silicon.NetRemoteLib.Node.NodeNavActionDabScan> r9 = com.frontier_silicon.NetRemoteLib.Node.NodeNavActionDabScan.class
            boolean r9 = r13.equals(r9)     // Catch:{ NodeParseErrorException -> 0x0056 }
            if (r9 == 0) goto L_0x009c
            com.frontier_silicon.NetRemoteLib.Node.NodeNavActionDabScan r9 = new com.frontier_silicon.NetRemoteLib.Node.NodeNavActionDabScan     // Catch:{ NodeParseErrorException -> 0x0056 }
            r10 = 0
            java.lang.Long r10 = java.lang.Long.valueOf(r10)     // Catch:{ NodeParseErrorException -> 0x0056 }
            r9.<init>((java.lang.Long) r10)     // Catch:{ NodeParseErrorException -> 0x0056 }
            r12.getNodeResult(r9)     // Catch:{ NodeParseErrorException -> 0x0056 }
            goto L_0x003e
        L_0x009c:
            java.lang.Class<com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsDabFreqList> r9 = com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsDabFreqList.class
            boolean r9 = r13.equals(r9)     // Catch:{ NodeParseErrorException -> 0x0056 }
            if (r9 == 0) goto L_0x00ad
            com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsDabFreqList r9 = new com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsDabFreqList     // Catch:{ NodeParseErrorException -> 0x0056 }
            r9.<init>(r7)     // Catch:{ NodeParseErrorException -> 0x0056 }
            r12.getNodeResult(r9)     // Catch:{ NodeParseErrorException -> 0x0056 }
            goto L_0x003e
        L_0x00ad:
            java.lang.Class<com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsEqPresets> r9 = com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsEqPresets.class
            boolean r9 = r13.equals(r9)     // Catch:{ NodeParseErrorException -> 0x0056 }
            if (r9 == 0) goto L_0x00be
            com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsEqPresets r9 = new com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsEqPresets     // Catch:{ NodeParseErrorException -> 0x0056 }
            r9.<init>(r7)     // Catch:{ NodeParseErrorException -> 0x0056 }
            r12.getNodeResult(r9)     // Catch:{ NodeParseErrorException -> 0x0056 }
            goto L_0x003e
        L_0x00be:
            if (r14 == 0) goto L_0x0057
            com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse$FSStatusCode r9 = r14.getFSStatus()     // Catch:{ NodeParseErrorException -> 0x0056 }
            com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse$FSStatusCode r10 = com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse.FSStatusCode.FS_FAIL     // Catch:{ NodeParseErrorException -> 0x0056 }
            if (r9 != r10) goto L_0x0057
            java.lang.Class<com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsDabFreqList> r9 = com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsDabFreqList.class
            boolean r9 = r13.equals(r9)     // Catch:{ NodeParseErrorException -> 0x0056 }
            if (r9 != 0) goto L_0x00d8
            java.lang.Class<com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsEqPresets> r9 = com.frontier_silicon.NetRemoteLib.Node.NodeSysCapsEqPresets.class
            boolean r9 = r13.equals(r9)     // Catch:{ NodeParseErrorException -> 0x0056 }
            if (r9 == 0) goto L_0x0057
        L_0x00d8:
            com.frontier_silicon.NetRemoteLib.Radio.Radio r9 = r12.mRadio     // Catch:{ NodeParseErrorException -> 0x0056 }
            java.util.List<java.lang.Class> r10 = r9.mNodesThatDoNotExist     // Catch:{ NodeParseErrorException -> 0x0056 }
            monitor-enter(r10)     // Catch:{ NodeParseErrorException -> 0x0056 }
            com.frontier_silicon.NetRemoteLib.Radio.Radio r9 = r12.mRadio     // Catch:{ all -> 0x0113 }
            java.util.List<java.lang.Class> r9 = r9.mNodesThatDoNotExist     // Catch:{ all -> 0x0113 }
            boolean r9 = r9.contains(r13)     // Catch:{ all -> 0x0113 }
            if (r9 != 0) goto L_0x00ee
            com.frontier_silicon.NetRemoteLib.Radio.Radio r9 = r12.mRadio     // Catch:{ all -> 0x0113 }
            java.util.List<java.lang.Class> r9 = r9.mNodesThatDoNotExist     // Catch:{ all -> 0x0113 }
            r9.add(r13)     // Catch:{ all -> 0x0113 }
        L_0x00ee:
            monitor-exit(r10)     // Catch:{ all -> 0x0113 }
            r9 = 1
            java.lang.Class[] r9 = new java.lang.Class[r9]     // Catch:{ SecurityException -> 0x0110, NoSuchMethodException -> 0x0122, IllegalArgumentException -> 0x011f, InstantiationException -> 0x011c, IllegalAccessException -> 0x0119, InvocationTargetException -> 0x0116 }
            r10 = 0
            java.lang.Class<org.w3c.dom.Node> r11 = org.w3c.dom.Node.class
            r9[r10] = r11     // Catch:{ SecurityException -> 0x0110, NoSuchMethodException -> 0x0122, IllegalArgumentException -> 0x011f, InstantiationException -> 0x011c, IllegalAccessException -> 0x0119, InvocationTargetException -> 0x0116 }
            java.lang.reflect.Constructor r3 = r13.getConstructor(r9)     // Catch:{ SecurityException -> 0x0110, NoSuchMethodException -> 0x0122, IllegalArgumentException -> 0x011f, InstantiationException -> 0x011c, IllegalAccessException -> 0x0119, InvocationTargetException -> 0x0116 }
            r9 = 1
            java.lang.Object[] r2 = new java.lang.Object[r9]     // Catch:{ SecurityException -> 0x0110, NoSuchMethodException -> 0x0122, IllegalArgumentException -> 0x011f, InstantiationException -> 0x011c, IllegalAccessException -> 0x0119, InvocationTargetException -> 0x0116 }
            r9 = 0
            r2[r9] = r7     // Catch:{ SecurityException -> 0x0110, NoSuchMethodException -> 0x0122, IllegalArgumentException -> 0x011f, InstantiationException -> 0x011c, IllegalAccessException -> 0x0119, InvocationTargetException -> 0x0116 }
            java.lang.Object r9 = r3.newInstance(r2)     // Catch:{ SecurityException -> 0x0110, NoSuchMethodException -> 0x0122, IllegalArgumentException -> 0x011f, InstantiationException -> 0x011c, IllegalAccessException -> 0x0119, InvocationTargetException -> 0x0116 }
            com.frontier_silicon.NetRemoteLib.Node.NodeInfo r9 = (com.frontier_silicon.NetRemoteLib.Node.NodeInfo) r9     // Catch:{ SecurityException -> 0x0110, NoSuchMethodException -> 0x0122, IllegalArgumentException -> 0x011f, InstantiationException -> 0x011c, IllegalAccessException -> 0x0119, InvocationTargetException -> 0x0116 }
            r0 = r9
            com.frontier_silicon.NetRemoteLib.Node.NodeInfo r0 = (com.frontier_silicon.NetRemoteLib.Node.NodeInfo) r0     // Catch:{ SecurityException -> 0x0110, NoSuchMethodException -> 0x0122, IllegalArgumentException -> 0x011f, InstantiationException -> 0x011c, IllegalAccessException -> 0x0119, InvocationTargetException -> 0x0116 }
            r8 = r0
            r12.getNodeResult(r8)     // Catch:{ SecurityException -> 0x0110, NoSuchMethodException -> 0x0122, IllegalArgumentException -> 0x011f, InstantiationException -> 0x011c, IllegalAccessException -> 0x0119, InvocationTargetException -> 0x0116 }
            goto L_0x003e
        L_0x0110:
            r9 = move-exception
            goto L_0x0057
        L_0x0113:
            r9 = move-exception
            monitor-exit(r10)     // Catch:{ all -> 0x0113 }
            throw r9     // Catch:{ NodeParseErrorException -> 0x0056 }
        L_0x0116:
            r9 = move-exception
            goto L_0x0057
        L_0x0119:
            r9 = move-exception
            goto L_0x0057
        L_0x011c:
            r9 = move-exception
            goto L_0x0057
        L_0x011f:
            r9 = move-exception
            goto L_0x0057
        L_0x0122:
            r9 = move-exception
            goto L_0x0057
        L_0x0125:
            r9 = move-exception
            goto L_0x001e
        */
        throw new UnsupportedOperationException("Method not decompiled: com.frontier_silicon.NetRemoteLib.Radio.GatherInitialData.getNodeError(java.lang.Class, com.frontier_silicon.NetRemoteLib.Radio.NodeErrorResponse):void");
    }
}
