package org.xbill.DNS;

import android.support.v7.widget.ActivityChooserView;
import java.io.IOException;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.commons.io.IOUtils;

public class Cache {
    private static final int defaultMaxEntries = 50000;
    private CacheMap data;
    private int dclass;
    private int maxcache;
    private int maxncache;

    private interface Element {
        int compareCredibility(int i);

        boolean expired();

        int getType();
    }

    static int access$000(long x0, long x1) {
        return limitExpire(x0, x1);
    }

    private static int limitExpire(long ttl, long maxttl) {
        if (maxttl >= 0 && maxttl < ttl) {
            ttl = maxttl;
        }
        long expire = (System.currentTimeMillis() / 1000) + ttl;
        if (expire < 0 || expire > TTL.MAX_VALUE) {
            return ActivityChooserView.ActivityChooserViewAdapter.MAX_ACTIVITY_COUNT_UNLIMITED;
        }
        return (int) expire;
    }

    private static class CacheRRset extends RRset implements Element {
        private static final long serialVersionUID = 5971755205903597024L;
        int credibility;
        int expire;

        public CacheRRset(Record rec, int cred, long maxttl) {
            this.credibility = cred;
            this.expire = Cache.access$000(rec.getTTL(), maxttl);
            addRR(rec);
        }

        public CacheRRset(RRset rrset, int cred, long maxttl) {
            super(rrset);
            this.credibility = cred;
            this.expire = Cache.access$000(rrset.getTTL(), maxttl);
        }

        public final boolean expired() {
            return ((int) (System.currentTimeMillis() / 1000)) >= this.expire;
        }

        public final int compareCredibility(int cred) {
            return this.credibility - cred;
        }

        public String toString() {
            StringBuffer sb = new StringBuffer();
            sb.append(super.toString());
            sb.append(" cl = ");
            sb.append(this.credibility);
            return sb.toString();
        }
    }

    private static class NegativeElement implements Element {
        int credibility;
        int expire;
        Name name;
        int type;

        public NegativeElement(Name name2, int type2, SOARecord soa, int cred, long maxttl) {
            this.name = name2;
            this.type = type2;
            long cttl = soa != null ? soa.getMinimum() : 0;
            this.credibility = cred;
            this.expire = Cache.access$000(cttl, maxttl);
        }

        public int getType() {
            return this.type;
        }

        public final boolean expired() {
            return ((int) (System.currentTimeMillis() / 1000)) >= this.expire;
        }

        public final int compareCredibility(int cred) {
            return this.credibility - cred;
        }

        public String toString() {
            StringBuffer sb = new StringBuffer();
            if (this.type == 0) {
                sb.append(new StringBuffer().append("NXDOMAIN ").append(this.name).toString());
            } else {
                sb.append(new StringBuffer().append("NXRRSET ").append(this.name).append(" ").append(Type.string(this.type)).toString());
            }
            sb.append(" cl = ");
            sb.append(this.credibility);
            return sb.toString();
        }
    }

    private static class CacheMap extends LinkedHashMap {
        private int maxsize = -1;

        CacheMap(int maxsize2) {
            super(16, 0.75f, true);
            this.maxsize = maxsize2;
        }

        /* access modifiers changed from: package-private */
        public int getMaxSize() {
            return this.maxsize;
        }

        /* access modifiers changed from: package-private */
        public void setMaxSize(int maxsize2) {
            this.maxsize = maxsize2;
        }

        /* access modifiers changed from: protected */
        public boolean removeEldestEntry(Map.Entry eldest) {
            return this.maxsize >= 0 && size() > this.maxsize;
        }
    }

    public Cache(int dclass2) {
        this.maxncache = -1;
        this.maxcache = -1;
        this.dclass = dclass2;
        this.data = new CacheMap(defaultMaxEntries);
    }

    public Cache() {
        this(1);
    }

    public Cache(String file) throws IOException {
        this.maxncache = -1;
        this.maxcache = -1;
        this.data = new CacheMap(defaultMaxEntries);
        Master m = new Master(file);
        while (true) {
            Record record = m.nextRecord();
            if (record != null) {
                addRecord(record, 0, m);
            } else {
                return;
            }
        }
    }

    private synchronized Object exactName(Name name) {
        return this.data.get(name);
    }

    private synchronized void removeName(Name name) {
        this.data.remove(name);
    }

