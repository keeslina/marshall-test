package com.apps_lib.multiroom.setup.dateTimeConfig;

import com.frontier_silicon.NetRemoteLib.Node.BaseSysClockSource;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Node.NodeListItem;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysClockDst;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysClockLocalDate;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysClockLocalTime;
import com.frontier_silicon.NetRemoteLib.Node.NodeSysClockUtcOffset;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.RadioNodeUtil;

public class DateTimeNodesSender {
    private final Radio mRadio;
    private final boolean mWaitAfterNodeSet;

    public DateTimeNodesSender(Radio radio) {
        this(radio, true);
    }

    DateTimeNodesSender(Radio radio, boolean waitAfterNodeSet) {
        this.mRadio = radio;
        this.mWaitAfterNodeSet = waitAfterNodeSet;
    }

    /* JADX WARNING: Can't fix incorrect switch cases order */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public boolean setup(com.apps_lib.multiroom.setup.dateTimeConfig.DateTimeParams r7) {
        /*
            r6 = this;
            r5 = 0
            if (r7 != 0) goto L_0x0004
        L_0x0003:
            return r5
        L_0x0004:
            com.frontier_silicon.NetRemoteLib.Radio.Radio r2 = r6.mRadio     // Catch:{ Exception -> 0x0040 }
            com.frontier_silicon.NetRemoteLib.Node.NodeSysClockMode r3 = new com.frontier_silicon.NetRemoteLib.Node.NodeSysClockMode     // Catch:{ Exception -> 0x0040 }
            com.frontier_silicon.NetRemoteLib.Node.BaseSysClockMode$Ord r4 = r7.mHourFormat     // Catch:{ Exception -> 0x0040 }
            r3.<init>((com.frontier_silicon.NetRemoteLib.Node.BaseSysClockMode.Ord) r4)     // Catch:{ Exception -> 0x0040 }
            r4 = 0
            r2.setNode((com.frontier_silicon.NetRemoteLib.Node.NodeInfo) r3, (boolean) r4)     // Catch:{ Exception -> 0x0040 }
            boolean r2 = r6.mWaitAfterNodeSet     // Catch:{ Exception -> 0x0040 }
            if (r2 == 0) goto L_0x0018
            com.frontier_silicon.components.common.RadioNodeUtil.waitDefaultMs()     // Catch:{ Exception -> 0x0040 }
        L_0x0018:
            com.frontier_silicon.NetRemoteLib.Node.NodeListItem$FieldSource r2 = r7.mClockSource     // Catch:{ Exception -> 0x0040 }
            com.frontier_silicon.NetRemoteLib.Node.BaseSysClockSource$Ord r0 = r6.getClockSourceForSendingToDevice(r2)     // Catch:{ Exception -> 0x0040 }
            com.frontier_silicon.NetRemoteLib.Radio.Radio r2 = r6.mRadio     // Catch:{ Exception -> 0x0040 }
            com.frontier_silicon.NetRemoteLib.Node.NodeSysClockSource r3 = new com.frontier_silicon.NetRemoteLib.Node.NodeSysClockSource     // Catch:{ Exception -> 0x0040 }
            r3.<init>((com.frontier_silicon.NetRemoteLib.Node.BaseSysClockSource.Ord) r0)     // Catch:{ Exception -> 0x0040 }
            r4 = 0
            r2.setNode((com.frontier_silicon.NetRemoteLib.Node.NodeInfo) r3, (boolean) r4)     // Catch:{ Exception -> 0x0040 }
            boolean r2 = r6.mWaitAfterNodeSet     // Catch:{ Exception -> 0x0040 }
            if (r2 == 0) goto L_0x0030
            com.frontier_silicon.components.common.RadioNodeUtil.waitDefaultMs()     // Catch:{ Exception -> 0x0040 }
        L_0x0030:
            int[] r2 = com.apps_lib.multiroom.setup.dateTimeConfig.DateTimeNodesSender.AnonymousClass1.$SwitchMap$com$frontier_silicon$NetRemoteLib$Node$BaseSysClockSource$Ord     // Catch:{ Exception -> 0x0040 }
            int r3 = r0.ordinal()     // Catch:{ Exception -> 0x0040 }
            r2 = r2[r3]     // Catch:{ Exception -> 0x0040 }
            switch(r2) {
                case 1: goto L_0x003c;
                case 2: goto L_0x0045;
                default: goto L_0x003b;
            }     // Catch:{ Exception -> 0x0040 }
        L_0x003b:
            goto L_0x0003
        L_0x003c:
            r6.sendSntpNodes(r7)     // Catch:{ Exception -> 0x0040 }
            goto L_0x0003
        L_0x0040:
            r1 = move-exception
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r1)
            goto L_0x0003
        L_0x0045:
            r6.sendManualDateTimeNodes(r7)     // Catch:{ Exception -> 0x0040 }
            goto L_0x0003
        */
        throw new UnsupportedOperationException("Method not decompiled: com.apps_lib.multiroom.setup.dateTimeConfig.DateTimeNodesSender.setup(com.apps_lib.multiroom.setup.dateTimeConfig.DateTimeParams):boolean");
    }

    private void sendSntpNodes(DateTimeParams dateTimeParams) {
        this.mRadio.setNode((NodeInfo) new NodeSysClockUtcOffset(Long.valueOf(dateTimeParams.mUtcOffsetSeconds)), false);
        if (this.mWaitAfterNodeSet) {
            RadioNodeUtil.waitDefaultMs();
        }
        this.mRadio.setNode((NodeInfo) new NodeSysClockDst(Long.valueOf((dateTimeParams.mDaylightSaving == null || !dateTimeParams.mDaylightSaving.booleanValue()) ? 0 : 1)), false);
        if (this.mWaitAfterNodeSet) {
            RadioNodeUtil.waitDefaultMs();
        }
    }

    private void sendManualDateTimeNodes(DateTimeParams dateTimeParams) {
        this.mRadio.setNode((NodeInfo) new NodeSysClockLocalDate(dateTimeParams.getDateString()), false);
        if (this.mWaitAfterNodeSet) {
            RadioNodeUtil.waitDefaultMs();
        }
        this.mRadio.setNode((NodeInfo) new NodeSysClockLocalTime(dateTimeParams.getTimeString()), false);
        if (this.mWaitAfterNodeSet) {
            RadioNodeUtil.waitDefaultMs();
        }
    }

    private BaseSysClockSource.Ord getClockSourceForSendingToDevice(NodeListItem.FieldSource fieldSource) {
        return BaseSysClockSource.Ord.values()[fieldSource.ordinal()];
    }
}
