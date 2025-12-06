package javax.jmdns.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.jmdns.impl.constants.DNSRecordClass;
import javax.jmdns.impl.constants.DNSRecordType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DNSCache extends ConcurrentHashMap<String, List<DNSEntry>> {
    private static Logger logger = LoggerFactory.getLogger(DNSCache.class.getName());
    private static final long serialVersionUID = 3024739453186759259L;

    public DNSCache() {
        this(1024);
    }

    /* JADX INFO: this call moved to the top of the method (can break code semantics) */
    public DNSCache(DNSCache map) {
        this(map != null ? map.size() : 1024);
        if (map != null) {
            putAll(map);
        }
    }

    public DNSCache(int initialCapacity) {
        super(initialCapacity);
    }

    /* access modifiers changed from: protected */
    public Object clone() throws CloneNotSupportedException {
        return new DNSCache(this);
    }

    public Collection<DNSEntry> allValues() {
        List<DNSEntry> allValues = new ArrayList<>();
        for (List<? extends DNSEntry> entry : values()) {
            if (entry != null) {
                allValues.addAll(entry);
            }
        }
        return allValues;
    }

    /* JADX WARNING: No exception handlers in catch block: Catch:{  } */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public java.util.Collection<? extends javax.jmdns.impl.DNSEntry> getDNSEntryList(java.lang.String r4) {
        /*
            r3 = this;
            java.util.Collection r0 = r3._getDNSEntryList(r4)
            if (r0 == 0) goto L_0x0013
            monitor-enter(r0)
            java.util.ArrayList r1 = new java.util.ArrayList     // Catch:{ all -> 0x000f }
            r1.<init>(r0)     // Catch:{ all -> 0x000f }
            monitor-exit(r0)     // Catch:{ all -> 0x0018 }
            r0 = r1
        L_0x000e:
            return r0
        L_0x000f:
            r2 = move-exception
            r1 = r0
        L_0x0011:
            monitor-exit(r0)     // Catch:{ all -> 0x0018 }
            throw r2
        L_0x0013:
            java.util.List r0 = java.util.Collections.emptyList()
            goto L_0x000e
        L_0x0018:
            r2 = move-exception
            goto L_0x0011
        */
        throw new UnsupportedOperationException("Method not decompiled: javax.jmdns.impl.DNSCache.getDNSEntryList(java.lang.String):java.util.Collection");
    }

    private Collection<? extends DNSEntry> _getDNSEntryList(String name) {
        return (Collection) get(name != null ? name.toLowerCase() : null);
    }

    public DNSEntry getDNSEntry(DNSEntry dnsEntry) {
        Collection<? extends DNSEntry> entryList;
        DNSEntry result = null;
        if (!(dnsEntry == null || (entryList = _getDNSEntryList(dnsEntry.getKey())) == null)) {
            synchronized (entryList) {
                Iterator<? extends DNSEntry> it = entryList.iterator();
                while (true) {
                    if (!it.hasNext()) {
                        break;
                    }
                    DNSEntry testDNSEntry = (DNSEntry) it.next();
                    if (testDNSEntry.isSameEntry(dnsEntry)) {
                        result = testDNSEntry;
                        break;
                    }
                }
            }
        }
        return result;
    }

    public DNSEntry getDNSEntry(String name, DNSRecordType type, DNSRecordClass recordClass) {
        DNSEntry result = null;
        Collection<? extends DNSEntry> entryList = _getDNSEntryList(name);
        if (entryList != null) {
            synchronized (entryList) {
                Iterator<? extends DNSEntry> it = entryList.iterator();
                while (true) {
                    if (!it.hasNext()) {
                        break;
                    }
                    DNSEntry testDNSEntry = (DNSEntry) it.next();
                    if (testDNSEntry.matchRecordType(type) && testDNSEntry.matchRecordClass(recordClass)) {
                        result = testDNSEntry;
                        break;
                    }
                }
            }
        }
        return result;
    }

    public Collection<? extends DNSEntry> getDNSEntryList(String name, DNSRecordType type, DNSRecordClass recordClass) {
        Collection<? extends DNSEntry> entryList = _getDNSEntryList(name);
        if (entryList == null) {
            return Collections.emptyList();
        }
        synchronized (entryList) {
            try {
                Collection<? extends DNSEntry> entryList2 = new ArrayList<>(entryList);
                try {
                    Iterator<? extends DNSEntry> i = entryList2.iterator();
                    while (i.hasNext()) {
                        DNSEntry testDNSEntry = (DNSEntry) i.next();
                        if (!testDNSEntry.matchRecordType(type) || !testDNSEntry.matchRecordClass(recordClass)) {
                            i.remove();
                        }
                    }
                    return entryList2;
                } catch (Throwable th) {
                    th = th;
                    throw th;
                }
            } catch (Throwable th2) {
                th = th2;
                Collection<? extends DNSEntry> collection = entryList;
                throw th;
            }
        }
    }

    public boolean addDNSEntry(DNSEntry dnsEntry) {
        if (dnsEntry == null) {
            return false;
        }
        List<DNSEntry> entryList = (List) get(dnsEntry.getKey());
        if (entryList == null) {
            putIfAbsent(dnsEntry.getKey(), new ArrayList());
            entryList = (List) get(dnsEntry.getKey());
        }
        synchronized (entryList) {
            entryList.add(dnsEntry);
        }
        return true;
    }

    public boolean removeDNSEntry(DNSEntry dnsEntry) {
        List<DNSEntry> entryList;
        if (!(dnsEntry == null || (entryList = (List) get(dnsEntry.getKey())) == null)) {
            synchronized (entryList) {
                entryList.remove(dnsEntry);
            }
        }
        return false;
    }

    public boolean replaceDNSEntry(DNSEntry newDNSEntry, DNSEntry existingDNSEntry) {
        if (newDNSEntry == null || existingDNSEntry == null || !newDNSEntry.getKey().equals(existingDNSEntry.getKey())) {
            return false;
        }
        List<DNSEntry> entryList = (List) get(newDNSEntry.getKey());
        if (entryList == null) {
            putIfAbsent(newDNSEntry.getKey(), new ArrayList());
            entryList = (List) get(newDNSEntry.getKey());
        }
        synchronized (entryList) {
            entryList.remove(existingDNSEntry);
            entryList.add(newDNSEntry);
        }
        return true;
    }

    public synchronized String toString() {
        StringBuilder sb;
        sb = new StringBuilder(2000);
        sb.append("\n\t---- cache ----");
        for (Map.Entry<String, List<DNSEntry>> entry : entrySet()) {
            sb.append("\n\n\t\tname '").append(entry.getKey()).append('\'');
            List<DNSEntry> entryList = entry.getValue();
            if (entryList == null || entryList.isEmpty()) {
                sb.append(" : no entries");
            } else {
                synchronized (entryList) {
                    for (DNSEntry dnsEntry : entryList) {
                        sb.append("\n\t\t\t").append(dnsEntry.toString());
                    }
                }
            }
        }
        return sb.toString();
    }

    public void logCachedContent() {
        if (logger.isTraceEnabled()) {
            logger.trace("Cached DNSEntries: {}", (Object) toString());
        }
    }
}
