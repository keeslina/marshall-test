package ar.com.hjg.pngj.pixels;

import java.nio.ByteOrder;

public final class DeflaterEstimatorLz4 {
    static final int COPY_LENGTH = 8;
    static final int HASH_LOG = 12;
    static final int HASH_LOG_64K = 13;
    static final int HASH_LOG_HC = 15;
    static final int HASH_TABLE_SIZE = 4096;
    static final int HASH_TABLE_SIZE_64K = 8192;
    static final int HASH_TABLE_SIZE_HC = 32768;
    static final int LAST_LITERALS = 5;
    static final int LZ4_64K_LIMIT = 65547;
    static final int MAX_DISTANCE = 65536;
    static final int MEMORY_USAGE = 14;
    static final int MF_LIMIT = 12;
    static final int MIN_LENGTH = 13;
    static final int MIN_MATCH = 4;
    static final int ML_BITS = 4;
    static final int ML_MASK = 15;
    static final ByteOrder NATIVE_BYTE_ORDER = ByteOrder.nativeOrder();
    static final int NOT_COMPRESSIBLE_DETECTION_LEVEL = 6;
    static final int OPTIMAL_ML = 18;
    static final int RUN_BITS = 4;
    static final int RUN_MASK = 15;
    static final int SKIP_STRENGTH = Math.max(6, 2);

    public int compressEstim(byte[] src, int srcOff, int srcLen) {
        if (srcLen < 10) {
            return srcLen;
        }
        int segments = ((srcLen + 65546) - 1) / 65546;
        int stride = srcLen / segments;
        if (stride >= 65546 || stride * segments > srcLen || segments < 1 || stride < 1) {
            throw new RuntimeException("?? " + srcLen);
        }
        int bytesIn = 0;
        int bytesOut = 0;
        int len = srcLen;
        while (len > 0) {
            if (len > stride) {
                len = stride;
            }
            bytesOut += compress64k(src, srcOff, len);
            srcOff += len;
            bytesIn += len;
            len = srcLen - bytesIn;
        }
        double ratio = ((double) bytesOut) / ((double) bytesIn);
        if (bytesIn != srcLen) {
            bytesOut = (int) ((((double) srcLen) * ratio) + 0.5d);
        }
        return bytesOut;
    }

    public int compressEstim(byte[] src) {
        return compressEstim(src, 0, src.length);
    }

