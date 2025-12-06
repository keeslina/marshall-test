package ar.com.hjg.pngj;

public class ImageLineInt implements IImageLine, IImageLineArray {
    protected FilterType filterType;
    public final ImageInfo imgInfo;
    protected final int[] scanline;
    protected final int size;

    public ImageLineInt(ImageInfo imgInfo2) {
        this(imgInfo2, (int[]) null);
    }

    public ImageLineInt(ImageInfo imgInfo2, int[] sci) {
        this.filterType = FilterType.FILTER_UNKNOWN;
        this.imgInfo = imgInfo2;
        this.filterType = FilterType.FILTER_UNKNOWN;
        this.size = imgInfo2.samplesPerRow;
        this.scanline = (sci == null || sci.length < this.size) ? new int[this.size] : sci;
    }

    public static IImageLineFactory<ImageLineInt> getFactory() {
        return new IImageLineFactory<ImageLineInt>() {
            public ImageLineInt createImageLine(ImageInfo iminfo) {
                return new ImageLineInt(iminfo);
            }
        };
    }

    public FilterType getFilterType() {
        return this.filterType;
    }

    public void setFilterType(FilterType ft) {
        this.filterType = ft;
    }

    public String toString() {
        return " cols=" + this.imgInfo.cols + " bpc=" + this.imgInfo.bitDepth + " size=" + this.scanline.length;
    }

