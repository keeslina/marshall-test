package ar.com.hjg.pngj;

import java.util.zip.Checksum;

public class ImageInfo {
    public static final int MAX_COLS_ROW = 16777216;
    public final boolean alpha;
    public final int bitDepth;
    public final int bitspPixel;
    public final int bytesPerRow;
    public final int bytesPixel;
    public final int channels;
    public final int cols;
    public final boolean greyscale;
    public final boolean indexed;
    public final boolean packed;
    public final int rows;
    public final int samplesPerRow;
    public final int samplesPerRowPacked;
    private long totalPixels;
    private long totalRawBytes;

    public ImageInfo(int cols2, int rows2, int bitdepth, boolean alpha2) {
        this(cols2, rows2, bitdepth, alpha2, false, false);
    }

    public ImageInfo(int cols2, int rows2, int bitdepth, boolean alpha2, boolean grayscale, boolean indexed2) {
        this.totalPixels = -1;
        this.totalRawBytes = -1;
        this.cols = cols2;
        this.rows = rows2;
        this.alpha = alpha2;
        this.indexed = indexed2;
        this.greyscale = grayscale;
        if (!this.greyscale || !indexed2) {
            this.channels = (grayscale || indexed2) ? alpha2 ? 2 : 1 : alpha2 ? 4 : 3;
            this.bitDepth = bitdepth;
            this.packed = bitdepth < 8;
            this.bitspPixel = this.channels * this.bitDepth;
            this.bytesPixel = (this.bitspPixel + 7) / 8;
            this.bytesPerRow = ((this.bitspPixel * cols2) + 7) / 8;
            this.samplesPerRow = this.channels * this.cols;
            this.samplesPerRowPacked = this.packed ? this.bytesPerRow : this.samplesPerRow;
            switch (this.bitDepth) {
                case 1:
                case 2:
                case 4:
                    if (!this.indexed && !this.greyscale) {
                        throw new PngjException("only indexed or grayscale can have bitdepth=" + this.bitDepth);
                    }
                case 8:
                    break;
                case 16:
                    if (this.indexed) {
                        throw new PngjException("indexed can't have bitdepth=" + this.bitDepth);
                    }
                    break;
                default:
                    throw new PngjException("invalid bitdepth=" + this.bitDepth);
            }
            if (cols2 < 1 || cols2 > 16777216) {
                throw new PngjException("invalid cols=" + cols2 + " ???");
            } else if (rows2 < 1 || rows2 > 16777216) {
                throw new PngjException("invalid rows=" + rows2 + " ???");
            } else if (this.samplesPerRow < 1) {
                throw new PngjException("invalid image parameters (overflow?)");
            }
        } else {
            throw new PngjException("palette and greyscale are mutually exclusive");
        }
    }

    public ImageInfo withSize(int cols2, int rows2) {
        return new ImageInfo(cols2 > 0 ? cols2 : this.cols, rows2 > 0 ? rows2 : this.rows, this.bitDepth, this.alpha, this.greyscale, this.indexed);
    }

    public long getTotalPixels() {
        if (this.totalPixels < 0) {
            this.totalPixels = ((long) this.cols) * ((long) this.rows);
        }
        return this.totalPixels;
    }

    public long getTotalRawBytes() {
        if (this.totalRawBytes < 0) {
            this.totalRawBytes = ((long) (this.bytesPerRow + 1)) * ((long) this.rows);
        }
        return this.totalRawBytes;
    }

    public String toString() {
        return "ImageInfo [cols=" + this.cols + ", rows=" + this.rows + ", bitDepth=" + this.bitDepth + ", channels=" + this.channels + ", alpha=" + this.alpha + ", greyscale=" + this.greyscale + ", indexed=" + this.indexed + "]";
    }

    public String toStringBrief() {
        return String.valueOf(this.cols) + "x" + this.rows + (this.bitDepth != 8 ? "d" + this.bitDepth : "") + (this.alpha ? "a" : "") + (this.indexed ? "p" : "") + (this.greyscale ? "g" : "");
    }

    public String toStringDetail() {
        return "ImageInfo [cols=" + this.cols + ", rows=" + this.rows + ", bitDepth=" + this.bitDepth + ", channels=" + this.channels + ", bitspPixel=" + this.bitspPixel + ", bytesPixel=" + this.bytesPixel + ", bytesPerRow=" + this.bytesPerRow + ", samplesPerRow=" + this.samplesPerRow + ", samplesPerRowP=" + this.samplesPerRowPacked + ", alpha=" + this.alpha + ", greyscale=" + this.greyscale + ", indexed=" + this.indexed + ", packed=" + this.packed + "]";
    }

    /* access modifiers changed from: package-private */
    public void updateCrc(Checksum crc) {
        int i;
        int i2 = 3;
        crc.update((byte) this.rows);
        crc.update((byte) (this.rows >> 8));
        crc.update((byte) (this.rows >> 16));
        crc.update((byte) this.cols);
        crc.update((byte) (this.cols >> 8));
        crc.update((byte) (this.cols >> 16));
        crc.update((byte) this.bitDepth);
        crc.update((byte) (this.indexed ? 1 : 2));
        if (this.greyscale) {
            i = 3;
        } else {
            i = 4;
        }
        crc.update((byte) i);
        if (!this.alpha) {
            i2 = 4;
        }
        crc.update((byte) i2);
    }

    public int hashCode() {
        int i;
        int i2 = 1231;
        int i3 = ((((((this.alpha ? 1231 : 1237) + 31) * 31) + this.bitDepth) * 31) + this.cols) * 31;
        if (this.greyscale) {
            i = 1231;
        } else {
            i = 1237;
        }
        int i4 = (i3 + i) * 31;
        if (!this.indexed) {
            i2 = 1237;
        }
        return ((i4 + i2) * 31) + this.rows;
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        ImageInfo other = (ImageInfo) obj;
        if (this.alpha != other.alpha) {
            return false;
        }
        if (this.bitDepth != other.bitDepth) {
            return false;
        }
        if (this.cols != other.cols) {
            return false;
        }
        if (this.greyscale != other.greyscale) {
            return false;
        }
        if (this.indexed != other.indexed) {
            return false;
        }
        if (this.rows != other.rows) {
            return false;
        }
        return true;
    }
}
