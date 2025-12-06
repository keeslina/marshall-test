package defpackage;

import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.InterruptedIOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import org.xbill.DNS.Address;
import org.xbill.DNS.CNAMERecord;
import org.xbill.DNS.Cache;
import org.xbill.DNS.DNAMERecord;
import org.xbill.DNS.Header;
import org.xbill.DNS.Message;
import org.xbill.DNS.Name;
import org.xbill.DNS.NameTooLongException;
import org.xbill.DNS.OPTRecord;
import org.xbill.DNS.RRset;
import org.xbill.DNS.Record;
import org.xbill.DNS.SetResponse;
import org.xbill.DNS.TSIG;
import org.xbill.DNS.TSIGRecord;
import org.xbill.DNS.Type;
import org.xbill.DNS.Zone;
import org.xbill.DNS.ZoneTransferException;

/* renamed from: jnamed  reason: default package */
public class jnamed {
    static final int FLAG_DNSSECOK = 1;
    static final int FLAG_SIGONLY = 2;
    Map TSIGs;
    Map caches;
    Map znames;

    private static String addrport(InetAddress addr, int port) {
        return new StringBuffer().append(addr.getHostAddress()).append("#").append(port).toString();
    }

    public jnamed(String conffile) throws IOException, ZoneTransferException {
        ArrayList<Integer> arrayList = new ArrayList<>();
        List<InetAddress> addresses = new ArrayList<>();
        try {
            FileInputStream fs = new FileInputStream(conffile);
            BufferedReader br = new BufferedReader(new InputStreamReader(fs));
            try {
                this.caches = new HashMap();
                this.znames = new HashMap();
                this.TSIGs = new HashMap();
                while (true) {
                    String line = br.readLine();
                    if (line == null) {
                        break;
                    }
                    StringTokenizer stringTokenizer = new StringTokenizer(line);
                    if (stringTokenizer.hasMoreTokens()) {
                        String keyword = stringTokenizer.nextToken();
                        if (!stringTokenizer.hasMoreTokens()) {
                            System.out.println(new StringBuffer().append("Invalid line: ").append(line).toString());
                        } else if (keyword.charAt(0) != '#') {
                            if (keyword.equals("primary")) {
                                addPrimaryZone(stringTokenizer.nextToken(), stringTokenizer.nextToken());
                            } else if (keyword.equals("secondary")) {
                                addSecondaryZone(stringTokenizer.nextToken(), stringTokenizer.nextToken());
                            } else if (keyword.equals("cache")) {
                                this.caches.put(new Integer(1), new Cache(stringTokenizer.nextToken()));
                            } else if (keyword.equals("key")) {
                                String s1 = stringTokenizer.nextToken();
                                String s2 = stringTokenizer.nextToken();
                                if (stringTokenizer.hasMoreTokens()) {
                                    addTSIG(s1, s2, stringTokenizer.nextToken());
                                } else {
                                    addTSIG("hmac-md5", s1, s2);
                                }
                            } else if (keyword.equals("port")) {
                                arrayList.add(Integer.valueOf(stringTokenizer.nextToken()));
                            } else if (keyword.equals("address")) {
                                addresses.add(Address.getByAddress(stringTokenizer.nextToken()));
                            } else {
                                System.out.println(new StringBuffer().append("unknown keyword: ").append(keyword).toString());
                            }
                        }
                    }
                }
                if (arrayList.size() == 0) {
                    arrayList.add(new Integer(53));
                }
                if (addresses.size() == 0) {
                    addresses.add(Address.getByAddress("0.0.0.0"));
                }
                for (InetAddress addr : addresses) {
                    for (Integer intValue : arrayList) {
                        int port = intValue.intValue();
                        addUDP(addr, port);
                        addTCP(addr, port);
                        System.out.println(new StringBuffer().append("jnamed: listening on ").append(addrport(addr, port)).toString());
                    }
                }
                System.out.println("jnamed: running");
            } finally {
                fs.close();
            }
        } catch (Exception e) {
            System.out.println(new StringBuffer().append("Cannot open ").append(conffile).toString());
        }
    }

    public void addPrimaryZone(String zname, String zonefile) throws IOException {
        Name origin = null;
        if (zname != null) {
            origin = Name.fromString(zname, Name.root);
        }
        Zone newzone = new Zone(origin, zonefile);
        this.znames.put(newzone.getOrigin(), newzone);
    }

    public void addSecondaryZone(String zone, String remote) throws IOException, ZoneTransferException {
        Name zname = Name.fromString(zone, Name.root);
        this.znames.put(zname, new Zone(zname, 1, remote));
    }

    public void addTSIG(String algstr, String namestr, String key) throws IOException {
        this.TSIGs.put(Name.fromString(namestr, Name.root), new TSIG(algstr, namestr, key));
    }

