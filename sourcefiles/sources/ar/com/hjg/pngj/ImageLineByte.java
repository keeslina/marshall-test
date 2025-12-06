package ar.com.hjg.pngj;

public class ImageLineByte implements IImageLine, IImageLineArray {
    protected FilterType filterType;
    public final ImageInfo imgInfo;
    final byte[] scanline;
    final byte[] scanline2;
    final int size;

    public ImageLineByte(ImageInfo imgInfo2) {
        this(imgInfo2, (byte[]) null);
    }

    public ImageLineByte(ImageInfo imgInfo2, byte[] sci) {
        this.imgInfo = imgInfo2;
        this.filterType = FilterType.FILTER_UNKNOWN;
        this.size = imgInfo2.samplesPerRow;
        this.scanline = (sci == null || sci.length < this.size) ? new byte[this.size] : sci;
        this.scanline2 = imgInfo2.bitDepth == 16 ? new byte[this.size] : null;
    }

    public static IImageLineFactory<ImageLineByte> getFactory() {
        return new IImageLineFactory<ImageLineByte>() {
            public ImageLineByte createImageLine(ImageInfo iminfo) {
                return new ImageLineByte(iminfo);
            }
        };
    }

    public FilterType getFilterUsed() {
        return this.filterType;
    }

    public byte[] getScanlineByte() {
        return this.scanline;
    }

    public byte[] getScanlineByte2() {
        return this.scanline2;
    }

    public String toString() {
        return " cols=" + this.imgInfo.cols + " bpc=" + this.imgInfo.bitDepth + " size=" + this.scanline.length;
    }

