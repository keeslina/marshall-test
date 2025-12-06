package ar.com.hjg.pngj;

import ar.com.hjg.pngj.chunks.PngChunkPLTE;
import ar.com.hjg.pngj.chunks.PngChunkTRNS;
import java.util.Arrays;
import org.xbill.DNS.WKSRecord;

public class ImageLineHelper {
    static int[][] DEPTH_UNPACK;
    static int[] DEPTH_UNPACK_1;
    static int[] DEPTH_UNPACK_2;
    static int[] DEPTH_UNPACK_4;

    static {
        initDepthScale();
    }

    private static void initDepthScale() {
        DEPTH_UNPACK_1 = new int[2];
        for (int i = 0; i < 2; i++) {
            DEPTH_UNPACK_1[i] = i * 255;
        }
        DEPTH_UNPACK_2 = new int[4];
        for (int i2 = 0; i2 < 4; i2++) {
            DEPTH_UNPACK_2[i2] = (i2 * 255) / 3;
        }
        DEPTH_UNPACK_4 = new int[16];
        for (int i3 = 0; i3 < 16; i3++) {
            DEPTH_UNPACK_4[i3] = (i3 * 255) / 15;
        }
        DEPTH_UNPACK = new int[][]{null, DEPTH_UNPACK_1, DEPTH_UNPACK_2, null, DEPTH_UNPACK_4};
    }

    public static void scaleUp(IImageLineArray line) {
        if (!line.getImageInfo().indexed && line.getImageInfo().bitDepth < 8) {
            int[] scaleArray = DEPTH_UNPACK[line.getImageInfo().bitDepth];
            if (line instanceof ImageLineInt) {
                ImageLineInt iline = (ImageLineInt) line;
                for (int i = 0; i < iline.getSize(); i++) {
                    iline.scanline[i] = scaleArray[iline.scanline[i]];
                }
            } else if (line instanceof ImageLineByte) {
                ImageLineByte iline2 = (ImageLineByte) line;
                for (int i2 = 0; i2 < iline2.getSize(); i2++) {
                    iline2.scanline[i2] = (byte) scaleArray[iline2.scanline[i2]];
                }
            } else {
                throw new PngjException("not implemented");
            }
        }
    }

    public static void scaleDown(IImageLineArray line) {
        if (!line.getImageInfo().indexed && line.getImageInfo().bitDepth < 8) {
            if (line instanceof ImageLineInt) {
                int scalefactor = 8 - line.getImageInfo().bitDepth;
                if (line instanceof ImageLineInt) {
                    ImageLineInt iline = (ImageLineInt) line;
                    for (int i = 0; i < line.getSize(); i++) {
                        iline.scanline[i] = iline.scanline[i] >> scalefactor;
                    }
                } else if (line instanceof ImageLineByte) {
                    ImageLineByte iline2 = (ImageLineByte) line;
                    for (int i2 = 0; i2 < line.getSize(); i2++) {
                        iline2.scanline[i2] = (byte) ((iline2.scanline[i2] & 255) >> scalefactor);
                    }
                }
            } else {
                throw new PngjException("not implemented");
            }
        }
    }

    public static byte scaleUp(int bitdepth, byte v) {
        return bitdepth < 8 ? (byte) DEPTH_UNPACK[bitdepth][v] : v;
    }

    public static byte scaleDown(int bitdepth, byte v) {
        return bitdepth < 8 ? (byte) (v >> (8 - bitdepth)) : v;
    }

    public static int[] palette2rgb(ImageLineInt line, PngChunkPLTE pal, PngChunkTRNS trns, int[] buf) {
        return palette2rgb(line, pal, trns, buf, false);
    }

