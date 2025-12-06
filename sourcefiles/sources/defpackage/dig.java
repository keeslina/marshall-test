package defpackage;

import java.io.IOException;
import org.xbill.DNS.Message;
import org.xbill.DNS.Name;
import org.xbill.DNS.Record;

/* renamed from: dig  reason: default package */
public class dig {
    static int dclass = 1;
    static Name name = null;
    static int type = 1;

    static void usage() {
        System.out.println("Usage: dig [@server] name [<type>] [<class>] [options]");
        System.exit(0);
    }

    static void doQuery(Message response, long ms) throws IOException {
        System.out.println("; java dig 0.0");
        System.out.println(response);
        System.out.println(new StringBuffer().append(";; Query time: ").append(ms).append(" ms").toString());
    }

    static void doAXFR(Message response) throws IOException {
        System.out.println(new StringBuffer().append("; java dig 0.0 <> ").append(name).append(" axfr").toString());
        if (response.isSigned()) {
            System.out.print(";; TSIG ");
            if (response.isVerified()) {
                System.out.println("ok");
            } else {
                System.out.println("failed");
            }
        }
        if (response.getRcode() != 0) {
            System.out.println(response);
            return;
        }
        Record[] records = response.getSectionArray(1);
        for (Record println : records) {
            System.out.println(println);
        }
        System.out.print(";; done (");
        System.out.print(response.getHeader().getCount(1));
        System.out.print(" records, ");
        System.out.print(response.getHeader().getCount(3));
        System.out.println(" additional)");
    }