    /* JADX WARNING: Removed duplicated region for block: B:35:0x00c9  */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public void readFromPngRaw(byte[] r16, int r17, int r18, int r19) {
        /*
            r15 = this;
            r12 = 0
            byte r12 = r16[r12]
            ar.com.hjg.pngj.FilterType r12 = ar.com.hjg.pngj.FilterType.getByVal(r12)
            r15.filterType = r12
            int r4 = r17 + -1
            int r12 = r19 + -1
            ar.com.hjg.pngj.ImageInfo r13 = r15.imgInfo
            int r13 = r13.channels
            int r11 = r12 * r13
            ar.com.hjg.pngj.ImageInfo r12 = r15.imgInfo
            int r12 = r12.bitDepth
            r13 = 8
            if (r12 != r13) goto L_0x0049
            r12 = 1
            r0 = r19
            if (r0 != r12) goto L_0x002a
            r12 = 1
            byte[] r13 = r15.scanline
            r14 = 0
            r0 = r16
            java.lang.System.arraycopy(r0, r12, r13, r14, r4)
        L_0x0029:
            return
        L_0x002a:
            r8 = 1
            r2 = 0
            ar.com.hjg.pngj.ImageInfo r12 = r15.imgInfo
            int r12 = r12.channels
            int r3 = r18 * r12
        L_0x0032:
            if (r8 > r4) goto L_0x0029
            byte[] r12 = r15.scanline
            byte r13 = r16[r8]
            r12[r3] = r13
            int r2 = r2 + 1
            ar.com.hjg.pngj.ImageInfo r12 = r15.imgInfo
            int r12 = r12.channels
            if (r2 != r12) goto L_0x0044
            r2 = 0
            int r3 = r3 + r11
        L_0x0044:
            int r8 = r8 + 1
            int r3 = r3 + 1
            goto L_0x0032
        L_0x0049:
            ar.com.hjg.pngj.ImageInfo r12 = r15.imgInfo
            int r12 = r12.bitDepth
            r13 = 16
            if (r12 != r13) goto L_0x009d
            r12 = 1
            r0 = r19
            if (r0 != r12) goto L_0x0071
            r3 = 0
            r8 = 1
        L_0x0058:
            ar.com.hjg.pngj.ImageInfo r12 = r15.imgInfo
            int r12 = r12.samplesPerRow
            if (r3 >= r12) goto L_0x0029
            byte[] r12 = r15.scanline
            int r9 = r8 + 1
            byte r13 = r16[r8]
            r12[r3] = r13
            byte[] r12 = r15.scanline2
            int r8 = r9 + 1
            byte r13 = r16[r9]
            r12[r3] = r13
            int r3 = r3 + 1
            goto L_0x0058
        L_0x0071:
            r8 = 1
            r2 = 0
            if (r18 == 0) goto L_0x009b
            ar.com.hjg.pngj.ImageInfo r12 = r15.imgInfo
            int r12 = r12.channels
            int r3 = r18 * r12
        L_0x007b:
            r9 = r8
        L_0x007c:
            if (r9 > r4) goto L_0x0029
            byte[] r12 = r15.scanline
            int r8 = r9 + 1
            byte r13 = r16[r9]
            r12[r3] = r13
            byte[] r12 = r15.scanline2
            int r9 = r8 + 1
            byte r13 = r16[r8]
            r12[r3] = r13
            int r2 = r2 + 1
            ar.com.hjg.pngj.ImageInfo r12 = r15.imgInfo
            int r12 = r12.channels
            if (r2 != r12) goto L_0x0098
            r2 = 0
            int r3 = r3 + r11
        L_0x0098:
            int r3 = r3 + 1
            goto L_0x007c
        L_0x009b:
            r3 = 0
            goto L_0x007b
        L_0x009d:
            ar.com.hjg.pngj.ImageInfo r12 = r15.imgInfo
            int r1 = r12.bitDepth
            int r6 = ar.com.hjg.pngj.ImageLineHelper.getMaskForPackedFormats(r1)
            ar.com.hjg.pngj.ImageInfo r12 = r15.imgInfo
            int r12 = r12.channels
            int r3 = r18 * r12
            r7 = 1
            r2 = 0
        L_0x00ad:
            r0 = r17
            if (r7 >= r0) goto L_0x0029
            r5 = r6
            int r10 = 8 - r1
        L_0x00b4:
            byte[] r12 = r15.scanline
            byte r13 = r16[r7]
            r13 = r13 & r5
            int r13 = r13 >> r10
            byte r13 = (byte) r13
            r12[r3] = r13
            int r5 = r5 >> r1
            int r10 = r10 - r1
            int r3 = r3 + 1
            int r2 = r2 + 1
            ar.com.hjg.pngj.ImageInfo r12 = r15.imgInfo
            int r12 = r12.channels
            if (r2 != r12) goto L_0x00cb
            r2 = 0
            int r3 = r3 + r11
        L_0x00cb:
            if (r5 == 0) goto L_0x00d1
            int r12 = r15.size
            if (r3 < r12) goto L_0x00b4
        L_0x00d1:
            int r7 = r7 + 1
            goto L_0x00ad
        */
        throw new UnsupportedOperationException("Method not decompiled: ar.com.hjg.pngj.ImageLineByte.readFromPngRaw(byte[], int, int, int):void");
    }

    public void writeToPngRaw(byte[] raw) {
        raw[0] = (byte) this.filterType.val;
        if (this.imgInfo.bitDepth == 8) {
            System.arraycopy(this.scanline, 0, raw, 1, this.size);
        } else if (this.imgInfo.bitDepth == 16) {
            int s = 1;
            for (int i = 0; i < this.size; i++) {
                int s2 = s + 1;
                raw[s] = this.scanline[i];
                s = s2 + 1;
                raw[s2] = this.scanline2[i];
            }
        } else {
            int bd = this.imgInfo.bitDepth;
            int shi = 8 - bd;
            int v = 0;
            int r = 1;
            for (int i2 = 0; i2 < this.size; i2++) {
                v |= this.scanline[i2] << shi;
                shi -= bd;
                if (shi < 0 || i2 == this.size - 1) {
                    raw[r] = (byte) v;
                    shi = 8 - bd;
                    v = 0;
                    r++;
                }
            }
        }
    }

    public void endReadFromPngRaw() {
    }

    public int getSize() {
        return this.size;
    }

    public int getElem(int i) {
        return this.scanline2 == null ? this.scanline[i] & 255 : ((this.scanline[i] & 255) << 8) | (this.scanline2[i] & 255);
    }

    public byte[] getScanline() {
        return this.scanline;
    }

    public ImageInfo getImageInfo() {
        return this.imgInfo;
    }

    public FilterType getFilterType() {
        return this.filterType;
    }

    public void setFilterType(FilterType ft) {
        this.filterType = ft;
    }
}