    static int[] lineToARGB32(ImageLineByte line, PngChunkPLTE pal, PngChunkTRNS trns, int[] buf) {
        int alpha;
        int alpha2;
        boolean alphachannel = line.imgInfo.alpha;
        int cols = line.getImageInfo().cols;
        if (buf == null || buf.length < cols) {
            buf = new int[cols];
        }
        if (line.getImageInfo().indexed) {
            int nindexesWithAlpha = trns != null ? trns.getPalletteAlpha().length : 0;
            for (int c = 0; c < cols; c++) {
                int index = line.scanline[c] & 255;
                buf[c] = ((index < nindexesWithAlpha ? trns.getPalletteAlpha()[index] : 255) << 24) | pal.getEntry(index);
            }
        } else if (line.imgInfo.greyscale) {
            int ga = trns != null ? trns.getGray() : -1;
            int c2 = 0;
            int c22 = 0;
            while (c2 < cols) {
                int c23 = c22 + 1;
                int g = line.scanline[c22] & 255;
                if (alphachannel) {
                    alpha2 = line.scanline[c23] & 255;
                    c23++;
                } else {
                    alpha2 = g != ga ? 255 : 0;
                }
                buf[c2] = (alpha2 << 24) | g | (g << 8) | (g << 16);
                c2++;
                c22 = c23;
            }
        } else {
            int ga2 = trns != null ? trns.getRGB888() : -1;
            int c3 = 0;
            int c24 = 0;
            while (c3 < cols) {
                int c25 = c24 + 1;
                int c26 = c25 + 1;
                int c27 = c26 + 1;
                int rgb = ((line.scanline[c24] & 255) << 16) | ((line.scanline[c25] & 255) << 8) | (line.scanline[c26] & 255);
                if (alphachannel) {
                    alpha = line.scanline[c27] & 255;
                    c27++;
                } else {
                    alpha = rgb != ga2 ? 255 : 0;
                }
                buf[c3] = (alpha << 24) | rgb;
                c3++;
                c24 = c27;
            }
        }
        return buf;
    }

    static byte[] lineToRGBA8888(ImageLineByte line, PngChunkPLTE pal, PngChunkTRNS trns, byte[] buf) {
        byte b;
        int i;
        boolean alphachannel = line.imgInfo.alpha;
        int cols = line.imgInfo.cols;
        int bytes = cols * 4;
        if (buf == null || buf.length < bytes) {
            buf = new byte[bytes];
        }
        if (line.imgInfo.indexed) {
            int nindexesWithAlpha = trns != null ? trns.getPalletteAlpha().length : 0;
            int b2 = 0;
            for (int c = 0; c < cols; c++) {
                int index = line.scanline[c] & 255;
                int rgb = pal.getEntry(index);
                int b3 = b2 + 1;
                buf[b2] = (byte) ((rgb >> 16) & 255);
                int b4 = b3 + 1;
                buf[b3] = (byte) ((rgb >> 8) & 255);
                int b5 = b4 + 1;
                buf[b4] = (byte) (rgb & 255);
                b2 = b5 + 1;
                if (index < nindexesWithAlpha) {
                    i = trns.getPalletteAlpha()[index];
                } else {
                    i = 255;
                }
                buf[b5] = (byte) i;
            }
        } else if (line.imgInfo.greyscale) {
            int ga = trns != null ? trns.getGray() : -1;
            int b6 = 0;
            int c2 = 0;
            while (b6 < bytes) {
                int c3 = c2 + 1;
                byte val = line.scanline[c2];
                int b7 = b6 + 1;
                buf[b6] = val;
                int b8 = b7 + 1;
                buf[b7] = val;
                int b9 = b8 + 1;
                buf[b8] = val;
                b6 = b9 + 1;
                if (alphachannel) {
                    b = line.scanline[c3];
                    c3++;
                } else {
                    b = (val & 255) == ga ? (byte) 0 : -1;
                }
                buf[b9] = b;
                c2 = c3;
            }
        } else if (alphachannel) {
            System.arraycopy(line.scanline, 0, buf, 0, bytes);
        } else {
            int b10 = 0;
            int c4 = 0;
            while (b10 < bytes) {
                int b11 = b10 + 1;
                int c5 = c4 + 1;
                buf[b10] = line.scanline[c4];
                int b12 = b11 + 1;
                int c6 = c5 + 1;
                buf[b11] = line.scanline[c5];
                int b13 = b12 + 1;
                int c7 = c6 + 1;
                buf[b12] = line.scanline[c6];
                b10 = b13 + 1;
                buf[b13] = -1;
                if (trns != null && buf[b10 - 3] == ((byte) trns.getRGB()[0]) && buf[b10 - 2] == ((byte) trns.getRGB()[1]) && buf[b10 - 1] == ((byte) trns.getRGB()[2])) {
                    buf[b10 - 1] = 0;
                    c4 = c7;
                } else {
                    c4 = c7;
                }
            }
        }
        return buf;
    }