    private synchronized Element[] allElements(Object types) {
        Element[] elementArr;
        if (types instanceof List) {
            List typelist = (List) types;
            elementArr = (Element[]) typelist.toArray(new Element[typelist.size()]);
        } else {
            elementArr = new Element[]{(Element) types};
        }
        return elementArr;
    }

    private synchronized Element oneElement(Name name, Object types, int type, int minCred) {
        Element found;
        found = null;
        if (type == 255) {
            throw new IllegalArgumentException("oneElement(ANY)");
        }
        if (types instanceof List) {
            List list = (List) types;
            int i = 0;
            while (true) {
                if (i >= list.size()) {
                    break;
                }
                Element set = (Element) list.get(i);
                if (set.getType() == type) {
                    found = set;
                    break;
                }
                i++;
            }
        } else {
            Element set2 = (Element) types;
            if (set2.getType() == type) {
                found = set2;
            }
        }
        if (found == null) {
            found = null;
        } else if (found.expired()) {
            removeElement(name, type);
            found = null;
        } else if (found.compareCredibility(minCred) < 0) {
            found = null;
        }
        return found;
    }

    private synchronized Element findElement(Name name, int type, int minCred) {
        Element oneElement;
        Object types = exactName(name);
        if (types == null) {
            oneElement = null;
        } else {
            oneElement = oneElement(name, types, type, minCred);
        }
        return oneElement;
    }

    /* JADX WARNING: Code restructure failed: missing block: B:21:?, code lost:
        r3.add(r9);
     */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    private synchronized void addElement(org.xbill.DNS.Name r8, org.xbill.DNS.Cache.Element r9) {
        /*
            r7 = this;
            monitor-enter(r7)
            org.xbill.DNS.Cache$CacheMap r6 = r7.data     // Catch:{ all -> 0x0033 }
            java.lang.Object r5 = r6.get(r8)     // Catch:{ all -> 0x0033 }
            if (r5 != 0) goto L_0x0010
            org.xbill.DNS.Cache$CacheMap r6 = r7.data     // Catch:{ all -> 0x0033 }
            r6.put(r8, r9)     // Catch:{ all -> 0x0033 }
        L_0x000e:
            monitor-exit(r7)
            return
        L_0x0010:
            int r4 = r9.getType()     // Catch:{ all -> 0x0033 }
            boolean r6 = r5 instanceof java.util.List     // Catch:{ all -> 0x0033 }
            if (r6 == 0) goto L_0x003d
            r0 = r5
            java.util.List r0 = (java.util.List) r0     // Catch:{ all -> 0x0033 }
            r3 = r0
            r2 = 0
        L_0x001d:
            int r6 = r3.size()     // Catch:{ all -> 0x0033 }
            if (r2 >= r6) goto L_0x0039
            java.lang.Object r1 = r3.get(r2)     // Catch:{ all -> 0x0033 }
            org.xbill.DNS.Cache$Element r1 = (org.xbill.DNS.Cache.Element) r1     // Catch:{ all -> 0x0033 }
            int r6 = r1.getType()     // Catch:{ all -> 0x0033 }
            if (r6 != r4) goto L_0x0036
            r3.set(r2, r9)     // Catch:{ all -> 0x0033 }
            goto L_0x000e
        L_0x0033:
            r6 = move-exception
            monitor-exit(r7)
            throw r6
        L_0x0036:
            int r2 = r2 + 1
            goto L_0x001d
        L_0x0039:
            r3.add(r9)     // Catch:{ all -> 0x0033 }
            goto L_0x000e
        L_0x003d:
            r0 = r5
            org.xbill.DNS.Cache$Element r0 = (org.xbill.DNS.Cache.Element) r0     // Catch:{ all -> 0x0033 }
            r1 = r0
            int r6 = r1.getType()     // Catch:{ all -> 0x0033 }
            if (r6 != r4) goto L_0x004d
            org.xbill.DNS.Cache$CacheMap r6 = r7.data     // Catch:{ all -> 0x0033 }
            r6.put(r8, r9)     // Catch:{ all -> 0x0033 }
            goto L_0x000e
        L_0x004d:
            java.util.LinkedList r3 = new java.util.LinkedList     // Catch:{ all -> 0x0033 }
            r3.<init>()     // Catch:{ all -> 0x0033 }
            r3.add(r1)     // Catch:{ all -> 0x0033 }
            r3.add(r9)     // Catch:{ all -> 0x0033 }
            org.xbill.DNS.Cache$CacheMap r6 = r7.data     // Catch:{ all -> 0x0033 }
            r6.put(r8, r3)     // Catch:{ all -> 0x0033 }
            goto L_0x000e
        */
        throw new UnsupportedOperationException("Method not decompiled: org.xbill.DNS.Cache.addElement(org.xbill.DNS.Name, org.xbill.DNS.Cache$Element):void");
    }

