package org.xbill.DNS;

import java.io.IOException;
import java.io.Serializable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.TreeMap;
import org.apache.commons.io.IOUtils;

public class Zone implements Serializable {
    public static final int PRIMARY = 1;
    public static final int SECONDARY = 2;
    private static final long serialVersionUID = -9220510891189510942L;
    private RRset NS;
    private SOARecord SOA;
    private Map data;
    private int dclass;
    private boolean hasWild;
    private Name origin;
    private Object originNode;

    static Map access$000(Zone x0) {
        return x0.data;
    }

    static Object access$100(Zone x0) {
        return x0.originNode;
    }

    static RRset[] access$200(Zone x0, Object x1) {
        return x0.allRRsets(x1);
    }

    static RRset access$300(Zone x0, Object x1, int x2) {
        return x0.oneRRset(x1, x2);
    }

    static Name access$400(Zone x0) {
        return x0.origin;
    }

    class ZoneIterator implements Iterator {
        private int count;
        private RRset[] current;
        private final Zone this$0;
        private boolean wantLastSOA;
        private Iterator zentries;

        ZoneIterator(Zone zone, boolean axfr) {
            this.this$0 = zone;
            synchronized (zone) {
                this.zentries = Zone.access$000(zone).entrySet().iterator();
            }
            this.wantLastSOA = axfr;
            RRset[] sets = Zone.access$200(zone, Zone.access$100(zone));
            this.current = new RRset[sets.length];
            int j = 2;
            for (int i = 0; i < sets.length; i++) {
                int type = sets[i].getType();
                if (type == 6) {
                    this.current[0] = sets[i];
                } else if (type == 2) {
                    this.current[1] = sets[i];
                } else {
                    this.current[j] = sets[i];
                    j++;
                }
            }
        }

        public boolean hasNext() {
            return this.current != null || this.wantLastSOA;
        }