    static byte[] lineToRGB888(ImageLineByte line, PngChunkPLTE pal, byte[] buf) {
        boolean alphachannel = line.imgInfo.alpha;
        int cols = line.imgInfo.cols;
        int bytes = cols * 3;
        if (buf == null || buf.length < bytes) {
            buf = new byte[bytes];
        }
        int[] rgb = new int[3];
        if (line.imgInfo.indexed) {
            int c = 0;
            int b = 0;
            while (c < cols) {
                pal.getEntryRgb(line.scanline[c] & 255, rgb);
                int b2 = b + 1;
                buf[b] = (byte) rgb[0];
                int b3 = b2 + 1;
                buf[b2] = (byte) rgb[1];
                buf[b3] = (byte) rgb[2];
                c++;
                b = b3 + 1;
            }
        } else if (line.imgInfo.greyscale) {
            int b4 = 0;
            int c2 = 0;
            while (b4 < bytes) {
                int c3 = c2 + 1;
                byte val = line.scanline[c2];
                int b5 = b4 + 1;
                buf[b4] = val;
                int b6 = b5 + 1;
                buf[b5] = val;
                int b7 = b6 + 1;
                buf[b6] = val;
                if (alphachannel) {
                    b4 = b7;
                    c2 = c3 + 1;
                } else {
                    b4 = b7;
                    c2 = c3;
                }
            }
        } else if (!alphachannel) {
            System.arraycopy(line.scanline, 0, buf, 0, bytes);
        } else {
            int b8 = 0;
            int c4 = 0;
            while (b8 < bytes) {
                int b9 = b8 + 1;
                int c5 = c4 + 1;
                buf[b8] = line.scanline[c4];
                int b10 = b9 + 1;
                int c6 = c5 + 1;
                buf[b9] = line.scanline[c5];
                buf[b10] = line.scanline[c6];
                b8 = b10 + 1;
                c4 = c6 + 1 + 1;
            }
        }
        return buf;
    }

    public static int[] palette2rgba(ImageLineInt line, PngChunkPLTE pal, PngChunkTRNS trns, int[] buf) {
        return palette2rgb(line, pal, trns, buf, true);
    }

    public static int[] palette2rgb(ImageLineInt line, PngChunkPLTE pal, int[] buf) {
        return palette2rgb(line, pal, (PngChunkTRNS) null, buf, false);
    }

    public static int[] convert2rgba(IImageLineArray line, PngChunkPLTE pal, PngChunkTRNS trns, int[] buf) {
        int i;
        int elem;
        int i2;
        int s;
        int elem2;
        ImageInfo imi = line.getImageInfo();
        int nsamples = imi.cols * 4;
        if (buf == null || buf.length < nsamples) {
            buf = new int[nsamples];
        }
        int maxval = imi.bitDepth == 16 ? 65535 : 255;
        Arrays.fill(buf, maxval);
        if (imi.indexed) {
            int tlen = trns != null ? trns.getPalletteAlpha().length : 0;
            for (int s2 = 0; s2 < imi.cols; s2++) {
                int index = line.getElem(s2);
                pal.getEntryRgb(index, buf, s2 * 4);
                if (index < tlen) {
                    buf[(s2 * 4) + 3] = trns.getPalletteAlpha()[index];
                }
            }
        } else if (imi.greyscale) {
            int[] unpack = null;
            if (imi.bitDepth < 8) {
                unpack = DEPTH_UNPACK[imi.bitDepth];
            }
            int s3 = 0;
            int i3 = 0;
            for (int p = 0; p < imi.cols; p++) {
                int s4 = s3 + 1;
                if (unpack != null) {
                    elem = unpack[line.getElem(i3)];
                    i2 = i3 + 1;
                } else {
                    elem = line.getElem(i3);
                    i2 = i3 + 1;
                }
                buf[s3] = elem;
                buf[s4] = buf[s4 - 1];
                int s5 = s4 + 1;
                buf[s5] = buf[s5 - 1];
                int s6 = s5 + 1;
                if (imi.channels == 2) {
                    s = s6 + 1;
                    if (unpack != null) {
                        elem2 = unpack[line.getElem(i3)];
                        i3++;
                    } else {
                        elem2 = line.getElem(i3);
                        i3++;
                    }
                    buf[s6] = elem2;
                } else {
                    s = s6 + 1;
                    buf[s6] = maxval;
                }
                s3 = s;
            }
        } else {
            int s7 = 0;
            int i4 = 0;
            for (int p2 = 0; p2 < imi.cols; p2++) {
                int s8 = s7 + 1;
                int i5 = i4 + 1;
                buf[s7] = line.getElem(i4);
                int s9 = s8 + 1;
                int i6 = i5 + 1;
                buf[s8] = line.getElem(i5);
                int s10 = s9 + 1;
                int i7 = i6 + 1;
                buf[s9] = line.getElem(i6);
                s7 = s10 + 1;
                if (imi.alpha) {
                    i4 = i7 + 1;
                    i = line.getElem(i7);
                } else {
                    i = maxval;
                    i4 = i7;
                }
                buf[s10] = i;
            }
        }
        return buf;
    }