    private synchronized void removeElement(Name name, int type) {
        Object types = this.data.get(name);
        if (types != null) {
            if (types instanceof List) {
                List list = (List) types;
                int i = 0;
                while (true) {
                    if (i >= list.size()) {
                        break;
                    } else if (((Element) list.get(i)).getType() == type) {
                        list.remove(i);
                        if (list.size() == 0) {
                            this.data.remove(name);
                        }
                    } else {
                        i++;
                    }
                }
            } else if (((Element) types).getType() == type) {
                this.data.remove(name);
            }
        }
    }

    public synchronized void clearCache() {
        this.data.clear();
    }

    public synchronized void addRecord(Record r, int cred, Object o) {
        Name name = r.getName();
        int type = r.getRRsetType();
        if (Type.isRR(type)) {
            Element element = findElement(name, type, cred);
            if (element == null) {
                addRRset(new CacheRRset(r, cred, (long) this.maxcache), cred);
            } else if (element.compareCredibility(cred) == 0 && (element instanceof CacheRRset)) {
                ((CacheRRset) element).addRR(r);
            }
        }
    }

    public synchronized void addRRset(RRset rrset, int cred) {
        CacheRRset crrset;
        long ttl = rrset.getTTL();
        Name name = rrset.getName();
        int type = rrset.getType();
        Element element = findElement(name, type, 0);
        if (ttl != 0) {
            if (element != null) {
                if (element.compareCredibility(cred) <= 0) {
                    element = null;
                }
            }
            if (element == null) {
                if (rrset instanceof CacheRRset) {
                    crrset = (CacheRRset) rrset;
                } else {
                    crrset = new CacheRRset(rrset, cred, (long) this.maxcache);
                }
                addElement(name, crrset);
            }
        } else if (element != null && element.compareCredibility(cred) <= 0) {
            removeElement(name, type);
        }
    }

    public synchronized void addNegative(Name name, int type, SOARecord soa, int cred) {
        long ttl = 0;
        if (soa != null) {
            ttl = soa.getTTL();
        }
        Element element = findElement(name, type, 0);
        if (ttl != 0) {
            if (element != null) {
                if (element.compareCredibility(cred) <= 0) {
                    element = null;
                }
            }
            if (element == null) {
                addElement(name, new NegativeElement(name, type, soa, cred, (long) this.maxncache));
            }
        } else if (element != null && element.compareCredibility(cred) <= 0) {
            removeElement(name, type);
        }
    }