    public Cache getCache(int dclass) {
        Cache c = (Cache) this.caches.get(new Integer(dclass));
        if (c != null) {
            return c;
        }
        Cache c2 = new Cache(dclass);
        this.caches.put(new Integer(dclass), c2);
        return c2;
    }

    public Zone findBestZone(Name name) {
        Zone foundzone = (Zone) this.znames.get(name);
        if (foundzone != null) {
            return foundzone;
        }
        int labels = name.labels();
        for (int i = 1; i < labels; i++) {
            Zone foundzone2 = (Zone) this.znames.get(new Name(name, i));
            if (foundzone2 != null) {
                return foundzone2;
            }
        }
        return null;
    }

    public RRset findExactMatch(Name name, int type, int dclass, boolean glue) {
        RRset[] rrsets;
        Zone zone = findBestZone(name);
        if (zone != null) {
            return zone.findExactMatch(name, type);
        }
        Cache cache = getCache(dclass);
        if (glue) {
            rrsets = cache.findAnyRecords(name, type);
        } else {
            rrsets = cache.findRecords(name, type);
        }
        if (rrsets == null) {
            return null;
        }
        return rrsets[0];
    }

    /* access modifiers changed from: package-private */
    public void addRRset(Name name, Message response, RRset rrset, int section, int flags) {
        int s = 1;
        while (s <= section) {
            if (!response.findRRset(name, rrset.getType(), s)) {
                s++;
            } else {
                return;
            }
        }
        if ((flags & 2) == 0) {
            Iterator it = rrset.rrs();
            while (it.hasNext()) {
                Record r = (Record) it.next();
                if (r.getName().isWild() && !name.isWild()) {
                    r = r.withName(name);
                }
                response.addRecord(r, section);
            }
        }
        if ((flags & 3) != 0) {
            Iterator it2 = rrset.sigs();
            while (it2.hasNext()) {
                Record r2 = (Record) it2.next();
                if (r2.getName().isWild() && !name.isWild()) {
                    r2 = r2.withName(name);
                }
                response.addRecord(r2, section);
            }
        }
    }

    private final void addSOA(Message response, Zone zone) {
        response.addRecord(zone.getSOA(), 2);
    }

    private final void addNS(Message response, Zone zone, int flags) {
        RRset nsRecords = zone.getNS();
        addRRset(nsRecords.getName(), response, nsRecords, 2, flags);
    }

    private final void addCacheNS(Message response, Cache cache, Name name) {
        SetResponse sr = cache.lookupRecords(name, 2, 0);
        if (sr.isDelegation()) {
            Iterator it = sr.getNS().rrs();
            while (it.hasNext()) {
                response.addRecord((Record) it.next(), 2);
            }
        }
    }

    private void addGlue(Message response, Name name, int flags) {
        RRset a = findExactMatch(name, 1, 1, true);
        if (a != null) {
            addRRset(name, response, a, 3, flags);
        }
    }

    private void addAdditional2(Message response, int section, int flags) {
        Record[] records = response.getSectionArray(section);
        for (Record r : records) {
            Name glueName = r.getAdditionalName();
            if (glueName != null) {
                addGlue(response, glueName, flags);
            }
        }
    }

    private final void addAdditional(Message response, int flags) {
        addAdditional2(response, 1, flags);
        addAdditional2(response, 2, flags);
    }

    /* access modifiers changed from: package-private */
    public byte addAnswer(Message response, Name name, int type, int dclass, int iterations, int flags) {
        SetResponse sr;
        byte rcode = 0;
        if (iterations > 6) {
            return 0;
        }
        if (type == 24 || type == 46) {
            type = 255;
            flags |= 2;
        }
        Zone zone = findBestZone(name);
        if (zone != null) {
            sr = zone.findRecords(name, type);
        } else {
            sr = getCache(dclass).lookupRecords(name, type, 3);
        }
        if (sr.isUnknown()) {
            addCacheNS(response, getCache(dclass), name);
        }
        if (sr.isNXDOMAIN()) {
            response.getHeader().setRcode(3);
            if (zone != null) {
                addSOA(response, zone);
                if (iterations == 0) {
                    response.getHeader().setFlag(5);
                }
            }
            rcode = 3;
        } else if (sr.isNXRRSET()) {
            if (zone != null) {
                addSOA(response, zone);
                if (iterations == 0) {
                    response.getHeader().setFlag(5);
                }
            }
        } else if (sr.isDelegation()) {
            RRset nsRecords = sr.getNS();
            addRRset(nsRecords.getName(), response, nsRecords, 2, flags);
        } else if (sr.isCNAME()) {
            CNAMERecord cname = sr.getCNAME();
            addRRset(name, response, new RRset((Record) cname), 1, flags);
            if (zone != null && iterations == 0) {
                response.getHeader().setFlag(5);
            }
            rcode = addAnswer(response, cname.getTarget(), type, dclass, iterations + 1, flags);
        } else if (sr.isDNAME()) {
            DNAMERecord dname = sr.getDNAME();
            addRRset(name, response, new RRset((Record) dname), 1, flags);
            try {
                Name newname = name.fromDNAME(dname);
                addRRset(name, response, new RRset((Record) new CNAMERecord(name, dclass, 0, newname)), 1, flags);
                if (zone != null && iterations == 0) {
                    response.getHeader().setFlag(5);
                }
                rcode = addAnswer(response, newname, type, dclass, iterations + 1, flags);
            } catch (NameTooLongException e) {
                return 6;
            }
        } else if (sr.isSuccessful()) {
            RRset[] rrsets = sr.answers();
            for (int i = 0; i < rrsets.length; i++) {
                addRRset(name, response, rrsets[i], 1, flags);
            }
            if (zone != null) {
                addNS(response, zone, flags);
                if (iterations == 0) {
                    response.getHeader().setFlag(5);
                }
            } else {
                addCacheNS(response, getCache(dclass), name);
            }
        }
        return rcode;
    }