    private static int[] palette2rgb(IImageLine line, PngChunkPLTE pal, PngChunkTRNS trns, int[] buf, boolean alphaForced) {
        boolean isalpha = trns != null;
        int channels = isalpha ? 4 : 3;
        ImageLineInt linei = line instanceof ImageLineInt ? line : null;
        ImageLineByte lineb = line instanceof ImageLineByte ? line : null;
        boolean isbyte = lineb != null;
        int cols = linei != null ? linei.imgInfo.cols : lineb.imgInfo.cols;
        int nsamples = cols * channels;
        if (buf == null || buf.length < nsamples) {
            buf = new int[nsamples];
        }
        int nindexesWithAlpha = trns != null ? trns.getPalletteAlpha().length : 0;
        for (int c = 0; c < cols; c++) {
            int index = isbyte ? lineb.scanline[c] & 255 : linei.scanline[c];
            pal.getEntryRgb(index, buf, c * channels);
            if (isalpha) {
                buf[(c * channels) + 3] = index < nindexesWithAlpha ? trns.getPalletteAlpha()[index] : 255;
            }
        }
        return buf;
    }

    public static String infoFirstLastPixels(ImageLineInt line) {
        if (line.imgInfo.channels == 1) {
            return String.format("first=(%d) last=(%d)", new Object[]{Integer.valueOf(line.scanline[0]), Integer.valueOf(line.scanline[line.scanline.length - 1])});
        }
        return String.format("first=(%d %d %d) last=(%d %d %d)", new Object[]{Integer.valueOf(line.scanline[0]), Integer.valueOf(line.scanline[1]), Integer.valueOf(line.scanline[2]), Integer.valueOf(line.scanline[line.scanline.length - line.imgInfo.channels]), Integer.valueOf(line.scanline[(line.scanline.length - line.imgInfo.channels) + 1]), Integer.valueOf(line.scanline[(line.scanline.length - line.imgInfo.channels) + 2])});
    }

    public static int getPixelRGB8(IImageLine line, int column) {
        if (line instanceof ImageLineInt) {
            int offset = column * ((ImageLineInt) line).imgInfo.channels;
            int[] scanline = ((ImageLineInt) line).getScanline();
            return (scanline[offset] << 16) | (scanline[offset + 1] << 8) | scanline[offset + 2];
        } else if (line instanceof ImageLineByte) {
            int offset2 = column * ((ImageLineByte) line).imgInfo.channels;
            byte[] scanline2 = ((ImageLineByte) line).getScanline();
            return ((scanline2[offset2] & 255) << 16) | ((scanline2[offset2 + 1] & 255) << 8) | (scanline2[offset2 + 2] & 255);
        } else {
            throw new PngjException("Not supported " + line.getClass());
        }
    }

    public static int getPixelARGB8(IImageLine line, int column) {
        if (line instanceof ImageLineInt) {
            int offset = column * ((ImageLineInt) line).imgInfo.channels;
            int[] scanline = ((ImageLineInt) line).getScanline();
            return (scanline[offset + 3] << 24) | (scanline[offset] << 16) | (scanline[offset + 1] << 8) | scanline[offset + 2];
        } else if (line instanceof ImageLineByte) {
            int offset2 = column * ((ImageLineByte) line).imgInfo.channels;
            byte[] scanline2 = ((ImageLineByte) line).getScanline();
            return ((scanline2[offset2 + 3] & 255) << 24) | ((scanline2[offset2] & 255) << 16) | ((scanline2[offset2 + 1] & 255) << 8) | (scanline2[offset2 + 2] & 255);
        } else {
            throw new PngjException("Not supported " + line.getClass());
        }
    }

    public static void setPixelsRGB8(ImageLineInt line, int[] rgb) {
        int i = 0;
        int j = 0;
        while (i < line.imgInfo.cols) {
            int j2 = j + 1;
            line.scanline[j] = (rgb[i] >> 16) & 255;
            int j3 = j2 + 1;
            line.scanline[j2] = (rgb[i] >> 8) & 255;
            line.scanline[j3] = rgb[i] & 255;
            i++;
            j = j3 + 1;
        }
    }

