package ar.com.hjg.pngj.pixels;

import ar.com.hjg.pngj.FilterType;
import ar.com.hjg.pngj.IDatChunkWriter;
import ar.com.hjg.pngj.ImageInfo;
import ar.com.hjg.pngj.PngHelperInternal;
import ar.com.hjg.pngj.PngjOutputException;
import java.io.OutputStream;

public abstract class PixelsWriter {
    private static final int IDAT_MAX_SIZE_DEFAULT = 32000;
    protected final int buflen;
    protected final int bytesPixel;
    protected final int bytesRow;
    private CompressorStream compressorStream;
    protected int currentRow;
    protected int deflaterCompLevel = 6;
    protected int deflaterStrategy = 0;
    protected FilterType filterType;
    private int[] filtersUsed = new int[5];
    private int idatMaxSize = IDAT_MAX_SIZE_DEFAULT;
    protected final ImageInfo imgInfo;
    protected boolean initdone = false;
    private OutputStream os;

    /* access modifiers changed from: protected */
    public abstract void filterAndWrite(byte[] bArr);

    public abstract byte[] getRowb();

    public PixelsWriter(ImageInfo imgInfo2) {
        this.imgInfo = imgInfo2;
        this.bytesRow = imgInfo2.bytesPerRow;
        this.buflen = this.bytesRow + 1;
        this.bytesPixel = imgInfo2.bytesPixel;
        this.currentRow = -1;
        this.filterType = FilterType.FILTER_DEFAULT;
    }

    public final void processRow(byte[] rowb) {
        if (!this.initdone) {
            init();
        }
        this.currentRow++;
        filterAndWrite(rowb);
    }

    /* access modifiers changed from: protected */
    public void sendToCompressedStream(byte[] rowf) {
        this.compressorStream.write(rowf, 0, rowf.length);
        int[] iArr = this.filtersUsed;
        byte b = rowf[0];
        iArr[b] = iArr[b] + 1;
    }

    /* access modifiers changed from: protected */
    public final byte[] filterRowWithFilterType(FilterType _filterType, byte[] _rowb, byte[] _rowbprev, byte[] _rowf) {
        if (_filterType == FilterType.FILTER_NONE) {
            _rowf = _rowb;
        }
        _rowf[0] = (byte) _filterType.val;
        switch (_filterType) {
            case FILTER_NONE:
                break;
            case FILTER_PAETH:
                for (int i = 1; i <= this.bytesPixel; i++) {
                    _rowf[i] = (byte) PngHelperInternal.filterRowPaeth(_rowb[i], 0, _rowbprev[i] & 255, 0);
                }
                int j = 1;
                int i2 = this.bytesPixel + 1;
                while (i2 <= this.bytesRow) {
                    _rowf[i2] = (byte) PngHelperInternal.filterRowPaeth(_rowb[i2], _rowb[j] & 255, _rowbprev[i2] & 255, _rowbprev[j] & 255);
                    i2++;
                    j++;
                }
                break;
            case FILTER_SUB:
                for (int i3 = 1; i3 <= this.bytesPixel; i3++) {
                    _rowf[i3] = _rowb[i3];
                }
                int j2 = 1;
                int i4 = this.bytesPixel + 1;
                while (i4 <= this.bytesRow) {
                    _rowf[i4] = (byte) (_rowb[i4] - _rowb[j2]);
                    i4++;
                    j2++;
                }
                break;
            case FILTER_AVERAGE:
                for (int i5 = 1; i5 <= this.bytesPixel; i5++) {
                    _rowf[i5] = (byte) (_rowb[i5] - ((_rowbprev[i5] & 255) / 2));
                }
                int j3 = 1;
                int i6 = this.bytesPixel + 1;
                while (i6 <= this.bytesRow) {
                    _rowf[i6] = (byte) (_rowb[i6] - (((_rowbprev[i6] & 255) + (_rowb[j3] & 255)) / 2));
                    i6++;
                    j3++;
                }
                break;
            case FILTER_UP:
                for (int i7 = 1; i7 <= this.bytesRow; i7++) {
                    _rowf[i7] = (byte) (_rowb[i7] - _rowbprev[i7]);
                }
                break;
            default:
                throw new PngjOutputException("Filter type not recognized: " + _filterType);
        }
        return _rowf;
    }

    /* access modifiers changed from: protected */
    public final void init() {
        if (!this.initdone) {
            initParams();
            this.initdone = true;
        }
    }

    /* access modifiers changed from: protected */
    public void initParams() {
        IDatChunkWriter idatWriter = new IDatChunkWriter(this.os, this.idatMaxSize);
        if (this.compressorStream == null) {
            this.compressorStream = new CompressorStreamDeflater(idatWriter, this.buflen, this.imgInfo.getTotalRawBytes(), this.deflaterCompLevel, this.deflaterStrategy);
        }
    }

    public void close() {
        if (this.compressorStream != null) {
            this.compressorStream.close();
        }
    }

    public void setDeflaterStrategy(Integer deflaterStrategy2) {
        this.deflaterStrategy = deflaterStrategy2.intValue();
    }

    public void setDeflaterCompLevel(Integer deflaterCompLevel2) {
        this.deflaterCompLevel = deflaterCompLevel2.intValue();
    }

    public Integer getDeflaterCompLevel() {
        return Integer.valueOf(this.deflaterCompLevel);
    }

    public final void setOs(OutputStream datStream) {
        this.os = datStream;
    }

    public OutputStream getOs() {
        return this.os;
    }

    public final FilterType getFilterType() {
        return this.filterType;
    }

    public final void setFilterType(FilterType filterType2) {
        this.filterType = filterType2;
    }

    public double getCompression() {
        if (this.compressorStream.isDone()) {
            return this.compressorStream.getCompressionRatio();
        }
        return 1.0d;
    }

    public void setCompressorStream(CompressorStream compressorStream2) {
        this.compressorStream = compressorStream2;
    }

    public long getTotalBytesToWrite() {
        return this.imgInfo.getTotalRawBytes();
    }

    public boolean isDone() {
        return this.currentRow == this.imgInfo.rows + -1;
    }

    /* access modifiers changed from: protected */
    public FilterType getDefaultFilter() {
        if (this.imgInfo.indexed || this.imgInfo.bitDepth < 8) {
            return FilterType.FILTER_NONE;
        }
        if (this.imgInfo.getTotalPixels() < 1024) {
            return FilterType.FILTER_NONE;
        }
        if (this.imgInfo.rows == 1) {
            return FilterType.FILTER_SUB;
        }
        if (this.imgInfo.cols == 1) {
            return FilterType.FILTER_UP;
        }
        return FilterType.FILTER_PAETH;
    }

    public final String getFiltersUsed() {
        return String.format("%d,%d,%d,%d,%d", new Object[]{Integer.valueOf((int) (((((double) this.filtersUsed[0]) * 100.0d) / ((double) this.imgInfo.rows)) + 0.5d)), Integer.valueOf((int) (((((double) this.filtersUsed[1]) * 100.0d) / ((double) this.imgInfo.rows)) + 0.5d)), Integer.valueOf((int) (((((double) this.filtersUsed[2]) * 100.0d) / ((double) this.imgInfo.rows)) + 0.5d)), Integer.valueOf((int) (((((double) this.filtersUsed[3]) * 100.0d) / ((double) this.imgInfo.rows)) + 0.5d)), Integer.valueOf((int) (((((double) this.filtersUsed[4]) * 100.0d) / ((double) this.imgInfo.rows)) + 0.5d))});
    }

    public void setIdatMaxSize(int idatMaxSize2) {
        this.idatMaxSize = idatMaxSize2;
    }
}
