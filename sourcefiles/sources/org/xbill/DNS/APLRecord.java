package org.xbill.DNS;

import java.io.IOException;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.xbill.DNS.Tokenizer;
import org.xbill.DNS.utils.base16;

public class APLRecord extends Record {
    private static final long serialVersionUID = -1348173791712935864L;
    private List elements;

    /* renamed from: org.xbill.DNS.APLRecord$1  reason: invalid class name */
    static class AnonymousClass1 {
    }

    static boolean access$000(int x0, int x1) {
        return validatePrefixLength(x0, x1);
    }

    public static class Element {
        public final Object address;
        public final int family;
        public final boolean negative;
        public final int prefixLength;

        Element(int x0, boolean x1, Object x2, int x3, AnonymousClass1 x4) {
            this(x0, x1, x2, x3);
        }

        private Element(int family2, boolean negative2, Object address2, int prefixLength2) {
            this.family = family2;
            this.negative = negative2;
            this.address = address2;
            this.prefixLength = prefixLength2;
            if (!APLRecord.access$000(family2, prefixLength2)) {
                throw new IllegalArgumentException("invalid prefix length");
            }
        }

        public Element(boolean negative2, InetAddress address2, int prefixLength2) {
            this(Address.familyOf(address2), negative2, address2, prefixLength2);
        }

        public String toString() {
            StringBuffer sb = new StringBuffer();
            if (this.negative) {
                sb.append("!");
            }
            sb.append(this.family);
            sb.append(":");
            if (this.family == 1 || this.family == 2) {
                sb.append(((InetAddress) this.address).getHostAddress());
            } else {
                sb.append(base16.toString((byte[]) this.address));
            }
            sb.append("/");
            sb.append(this.prefixLength);
            return sb.toString();
        }

        public boolean equals(Object arg) {
            if (arg == null || !(arg instanceof Element)) {
                return false;
            }
            Element elt = (Element) arg;
            if (this.family == elt.family && this.negative == elt.negative && this.prefixLength == elt.prefixLength && this.address.equals(elt.address)) {
                return true;
            }
            return false;
        }

        public int hashCode() {
            return (this.negative ? 1 : 0) + this.prefixLength + this.address.hashCode();
        }
    }

    APLRecord() {
    }

    /* access modifiers changed from: package-private */
    public Record getObject() {
        return new APLRecord();
    }

    private static boolean validatePrefixLength(int family, int prefixLength) {
        if (prefixLength < 0 || prefixLength >= 256) {
            return false;
        }
        if (family == 1 && prefixLength > 32) {
            return false;
        }
        if (family != 2 || prefixLength <= 128) {
            return true;
        }
        return false;
    }

    public APLRecord(Name name, int dclass, long ttl, List elements2) {
        super(name, 42, dclass, ttl);
        this.elements = new ArrayList(elements2.size());
        for (Object o : elements2) {
            if (!(o instanceof Element)) {
                throw new IllegalArgumentException("illegal element");
            }
            Element element = (Element) o;
            if (element.family == 1 || element.family == 2) {
                this.elements.add(element);
            } else {
                throw new IllegalArgumentException("unknown family");
            }
        }
    }

    private static byte[] parseAddress(byte[] in, int length) throws WireParseException {
        if (in.length > length) {
            throw new WireParseException("invalid address length");
        } else if (in.length == length) {
            return in;
        } else {
            byte[] out = new byte[length];
            System.arraycopy(in, 0, out, 0, in.length);
            return out;
        }
    }

    /* access modifiers changed from: package-private */
    public void rrFromWire(DNSInput in) throws IOException {
        Element element;
        this.elements = new ArrayList(1);
        while (in.remaining() != 0) {
            int family = in.readU16();
            int prefix = in.readU8();
            int length = in.readU8();
            boolean negative = (length & 128) != 0;
            byte[] data = in.readByteArray(length & -129);
            if (!validatePrefixLength(family, prefix)) {
                throw new WireParseException("invalid prefix length");
            }
            if (family == 1 || family == 2) {
                element = new Element(negative, InetAddress.getByAddress(parseAddress(data, Address.addressLength(family))), prefix);
            } else {
                element = new Element(family, negative, data, prefix, (AnonymousClass1) null);
            }
            this.elements.add(element);
        }
    }

    /* access modifiers changed from: package-private */
    public void rdataFromString(Tokenizer st, Name origin) throws IOException {
        this.elements = new ArrayList(1);
        while (true) {
            Tokenizer.Token t = st.get();
            if (!t.isString()) {
                st.unget();
                return;
            }
            boolean negative = false;
            String s = t.value;
            int start = 0;
            if (s.startsWith("!")) {
                negative = true;
                start = 1;
            }
            int colon = s.indexOf(58, start);
            if (colon < 0) {
                throw st.exception("invalid address prefix element");
            }
            int slash = s.indexOf(47, colon);
            if (slash < 0) {
                throw st.exception("invalid address prefix element");
            }
            String familyString = s.substring(start, colon);
            String addressString = s.substring(colon + 1, slash);
            String prefixString = s.substring(slash + 1);
            try {
                int family = Integer.parseInt(familyString);
                if (family == 1 || family == 2) {
                    try {
                        int prefix = Integer.parseInt(prefixString);
                        if (!validatePrefixLength(family, prefix)) {
                            throw st.exception("invalid prefix length");
                        }
                        byte[] bytes = Address.toByteArray(addressString, family);
                        if (bytes == null) {
                            throw st.exception(new StringBuffer().append("invalid IP address ").append(addressString).toString());
                        } else {
                            this.elements.add(new Element(negative, InetAddress.getByAddress(bytes), prefix));
                        }
                    } catch (NumberFormatException e) {
                        throw st.exception("invalid prefix length");
                    }
                } else {
                    throw st.exception("unknown family");
                }
            } catch (NumberFormatException e2) {
                throw st.exception("invalid family");
            }
        }
    }

    /* access modifiers changed from: package-private */
    public String rrToString() {
        StringBuffer sb = new StringBuffer();
        Iterator it = this.elements.iterator();
        while (it.hasNext()) {
            sb.append((Element) it.next());
            if (it.hasNext()) {
                sb.append(" ");
            }
        }
        return sb.toString();
    }

    public List getElements() {
        return this.elements;
    }

    private static int addressLength(byte[] addr) {
        for (int i = addr.length - 1; i >= 0; i--) {
            if (addr[i] != 0) {
                return i + 1;
            }
        }
        return 0;
    }

    /* access modifiers changed from: package-private */
    public void rrToWire(DNSOutput out, Compression c, boolean canonical) {
        int length;
        byte[] data;
        for (Element element : this.elements) {
            if (element.family == 1 || element.family == 2) {
                data = ((InetAddress) element.address).getAddress();
                length = addressLength(data);
            } else {
                data = (byte[]) element.address;
                length = data.length;
            }
            int wlength = length;
            if (element.negative) {
                wlength |= 128;
            }
            out.writeU16(element.family);
            out.writeU8(element.prefixLength);
            out.writeU8(wlength);
            out.writeByteArray(data, 0, length);
        }
    }
}