    /* access modifiers changed from: package-private */
    public byte[] doAXFR(Name name, Message query, TSIG tsig, TSIGRecord qtsig, Socket s) {
        Zone zone = (Zone) this.znames.get(name);
        boolean first = true;
        if (zone == null) {
            return errorMessage(query, 5);
        }
        Iterator it = zone.AXFR();
        try {
            DataOutputStream dataOut = new DataOutputStream(s.getOutputStream());
            int id = query.getHeader().getID();
            while (it.hasNext()) {
                RRset rrset = (RRset) it.next();
                Message response = new Message(id);
                Header header = response.getHeader();
                header.setFlag(0);
                header.setFlag(5);
                addRRset(rrset.getName(), response, rrset, 1, 1);
                if (tsig != null) {
                    tsig.applyStream(response, qtsig, first);
                    qtsig = response.getTSIG();
                }
                first = false;
                byte[] out = response.toWire();
                dataOut.writeShort(out.length);
                dataOut.write(out);
            }
        } catch (IOException e) {
            System.out.println("AXFR failed");
        }
        try {
            s.close();
        } catch (IOException e2) {
        }
        return null;
    }

    /* access modifiers changed from: package-private */
    public byte[] generateReply(Message query, byte[] in, int length, Socket s) throws IOException {
        int maxLength;
        int flags = 0;
        Header header = query.getHeader();
        if (header.getFlag(0)) {
            return null;
        }
        if (header.getRcode() != 0) {
            return errorMessage(query, 1);
        }
        if (header.getOpcode() != 0) {
            return errorMessage(query, 4);
        }
        Record queryRecord = query.getQuestion();
        TSIGRecord queryTSIG = query.getTSIG();
        TSIG tsig = null;
        if (queryTSIG != null && ((tsig = (TSIG) this.TSIGs.get(queryTSIG.getName())) == null || tsig.verify(query, in, length, (TSIGRecord) null) != 0)) {
            return formerrMessage(in);
        }
        OPTRecord queryOPT = query.getOPT();
        if (queryOPT == null || queryOPT.getVersion() > 0) {
        }
        if (s != null) {
            maxLength = 65535;
        } else if (queryOPT != null) {
            maxLength = Math.max(queryOPT.getPayloadSize(), 512);
        } else {
            maxLength = 512;
        }
        if (!(queryOPT == null || (queryOPT.getFlags() & 32768) == 0)) {
            flags = 1;
        }
        Message response = new Message(query.getHeader().getID());
        response.getHeader().setFlag(0);
        if (query.getHeader().getFlag(7)) {
            response.getHeader().setFlag(7);
        }
        response.addRecord(queryRecord, 0);
        Name name = queryRecord.getName();
        int type = queryRecord.getType();
        int dclass = queryRecord.getDClass();
        if (type == 252 && s != null) {
            return doAXFR(name, query, tsig, queryTSIG, s);
        }
        if (!Type.isRR(type) && type != 255) {
            return errorMessage(query, 4);
        }
        byte rcode = addAnswer(response, name, type, dclass, 0, flags);
        if (rcode != 0 && rcode != 3) {
            return errorMessage(query, rcode);
        }
        addAdditional(response, flags);
        if (queryOPT != null) {
            response.addRecord(new OPTRecord(4096, rcode, 0, flags == 1 ? 32768 : 0), 3);
        }
        response.setTSIG(tsig, 0, queryTSIG);
        return response.toWire(maxLength);
    }