        public Object next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            } else if (this.current == null) {
                this.wantLastSOA = false;
                return Zone.access$300(this.this$0, Zone.access$100(this.this$0), 6);
            } else {
                RRset[] rRsetArr = this.current;
                int i = this.count;
                this.count = i + 1;
                RRset rRset = rRsetArr[i];
                if (this.count != this.current.length) {
                    return rRset;
                }
                this.current = null;
                while (this.zentries.hasNext()) {
                    Map.Entry entry = (Map.Entry) this.zentries.next();
                    if (!entry.getKey().equals(Zone.access$400(this.this$0))) {
                        RRset[] sets = Zone.access$200(this.this$0, entry.getValue());
                        if (sets.length != 0) {
                            this.current = sets;
                            this.count = 0;
                            return rRset;
                        }
                    }
                }
                return rRset;
            }
        }

        public void remove() {
            throw new UnsupportedOperationException();
        }
    }

    private void validate() throws IOException {
        this.originNode = exactName(this.origin);
        if (this.originNode == null) {
            throw new IOException(new StringBuffer().append(this.origin).append(": no data specified").toString());
        }
        RRset rrset = oneRRset(this.originNode, 6);
        if (rrset == null || rrset.size() != 1) {
            throw new IOException(new StringBuffer().append(this.origin).append(": exactly 1 SOA must be specified").toString());
        }
        this.SOA = (SOARecord) rrset.rrs().next();
        this.NS = oneRRset(this.originNode, 2);
        if (this.NS == null) {
            throw new IOException(new StringBuffer().append(this.origin).append(": no NS set specified").toString());
        }
    }

    private final void maybeAddRecord(Record record) throws IOException {
        int rtype = record.getType();
        Name name = record.getName();
        if (rtype == 6 && !name.equals(this.origin)) {
            throw new IOException(new StringBuffer().append("SOA owner ").append(name).append(" does not match zone origin ").append(this.origin).toString());
        } else if (name.subdomain(this.origin)) {
            addRecord(record);
        }
    }

    public Zone(Name zone, String file) throws IOException {
        this.dclass = 1;
        this.data = new TreeMap();
        if (zone == null) {
            throw new IllegalArgumentException("no zone name specified");
        }
        Master m = new Master(file, zone);
        this.origin = zone;
        while (true) {
            Record record = m.nextRecord();
            if (record != null) {
                maybeAddRecord(record);
            } else {
                validate();
                return;
            }
        }
    }

    public Zone(Name zone, Record[] records) throws IOException {
        this.dclass = 1;
        this.data = new TreeMap();
        if (zone == null) {
            throw new IllegalArgumentException("no zone name specified");
        }
        this.origin = zone;
        for (Record maybeAddRecord : records) {
            maybeAddRecord(maybeAddRecord);
        }
        validate();
    }

    private void fromXFR(ZoneTransferIn xfrin) throws IOException, ZoneTransferException {
        this.data = new TreeMap();
        this.origin = xfrin.getName();
        for (Record record : xfrin.run()) {
            maybeAddRecord(record);
        }
        if (!xfrin.isAXFR()) {
            throw new IllegalArgumentException("zones can only be created from AXFRs");
        }
        validate();
    }

    public Zone(ZoneTransferIn xfrin) throws IOException, ZoneTransferException {
        this.dclass = 1;
        fromXFR(xfrin);
    }

    public Zone(Name zone, int dclass2, String remote) throws IOException, ZoneTransferException {
        this.dclass = 1;
        ZoneTransferIn xfrin = ZoneTransferIn.newAXFR(zone, remote, (TSIG) null);
        xfrin.setDClass(dclass2);
        fromXFR(xfrin);
    }

    public Name getOrigin() {
        return this.origin;
    }

    public RRset getNS() {
        return this.NS;
    }

    public SOARecord getSOA() {
        return this.SOA;
    }

    public int getDClass() {
        return this.dclass;
    }

    private synchronized Object exactName(Name name) {
        return this.data.get(name);
    }

    private synchronized RRset[] allRRsets(Object types) {
        RRset[] rRsetArr;
        if (types instanceof List) {
            List typelist = (List) types;
            rRsetArr = (RRset[]) typelist.toArray(new RRset[typelist.size()]);
        } else {
            rRsetArr = new RRset[]{(RRset) types};
        }
        return rRsetArr;
    }

    /* JADX WARNING: Code restructure failed: missing block: B:23:0x0038, code lost:
        if (r3.getType() != r8) goto L_0x003a;
     */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    private synchronized org.xbill.DNS.RRset oneRRset(java.lang.Object r7, int r8) {
        /*
            r6 = this;
            monitor-enter(r6)
            r4 = 255(0xff, float:3.57E-43)
            if (r8 != r4) goto L_0x0010
            java.lang.IllegalArgumentException r4 = new java.lang.IllegalArgumentException     // Catch:{ all -> 0x000d }
            java.lang.String r5 = "oneRRset(ANY)"
            r4.<init>(r5)     // Catch:{ all -> 0x000d }
            throw r4     // Catch:{ all -> 0x000d }
        L_0x000d:
            r4 = move-exception
            monitor-exit(r6)
            throw r4
        L_0x0010:
            boolean r4 = r7 instanceof java.util.List     // Catch:{ all -> 0x000d }
            if (r4 == 0) goto L_0x0030
            r0 = r7
            java.util.List r0 = (java.util.List) r0     // Catch:{ all -> 0x000d }
            r2 = r0
            r1 = 0
        L_0x0019:
            int r4 = r2.size()     // Catch:{ all -> 0x000d }
            if (r1 >= r4) goto L_0x003a
            java.lang.Object r3 = r2.get(r1)     // Catch:{ all -> 0x000d }
            org.xbill.DNS.RRset r3 = (org.xbill.DNS.RRset) r3     // Catch:{ all -> 0x000d }
            int r4 = r3.getType()     // Catch:{ all -> 0x000d }
            if (r4 != r8) goto L_0x002d
        L_0x002b:
            monitor-exit(r6)
            return r3
        L_0x002d:
            int r1 = r1 + 1
            goto L_0x0019
        L_0x0030:
            r0 = r7
            org.xbill.DNS.RRset r0 = (org.xbill.DNS.RRset) r0     // Catch:{ all -> 0x000d }
            r3 = r0
            int r4 = r3.getType()     // Catch:{ all -> 0x000d }
            if (r4 == r8) goto L_0x002b
        L_0x003a:
            r3 = 0
            goto L_0x002b
        */
        throw new UnsupportedOperationException("Method not decompiled: org.xbill.DNS.Zone.oneRRset(java.lang.Object, int):org.xbill.DNS.RRset");
    }

    private synchronized RRset findRRset(Name name, int type) {
        RRset oneRRset;
        Object types = exactName(name);
        if (types == null) {
            oneRRset = null;
        } else {
            oneRRset = oneRRset(types, type);
        }
        return oneRRset;
    }

    /* JADX WARNING: Code restructure failed: missing block: B:26:?, code lost:
        r2.add(r9);
     */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    private synchronized void addRRset(org.xbill.DNS.Name r8, org.xbill.DNS.RRset r9) {
        /*
            r7 = this;
            monitor-enter(r7)
            boolean r6 = r7.hasWild     // Catch:{ all -> 0x0040 }
            if (r6 != 0) goto L_0x000e
            boolean r6 = r8.isWild()     // Catch:{ all -> 0x0040 }
            if (r6 == 0) goto L_0x000e
            r6 = 1
            r7.hasWild = r6     // Catch:{ all -> 0x0040 }
        L_0x000e:
            java.util.Map r6 = r7.data     // Catch:{ all -> 0x0040 }
            java.lang.Object r5 = r6.get(r8)     // Catch:{ all -> 0x0040 }
            if (r5 != 0) goto L_0x001d
            java.util.Map r6 = r7.data     // Catch:{ all -> 0x0040 }
            r6.put(r8, r9)     // Catch:{ all -> 0x0040 }
        L_0x001b:
            monitor-exit(r7)
            return
        L_0x001d:
            int r3 = r9.getType()     // Catch:{ all -> 0x0040 }
            boolean r6 = r5 instanceof java.util.List     // Catch:{ all -> 0x0040 }
            if (r6 == 0) goto L_0x004a
            r0 = r5
            java.util.List r0 = (java.util.List) r0     // Catch:{ all -> 0x0040 }
            r2 = r0
            r1 = 0
        L_0x002a:
            int r6 = r2.size()     // Catch:{ all -> 0x0040 }
            if (r1 >= r6) goto L_0x0046
            java.lang.Object r4 = r2.get(r1)     // Catch:{ all -> 0x0040 }
            org.xbill.DNS.RRset r4 = (org.xbill.DNS.RRset) r4     // Catch:{ all -> 0x0040 }
            int r6 = r4.getType()     // Catch:{ all -> 0x0040 }
            if (r6 != r3) goto L_0x0043
            r2.set(r1, r9)     // Catch:{ all -> 0x0040 }
            goto L_0x001b
        L_0x0040:
            r6 = move-exception
            monitor-exit(r7)
            throw r6
        L_0x0043:
            int r1 = r1 + 1
            goto L_0x002a
        L_0x0046:
            r2.add(r9)     // Catch:{ all -> 0x0040 }
            goto L_0x001b
        L_0x004a:
            r0 = r5
            org.xbill.DNS.RRset r0 = (org.xbill.DNS.RRset) r0     // Catch:{ all -> 0x0040 }
            r4 = r0
            int r6 = r4.getType()     // Catch:{ all -> 0x0040 }
            if (r6 != r3) goto L_0x005a
            java.util.Map r6 = r7.data     // Catch:{ all -> 0x0040 }
            r6.put(r8, r9)     // Catch:{ all -> 0x0040 }
            goto L_0x001b
        L_0x005a:
            java.util.LinkedList r2 = new java.util.LinkedList     // Catch:{ all -> 0x0040 }
            r2.<init>()     // Catch:{ all -> 0x0040 }
            r2.add(r4)     // Catch:{ all -> 0x0040 }
            r2.add(r9)     // Catch:{ all -> 0x0040 }
            java.util.Map r6 = r7.data     // Catch:{ all -> 0x0040 }
            r6.put(r8, r2)     // Catch:{ all -> 0x0040 }
            goto L_0x001b
        */
        throw new UnsupportedOperationException("Method not decompiled: org.xbill.DNS.Zone.addRRset(org.xbill.DNS.Name, org.xbill.DNS.RRset):void");
    }

    private synchronized void removeRRset(Name name, int type) {
        Object types = this.data.get(name);
        if (types != null) {
            if (types instanceof List) {
                List list = (List) types;
                int i = 0;
                while (true) {
                    if (i >= list.size()) {
                        break;
                    } else if (((RRset) list.get(i)).getType() == type) {
                        list.remove(i);
                        if (list.size() == 0) {
                            this.data.remove(name);
                        }
                    } else {
                        i++;
                    }
                }
            } else if (((RRset) types).getType() == type) {
                this.data.remove(name);
            }
        }
    }

    /* JADX WARNING: Code restructure failed: missing block: B:35:?, code lost:
        r8 = new org.xbill.DNS.SetResponse(6);
        r7 = allRRsets(r11);
        r0 = 0;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:37:0x0065, code lost:
        if (r0 >= r7.length) goto L_0x000e;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:38:0x0067, code lost:
        r8.addRRset(r7[r0]);
        r0 = r0 + 1;
     */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    private synchronized org.xbill.DNS.SetResponse lookup(org.xbill.DNS.Name r14, int r15) {
        /*
            r13 = this;
            monitor-enter(r13)
            org.xbill.DNS.Name r12 = r13.origin     // Catch:{ all -> 0x0050 }
            boolean r12 = r14.subdomain(r12)     // Catch:{ all -> 0x0050 }
            if (r12 != 0) goto L_0x0010
            r12 = 1
            org.xbill.DNS.SetResponse r8 = org.xbill.DNS.SetResponse.ofType(r12)     // Catch:{ all -> 0x0050 }
        L_0x000e:
            monitor-exit(r13)
            return r8
        L_0x0010:
            int r3 = r14.labels()     // Catch:{ all -> 0x0050 }
            org.xbill.DNS.Name r12 = r13.origin     // Catch:{ all -> 0x0050 }
            int r5 = r12.labels()     // Catch:{ all -> 0x0050 }
            r9 = r5
        L_0x001b:
            if (r9 > r3) goto L_0x00a8
            if (r9 != r5) goto L_0x0030
            r2 = 1
        L_0x0020:
            if (r9 != r3) goto L_0x0032
            r1 = 1
        L_0x0023:
            if (r2 == 0) goto L_0x0034
            org.xbill.DNS.Name r10 = r13.origin     // Catch:{ all -> 0x0050 }
        L_0x0027:
            java.lang.Object r11 = r13.exactName(r10)     // Catch:{ all -> 0x0050 }
            if (r11 != 0) goto L_0x0040
        L_0x002d:
            int r9 = r9 + 1
            goto L_0x001b
        L_0x0030:
            r2 = 0
            goto L_0x0020
        L_0x0032:
            r1 = 0
            goto L_0x0023
        L_0x0034:
            if (r1 == 0) goto L_0x0038
            r10 = r14
            goto L_0x0027
        L_0x0038:
            org.xbill.DNS.Name r10 = new org.xbill.DNS.Name     // Catch:{ all -> 0x0050 }
            int r12 = r3 - r9
            r10.<init>((org.xbill.DNS.Name) r14, (int) r12)     // Catch:{ all -> 0x0050 }
            goto L_0x0027
        L_0x0040:
            if (r2 != 0) goto L_0x0053
            r12 = 2
            org.xbill.DNS.RRset r4 = r13.oneRRset(r11, r12)     // Catch:{ all -> 0x0050 }
            if (r4 == 0) goto L_0x0053
            org.xbill.DNS.SetResponse r8 = new org.xbill.DNS.SetResponse     // Catch:{ all -> 0x0050 }
            r12 = 3
            r8.<init>(r12, r4)     // Catch:{ all -> 0x0050 }
            goto L_0x000e
        L_0x0050:
            r12 = move-exception
            monitor-exit(r13)
            throw r12
        L_0x0053:
            if (r1 == 0) goto L_0x006f
            r12 = 255(0xff, float:3.57E-43)
            if (r15 != r12) goto L_0x006f
            org.xbill.DNS.SetResponse r8 = new org.xbill.DNS.SetResponse     // Catch:{ all -> 0x0050 }
            r12 = 6
            r8.<init>(r12)     // Catch:{ all -> 0x0050 }
            org.xbill.DNS.RRset[] r7 = r13.allRRsets(r11)     // Catch:{ all -> 0x0050 }
            r0 = 0
        L_0x0064:
            int r12 = r7.length     // Catch:{ all -> 0x0050 }
            if (r0 >= r12) goto L_0x000e
            r12 = r7[r0]     // Catch:{ all -> 0x0050 }
            r8.addRRset(r12)     // Catch:{ all -> 0x0050 }
            int r0 = r0 + 1
            goto L_0x0064
        L_0x006f:
            if (r1 == 0) goto L_0x008f
            org.xbill.DNS.RRset r6 = r13.oneRRset(r11, r15)     // Catch:{ all -> 0x0050 }
            if (r6 == 0) goto L_0x0081
            org.xbill.DNS.SetResponse r8 = new org.xbill.DNS.SetResponse     // Catch:{ all -> 0x0050 }
            r12 = 6
            r8.<init>(r12)     // Catch:{ all -> 0x0050 }
            r8.addRRset(r6)     // Catch:{ all -> 0x0050 }
            goto L_0x000e
        L_0x0081:
            r12 = 5
            org.xbill.DNS.RRset r6 = r13.oneRRset(r11, r12)     // Catch:{ all -> 0x0050 }
            if (r6 == 0) goto L_0x009f
            org.xbill.DNS.SetResponse r8 = new org.xbill.DNS.SetResponse     // Catch:{ all -> 0x0050 }
            r12 = 4
            r8.<init>(r12, r6)     // Catch:{ all -> 0x0050 }
            goto L_0x000e
        L_0x008f:
            r12 = 39
            org.xbill.DNS.RRset r6 = r13.oneRRset(r11, r12)     // Catch:{ all -> 0x0050 }
            if (r6 == 0) goto L_0x009f
            org.xbill.DNS.SetResponse r8 = new org.xbill.DNS.SetResponse     // Catch:{ all -> 0x0050 }
            r12 = 5
            r8.<init>(r12, r6)     // Catch:{ all -> 0x0050 }
            goto L_0x000e
        L_0x009f:
            if (r1 == 0) goto L_0x002d
            r12 = 2
            org.xbill.DNS.SetResponse r8 = org.xbill.DNS.SetResponse.ofType(r12)     // Catch:{ all -> 0x0050 }
            goto L_0x000e
        L_0x00a8:
            boolean r12 = r13.hasWild     // Catch:{ all -> 0x0050 }
            if (r12 == 0) goto L_0x00d1
            r0 = 0
        L_0x00ad:
            int r12 = r3 - r5
            if (r0 >= r12) goto L_0x00d1
            int r12 = r0 + 1
            org.xbill.DNS.Name r10 = r14.wild(r12)     // Catch:{ all -> 0x0050 }
            java.lang.Object r11 = r13.exactName(r10)     // Catch:{ all -> 0x0050 }
            if (r11 != 0) goto L_0x00c0
        L_0x00bd:
            int r0 = r0 + 1
            goto L_0x00ad
        L_0x00c0:
            org.xbill.DNS.RRset r6 = r13.oneRRset(r11, r15)     // Catch:{ all -> 0x0050 }
            if (r6 == 0) goto L_0x00bd
            org.xbill.DNS.SetResponse r8 = new org.xbill.DNS.SetResponse     // Catch:{ all -> 0x0050 }
            r12 = 6
            r8.<init>(r12)     // Catch:{ all -> 0x0050 }
            r8.addRRset(r6)     // Catch:{ all -> 0x0050 }
            goto L_0x000e
        L_0x00d1:
            r12 = 1
            org.xbill.DNS.SetResponse r8 = org.xbill.DNS.SetResponse.ofType(r12)     // Catch:{ all -> 0x0050 }
            goto L_0x000e
        */
        throw new UnsupportedOperationException("Method not decompiled: org.xbill.DNS.Zone.lookup(org.xbill.DNS.Name, int):org.xbill.DNS.SetResponse");
    }

    public SetResponse findRecords(Name name, int type) {
        return lookup(name, type);
    }

    public RRset findExactMatch(Name name, int type) {
        Object types = exactName(name);
        if (types == null) {
            return null;
        }
        return oneRRset(types, type);
    }

    public void addRRset(RRset rrset) {
        addRRset(rrset.getName(), rrset);
    }

    public void addRecord(Record r) {
        Name name = r.getName();
        int rtype = r.getRRsetType();
        synchronized (this) {
            RRset rrset = findRRset(name, rtype);
            if (rrset == null) {
                addRRset(name, new RRset(r));
            } else {
                rrset.addRR(r);
            }
        }
    }

    /* JADX WARNING: Code restructure failed: missing block: B:19:?, code lost:
        return;
     */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public void removeRecord(org.xbill.DNS.Record r6) {
        /*
            r5 = this;
            org.xbill.DNS.Name r0 = r6.getName()
            int r2 = r6.getRRsetType()
            monitor-enter(r5)
            org.xbill.DNS.RRset r1 = r5.findRRset(r0, r2)     // Catch:{ all -> 0x0027 }
            if (r1 != 0) goto L_0x0011
            monitor-exit(r5)     // Catch:{ all -> 0x0027 }
        L_0x0010:
            return
        L_0x0011:
            int r3 = r1.size()     // Catch:{ all -> 0x0027 }
            r4 = 1
            if (r3 != r4) goto L_0x002a
            org.xbill.DNS.Record r3 = r1.first()     // Catch:{ all -> 0x0027 }
            boolean r3 = r3.equals(r6)     // Catch:{ all -> 0x0027 }
            if (r3 == 0) goto L_0x002a
            r5.removeRRset(r0, r2)     // Catch:{ all -> 0x0027 }
        L_0x0025:
            monitor-exit(r5)     // Catch:{ all -> 0x0027 }
            goto L_0x0010
        L_0x0027:
            r3 = move-exception
            monitor-exit(r5)     // Catch:{ all -> 0x0027 }
            throw r3
        L_0x002a:
            r1.deleteRR(r6)     // Catch:{ all -> 0x0027 }
            goto L_0x0025
        */
        throw new UnsupportedOperationException("Method not decompiled: org.xbill.DNS.Zone.removeRecord(org.xbill.DNS.Record):void");
    }

    public Iterator iterator() {
        return new ZoneIterator(this, false);
    }

    public Iterator AXFR() {
        return new ZoneIterator(this, true);
    }

    private void nodeToString(StringBuffer sb, Object node) {
        RRset[] sets = allRRsets(node);
        for (RRset rrset : sets) {
            Iterator it = rrset.rrs();
            while (it.hasNext()) {
                sb.append(new StringBuffer().append(it.next()).append(IOUtils.LINE_SEPARATOR_UNIX).toString());
            }
            Iterator it2 = rrset.sigs();
            while (it2.hasNext()) {
                sb.append(new StringBuffer().append(it2.next()).append(IOUtils.LINE_SEPARATOR_UNIX).toString());
            }
        }
    }

    public synchronized String toMasterFile() {
        StringBuffer sb;
        sb = new StringBuffer();
        nodeToString(sb, this.originNode);
        for (Map.Entry entry : this.data.entrySet()) {
            if (!this.origin.equals(entry.getKey())) {
                nodeToString(sb, entry.getValue());
            }
        }
        return sb.toString();
    }

    public String toString() {
        return toMasterFile();
    }
}