    public static void setPixelRGB8(ImageLineInt line, int col, int r, int g, int b) {
        int col2 = col * line.imgInfo.channels;
        int col3 = col2 + 1;
        line.scanline[col2] = r;
        line.scanline[col3] = g;
        line.scanline[col3 + 1] = b;
    }

    public static void setPixelRGB8(ImageLineInt line, int col, int rgb) {
        setPixelRGB8(line, col, (rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255);
    }

    public static void setPixelsRGBA8(ImageLineInt line, int[] rgb) {
        int j = 0;
        for (int i = 0; i < line.imgInfo.cols; i++) {
            int j2 = j + 1;
            line.scanline[j] = (rgb[i] >> 16) & 255;
            int j3 = j2 + 1;
            line.scanline[j2] = (rgb[i] >> 8) & 255;
            int j4 = j3 + 1;
            line.scanline[j3] = rgb[i] & 255;
            j = j4 + 1;
            line.scanline[j4] = (rgb[i] >> 24) & 255;
        }
    }

    public static void setPixelRGBA8(ImageLineInt line, int col, int r, int g, int b, int a) {
        int col2 = col * line.imgInfo.channels;
        int col3 = col2 + 1;
        line.scanline[col2] = r;
        int col4 = col3 + 1;
        line.scanline[col3] = g;
        line.scanline[col4] = b;
        line.scanline[col4 + 1] = a;
    }

    public static void setPixelRGBA8(ImageLineInt line, int col, int rgb) {
        ImageLineInt imageLineInt = line;
        int i = col;
        setPixelRGBA8(imageLineInt, i, (rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, (rgb >> 24) & 255);
    }

    public static void setValD(ImageLineInt line, int i, double d) {
        line.scanline[i] = double2int(line, d);
    }

    public static int interpol(int a, int b, int c, int d, double dx, double dy) {
        return (int) (((1.0d - dy) * ((((double) a) * (1.0d - dx)) + (((double) b) * dx))) + (((((double) c) * (1.0d - dx)) + (((double) d) * dx)) * dy) + 0.5d);
    }

    public static double int2double(ImageLineInt line, int p) {
        return line.imgInfo.bitDepth == 16 ? ((double) p) / 65535.0d : ((double) p) / 255.0d;
    }

    public static double int2doubleClamped(ImageLineInt line, int p) {
        double d = line.imgInfo.bitDepth == 16 ? ((double) p) / 65535.0d : ((double) p) / 255.0d;
        if (d <= 0.0d) {
            return 0.0d;
        }
        if (d >= 1.0d) {
            return 1.0d;
        }
        return d;
    }

    public static int double2int(ImageLineInt line, double d) {
        if (d <= 0.0d) {
            d = 0.0d;
        } else if (d >= 1.0d) {
            d = 1.0d;
        }
        return line.imgInfo.bitDepth == 16 ? (int) ((65535.0d * d) + 0.5d) : (int) ((255.0d * d) + 0.5d);
    }

    public static int double2intClamped(ImageLineInt line, double d) {
        if (d <= 0.0d) {
            d = 0.0d;
        } else if (d >= 1.0d) {
            d = 1.0d;
        }
        return line.imgInfo.bitDepth == 16 ? (int) ((65535.0d * d) + 0.5d) : (int) ((255.0d * d) + 0.5d);
    }

    public static int clampTo_0_255(int i) {
        if (i > 255) {
            return 255;
        }
        if (i < 0) {
            return 0;
        }
        return i;
    }

    public static int clampTo_0_65535(int i) {
        if (i > 65535) {
            return 65535;
        }
        if (i < 0) {
            return 0;
        }
        return i;
    }

    public static int clampTo_128_127(int x) {
        if (x > 127) {
            return WKSRecord.Service.LOCUS_CON;
        }
        if (x < -128) {
            return -128;
        }
        return x;
    }

    public static int getMaskForPackedFormats(int bitDepth) {
        if (bitDepth == 4) {
            return 240;
        }
        if (bitDepth == 2) {
            return 192;
        }
        return 128;
    }

    public static int getMaskForPackedFormatsLs(int bitDepth) {
        if (bitDepth == 4) {
            return 15;
        }
        if (bitDepth == 2) {
            return 3;
        }
        return 1;
    }
}
