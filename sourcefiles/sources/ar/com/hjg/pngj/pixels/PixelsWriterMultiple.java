package ar.com.hjg.pngj.pixels;

import ar.com.hjg.pngj.FilterType;
import ar.com.hjg.pngj.IDatChunkWriter;
import ar.com.hjg.pngj.ImageInfo;
import java.util.LinkedList;

public class PixelsWriterMultiple extends PixelsWriter {
    protected static final int HINT_MEMORY_DEFAULT_KB = 100;
    protected int bandNum = -1;
    protected CompressorStream[] filterBank = new CompressorStream[6];
    protected byte[] filteredRowTmp;
    protected byte[][] filteredRows = new byte[5][];
    protected FiltersPerformance filtersPerf;
    protected int firstRowInThisBand;
    protected int hintMemoryKb = 100;
    private int hintRowsPerBand = 1000;
    protected int lastRowInThisBand;
    protected int rowInBand = -1;
    protected LinkedList<byte[]> rows;
    protected int rowsPerBand = 0;
    protected int rowsPerBandCurrent = 0;
    private boolean tryAdaptive = true;
    private boolean useLz4 = true;

    public PixelsWriterMultiple(ImageInfo imgInfo) {
        super(imgInfo);
        this.filtersPerf = new FiltersPerformance(imgInfo);
        this.rows = new LinkedList<>();
        for (int i = 0; i < 2; i++) {
            this.rows.add(new byte[this.buflen]);
        }
        this.filteredRowTmp = new byte[this.buflen];
    }

    /* access modifiers changed from: protected */
    public void filterAndWrite(byte[] rowb) {
        byte[] filtered;
        if (!this.initdone) {
            init();
        }
        if (rowb != this.rows.get(0)) {
            throw new RuntimeException("?");
        }
        setBandFromNewRown();
        byte[] rowbprev = this.rows.get(1);
        for (FilterType ftype : FilterType.getAllStandardNoneLast()) {
            if (this.currentRow != 0 || ftype == FilterType.FILTER_NONE || ftype == FilterType.FILTER_SUB) {
                byte[] filtered2 = filterRowWithFilterType(ftype, rowb, rowbprev, this.filteredRows[ftype.val]);
                this.filterBank[ftype.val].write(filtered2);
                if (this.currentRow == 0 && ftype == FilterType.FILTER_SUB) {
                    this.filterBank[FilterType.FILTER_PAETH.val].write(filtered2);
                    this.filterBank[FilterType.FILTER_AVERAGE.val].write(filtered2);
                    this.filterBank[FilterType.FILTER_UP.val].write(filtered2);
                }
                if (this.tryAdaptive) {
                    this.filtersPerf.updateFromFiltered(ftype, filtered2, this.currentRow);
                }
            }
        }
        this.filteredRows[0] = rowb;
        if (this.tryAdaptive) {
            this.filterBank[5].write(this.filteredRows[this.filtersPerf.getPreferred().val]);
        }
        if (this.currentRow == this.lastRowInThisBand) {
            byte[] filtersAdapt = this.filterBank[getBestCompressor()].getFirstBytes();
            int r = this.firstRowInThisBand;
            int i = 0;
            int j = this.lastRowInThisBand - this.firstRowInThisBand;
            while (r <= this.lastRowInThisBand) {
                byte fti = filtersAdapt[i];
                if (r != this.lastRowInThisBand) {
                    filtered = filterRowWithFilterType(FilterType.getByVal(fti), this.rows.get(j), this.rows.get(j + 1), this.filteredRowTmp);
                } else {
                    filtered = this.filteredRows[fti];
                }
                sendToCompressedStream(filtered);
                r++;
                j--;
                i++;
            }
        }
        if (this.rows.size() > this.rowsPerBandCurrent) {
            this.rows.addFirst(this.rows.removeLast());
        } else {
            this.rows.addFirst(new byte[this.buflen]);
        }
    }

    public byte[] getRowb() {
        return this.rows.get(0);
    }

