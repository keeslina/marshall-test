package ar.com.hjg.pngj;

import java.util.Arrays;
import java.util.zip.Checksum;
import java.util.zip.Inflater;

public class IdatSet extends DeflatedChunksSet {
    protected final Deinterlacer deinterlacer;
    protected int[] filterUseStat;
    protected final ImageInfo imgInfo;
    protected byte[] rowUnfiltered;
    protected byte[] rowUnfilteredPrev;
    final RowInfo rowinfo;

    public IdatSet(String id, ImageInfo iminfo, Deinterlacer deinterlacer2) {
        this(id, iminfo, deinterlacer2, (Inflater) null, (byte[]) null);
    }

    /* JADX WARNING: Illegal instructions before constructor call */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public IdatSet(java.lang.String r7, ar.com.hjg.pngj.ImageInfo r8, ar.com.hjg.pngj.Deinterlacer r9, java.util.zip.Inflater r10, byte[] r11) {
        /*
            r6 = this;
            if (r9 == 0) goto L_0x0024
            int r0 = r9.getBytesToRead()
            int r2 = r0 + 1
        L_0x0008:
            int r0 = r8.bytesPerRow
            int r3 = r0 + 1
            r0 = r6
            r1 = r7
            r4 = r10
            r5 = r11
            r0.<init>(r1, r2, r3, r4, r5)
            r0 = 5
            int[] r0 = new int[r0]
            r6.filterUseStat = r0
            r6.imgInfo = r8
            r6.deinterlacer = r9
            ar.com.hjg.pngj.RowInfo r0 = new ar.com.hjg.pngj.RowInfo
            r0.<init>(r8, r9)
            r6.rowinfo = r0
            return
        L_0x0024:
            int r0 = r8.bytesPerRow
            int r2 = r0 + 1
            goto L_0x0008
        */
        throw new UnsupportedOperationException("Method not decompiled: ar.com.hjg.pngj.IdatSet.<init>(java.lang.String, ar.com.hjg.pngj.ImageInfo, ar.com.hjg.pngj.Deinterlacer, java.util.zip.Inflater, byte[]):void");
    }

    public void unfilterRow() {
        unfilterRow(this.rowinfo.bytesRow);
    }

    /* access modifiers changed from: protected */
    public void unfilterRow(int nbytes) {
        if (this.rowUnfiltered == null || this.rowUnfiltered.length < this.row.length) {
            this.rowUnfiltered = new byte[this.row.length];
            this.rowUnfilteredPrev = new byte[this.row.length];
        }
        if (this.rowinfo.rowNsubImg == 0) {
            Arrays.fill(this.rowUnfiltered, (byte) 0);
        }
        byte[] tmp = this.rowUnfiltered;
        this.rowUnfiltered = this.rowUnfilteredPrev;
        this.rowUnfilteredPrev = tmp;
        byte ftn = this.row[0];
        if (!FilterType.isValidStandard((int) ftn)) {
            throw new PngjInputException("Filter type " + ftn + " invalid");
        }
        FilterType ft = FilterType.getByVal(ftn);
        int[] iArr = this.filterUseStat;
        iArr[ftn] = iArr[ftn] + 1;
        this.rowUnfiltered[0] = this.row[0];
        switch (ft) {
            case FILTER_NONE:
                unfilterRowNone(nbytes);
                return;
            case FILTER_SUB:
                unfilterRowSub(nbytes);
                return;
            case FILTER_UP:
                unfilterRowUp(nbytes);
                return;
            case FILTER_AVERAGE:
                unfilterRowAverage(nbytes);
                return;
            case FILTER_PAETH:
                unfilterRowPaeth(nbytes);
                return;
            default:
                throw new PngjInputException("Filter type " + ftn + " not implemented");
        }
    }

    private void unfilterRowAverage(int nbytes) {
        int j = 1 - this.imgInfo.bytesPixel;
        int i = 1;
        while (i <= nbytes) {
            this.rowUnfiltered[i] = (byte) (this.row[i] + (((this.rowUnfilteredPrev[i] & 255) + (j > 0 ? this.rowUnfiltered[j] & 255 : 0)) / 2));
            i++;
            j++;
        }
    }

    private void unfilterRowNone(int nbytes) {
        for (int i = 1; i <= nbytes; i++) {
            this.rowUnfiltered[i] = this.row[i];
        }
    }

    private void unfilterRowPaeth(int nbytes) {
        int x;
        int y;
        int j = 1 - this.imgInfo.bytesPixel;
        int i = 1;
        while (i <= nbytes) {
            if (j > 0) {
                x = this.rowUnfiltered[j] & 255;
            } else {
                x = 0;
            }
            if (j > 0) {
                y = this.rowUnfilteredPrev[j] & 255;
            } else {
                y = 0;
            }
            this.rowUnfiltered[i] = (byte) (this.row[i] + PngHelperInternal.filterPaethPredictor(x, this.rowUnfilteredPrev[i] & 255, y));
            i++;
            j++;
        }
    }

    private void unfilterRowSub(int nbytes) {
        for (int i = 1; i <= this.imgInfo.bytesPixel; i++) {
            this.rowUnfiltered[i] = this.row[i];
        }
        int j = 1;
        int i2 = this.imgInfo.bytesPixel + 1;
        while (i2 <= nbytes) {
            this.rowUnfiltered[i2] = (byte) (this.row[i2] + this.rowUnfiltered[j]);
            i2++;
            j++;
        }
    }

    private void unfilterRowUp(int nbytes) {
        for (int i = 1; i <= nbytes; i++) {
            this.rowUnfiltered[i] = (byte) (this.row[i] + this.rowUnfilteredPrev[i]);
        }
    }

    /* access modifiers changed from: protected */
    public void preProcessRow() {
        super.preProcessRow();
        this.rowinfo.update(getRown());
        unfilterRow();
        this.rowinfo.updateBuf(this.rowUnfiltered, this.rowinfo.bytesRow + 1);
    }

    /* access modifiers changed from: protected */
    public int processRowCallback() {
        return advanceToNextRow();
    }

    /* access modifiers changed from: protected */
    public void processDoneCallback() {
        super.processDoneCallback();
    }

    public int advanceToNextRow() {
        int bytesNextRow = 0;
        if (this.deinterlacer == null) {
            if (getRown() < this.imgInfo.rows - 1) {
                bytesNextRow = this.imgInfo.bytesPerRow + 1;
            }
        } else if (this.deinterlacer.nextRow()) {
            bytesNextRow = this.deinterlacer.getBytesToRead() + 1;
        }
        if (!isCallbackMode()) {
            prepareForNextRow(bytesNextRow);
        }
        return bytesNextRow;
    }

    public boolean isRowReady() {
        return !isWaitingForMoreInput();
    }

    public byte[] getUnfilteredRow() {
        return this.rowUnfiltered;
    }

    public Deinterlacer getDeinterlacer() {
        return this.deinterlacer;
    }

    /* access modifiers changed from: package-private */
    public void updateCrcs(Checksum... idatCrcs) {
        for (Checksum idatCrca : idatCrcs) {
            if (idatCrca != null) {
                idatCrca.update(getUnfilteredRow(), 1, getRowFilled() - 1);
            }
        }
    }

    public void close() {
        super.close();
        this.rowUnfiltered = null;
        this.rowUnfilteredPrev = null;
    }

    public int[] getFilterUseStat() {
        return this.filterUseStat;
    }
}
