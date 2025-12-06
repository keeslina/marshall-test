package com.frontier_silicon.NetRemoteLib;

import com.frontier_silicon.loggerlib.LogLevel;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class EventHelper<IndexType, CallbackType> {
    private Map<IndexType, List<EventHelper<IndexType, CallbackType>.CallbackRecord>> RegisteredCallbacks = new HashMap();

    public interface CallCallbackCodeFragment {
        void run(Object obj, Object obj2);
    }

    public class CallbackRecord {
        public boolean mCallOnMainThread;
        public CallbackType mCallback;
        public Object mTag;

        public CallbackRecord(CallbackType callback, Object tag, boolean callOnMainThread) {
            this.mCallback = callback;
            this.mTag = tag;
            this.mCallOnMainThread = callOnMainThread;
        }

        public boolean equals(EventHelper<IndexType, CallbackType>.CallbackRecord otherRecord) {
            boolean callsOnMainThreadMath;
            boolean callbacksMatch;
            if (otherRecord.mCallOnMainThread == this.mCallOnMainThread) {
                callsOnMainThreadMath = true;
            } else {
                callsOnMainThreadMath = false;
            }
            if (!(otherRecord.mCallback == null && this.mCallback == null) && (otherRecord.mCallback == null || !otherRecord.mCallback.equals(this.mCallback))) {
                callbacksMatch = false;
            } else {
                callbacksMatch = true;
            }
            if (!callsOnMainThreadMath || !callbacksMatch) {
                return false;
            }
            return true;
        }
    }

    public void registerCallback(IndexType index, boolean callbackOnMainThread, CallbackType callback, Object tag) {
        List<EventHelper<IndexType, CallbackType>.CallbackRecord> list;
        synchronized (this.RegisteredCallbacks) {
            if (!this.RegisteredCallbacks.containsKey(index)) {
                list = new ArrayList<>();
            } else {
                list = this.RegisteredCallbacks.get(index);
            }
            EventHelper<IndexType, CallbackType>.CallbackRecord record = new CallbackRecord(callback, tag, callbackOnMainThread);
            for (EventHelper<IndexType, CallbackType>.CallbackRecord existingRecord : list) {
                if (existingRecord.equals(record)) {
                    NetRemote.log(LogLevel.Error, "Registering duplicate callback: " + callback.toString());
                }
            }
            list.add(record);
            NetRemote.log(256, LogLevel.Info, "Registering callback " + callback.toString() + " against index " + index.toString());
            this.RegisteredCallbacks.put(index, list);
        }
    }

    public void registerCallback(IndexType index, boolean callbackOnMainThread, CallbackType callback) {
        registerCallback(index, callbackOnMainThread, callback, (Object) null);
    }

    public void registerCallbacks(IndexType[] indices, boolean callbackOnMainThread, CallbackType callback, Object tag) {
        for (IndexType index : indices) {
            registerCallback(index, callbackOnMainThread, callback, tag);
        }
    }

    public void registerCallbacks(IndexType[] indices, boolean callbackOnMainThread, CallbackType callback) {
        registerCallbacks(indices, callbackOnMainThread, callback, (Object) null);
    }

    /* JADX WARNING: Code restructure failed: missing block: B:26:?, code lost:
        return;
     */
    /* JADX WARNING: Removed duplicated region for block: B:10:0x002e  */
    /* JADX WARNING: Removed duplicated region for block: B:23:0x0072 A[EDGE_INSN: B:23:0x0072->B:15:0x0072 ?: BREAK  , SYNTHETIC] */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public void deregisterCallback(IndexType r10, CallbackType r11) {
        /*
            r9 = this;
            java.util.Map<IndexType, java.util.List<com.frontier_silicon.NetRemoteLib.EventHelper<IndexType, CallbackType>$CallbackRecord>> r5 = r9.RegisteredCallbacks
            monitor-enter(r5)
            java.util.Map<IndexType, java.util.List<com.frontier_silicon.NetRemoteLib.EventHelper<IndexType, CallbackType>$CallbackRecord>> r4 = r9.RegisteredCallbacks     // Catch:{ all -> 0x007d }
            boolean r4 = r4.containsKey(r10)     // Catch:{ all -> 0x007d }
            if (r4 != 0) goto L_0x0014
            com.frontier_silicon.loggerlib.LogLevel r4 = com.frontier_silicon.loggerlib.LogLevel.Error     // Catch:{ all -> 0x007d }
            java.lang.String r6 = "Attempt to deregister callback using index that has no records against it."
            com.frontier_silicon.NetRemoteLib.NetRemote.log((com.frontier_silicon.loggerlib.LogLevel) r4, (java.lang.String) r6)     // Catch:{ all -> 0x007d }
            monitor-exit(r5)     // Catch:{ all -> 0x007d }
        L_0x0013:
            return
        L_0x0014:
            java.util.Map<IndexType, java.util.List<com.frontier_silicon.NetRemoteLib.EventHelper<IndexType, CallbackType>$CallbackRecord>> r4 = r9.RegisteredCallbacks     // Catch:{ all -> 0x007d }
            java.lang.Object r2 = r4.get(r10)     // Catch:{ all -> 0x007d }
            java.util.List r2 = (java.util.List) r2     // Catch:{ all -> 0x007d }
            com.frontier_silicon.NetRemoteLib.EventHelper$CallbackRecord r3 = new com.frontier_silicon.NetRemoteLib.EventHelper$CallbackRecord     // Catch:{ all -> 0x007d }
            r4 = 0
            r6 = 0
            r3.<init>(r11, r4, r6)     // Catch:{ all -> 0x007d }
            r0 = 0
            java.util.Iterator r4 = r2.iterator()     // Catch:{ all -> 0x007d }
        L_0x0028:
            boolean r6 = r4.hasNext()     // Catch:{ all -> 0x007d }
            if (r6 == 0) goto L_0x0072
            java.lang.Object r1 = r4.next()     // Catch:{ all -> 0x007d }
            com.frontier_silicon.NetRemoteLib.EventHelper$CallbackRecord r1 = (com.frontier_silicon.NetRemoteLib.EventHelper.CallbackRecord) r1     // Catch:{ all -> 0x007d }
            CallbackType r6 = r3.mCallback     // Catch:{ all -> 0x007d }
            CallbackType r7 = r1.mCallback     // Catch:{ all -> 0x007d }
            if (r6 == r7) goto L_0x0040
            boolean r6 = r1.equals(r3)     // Catch:{ all -> 0x007d }
            if (r6 == 0) goto L_0x0028
        L_0x0040:
            r4 = 256(0x100, float:3.59E-43)
            com.frontier_silicon.loggerlib.LogLevel r6 = com.frontier_silicon.loggerlib.LogLevel.Info     // Catch:{ all -> 0x007d }
            java.lang.StringBuilder r7 = new java.lang.StringBuilder     // Catch:{ all -> 0x007d }
            r7.<init>()     // Catch:{ all -> 0x007d }
            java.lang.String r8 = "Removing callback "
            java.lang.StringBuilder r7 = r7.append(r8)     // Catch:{ all -> 0x007d }
            CallbackType r8 = r1.mCallback     // Catch:{ all -> 0x007d }
            java.lang.String r8 = r8.toString()     // Catch:{ all -> 0x007d }
            java.lang.StringBuilder r7 = r7.append(r8)     // Catch:{ all -> 0x007d }
            java.lang.String r8 = " against index "
            java.lang.StringBuilder r7 = r7.append(r8)     // Catch:{ all -> 0x007d }
            java.lang.String r8 = r10.toString()     // Catch:{ all -> 0x007d }
            java.lang.StringBuilder r7 = r7.append(r8)     // Catch:{ all -> 0x007d }
            java.lang.String r7 = r7.toString()     // Catch:{ all -> 0x007d }
            com.frontier_silicon.NetRemoteLib.NetRemote.log((int) r4, (com.frontier_silicon.loggerlib.LogLevel) r6, (java.lang.String) r7)     // Catch:{ all -> 0x007d }
            r2.remove(r1)     // Catch:{ all -> 0x007d }
            r0 = 1
        L_0x0072:
            if (r0 != 0) goto L_0x007b
            com.frontier_silicon.loggerlib.LogLevel r4 = com.frontier_silicon.loggerlib.LogLevel.Error     // Catch:{ all -> 0x007d }
            java.lang.String r6 = "Attempt to deregister callback for a callback that has not been registered."
            com.frontier_silicon.NetRemoteLib.NetRemote.log((com.frontier_silicon.loggerlib.LogLevel) r4, (java.lang.String) r6)     // Catch:{ all -> 0x007d }
        L_0x007b:
            monitor-exit(r5)     // Catch:{ all -> 0x007d }
            goto L_0x0013
        L_0x007d:
            r4 = move-exception
            monitor-exit(r5)     // Catch:{ all -> 0x007d }
            throw r4
        */
        throw new UnsupportedOperationException("Method not decompiled: com.frontier_silicon.NetRemoteLib.EventHelper.deregisterCallback(java.lang.Object, java.lang.Object):void");
    }

    public void deregisterCallbacks(Class type) {
        boolean changesMade;
        String typeName = NetRemote.getClassName(type);
        synchronized (this.RegisteredCallbacks) {
            NetRemote.log(256, LogLevel.Info, "Removing all callbacks for class name" + type.toString());
            for (List<EventHelper<IndexType, CallbackType>.CallbackRecord> list : this.RegisteredCallbacks.values()) {
                do {
                    changesMade = false;
                    Iterator<EventHelper<IndexType, CallbackType>.CallbackRecord> it = list.iterator();
                    while (true) {
                        if (!it.hasNext()) {
                            break;
                        }
                        EventHelper<IndexType, CallbackType>.CallbackRecord item = it.next();
                        if (typeName.equals(NetRemote.getClassName(item.mCallback.getClass()))) {
                            list.remove(item);
                            changesMade = true;
                            continue;
                            break;
                        }
                    }
                } while (changesMade);
            }
        }
    }

    public Collection<EventHelper<IndexType, CallbackType>.CallbackRecord> getCallbacks(IndexType index) {
        Collection<EventHelper<IndexType, CallbackType>.CallbackRecord> unmodifiableCollection;
        synchronized (this.RegisteredCallbacks) {
            if (!this.RegisteredCallbacks.containsKey(index)) {
                unmodifiableCollection = new ArrayList<>();
            } else {
                unmodifiableCollection = Collections.unmodifiableCollection(new ArrayList(this.RegisteredCallbacks.get(index)));
            }
        }
        return unmodifiableCollection;
    }

    public void callCallbacks(IndexType index, final CallCallbackCodeFragment code) {
        Collection<EventHelper<IndexType, CallbackType>.CallbackRecord> callbacks;
        synchronized (this.RegisteredCallbacks) {
            callbacks = getCallbacks(index);
        }
        for (final CallbackRecord record : callbacks) {
            NetRemote.getMainThreadExecutor().executeOnMainThread(new Runnable() {
                public void run() {
                    code.run(record.mCallback, record.mTag);
                }
            }, record.mCallOnMainThread);
        }
    }

    public void updateTag(IndexType index, CallbackType callback, Object newTagValue) {
        synchronized (this.RegisteredCallbacks) {
            for (CallbackRecord record : getCallbacks(index)) {
                if (record.mCallback.equals(callback)) {
                    record.mTag = newTagValue;
                }
            }
        }
    }

    public void clearAllCallbacks() {
        NetRemote.log(256, LogLevel.Info, "Removing ALL callbacks.");
        synchronized (this.RegisteredCallbacks) {
            this.RegisteredCallbacks.clear();
        }
    }
}