    /* access modifiers changed from: protected */
    /* JADX WARNING: Code restructure failed: missing block: B:51:?, code lost:
        r7 = new org.xbill.DNS.SetResponse(2);
     */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public synchronized org.xbill.DNS.SetResponse lookup(org.xbill.DNS.Name r13, int r14, int r15) {
        /*
            r12 = this;
            monitor-enter(r12)
            int r6 = r13.labels()     // Catch:{ all -> 0x0084 }
            r8 = r6
        L_0x0006:
            r11 = 1
            if (r8 < r11) goto L_0x00dc
            r11 = 1
            if (r8 != r11) goto L_0x001f
            r5 = 1
        L_0x000d:
            if (r8 != r6) goto L_0x0021
            r4 = 1
        L_0x0010:
            if (r5 == 0) goto L_0x0023
            org.xbill.DNS.Name r9 = org.xbill.DNS.Name.root     // Catch:{ all -> 0x0084 }
        L_0x0014:
            org.xbill.DNS.Cache$CacheMap r11 = r12.data     // Catch:{ all -> 0x0084 }
            java.lang.Object r10 = r11.get(r9)     // Catch:{ all -> 0x0084 }
            if (r10 != 0) goto L_0x002f
        L_0x001c:
            int r8 = r8 + -1
            goto L_0x0006
        L_0x001f:
            r5 = 0
            goto L_0x000d
        L_0x0021:
            r4 = 0
            goto L_0x0010
        L_0x0023:
            if (r4 == 0) goto L_0x0027
            r9 = r13
            goto L_0x0014
        L_0x0027:
            org.xbill.DNS.Name r9 = new org.xbill.DNS.Name     // Catch:{ all -> 0x0084 }
            int r11 = r6 - r8
            r9.<init>((org.xbill.DNS.Name) r13, (int) r11)     // Catch:{ all -> 0x0084 }
            goto L_0x0014
        L_0x002f:
            if (r4 == 0) goto L_0x006c
            r11 = 255(0xff, float:3.57E-43)
            if (r14 != r11) goto L_0x006c
            org.xbill.DNS.SetResponse r7 = new org.xbill.DNS.SetResponse     // Catch:{ all -> 0x0084 }
            r11 = 6
            r7.<init>(r11)     // Catch:{ all -> 0x0084 }
            org.xbill.DNS.Cache$Element[] r2 = r12.allElements(r10)     // Catch:{ all -> 0x0084 }
            r0 = 0
            r3 = 0
        L_0x0041:
            int r11 = r2.length     // Catch:{ all -> 0x0084 }
            if (r3 >= r11) goto L_0x0068
            r1 = r2[r3]     // Catch:{ all -> 0x0084 }
            boolean r11 = r1.expired()     // Catch:{ all -> 0x0084 }
            if (r11 == 0) goto L_0x0056
            int r11 = r1.getType()     // Catch:{ all -> 0x0084 }
            r12.removeElement(r9, r11)     // Catch:{ all -> 0x0084 }
        L_0x0053:
            int r3 = r3 + 1
            goto L_0x0041
        L_0x0056:
            boolean r11 = r1 instanceof org.xbill.DNS.Cache.CacheRRset     // Catch:{ all -> 0x0084 }
            if (r11 == 0) goto L_0x0053
            int r11 = r1.compareCredibility(r15)     // Catch:{ all -> 0x0084 }
            if (r11 < 0) goto L_0x0053
            org.xbill.DNS.Cache$CacheRRset r1 = (org.xbill.DNS.Cache.CacheRRset) r1     // Catch:{ all -> 0x0084 }
            r7.addRRset(r1)     // Catch:{ all -> 0x0084 }
            int r0 = r0 + 1
            goto L_0x0053
        L_0x0068:
            if (r0 <= 0) goto L_0x00b9
        L_0x006a:
            monitor-exit(r12)
            return r7
        L_0x006c:
            if (r4 == 0) goto L_0x00a4
            org.xbill.DNS.Cache$Element r1 = r12.oneElement(r9, r10, r14, r15)     // Catch:{ all -> 0x0084 }
            if (r1 == 0) goto L_0x0087
            boolean r11 = r1 instanceof org.xbill.DNS.Cache.CacheRRset     // Catch:{ all -> 0x0084 }
            if (r11 == 0) goto L_0x0087
            org.xbill.DNS.SetResponse r7 = new org.xbill.DNS.SetResponse     // Catch:{ all -> 0x0084 }
            r11 = 6
            r7.<init>(r11)     // Catch:{ all -> 0x0084 }
            org.xbill.DNS.Cache$CacheRRset r1 = (org.xbill.DNS.Cache.CacheRRset) r1     // Catch:{ all -> 0x0084 }
            r7.addRRset(r1)     // Catch:{ all -> 0x0084 }
            goto L_0x006a
        L_0x0084:
            r11 = move-exception
            monitor-exit(r12)
            throw r11
        L_0x0087:
            if (r1 == 0) goto L_0x0090
            org.xbill.DNS.SetResponse r7 = new org.xbill.DNS.SetResponse     // Catch:{ all -> 0x0084 }
            r11 = 2
            r7.<init>(r11)     // Catch:{ all -> 0x0084 }
            goto L_0x006a
        L_0x0090:
            r11 = 5
            org.xbill.DNS.Cache$Element r1 = r12.oneElement(r9, r10, r11, r15)     // Catch:{ all -> 0x0084 }
            if (r1 == 0) goto L_0x00b9
            boolean r11 = r1 instanceof org.xbill.DNS.Cache.CacheRRset     // Catch:{ all -> 0x0084 }
            if (r11 == 0) goto L_0x00b9
            org.xbill.DNS.SetResponse r7 = new org.xbill.DNS.SetResponse     // Catch:{ all -> 0x0084 }
            r11 = 4
            org.xbill.DNS.Cache$CacheRRset r1 = (org.xbill.DNS.Cache.CacheRRset) r1     // Catch:{ all -> 0x0084 }
            r7.<init>(r11, r1)     // Catch:{ all -> 0x0084 }
            goto L_0x006a
        L_0x00a4:
            r11 = 39
            org.xbill.DNS.Cache$Element r1 = r12.oneElement(r9, r10, r11, r15)     // Catch:{ all -> 0x0084 }
            if (r1 == 0) goto L_0x00b9
            boolean r11 = r1 instanceof org.xbill.DNS.Cache.CacheRRset     // Catch:{ all -> 0x0084 }
            if (r11 == 0) goto L_0x00b9
            org.xbill.DNS.SetResponse r7 = new org.xbill.DNS.SetResponse     // Catch:{ all -> 0x0084 }
            r11 = 5
            org.xbill.DNS.Cache$CacheRRset r1 = (org.xbill.DNS.Cache.CacheRRset) r1     // Catch:{ all -> 0x0084 }
            r7.<init>(r11, r1)     // Catch:{ all -> 0x0084 }
            goto L_0x006a
        L_0x00b9:
            r11 = 2
            org.xbill.DNS.Cache$Element r1 = r12.oneElement(r9, r10, r11, r15)     // Catch:{ all -> 0x0084 }
            if (r1 == 0) goto L_0x00cd
            boolean r11 = r1 instanceof org.xbill.DNS.Cache.CacheRRset     // Catch:{ all -> 0x0084 }
            if (r11 == 0) goto L_0x00cd
            org.xbill.DNS.SetResponse r7 = new org.xbill.DNS.SetResponse     // Catch:{ all -> 0x0084 }
            r11 = 3
            org.xbill.DNS.Cache$CacheRRset r1 = (org.xbill.DNS.Cache.CacheRRset) r1     // Catch:{ all -> 0x0084 }
            r7.<init>(r11, r1)     // Catch:{ all -> 0x0084 }
            goto L_0x006a
        L_0x00cd:
            if (r4 == 0) goto L_0x001c
            r11 = 0
            org.xbill.DNS.Cache$Element r1 = r12.oneElement(r9, r10, r11, r15)     // Catch:{ all -> 0x0084 }
            if (r1 == 0) goto L_0x001c
            r11 = 1
            org.xbill.DNS.SetResponse r7 = org.xbill.DNS.SetResponse.ofType(r11)     // Catch:{ all -> 0x0084 }
            goto L_0x006a
        L_0x00dc:
            r11 = 0
            org.xbill.DNS.SetResponse r7 = org.xbill.DNS.SetResponse.ofType(r11)     // Catch:{ all -> 0x0084 }
            goto L_0x006a
        */
        throw new UnsupportedOperationException("Method not decompiled: org.xbill.DNS.Cache.lookup(org.xbill.DNS.Name, int, int):org.xbill.DNS.SetResponse");
    }