    /* access modifiers changed from: package-private */
    public byte[] buildErrorMessage(Header header, int rcode, Record question) {
        Message response = new Message();
        response.setHeader(header);
        for (int i = 0; i < 4; i++) {
            response.removeAllRecords(i);
        }
        if (rcode == 2) {
            response.addRecord(question, 0);
        }
        header.setRcode(rcode);
        return response.toWire();
    }

    public byte[] formerrMessage(byte[] in) {
        try {
            return buildErrorMessage(new Header(in), 1, (Record) null);
        } catch (IOException e) {
            return null;
        }
    }

    public byte[] errorMessage(Message query, int rcode) {
        return buildErrorMessage(query.getHeader(), rcode, query.getQuestion());
    }

    public void TCPclient(Socket s) {
        byte[] response;
        try {
            DataInputStream dataIn = new DataInputStream(s.getInputStream());
            byte[] in = new byte[dataIn.readUnsignedShort()];
            dataIn.readFully(in);
            try {
                response = generateReply(new Message(in), in, in.length, s);
                if (response == null) {
                    try {
                        s.close();
                        return;
                    } catch (IOException e) {
                        return;
                    }
                }
            } catch (IOException e2) {
                response = formerrMessage(in);
            }
            DataOutputStream dataOut = new DataOutputStream(s.getOutputStream());
            dataOut.writeShort(response.length);
            dataOut.write(response);
            try {
                s.close();
            } catch (IOException e3) {
            }
        } catch (IOException e4) {
            System.out.println(new StringBuffer().append("TCPclient(").append(addrport(s.getLocalAddress(), s.getLocalPort())).append("): ").append(e4).toString());
            try {
                s.close();
            } catch (IOException e5) {
            }
        } catch (Throwable th) {
            try {
                s.close();
            } catch (IOException e6) {
            }
            throw th;
        }
    }

    public void serveTCP(InetAddress addr, int port) {
        try {
            while (true) {
                new Thread(new Runnable(this, new ServerSocket(port, 128, addr).accept()) {
                    private final jnamed this$0;
                    private final Socket val$s;

                    {
                        this.this$0 = r1;
                        this.val$s = r2;
                    }

                    public void run() {
                        this.this$0.TCPclient(this.val$s);
                    }
                }).start();
            }
        } catch (IOException e) {
            System.out.println(new StringBuffer().append("serveTCP(").append(addrport(addr, port)).append("): ").append(e).toString());
        }
    }

    public void serveUDP(InetAddress addr, int port) {
        byte[] response;
        try {
            DatagramSocket sock = new DatagramSocket(port, addr);
            byte[] in = new byte[512];
            DatagramPacket indp = new DatagramPacket(in, in.length);
            DatagramPacket outdp = null;
            while (true) {
                indp.setLength(in.length);
                try {
                    sock.receive(indp);
                    try {
                        response = generateReply(new Message(in), in, indp.getLength(), (Socket) null);
                        if (response == null) {
                        }
                    } catch (IOException e) {
                        response = formerrMessage(in);
                    }
                    if (outdp == null) {
                        outdp = new DatagramPacket(response, response.length, indp.getAddress(), indp.getPort());
                    } else {
                        outdp.setData(response);
                        outdp.setLength(response.length);
                        outdp.setAddress(indp.getAddress());
                        outdp.setPort(indp.getPort());
                    }
                    sock.send(outdp);
                } catch (InterruptedIOException e2) {
                }
            }
        } catch (IOException e3) {
            System.out.println(new StringBuffer().append("serveUDP(").append(addrport(addr, port)).append("): ").append(e3).toString());
        }
    }

    public void addTCP(InetAddress addr, int port) {
        new Thread(new Runnable(this, addr, port) {
            private final jnamed this$0;
            private final InetAddress val$addr;
            private final int val$port;

            {
                this.this$0 = r1;
                this.val$addr = r2;
                this.val$port = r3;
            }

            public void run() {
                this.this$0.serveTCP(this.val$addr, this.val$port);
            }
        }).start();
    }

    public void addUDP(InetAddress addr, int port) {
        new Thread(new Runnable(this, addr, port) {
            private final jnamed this$0;
            private final InetAddress val$addr;
            private final int val$port;

            {
                this.this$0 = r1;
                this.val$addr = r2;
                this.val$port = r3;
            }

            public void run() {
                this.this$0.serveUDP(this.val$addr, this.val$port);
            }
        }).start();
    }

    public static void main(String[] args) {
        String conf;
        if (args.length > 1) {
            System.out.println("usage: jnamed [conf]");
            System.exit(0);
        }
        try {
            if (args.length == 1) {
                conf = args[0];
            } else {
                conf = "jnamed.conf";
            }
            new jnamed(conf);
        } catch (IOException e) {
            System.out.println(e);
        } catch (ZoneTransferException e2) {
            System.out.println(e2);
        }
    }
}