    private void setBandFromNewRown() {
        boolean newBand;
        boolean z = true;
        if (this.currentRow == 0 || this.currentRow > this.lastRowInThisBand) {
            newBand = true;
        } else {
            newBand = false;
        }
        if (this.currentRow == 0) {
            this.bandNum = -1;
        }
        if (newBand) {
            this.bandNum++;
            this.rowInBand = 0;
        } else {
            this.rowInBand++;
        }
        if (newBand) {
            this.firstRowInThisBand = this.currentRow;
            this.lastRowInThisBand = (this.firstRowInThisBand + this.rowsPerBand) - 1;
            if ((this.firstRowInThisBand + (this.rowsPerBand * 2)) - 1 >= this.imgInfo.rows) {
                this.lastRowInThisBand = this.imgInfo.rows - 1;
            }
            this.rowsPerBandCurrent = (this.lastRowInThisBand + 1) - this.firstRowInThisBand;
            if (this.rowsPerBandCurrent <= 3 || (this.rowsPerBandCurrent < 10 && this.imgInfo.bytesPerRow < 64)) {
                z = false;
            }
            this.tryAdaptive = z;
            rebuildFiltersBank();
        }
    }

    private void rebuildFiltersBank() {
        long bytesPerBandCurrent = ((long) this.rowsPerBandCurrent) * ((long) this.buflen);
        for (int i = 0; i <= 5; i++) {
            CompressorStream cp = this.filterBank[i];
            if (cp == null || cp.totalbytes != bytesPerBandCurrent) {
                if (cp != null) {
                    cp.close();
                }
                if (this.useLz4) {
                    cp = new CompressorStreamLz4((IDatChunkWriter) null, this.buflen, bytesPerBandCurrent);
                } else {
                    cp = new CompressorStreamDeflater((IDatChunkWriter) null, this.buflen, bytesPerBandCurrent, 4, 0);
                }
                this.filterBank[i] = cp;
            } else {
                cp.reset();
            }
            cp.setStoreFirstByte(true, this.rowsPerBandCurrent);
        }
    }

    private int computeInitialRowsPerBand() {
        int r = (int) (((((double) this.hintMemoryKb) * 1024.0d) / ((double) (this.imgInfo.bytesPerRow + 1))) - 5.0d);
        if (r < 1) {
            r = 1;
        }
        if (this.hintRowsPerBand > 0 && r > this.hintRowsPerBand) {
            r = this.hintRowsPerBand;
        }
        if (r > this.imgInfo.rows) {
            r = this.imgInfo.rows;
        }
        if (r <= 2 || r <= this.imgInfo.rows / 8) {
            return r;
        }
        int k = (this.imgInfo.rows + (r - 1)) / r;
        return (this.imgInfo.rows + (k / 2)) / k;
    }

    private int getBestCompressor() {
        double bestcr = Double.MAX_VALUE;
        int bestb = -1;
        for (int i = this.tryAdaptive ? 5 : 4; i >= 0; i--) {
            double cr = this.filterBank[i].getCompressionRatio();
            if (cr <= bestcr) {
                bestb = i;
                bestcr = cr;
            }
        }
        return bestb;
    }

    /* access modifiers changed from: protected */
    public void initParams() {
        super.initParams();
        if (this.imgInfo.cols < 3 && !FilterType.isValidStandard(this.filterType)) {
            this.filterType = FilterType.FILTER_DEFAULT;
        }
        if (this.imgInfo.rows < 3 && !FilterType.isValidStandard(this.filterType)) {
            this.filterType = FilterType.FILTER_DEFAULT;
        }
        for (int i = 1; i <= 4; i++) {
            if (this.filteredRows[i] == null || this.filteredRows[i].length < this.buflen) {
                this.filteredRows[i] = new byte[this.buflen];
            }
        }
        if (this.rowsPerBand == 0) {
            this.rowsPerBand = computeInitialRowsPerBand();
        }
    }

    public void close() {
        super.close();
        this.rows.clear();
        for (CompressorStream f : this.filterBank) {
            f.close();
        }
    }

    public void setHintMemoryKb(int hintMemoryKb2) {
        if (hintMemoryKb2 <= 0) {
            hintMemoryKb2 = 100;
        } else if (hintMemoryKb2 > 10000) {
            hintMemoryKb2 = 10000;
        }
        this.hintMemoryKb = hintMemoryKb2;
    }

    public void setHintRowsPerBand(int hintRowsPerBand2) {
        this.hintRowsPerBand = hintRowsPerBand2;
    }

    public void setUseLz4(boolean lz4) {
        this.useLz4 = lz4;
    }

    public FiltersPerformance getFiltersPerf() {
        return this.filtersPerf;
    }

    public void setTryAdaptive(boolean tryAdaptive2) {
        this.tryAdaptive = tryAdaptive2;
    }
}
