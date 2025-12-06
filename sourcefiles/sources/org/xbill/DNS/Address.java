package org.xbill.DNS;

import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;

public final class Address {
    public static final int IPv4 = 1;
    public static final int IPv6 = 2;

    private Address() {
    }

    private static byte[] parseV4(String s) {
        int currentOctet;
        byte[] values = new byte[4];
        int length = s.length();
        int currentValue = 0;
        int numDigits = 0;
        int i = 0;
        int currentOctet2 = 0;
        while (i < length) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') {
                if (c != '.') {
                    return null;
                }
                if (currentOctet2 == 3) {
                    return null;
                }
                if (numDigits == 0) {
                    return null;
                }
                currentOctet = currentOctet2 + 1;
                values[currentOctet2] = (byte) currentValue;
                currentValue = 0;
                numDigits = 0;
            } else if (numDigits == 3) {
                return null;
            } else {
                if (numDigits > 0 && currentValue == 0) {
                    return null;
                }
                numDigits++;
                currentValue = (currentValue * 10) + (c - '0');
                if (currentValue > 255) {
                    return null;
                }
                currentOctet = currentOctet2;
            }
            i++;
            currentOctet2 = currentOctet;
        }
        if (currentOctet2 != 3) {
            return null;
        }
        if (numDigits == 0) {
            return null;
        }
        values[currentOctet2] = (byte) currentValue;
        return values;
    }

    private static byte[] parseV6(String s) {
        int j;
        byte[] v4addr;
        int range = -1;
        byte[] data = new byte[16];
        String[] tokens = s.split(":", -1);
        int first = 0;
        int last = tokens.length - 1;
        if (tokens[0].length() == 0) {
            if (last - 0 <= 0 || tokens[1].length() != 0) {
                return null;
            }
            first = 0 + 1;
        }
        if (tokens[last].length() == 0) {
            if (last - first <= 0 || tokens[last - 1].length() != 0) {
                return null;
            }
            last--;
        }
        if ((last - first) + 1 > 8) {
            return null;
        }
        int i = first;
        int j2 = 0;
        while (true) {
            if (i > last) {
                j = j2;
                break;
            }
            if (tokens[i].length() == 0) {
                if (range >= 0) {
                    return null;
                }
                range = j2;
            } else if (tokens[i].indexOf(46) < 0) {
                int k = 0;
                while (k < tokens[i].length()) {
                    try {
                        if (Character.digit(tokens[i].charAt(k), 16) < 0) {
                            return null;
                        }
                        k++;
                    } catch (NumberFormatException e) {
                        int i2 = j2;
                    }
                }
                int x = Integer.parseInt(tokens[i], 16);
                if (x > 65535 || x < 0) {
                    return null;
                }
                int j3 = j2 + 1;
                try {
                    data[j2] = (byte) (x >>> 8);
                    j2 = j3 + 1;
                    data[j3] = (byte) (x & 255);
                } catch (NumberFormatException e2) {
                    return null;
                }
            } else if (i < last || i > 6 || (v4addr = toByteArray(tokens[i], 1)) == null) {
                return null;
            } else {
                int k2 = 0;
                while (k2 < 4) {
                    data[j2] = v4addr[k2];
                    k2++;
                    j2++;
                }
                j = j2;
            }
            i++;
            j2 = j2;
        }
        if (j < 16 && range < 0) {
            return null;
        }
        if (range < 0) {
            return data;
        }
        int empty = 16 - j;
        System.arraycopy(data, range, data, range + empty, j - range);
        for (int i3 = range; i3 < range + empty; i3++) {
            data[i3] = 0;
        }
        return data;
    }

    public static int[] toArray(String s, int family) {
        byte[] byteArray = toByteArray(s, family);
        if (byteArray == null) {
            return null;
        }
        int[] intArray = new int[byteArray.length];
        for (int i = 0; i < byteArray.length; i++) {
            intArray[i] = byteArray[i] & 255;
        }
        return intArray;
    }

    public static int[] toArray(String s) {
        return toArray(s, 1);
    }

    public static byte[] toByteArray(String s, int family) {
        if (family == 1) {
            return parseV4(s);
        }
        if (family == 2) {
            return parseV6(s);
        }
        throw new IllegalArgumentException("unknown address family");
    }

    public static boolean isDottedQuad(String s) {
        if (toByteArray(s, 1) != null) {
            return true;
        }
        return false;
    }

    public static String toDottedQuad(byte[] addr) {
        return new StringBuffer().append(addr[0] & 255).append(".").append(addr[1] & 255).append(".").append(addr[2] & 255).append(".").append(addr[3] & 255).toString();
    }

    public static String toDottedQuad(int[] addr) {
        return new StringBuffer().append(addr[0]).append(".").append(addr[1]).append(".").append(addr[2]).append(".").append(addr[3]).toString();
    }

    private static Record[] lookupHostName(String name, boolean all) throws UnknownHostException {
        Record[] aaaa;
        try {
            Lookup lookup = new Lookup(name, 1);
            Record[] a = lookup.run();
            if (a == null) {
                if (lookup.getResult() == 4 && (aaaa = new Lookup(name, 28).run()) != null) {
                    return aaaa;
                }
                throw new UnknownHostException("unknown host");
            } else if (!all) {
                return a;
            } else {
                Record[] aaaa2 = new Lookup(name, 28).run();
                if (aaaa2 == null) {
                    return a;
                }
                Record[] merged = new Record[(a.length + aaaa2.length)];
                System.arraycopy(a, 0, merged, 0, a.length);
                System.arraycopy(aaaa2, 0, merged, a.length, aaaa2.length);
                return merged;
            }
        } catch (TextParseException e) {
            throw new UnknownHostException("invalid name");
        }
    }

    private static InetAddress addrFromRecord(String name, Record r) throws UnknownHostException {
        InetAddress addr;
        if (r instanceof ARecord) {
            addr = ((ARecord) r).getAddress();
        } else {
            addr = ((AAAARecord) r).getAddress();
        }
        return InetAddress.getByAddress(name, addr.getAddress());
    }

    public static InetAddress getByName(String name) throws UnknownHostException {
        try {
            return getByAddress(name);
        } catch (UnknownHostException e) {
            return addrFromRecord(name, lookupHostName(name, false)[0]);
        }
    }

    public static InetAddress[] getAllByName(String name) throws UnknownHostException {
        try {
            return new InetAddress[]{getByAddress(name)};
        } catch (UnknownHostException e) {
            Record[] records = lookupHostName(name, true);
            InetAddress[] addrs = new InetAddress[records.length];
            for (int i = 0; i < records.length; i++) {
                addrs[i] = addrFromRecord(name, records[i]);
            }
            return addrs;
        }
    }

    public static InetAddress getByAddress(String addr) throws UnknownHostException {
        byte[] bytes = toByteArray(addr, 1);
        if (bytes != null) {
            return InetAddress.getByAddress(addr, bytes);
        }
        byte[] bytes2 = toByteArray(addr, 2);
        if (bytes2 != null) {
            return InetAddress.getByAddress(addr, bytes2);
        }
        throw new UnknownHostException(new StringBuffer().append("Invalid address: ").append(addr).toString());
    }

    public static InetAddress getByAddress(String addr, int family) throws UnknownHostException {
        if (family == 1 || family == 2) {
            byte[] bytes = toByteArray(addr, family);
            if (bytes != null) {
                return InetAddress.getByAddress(addr, bytes);
            }
            throw new UnknownHostException(new StringBuffer().append("Invalid address: ").append(addr).toString());
        }
        throw new IllegalArgumentException("unknown address family");
    }

    public static String getHostName(InetAddress addr) throws UnknownHostException {
        Record[] records = new Lookup(ReverseMap.fromAddress(addr), 12).run();
        if (records != null) {
            return ((PTRRecord) records[0]).getTarget().toString();
        }
        throw new UnknownHostException("unknown address");
    }

    public static int familyOf(InetAddress address) {
        if (address instanceof Inet4Address) {
            return 1;
        }
        if (address instanceof Inet6Address) {
            return 2;
        }
        throw new IllegalArgumentException("unknown address family");
    }

    public static int addressLength(int family) {
        if (family == 1) {
            return 4;
        }
        if (family == 2) {
            return 16;
        }
        throw new IllegalArgumentException("unknown address family");
    }

    public static InetAddress truncate(InetAddress address, int maskLength) {
        int maxMaskLength = addressLength(familyOf(address)) * 8;
        if (maskLength < 0 || maskLength > maxMaskLength) {
            throw new IllegalArgumentException("invalid mask length");
        } else if (maskLength == maxMaskLength) {
            return address;
        } else {
            byte[] bytes = address.getAddress();
            for (int i = (maskLength / 8) + 1; i < bytes.length; i++) {
                bytes[i] = 0;
            }
            int bitmask = 0;
            for (int i2 = 0; i2 < maskLength % 8; i2++) {
                bitmask |= 1 << (7 - i2);
            }
            int i3 = maskLength / 8;
            bytes[i3] = (byte) (bytes[i3] & bitmask);
            try {
                return InetAddress.getByAddress(bytes);
            } catch (UnknownHostException e) {
                throw new IllegalArgumentException("invalid address");
            }
        }
    }
}
