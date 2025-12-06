package javax.jmdns.impl.tasks.state;

import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import javax.jmdns.ServiceInfo;
import javax.jmdns.impl.DNSOutgoing;
import javax.jmdns.impl.DNSStatefulObject;
import javax.jmdns.impl.JmDNSImpl;
import javax.jmdns.impl.ServiceInfoImpl;
import javax.jmdns.impl.constants.DNSConstants;
import javax.jmdns.impl.constants.DNSState;
import javax.jmdns.impl.tasks.DNSTask;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class DNSStateTask extends DNSTask {
    private static int _defaultTTL = DNSConstants.DNS_TTL;
    static Logger logger = LoggerFactory.getLogger(DNSStateTask.class.getName());
    private DNSState _taskState = null;
    private final int _ttl;

    /* access modifiers changed from: protected */
    public abstract void advanceTask();

    /* access modifiers changed from: protected */
    public abstract DNSOutgoing buildOutgoingForDNS(DNSOutgoing dNSOutgoing) throws IOException;

    /* access modifiers changed from: protected */
    public abstract DNSOutgoing buildOutgoingForInfo(ServiceInfoImpl serviceInfoImpl, DNSOutgoing dNSOutgoing) throws IOException;

    /* access modifiers changed from: protected */
    public abstract boolean checkRunCondition();

    /* access modifiers changed from: protected */
    public abstract DNSOutgoing createOugoing();

    public abstract String getTaskDescription();

    /* access modifiers changed from: protected */
    public abstract void recoverTask(Throwable th);

    public static int defaultTTL() {
        return _defaultTTL;
    }

    public static void setDefaultTTL(int value) {
        _defaultTTL = value;
    }

    public DNSStateTask(JmDNSImpl jmDNSImpl, int ttl) {
        super(jmDNSImpl);
        this._ttl = ttl;
    }

    public int getTTL() {
        return this._ttl;
    }

    /* access modifiers changed from: protected */
    public void associate(DNSState state) {
        synchronized (getDns()) {
            getDns().associateWithTask(this, state);
        }
        Iterator<ServiceInfo> it = getDns().getServices().values().iterator();
        while (it.hasNext()) {
            ((ServiceInfoImpl) it.next()).associateWithTask(this, state);
        }
    }

    /* access modifiers changed from: protected */
    public void removeAssociation() {
        synchronized (getDns()) {
            getDns().removeAssociationWithTask(this);
        }
        Iterator<ServiceInfo> it = getDns().getServices().values().iterator();
        while (it.hasNext()) {
            ((ServiceInfoImpl) it.next()).removeAssociationWithTask(this);
        }
    }

    /* JADX WARNING: No exception handlers in catch block: Catch:{  } */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public void run() {
        /*
            r12 = this;
            javax.jmdns.impl.DNSOutgoing r3 = r12.createOugoing()
            boolean r6 = r12.checkRunCondition()     // Catch:{ Throwable -> 0x00ab }
            if (r6 != 0) goto L_0x000e
            r12.cancel()     // Catch:{ Throwable -> 0x00ab }
        L_0x000d:
            return
        L_0x000e:
            java.util.ArrayList r5 = new java.util.ArrayList     // Catch:{ Throwable -> 0x00ab }
            r5.<init>()     // Catch:{ Throwable -> 0x00ab }
            javax.jmdns.impl.JmDNSImpl r7 = r12.getDns()     // Catch:{ Throwable -> 0x00ab }
            monitor-enter(r7)     // Catch:{ Throwable -> 0x00ab }
            javax.jmdns.impl.JmDNSImpl r6 = r12.getDns()     // Catch:{ all -> 0x00d0 }
            javax.jmdns.impl.constants.DNSState r8 = r12.getTaskState()     // Catch:{ all -> 0x00d0 }
            boolean r6 = r6.isAssociatedWithTask(r12, r8)     // Catch:{ all -> 0x00d0 }
            if (r6 == 0) goto L_0x0054
            org.slf4j.Logger r6 = logger     // Catch:{ all -> 0x00d0 }
            java.lang.String r8 = "{}.run() JmDNS {} {}"
            r9 = 3
            java.lang.Object[] r9 = new java.lang.Object[r9]     // Catch:{ all -> 0x00d0 }
            r10 = 0
            java.lang.String r11 = r12.getName()     // Catch:{ all -> 0x00d0 }
            r9[r10] = r11     // Catch:{ all -> 0x00d0 }
            r10 = 1
            java.lang.String r11 = r12.getTaskDescription()     // Catch:{ all -> 0x00d0 }
            r9[r10] = r11     // Catch:{ all -> 0x00d0 }
            r10 = 2
            javax.jmdns.impl.JmDNSImpl r11 = r12.getDns()     // Catch:{ all -> 0x00d0 }
            java.lang.String r11 = r11.getName()     // Catch:{ all -> 0x00d0 }
            r9[r10] = r11     // Catch:{ all -> 0x00d0 }
            r6.debug((java.lang.String) r8, (java.lang.Object[]) r9)     // Catch:{ all -> 0x00d0 }
            javax.jmdns.impl.JmDNSImpl r6 = r12.getDns()     // Catch:{ all -> 0x00d0 }
            r5.add(r6)     // Catch:{ all -> 0x00d0 }
            javax.jmdns.impl.DNSOutgoing r3 = r12.buildOutgoingForDNS(r3)     // Catch:{ all -> 0x00d0 }
        L_0x0054:
            monitor-exit(r7)     // Catch:{ all -> 0x00d0 }
            javax.jmdns.impl.JmDNSImpl r6 = r12.getDns()     // Catch:{ Throwable -> 0x00ab }
            java.util.Map r6 = r6.getServices()     // Catch:{ Throwable -> 0x00ab }
            java.util.Collection r6 = r6.values()     // Catch:{ Throwable -> 0x00ab }
            java.util.Iterator r6 = r6.iterator()     // Catch:{ Throwable -> 0x00ab }
        L_0x0065:
            boolean r7 = r6.hasNext()     // Catch:{ Throwable -> 0x00ab }
            if (r7 == 0) goto L_0x00d3
            java.lang.Object r4 = r6.next()     // Catch:{ Throwable -> 0x00ab }
            javax.jmdns.ServiceInfo r4 = (javax.jmdns.ServiceInfo) r4     // Catch:{ Throwable -> 0x00ab }
            r0 = r4
            javax.jmdns.impl.ServiceInfoImpl r0 = (javax.jmdns.impl.ServiceInfoImpl) r0     // Catch:{ Throwable -> 0x00ab }
            r2 = r0
            monitor-enter(r2)     // Catch:{ Throwable -> 0x00ab }
            javax.jmdns.impl.constants.DNSState r7 = r12.getTaskState()     // Catch:{ all -> 0x00a8 }
            boolean r7 = r2.isAssociatedWithTask(r12, r7)     // Catch:{ all -> 0x00a8 }
            if (r7 == 0) goto L_0x00a6
            org.slf4j.Logger r7 = logger     // Catch:{ all -> 0x00a8 }
            java.lang.String r8 = "{}.run() JmDNS {} {}"
            r9 = 3
            java.lang.Object[] r9 = new java.lang.Object[r9]     // Catch:{ all -> 0x00a8 }
            r10 = 0
            java.lang.String r11 = r12.getName()     // Catch:{ all -> 0x00a8 }
            r9[r10] = r11     // Catch:{ all -> 0x00a8 }
            r10 = 1
            java.lang.String r11 = r12.getTaskDescription()     // Catch:{ all -> 0x00a8 }
            r9[r10] = r11     // Catch:{ all -> 0x00a8 }
            r10 = 2
            java.lang.String r11 = r2.getQualifiedName()     // Catch:{ all -> 0x00a8 }
            r9[r10] = r11     // Catch:{ all -> 0x00a8 }
            r7.debug((java.lang.String) r8, (java.lang.Object[]) r9)     // Catch:{ all -> 0x00a8 }
            r5.add(r2)     // Catch:{ all -> 0x00a8 }
            javax.jmdns.impl.DNSOutgoing r3 = r12.buildOutgoingForInfo(r2, r3)     // Catch:{ all -> 0x00a8 }
        L_0x00a6:
            monitor-exit(r2)     // Catch:{ all -> 0x00a8 }
            goto L_0x0065
        L_0x00a8:
            r6 = move-exception
            monitor-exit(r2)     // Catch:{ all -> 0x00a8 }
            throw r6     // Catch:{ Throwable -> 0x00ab }
        L_0x00ab:
            r1 = move-exception
            org.slf4j.Logger r6 = logger
            java.lang.StringBuilder r7 = new java.lang.StringBuilder
            r7.<init>()
            java.lang.String r8 = r12.getName()
            java.lang.StringBuilder r7 = r7.append(r8)
            java.lang.String r8 = ".run() exception "
            java.lang.StringBuilder r7 = r7.append(r8)
            java.lang.String r7 = r7.toString()
            r6.warn((java.lang.String) r7, (java.lang.Throwable) r1)
            r12.recoverTask(r1)
        L_0x00cb:
            r12.advanceTask()
            goto L_0x000d
        L_0x00d0:
            r6 = move-exception
            monitor-exit(r7)     // Catch:{ all -> 0x00d0 }
            throw r6     // Catch:{ Throwable -> 0x00ab }
        L_0x00d3:
            boolean r6 = r3.isEmpty()     // Catch:{ Throwable -> 0x00ab }
            if (r6 != 0) goto L_0x0103
            org.slf4j.Logger r6 = logger     // Catch:{ Throwable -> 0x00ab }
            java.lang.String r7 = "{}.run() JmDNS {} #{}"
            r8 = 3
            java.lang.Object[] r8 = new java.lang.Object[r8]     // Catch:{ Throwable -> 0x00ab }
            r9 = 0
            java.lang.String r10 = r12.getName()     // Catch:{ Throwable -> 0x00ab }
            r8[r9] = r10     // Catch:{ Throwable -> 0x00ab }
            r9 = 1
            java.lang.String r10 = r12.getTaskDescription()     // Catch:{ Throwable -> 0x00ab }
            r8[r9] = r10     // Catch:{ Throwable -> 0x00ab }
            r9 = 2
            javax.jmdns.impl.constants.DNSState r10 = r12.getTaskState()     // Catch:{ Throwable -> 0x00ab }
            r8[r9] = r10     // Catch:{ Throwable -> 0x00ab }
            r6.debug((java.lang.String) r7, (java.lang.Object[]) r8)     // Catch:{ Throwable -> 0x00ab }
            javax.jmdns.impl.JmDNSImpl r6 = r12.getDns()     // Catch:{ Throwable -> 0x00ab }
            r6.send(r3)     // Catch:{ Throwable -> 0x00ab }
            r12.advanceObjectsState(r5)     // Catch:{ Throwable -> 0x00ab }
            goto L_0x00cb
        L_0x0103:
            r12.advanceObjectsState(r5)     // Catch:{ Throwable -> 0x00ab }
            r12.cancel()     // Catch:{ Throwable -> 0x00ab }
            goto L_0x000d
        */
        throw new UnsupportedOperationException("Method not decompiled: javax.jmdns.impl.tasks.state.DNSStateTask.run():void");
    }

    /* access modifiers changed from: protected */
    public void advanceObjectsState(List<DNSStatefulObject> list) {
        if (list != null) {
            for (DNSStatefulObject object : list) {
                synchronized (object) {
                    object.advanceState(this);
                }
            }
        }
    }

    /* access modifiers changed from: protected */
    public DNSState getTaskState() {
        return this._taskState;
    }

    /* access modifiers changed from: protected */
    public void setTaskState(DNSState taskState) {
        this._taskState = taskState;
    }
}