    public SetResponse lookupRecords(Name name, int type, int minCred) {
        return lookup(name, type, minCred);
    }

    private RRset[] findRecords(Name name, int type, int minCred) {
        SetResponse cr = lookupRecords(name, type, minCred);
        if (cr.isSuccessful()) {
            return cr.answers();
        }
        return null;
    }

    public RRset[] findRecords(Name name, int type) {
        return findRecords(name, type, 3);
    }

    public RRset[] findAnyRecords(Name name, int type) {
        return findRecords(name, type, 2);
    }

    private final int getCred(int section, boolean isAuth) {
        if (section == 1) {
            if (isAuth) {
                return 4;
            }
            return 3;
        } else if (section == 2) {
            if (!isAuth) {
                return 3;
            }
            return 4;
        } else if (section == 3) {
            return 1;
        } else {
            throw new IllegalArgumentException("getCred: invalid section");
        }
    }

    private static void markAdditional(RRset rrset, Set names) {
        if (rrset.first().getAdditionalName() != null) {
            Iterator it = rrset.rrs();
            while (it.hasNext()) {
                Name name = ((Record) it.next()).getAdditionalName();
                if (name != null) {
                    names.add(name);
                }
            }
        }
    }

    public SetResponse addMessage(Message in) {
        int cachetype;
        int responseType;
        boolean isAuth = in.getHeader().getFlag(5);
        Record question = in.getQuestion();
        int rcode = in.getHeader().getRcode();
        boolean completed = false;
        SetResponse response = null;
        boolean verbose = Options.check("verbosecache");
        if ((rcode != 0 && rcode != 3) || question == null) {
            return null;
        }
        Name qname = question.getName();
        int qtype = question.getType();
        int qclass = question.getDClass();
        Name curname = qname;
        HashSet additionalNames = new HashSet();
        RRset[] answers = in.getSectionRRsets(1);
        for (int i = 0; i < answers.length; i++) {
            if (answers[i].getDClass() == qclass) {
                int type = answers[i].getType();
                Name name = answers[i].getName();
                int cred = getCred(1, isAuth);
                if ((type == qtype || qtype == 255) && name.equals(curname)) {
                    addRRset(answers[i], cred);
                    completed = true;
                    if (curname == qname) {
                        if (response == null) {
                            response = new SetResponse(6);
                        }
                        response.addRRset(answers[i]);
                    }
                    markAdditional(answers[i], additionalNames);
                } else if (type == 5 && name.equals(curname)) {
                    addRRset(answers[i], cred);
                    if (curname == qname) {
                        response = new SetResponse(4, answers[i]);
                    }
                    curname = ((CNAMERecord) answers[i].first()).getTarget();
                } else if (type == 39 && curname.subdomain(name)) {
                    addRRset(answers[i], cred);
                    if (curname == qname) {
                        response = new SetResponse(5, answers[i]);
                    }
                    try {
                        curname = curname.fromDNAME((DNAMERecord) answers[i].first());
                    } catch (NameTooLongException e) {
                    }
                }
            }
        }
        RRset[] auth = in.getSectionRRsets(2);
        RRset soa = null;
        RRset ns = null;
        for (int i2 = 0; i2 < auth.length; i2++) {
            if (auth[i2].getType() == 6 && curname.subdomain(auth[i2].getName())) {
                soa = auth[i2];
            } else if (auth[i2].getType() == 2 && curname.subdomain(auth[i2].getName())) {
                ns = auth[i2];
            }
        }
        if (!completed) {
            if (rcode == 3) {
                cachetype = 0;
            } else {
                cachetype = qtype;
            }
            if (rcode == 3 || soa != null || ns == null) {
                int cred2 = getCred(2, isAuth);
                SOARecord soarec = null;
                if (soa != null) {
                    soarec = (SOARecord) soa.first();
                }
                addNegative(curname, cachetype, soarec, cred2);
                if (response == null) {
                    if (rcode == 3) {
                        responseType = 1;
                    } else {
                        responseType = 2;
                    }
                    response = SetResponse.ofType(responseType);
                }
            } else {
                addRRset(ns, getCred(2, isAuth));
                markAdditional(ns, additionalNames);
                if (response == null) {
                    response = new SetResponse(3, ns);
                }
            }
        } else if (rcode == 0 && ns != null) {
            addRRset(ns, getCred(2, isAuth));
            markAdditional(ns, additionalNames);
        }
        RRset[] addl = in.getSectionRRsets(3);
        for (int i3 = 0; i3 < addl.length; i3++) {
            int type2 = addl[i3].getType();
            if ((type2 == 1 || type2 == 28 || type2 == 38) && additionalNames.contains(addl[i3].getName())) {
                addRRset(addl[i3], getCred(3, isAuth));
            }
        }
        if (verbose) {
            System.out.println(new StringBuffer().append("addMessage: ").append(response).toString());
        }
        return response;
    }

    public void flushSet(Name name, int type) {
        removeElement(name, type);
    }

    public void flushName(Name name) {
        removeName(name);
    }

    public void setMaxNCache(int seconds) {
        this.maxncache = seconds;
    }

    public int getMaxNCache() {
        return this.maxncache;
    }

    public void setMaxCache(int seconds) {
        this.maxcache = seconds;
    }

    public int getMaxCache() {
        return this.maxcache;
    }

    public int getSize() {
        return this.data.size();
    }

    public int getMaxEntries() {
        return this.data.getMaxSize();
    }

    public void setMaxEntries(int entries) {
        this.data.setMaxSize(entries);
    }

    public int getDClass() {
        return this.dclass;
    }

    public String toString() {
        StringBuffer sb = new StringBuffer();
        synchronized (this) {
            for (Object allElements : this.data.values()) {
                Element[] elements = allElements(allElements);
                for (Element append : elements) {
                    sb.append(append);
                    sb.append(IOUtils.LINE_SEPARATOR_UNIX);
                }
            }
        }
        return sb.toString();
    }
}
