package ar.com.hjg.pngj.chunks;

import ar.com.hjg.pngj.ImageInfo;

public class ChunkCopyBehaviour {
    public static final int COPY_ALL = 8;
    public static final int COPY_ALL_SAFE = 4;
    public static final int COPY_ALMOSTALL = 256;
    public static final int COPY_NONE = 0;
    public static final int COPY_PALETTE = 1;
    public static final int COPY_PHYS = 16;
    public static final int COPY_TEXTUAL = 32;
    public static final int COPY_TRANSPARENCY = 64;
    public static final int COPY_UNKNOWN = 128;

    /* access modifiers changed from: private */
    public static boolean maskMatch(int v, int mask) {
        return (v & mask) != 0;
    }

    public static ChunkPredicate createPredicate(final int copyFromMask, final ImageInfo imgInfo) {
        return new ChunkPredicate() {
            /* JADX WARNING: Removed duplicated region for block: B:12:0x002e A[RETURN, SYNTHETIC] */
            /* Code decompiled incorrectly, please refer to instructions dump. */
            public boolean match(ar.com.hjg.pngj.chunks.PngChunk r7) {
                /*
                    r6 = this;
                    r5 = 8
                    r2 = 1
                    boolean r3 = r7.crit
                    if (r3 == 0) goto L_0x0030
                    java.lang.String r3 = r7.id
                    java.lang.String r4 = "PLTE"
                    boolean r3 = r3.equals(r4)
                    if (r3 == 0) goto L_0x002e
                    ar.com.hjg.pngj.ImageInfo r3 = r2
                    boolean r3 = r3.indexed
                    if (r3 == 0) goto L_0x0020
                    int r3 = r1
                    boolean r3 = ar.com.hjg.pngj.chunks.ChunkCopyBehaviour.maskMatch(r3, r2)
                    if (r3 == 0) goto L_0x0020
                L_0x001f:
                    return r2
                L_0x0020:
                    ar.com.hjg.pngj.ImageInfo r3 = r2
                    boolean r3 = r3.greyscale
                    if (r3 != 0) goto L_0x002e
                    int r3 = r1
                    boolean r3 = ar.com.hjg.pngj.chunks.ChunkCopyBehaviour.maskMatch(r3, r5)
                    if (r3 != 0) goto L_0x001f
                L_0x002e:
                    r2 = 0
                    goto L_0x001f
                L_0x0030:
                    boolean r1 = r7 instanceof ar.com.hjg.pngj.chunks.PngChunkTextVar
                    boolean r0 = r7.safe
                    int r3 = r1
                    boolean r3 = ar.com.hjg.pngj.chunks.ChunkCopyBehaviour.maskMatch(r3, r5)
                    if (r3 != 0) goto L_0x001f
                    if (r0 == 0) goto L_0x0047
                    int r3 = r1
                    r4 = 4
                    boolean r3 = ar.com.hjg.pngj.chunks.ChunkCopyBehaviour.maskMatch(r3, r4)
                    if (r3 != 0) goto L_0x001f
                L_0x0047:
                    java.lang.String r3 = r7.id
                    java.lang.String r4 = "tRNS"
                    boolean r3 = r3.equals(r4)
                    if (r3 == 0) goto L_0x005b
                    int r3 = r1
                    r4 = 64
                    boolean r3 = ar.com.hjg.pngj.chunks.ChunkCopyBehaviour.maskMatch(r3, r4)
                    if (r3 != 0) goto L_0x001f
                L_0x005b:
                    java.lang.String r3 = r7.id
                    java.lang.String r4 = "pHYs"
                    boolean r3 = r3.equals(r4)
                    if (r3 == 0) goto L_0x006f
                    int r3 = r1
                    r4 = 16
                    boolean r3 = ar.com.hjg.pngj.chunks.ChunkCopyBehaviour.maskMatch(r3, r4)
                    if (r3 != 0) goto L_0x001f
                L_0x006f:
                    if (r1 == 0) goto L_0x007b
                    int r3 = r1
                    r4 = 32
                    boolean r3 = ar.com.hjg.pngj.chunks.ChunkCopyBehaviour.maskMatch(r3, r4)
                    if (r3 != 0) goto L_0x001f
                L_0x007b:
                    int r3 = r1
                    r4 = 256(0x100, float:3.59E-43)
                    boolean r3 = ar.com.hjg.pngj.chunks.ChunkCopyBehaviour.maskMatch(r3, r4)
                    if (r3 == 0) goto L_0x00a1
                    boolean r3 = ar.com.hjg.pngj.chunks.ChunkHelper.isUnknown(r7)
                    if (r3 != 0) goto L_0x00a1
                    if (r1 != 0) goto L_0x00a1
                    java.lang.String r3 = r7.id
                    java.lang.String r4 = "hIST"
                    boolean r3 = r3.equals(r4)
                    if (r3 != 0) goto L_0x00a1
                    java.lang.String r3 = r7.id
                    java.lang.String r4 = "tIME"
                    boolean r3 = r3.equals(r4)
                    if (r3 == 0) goto L_0x001f
                L_0x00a1:
                    int r3 = r1
                    r4 = 128(0x80, float:1.794E-43)
                    boolean r3 = ar.com.hjg.pngj.chunks.ChunkCopyBehaviour.maskMatch(r3, r4)
                    if (r3 == 0) goto L_0x002e
                    boolean r3 = ar.com.hjg.pngj.chunks.ChunkHelper.isUnknown(r7)
                    if (r3 == 0) goto L_0x002e
                    goto L_0x001f
                */
                throw new UnsupportedOperationException("Method not decompiled: ar.com.hjg.pngj.chunks.ChunkCopyBehaviour.AnonymousClass1.match(ar.com.hjg.pngj.chunks.PngChunk):boolean");
            }
        };
    }
}