    /* JADX WARNING: Code restructure failed: missing block: B:117:?, code lost:
        return;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:75:0x0172, code lost:
        java.lang.System.out.println("Invalid address");
     */
    /* JADX WARNING: Failed to process nested try/catch */
    /* JADX WARNING: Removed duplicated region for block: B:45:0x00ce  */
    /* JADX WARNING: Removed duplicated region for block: B:48:0x00e3  */
    /* JADX WARNING: Removed duplicated region for block: B:51:0x0106  */
    /* JADX WARNING: Removed duplicated region for block: B:95:0x021e  */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public static void main(java.lang.String[] r32) throws java.io.IOException {
        /*
            r25 = 0
            r22 = 0
            r19 = 0
            r0 = r32
            int r0 = r0.length
            r28 = r0
            r29 = 1
            r0 = r28
            r1 = r29
            if (r0 >= r1) goto L_0x0016
            usage()
        L_0x0016:
            r8 = 0
            r28 = r32[r8]     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            java.lang.String r29 = "@"
            boolean r28 = r28.startsWith(r29)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            if (r28 == 0) goto L_0x022d
            int r9 = r8 + 1
            r28 = r32[r8]     // Catch:{ ArrayIndexOutOfBoundsException -> 0x0229 }
            r29 = 1
            java.lang.String r25 = r28.substring(r29)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x0229 }
        L_0x002b:
            if (r25 == 0) goto L_0x008f
            org.xbill.DNS.SimpleResolver r23 = new org.xbill.DNS.SimpleResolver     // Catch:{ ArrayIndexOutOfBoundsException -> 0x0229 }
            r0 = r23
            r1 = r25
            r0.<init>(r1)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x0229 }
            r22 = r23
        L_0x0038:
            int r8 = r9 + 1
            r16 = r32[r9]     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            java.lang.String r28 = "-x"
            r0 = r16
            r1 = r28
            boolean r28 = r0.equals(r1)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            if (r28 == 0) goto L_0x0097
            int r9 = r8 + 1
            r28 = r32[r8]     // Catch:{ ArrayIndexOutOfBoundsException -> 0x0229 }
            org.xbill.DNS.Name r28 = org.xbill.DNS.ReverseMap.fromAddress((java.lang.String) r28)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x0229 }
            name = r28     // Catch:{ ArrayIndexOutOfBoundsException -> 0x0229 }
            r28 = 12
            type = r28     // Catch:{ ArrayIndexOutOfBoundsException -> 0x0229 }
            r28 = 1
            dclass = r28     // Catch:{ ArrayIndexOutOfBoundsException -> 0x0229 }
            r8 = r9
        L_0x005b:
            r28 = r32[r8]     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            java.lang.String r29 = "-"
            boolean r28 = r28.startsWith(r29)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            if (r28 == 0) goto L_0x00cc
            r28 = r32[r8]     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            int r28 = r28.length()     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            r29 = 1
            r0 = r28
            r1 = r29
            if (r0 <= r1) goto L_0x00cc
            r28 = r32[r8]     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            r29 = 1
            char r28 = r28.charAt(r29)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            switch(r28) {
                case 98: goto L_0x014b;
                case 99: goto L_0x007e;
                case 100: goto L_0x0202;
                case 101: goto L_0x01b8;
                case 102: goto L_0x007e;
                case 103: goto L_0x007e;
                case 104: goto L_0x007e;
                case 105: goto L_0x01ad;
                case 106: goto L_0x007e;
                case 107: goto L_0x017a;
                case 108: goto L_0x007e;
                case 109: goto L_0x007e;
                case 110: goto L_0x007e;
                case 111: goto L_0x007e;
                case 112: goto L_0x0111;
                case 113: goto L_0x021a;
                case 114: goto L_0x007e;
                case 115: goto L_0x007e;
                case 116: goto L_0x01a2;
                default: goto L_0x007e;
            }     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
        L_0x007e:
            java.io.PrintStream r28 = java.lang.System.out     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            java.lang.String r29 = "Invalid option: "
            r28.print(r29)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            java.io.PrintStream r28 = java.lang.System.out     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            r29 = r32[r8]     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            r28.println(r29)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
        L_0x008c:
            int r8 = r8 + 1
            goto L_0x005b
        L_0x008f:
            org.xbill.DNS.SimpleResolver r23 = new org.xbill.DNS.SimpleResolver     // Catch:{ ArrayIndexOutOfBoundsException -> 0x0229 }
            r23.<init>()     // Catch:{ ArrayIndexOutOfBoundsException -> 0x0229 }
            r22 = r23
            goto L_0x0038
        L_0x0097:
            org.xbill.DNS.Name r28 = org.xbill.DNS.Name.root     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            r0 = r16
            r1 = r28
            org.xbill.DNS.Name r28 = org.xbill.DNS.Name.fromString(r0, r1)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            name = r28     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            r28 = r32[r8]     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            int r28 = org.xbill.DNS.Type.value(r28)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            type = r28     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            int r28 = type     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            if (r28 >= 0) goto L_0x010a
            r28 = 1
            type = r28     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
        L_0x00b3:
            r28 = r32[r8]     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            int r28 = org.xbill.DNS.DClass.value(r28)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            dclass = r28     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            int r28 = dclass     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            if (r28 >= 0) goto L_0x010d
            r28 = 1
            dclass = r28     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            goto L_0x005b
        L_0x00c4:
            r10 = move-exception
        L_0x00c5:
            org.xbill.DNS.Name r28 = name
            if (r28 != 0) goto L_0x00cc
            usage()
        L_0x00cc:
            if (r22 != 0) goto L_0x00d3
            org.xbill.DNS.SimpleResolver r22 = new org.xbill.DNS.SimpleResolver
            r22.<init>()
        L_0x00d3:
            org.xbill.DNS.Name r28 = name
            int r29 = type
            int r30 = dclass
            org.xbill.DNS.Record r21 = org.xbill.DNS.Record.newRecord(r28, r29, r30)
            org.xbill.DNS.Message r20 = org.xbill.DNS.Message.newQuery(r21)
            if (r19 == 0) goto L_0x00ec
            java.io.PrintStream r28 = java.lang.System.out
            r0 = r28
            r1 = r20
            r0.println(r1)
        L_0x00ec:
            long r26 = java.lang.System.currentTimeMillis()
            r0 = r22
            r1 = r20
            org.xbill.DNS.Message r24 = r0.send(r1)
            long r14 = java.lang.System.currentTimeMillis()
            int r28 = type
            r29 = 252(0xfc, float:3.53E-43)
            r0 = r28
            r1 = r29
            if (r0 != r1) goto L_0x021e
            doAXFR(r24)
        L_0x0109:
            return
        L_0x010a:
            int r8 = r8 + 1
            goto L_0x00b3
        L_0x010d:
            int r8 = r8 + 1
            goto L_0x005b
        L_0x0111:
            r28 = r32[r8]     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            int r28 = r28.length()     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            r29 = 2
            r0 = r28
            r1 = r29
            if (r0 <= r1) goto L_0x013d
            r28 = r32[r8]     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            r29 = 2
            java.lang.String r18 = r28.substring(r29)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
        L_0x0127:
            int r17 = java.lang.Integer.parseInt(r18)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            if (r17 < 0) goto L_0x0135
            r28 = 65536(0x10000, float:9.18355E-41)
            r0 = r17
            r1 = r28
            if (r0 <= r1) goto L_0x0142
        L_0x0135:
            java.io.PrintStream r28 = java.lang.System.out     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            java.lang.String r29 = "Invalid port"
            r28.println(r29)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            goto L_0x0109
        L_0x013d:
            int r8 = r8 + 1
            r18 = r32[r8]     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            goto L_0x0127
        L_0x0142:
            r0 = r22
            r1 = r17
            r0.setPort(r1)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            goto L_0x008c
        L_0x014b:
            r28 = r32[r8]     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            int r28 = r28.length()     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            r29 = 2
            r0 = r28
            r1 = r29
            if (r0 <= r1) goto L_0x016c
            r28 = r32[r8]     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            r29 = 2
            java.lang.String r7 = r28.substring(r29)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
        L_0x0161:
            java.net.InetAddress r6 = java.net.InetAddress.getByName(r7)     // Catch:{ Exception -> 0x0171 }
            r0 = r22
            r0.setLocalAddress((java.net.InetAddress) r6)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            goto L_0x008c
        L_0x016c:
            int r8 = r8 + 1
            r7 = r32[r8]     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            goto L_0x0161
        L_0x0171:
            r10 = move-exception
            java.io.PrintStream r28 = java.lang.System.out     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            java.lang.String r29 = "Invalid address"
            r28.println(r29)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            goto L_0x0109
        L_0x017a:
            r28 = r32[r8]     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            int r28 = r28.length()     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            r29 = 2
            r0 = r28
            r1 = r29
            if (r0 <= r1) goto L_0x019d
            r28 = r32[r8]     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            r29 = 2
            java.lang.String r13 = r28.substring(r29)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
        L_0x0190:
            org.xbill.DNS.TSIG r28 = org.xbill.DNS.TSIG.fromString(r13)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            r0 = r22
            r1 = r28
            r0.setTSIGKey(r1)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            goto L_0x008c
        L_0x019d:
            int r8 = r8 + 1
            r13 = r32[r8]     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            goto L_0x0190
        L_0x01a2:
            r28 = 1
            r0 = r22
            r1 = r28
            r0.setTCP(r1)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            goto L_0x008c
        L_0x01ad:
            r28 = 1
            r0 = r22
            r1 = r28
            r0.setIgnoreTruncation(r1)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            goto L_0x008c
        L_0x01b8:
            r28 = r32[r8]     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            int r28 = r28.length()     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            r29 = 2
            r0 = r28
            r1 = r29
            if (r0 <= r1) goto L_0x01f6
            r28 = r32[r8]     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            r29 = 2
            java.lang.String r12 = r28.substring(r29)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
        L_0x01ce:
            int r11 = java.lang.Integer.parseInt(r12)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            if (r11 < 0) goto L_0x01da
            r28 = 1
            r0 = r28
            if (r11 <= r0) goto L_0x01fb
        L_0x01da:
            java.io.PrintStream r28 = java.lang.System.out     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            java.lang.StringBuffer r29 = new java.lang.StringBuffer     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            r29.<init>()     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            java.lang.String r30 = "Unsupported EDNS level: "
            java.lang.StringBuffer r29 = r29.append(r30)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            r0 = r29
            java.lang.StringBuffer r29 = r0.append(r11)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            java.lang.String r29 = r29.toString()     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            r28.println(r29)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            goto L_0x0109
        L_0x01f6:
            int r8 = r8 + 1
            r12 = r32[r8]     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            goto L_0x01ce
        L_0x01fb:
            r0 = r22
            r0.setEDNS(r11)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            goto L_0x008c
        L_0x0202:
            r28 = 0
            r29 = 0
            r30 = 32768(0x8000, float:4.5918E-41)
            r31 = 0
            r0 = r22
            r1 = r28
            r2 = r29
            r3 = r30
            r4 = r31
            r0.setEDNS(r1, r2, r3, r4)     // Catch:{ ArrayIndexOutOfBoundsException -> 0x00c4 }
            goto L_0x008c
        L_0x021a:
            r19 = 1
            goto L_0x008c
        L_0x021e:
            long r28 = r14 - r26
            r0 = r24
            r1 = r28
            doQuery(r0, r1)
            goto L_0x0109
        L_0x0229:
            r10 = move-exception
            r8 = r9
            goto L_0x00c5
        L_0x022d:
            r9 = r8
            goto L_0x002b
        */
        throw new UnsupportedOperationException("Method not decompiled: defpackage.dig.main(java.lang.String[]):void");
    }
}