    /* JADX WARNING: Removed duplicated region for block: B:38:0x00fc  */
    /* JADX WARNING: Removed duplicated region for block: B:43:0x010b  */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public void readFromPngRaw(byte[] r17, int r18, int r19, int r20) {
        /*
            r16 = this;
            r13 = 0
            byte r13 = r17[r13]
            ar.com.hjg.pngj.FilterType r13 = ar.com.hjg.pngj.FilterType.getByVal(r13)
            r0 = r16
            r0.setFilterType(r13)
            int r5 = r18 + -1
            int r13 = r20 + -1
            r0 = r16
            ar.com.hjg.pngj.ImageInfo r14 = r0.imgInfo
            int r14 = r14.channels
            int r12 = r13 * r14
            r0 = r16
            ar.com.hjg.pngj.ImageInfo r13 = r0.imgInfo
            int r13 = r13.bitDepth
            r14 = 8
            if (r13 != r14) goto L_0x0064
            r13 = 1
            r0 = r20
            if (r0 != r13) goto L_0x003d
            r3 = 0
        L_0x0028:
            r0 = r16
            int r13 = r0.size
            if (r3 >= r13) goto L_0x010a
            r0 = r16
            int[] r13 = r0.scanline
            int r14 = r3 + 1
            byte r14 = r17[r14]
            r14 = r14 & 255(0xff, float:3.57E-43)
            r13[r3] = r14
            int r3 = r3 + 1
            goto L_0x0028
        L_0x003d:
            r9 = 1
            r2 = 0
            r0 = r16
            ar.com.hjg.pngj.ImageInfo r13 = r0.imgInfo
            int r13 = r13.channels
            int r3 = r19 * r13
        L_0x0047:
            if (r9 > r5) goto L_0x010a
            r0 = r16
            int[] r13 = r0.scanline
            byte r14 = r17[r9]
            r14 = r14 & 255(0xff, float:3.57E-43)
            r13[r3] = r14
            int r2 = r2 + 1
            r0 = r16
            ar.com.hjg.pngj.ImageInfo r13 = r0.imgInfo
            int r13 = r13.channels
            if (r2 != r13) goto L_0x005f
            r2 = 0
            int r3 = r3 + r12
        L_0x005f:
            int r9 = r9 + 1
            int r3 = r3 + 1
            goto L_0x0047
        L_0x0064:
            r0 = r16
            ar.com.hjg.pngj.ImageInfo r13 = r0.imgInfo
            int r13 = r13.bitDepth
            r14 = 16
            if (r13 != r14) goto L_0x00c9
            r13 = 1
            r0 = r20
            if (r0 != r13) goto L_0x0093
            r3 = 0
            r9 = 1
        L_0x0075:
            r0 = r16
            int r13 = r0.size
            if (r3 >= r13) goto L_0x010a
            r0 = r16
            int[] r13 = r0.scanline
            int r10 = r9 + 1
            byte r14 = r17[r9]
            r14 = r14 & 255(0xff, float:3.57E-43)
            int r14 = r14 << 8
            int r9 = r10 + 1
            byte r15 = r17[r10]
            r15 = r15 & 255(0xff, float:3.57E-43)
            r14 = r14 | r15
            r13[r3] = r14
            int r3 = r3 + 1
            goto L_0x0075
        L_0x0093:
            r9 = 1
            r2 = 0
            if (r19 == 0) goto L_0x00c7
            r0 = r16
            ar.com.hjg.pngj.ImageInfo r13 = r0.imgInfo
            int r13 = r13.channels
            int r3 = r19 * r13
        L_0x009f:
            r10 = r9
        L_0x00a0:
            if (r10 > r5) goto L_0x010a
            r0 = r16
            int[] r13 = r0.scanline
            int r9 = r10 + 1
            byte r14 = r17[r10]
            r14 = r14 & 255(0xff, float:3.57E-43)
            int r14 = r14 << 8
            byte r15 = r17[r9]
            r15 = r15 & 255(0xff, float:3.57E-43)
            r14 = r14 | r15
            r13[r3] = r14
            int r2 = r2 + 1
            r0 = r16
            ar.com.hjg.pngj.ImageInfo r13 = r0.imgInfo
            int r13 = r13.channels
            if (r2 != r13) goto L_0x00c1
            r2 = 0
            int r3 = r3 + r12
        L_0x00c1:
            int r9 = r9 + 1
            int r3 = r3 + 1
            r10 = r9
            goto L_0x00a0
        L_0x00c7:
            r3 = 0
            goto L_0x009f
        L_0x00c9:
            r0 = r16
            ar.com.hjg.pngj.ImageInfo r13 = r0.imgInfo
            int r1 = r13.bitDepth
            int r7 = ar.com.hjg.pngj.ImageLineHelper.getMaskForPackedFormats(r1)
            r0 = r16
            ar.com.hjg.pngj.ImageInfo r13 = r0.imgInfo
            int r13 = r13.channels
            int r3 = r19 * r13
            r8 = 1
            r2 = 0
        L_0x00dd:
            r0 = r18
            if (r8 >= r0) goto L_0x010a
            r6 = r7
            int r11 = 8 - r1
        L_0x00e4:
            r0 = r16
            int[] r13 = r0.scanline
            int r4 = r3 + 1
            byte r14 = r17[r8]
            r14 = r14 & r6
            int r14 = r14 >> r11
            r13[r3] = r14
            int r6 = r6 >> r1
            int r11 = r11 - r1
            int r2 = r2 + 1
            r0 = r16
            ar.com.hjg.pngj.ImageInfo r13 = r0.imgInfo
            int r13 = r13.channels
            if (r2 != r13) goto L_0x010b
            r2 = 0
            int r3 = r4 + r12
        L_0x00ff:
            if (r6 == 0) goto L_0x0107
            r0 = r16
            int r13 = r0.size
            if (r3 < r13) goto L_0x00e4
        L_0x0107:
            int r8 = r8 + 1
            goto L_0x00dd
        L_0x010a:
            return
        L_0x010b:
            r3 = r4
            goto L_0x00ff
        */
        throw new UnsupportedOperationException("Method not decompiled: ar.com.hjg.pngj.ImageLineInt.readFromPngRaw(byte[], int, int, int):void");
    }

    public void writeToPngRaw(byte[] raw) {
        raw[0] = (byte) this.filterType.val;
        if (this.imgInfo.bitDepth == 8) {
            for (int i = 0; i < this.size; i++) {
                raw[i + 1] = (byte) this.scanline[i];
            }
        } else if (this.imgInfo.bitDepth == 16) {
            int s = 1;
            for (int i2 = 0; i2 < this.size; i2++) {
                int s2 = s + 1;
                raw[s] = (byte) (this.scanline[i2] >> 8);
                s = s2 + 1;
                raw[s2] = (byte) (this.scanline[i2] & 255);
            }
        } else {
            int bd = this.imgInfo.bitDepth;
            int shi = 8 - bd;
            int v = 0;
            int r = 1;
            for (int i3 = 0; i3 < this.size; i3++) {
                v |= this.scanline[i3] << shi;
                shi -= bd;
                if (shi < 0 || i3 == this.size - 1) {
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
        return this.scanline[i];
    }

    public int[] getScanline() {
        return this.scanline;
    }

    public ImageInfo getImageInfo() {
        return this.imgInfo;
    }
}