    /* JADX WARNING: Code restructure failed: missing block: B:13:0x0063, code lost:
        r4 = commonBytesBackward(r20, r12, r14, r21, r2);
        r14 = r14 - r4;
        r12 = r12 - r4;
        r13 = r14 - r2;
        r3 = r3 + 1;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:14:0x0075, code lost:
        if (r13 < 15) goto L_0x0089;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:16:0x007b, code lost:
        if (r13 <= 15) goto L_0x0087;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:17:0x007d, code lost:
        r3 = r3 + ((r13 - 15) / 255);
     */
    /* JADX WARNING: Code restructure failed: missing block: B:18:0x0087, code lost:
        r3 = r3 + 1;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:19:0x0089, code lost:
        r3 = r3 + r13;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:20:0x008a, code lost:
        r3 = r3 + 2;
        r14 = r14 + 4;
        r10 = commonBytes(r20, r12 + 4, r14, r17);
        r14 = r14 + r10;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:21:0x009d, code lost:
        if (r10 < 15) goto L_0x00b1;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:23:0x00a3, code lost:
        if (r10 < 270) goto L_0x00af;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:24:0x00a5, code lost:
        r3 = r3 + ((r10 - 15) / 255);
     */
    /* JADX WARNING: Code restructure failed: missing block: B:25:0x00af, code lost:
        r3 = r3 + 1;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:26:0x00b1, code lost:
        if (r14 <= r11) goto L_0x00b6;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:27:0x00b3, code lost:
        r2 = r14;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:28:0x00b6, code lost:
        writeShort(r9, hash64k(readInt(r20, r14 - 2)), (r14 - 2) - r21);
        r8 = hash64k(readInt(r20, r14));
        r12 = r21 + readShort(r9, r8);
        writeShort(r9, r8, r14 - r21);
     */
    /* JADX WARNING: Code restructure failed: missing block: B:29:0x00ec, code lost:
        if (readIntEquals(r20, r14, r12) != false) goto L_0x00f4;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:31:0x00f4, code lost:
        r3 = r3 + 1;
     */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    static int compress64k(byte[] r20, int r21, int r22) {
        /*
            int r16 = r21 + r22
            int r17 = r16 + -5
            int r11 = r16 + -12
            r14 = r21
            r3 = 0
            r2 = r14
            r18 = 13
            r0 = r22
            r1 = r18
            if (r0 < r1) goto L_0x002e
            r18 = 8192(0x2000, float:1.14794E-41)
            r0 = r18
            short[] r9 = new short[r0]
            int r14 = r14 + 1
        L_0x001a:
            r7 = r14
            r18 = 1
            int r19 = SKIP_STRENGTH
            int r18 = r18 << r19
            int r5 = r18 + 3
        L_0x0023:
            r14 = r7
            int r6 = r5 + 1
            int r18 = SKIP_STRENGTH
            int r18 = r5 >>> r18
            int r7 = r7 + r18
            if (r7 <= r11) goto L_0x0044
        L_0x002e:
            int r13 = r16 - r2
            r18 = 270(0x10e, float:3.78E-43)
            r0 = r18
            if (r13 < r0) goto L_0x0040
            int r18 = r13 + -15
            r0 = r18
            int r0 = r0 / 255
            r18 = r0
            int r3 = r3 + r18
        L_0x0040:
            int r3 = r3 + 1
            int r3 = r3 + r13
            return r3
        L_0x0044:
            r0 = r20
            int r18 = readInt(r0, r14)
            int r8 = hash64k(r18)
            int r18 = readShort(r9, r8)
            int r12 = r21 + r18
            int r18 = r14 - r21
            r0 = r18
            writeShort(r9, r8, r0)
            r0 = r20
            boolean r18 = readIntEquals(r0, r12, r14)
            if (r18 == 0) goto L_0x00f7
            r0 = r20
            r1 = r21
            int r4 = commonBytesBackward(r0, r12, r14, r1, r2)
            int r14 = r14 - r4
            int r12 = r12 - r4
            int r13 = r14 - r2
            int r3 = r3 + 1
            r18 = 15
            r0 = r18
            if (r13 < r0) goto L_0x0089
            r18 = 15
            r0 = r18
            if (r13 <= r0) goto L_0x0087
            int r18 = r13 + -15
            r0 = r18
            int r0 = r0 / 255
            r18 = r0
            int r3 = r3 + r18
        L_0x0087:
            int r3 = r3 + 1
        L_0x0089:
            int r3 = r3 + r13
        L_0x008a:
            int r3 = r3 + 2
            int r14 = r14 + 4
            int r12 = r12 + 4
            r0 = r20
            r1 = r17
            int r10 = commonBytes(r0, r12, r14, r1)
            int r14 = r14 + r10
            r18 = 15
            r0 = r18
            if (r10 < r0) goto L_0x00b1
            r18 = 270(0x10e, float:3.78E-43)
            r0 = r18
            if (r10 < r0) goto L_0x00af
            int r18 = r10 + -15
            r0 = r18
            int r0 = r0 / 255
            r18 = r0
            int r3 = r3 + r18
        L_0x00af:
            int r3 = r3 + 1
        L_0x00b1:
            if (r14 <= r11) goto L_0x00b6
            r2 = r14
            goto L_0x002e
        L_0x00b6:
            int r18 = r14 + -2
            r0 = r20
            r1 = r18
            int r18 = readInt(r0, r1)
            int r18 = hash64k(r18)
            int r19 = r14 + -2
            int r19 = r19 - r21
            r0 = r18
            r1 = r19
            writeShort(r9, r0, r1)
            r0 = r20
            int r18 = readInt(r0, r14)
            int r8 = hash64k(r18)
            int r18 = readShort(r9, r8)
            int r12 = r21 + r18
            int r18 = r14 - r21
            r0 = r18
            writeShort(r9, r8, r0)
            r0 = r20
            boolean r18 = readIntEquals(r0, r14, r12)
            if (r18 != 0) goto L_0x00f4
            int r15 = r14 + 1
            r2 = r14
            r14 = r15
            goto L_0x001a
        L_0x00f4:
            int r3 = r3 + 1
            goto L_0x008a
        L_0x00f7:
            r5 = r6
            goto L_0x0023
        */
        throw new UnsupportedOperationException("Method not decompiled: ar.com.hjg.pngj.pixels.DeflaterEstimatorLz4.compress64k(byte[], int, int):int");
    }

    static final int maxCompressedLength(int length) {
        if (length >= 0) {
            return (length / 255) + length + 16;
        }
        throw new IllegalArgumentException("length must be >= 0, got " + length);
    }

    static int hash(int i) {
        return (-1640531535 * i) >>> 20;
    }

    static int hash64k(int i) {
        return (-1640531535 * i) >>> 19;
    }

    static int readShortLittleEndian(byte[] buf, int i) {
        return (buf[i] & 255) | ((buf[i + 1] & 255) << 8);
    }

    static boolean readIntEquals(byte[] buf, int i, int j) {
        return buf[i] == buf[j] && buf[i + 1] == buf[j + 1] && buf[i + 2] == buf[j + 2] && buf[i + 3] == buf[j + 3];
    }

    static int commonBytes(byte[] b, int o1, int o2, int limit) {
        int count = 0;
        int o22 = o2;
        int o12 = o1;
        while (true) {
            if (o22 >= limit) {
                int i = o22;
                int i2 = o12;
                break;
            }
            int o13 = o12 + 1;
            int o23 = o22 + 1;
            if (b[o12] != b[o22]) {
                break;
            }
            count++;
            o22 = o23;
            o12 = o13;
        }
        return count;
    }

    static int commonBytesBackward(byte[] b, int o1, int o2, int l1, int l2) {
        int count = 0;
        while (o1 > l1 && o2 > l2) {
            o1--;
            o2--;
            if (b[o1] != b[o2]) {
                break;
            }
            count++;
        }
        return count;
    }

    static int readShort(short[] buf, int off) {
        return buf[off] & 65535;
    }

    static byte readByte(byte[] buf, int i) {
        return buf[i];
    }

    static void checkRange(byte[] buf, int off) {
        if (off < 0 || off >= buf.length) {
            throw new ArrayIndexOutOfBoundsException(off);
        }
    }

    static void checkRange(byte[] buf, int off, int len) {
        checkLength(len);
        if (len > 0) {
            checkRange(buf, off);
            checkRange(buf, (off + len) - 1);
        }
    }

    static void checkLength(int len) {
        if (len < 0) {
            throw new IllegalArgumentException("lengths must be >= 0");
        }
    }

    static int readIntBE(byte[] buf, int i) {
        return ((buf[i] & 255) << 24) | ((buf[i + 1] & 255) << 16) | ((buf[i + 2] & 255) << 8) | (buf[i + 3] & 255);
    }

    static int readIntLE(byte[] buf, int i) {
        return (buf[i] & 255) | ((buf[i + 1] & 255) << 8) | ((buf[i + 2] & 255) << 16) | ((buf[i + 3] & 255) << 24);
    }

    static int readInt(byte[] buf, int i) {
        if (NATIVE_BYTE_ORDER == ByteOrder.BIG_ENDIAN) {
            return readIntBE(buf, i);
        }
        return readIntLE(buf, i);
    }

    static void writeShort(short[] buf, int off, int v) {
        buf[off] = (short) v;
    }
}
