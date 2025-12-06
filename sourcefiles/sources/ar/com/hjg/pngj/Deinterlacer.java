package ar.com.hjg.pngj;

public class Deinterlacer {
    private int cols;
    private int currRowReal;
    private int currRowSeq;
    private int currRowSubimg;
    int dX;
    int dXsamples;
    int dY;
    private boolean ended = false;
    final ImageInfo imi;
    int oX;
    int oXsamples;
    int oY;
    private int pass;
    private int rows;
    int totalRows;

    public Deinterlacer(ImageInfo iminfo) {
        this.imi = iminfo;
        this.pass = 0;
        this.currRowSubimg = -1;
        this.currRowReal = -1;
        this.currRowSeq = 0;
        this.ended = false;
        this.totalRows = 0;
        setPass(1);
        setRow(0);
    }

    private void setRow(int n) {
        this.currRowSubimg = n;
        this.currRowReal = (this.dY * n) + this.oY;
        if (this.currRowReal < 0 || this.currRowReal >= this.imi.rows) {
            throw new PngjExceptionInternal("bad row - this should not happen");
        }
    }

    /* access modifiers changed from: package-private */
    public boolean nextRow() {
        this.currRowSeq++;
        if (this.rows != 0 && this.currRowSubimg < this.rows - 1) {
            setRow(this.currRowSubimg + 1);
        } else if (this.pass == 7) {
            this.ended = true;
            return false;
        } else {
            setPass(this.pass + 1);
            if (this.rows == 0) {
                this.currRowSeq--;
                return nextRow();
            }
            setRow(0);
        }
        return true;
    }

    /* access modifiers changed from: package-private */
    public boolean isEnded() {
        return this.ended;
    }

    /* access modifiers changed from: package-private */
    public void setPass(int p) {
        int i;
        if (this.pass != p) {
            this.pass = p;
            byte[] pp = paramsForPass(p);
            this.dX = pp[0];
            this.dY = pp[1];
            this.oX = pp[2];
            this.oY = pp[3];
            this.rows = this.imi.rows > this.oY ? (((this.imi.rows + this.dY) - 1) - this.oY) / this.dY : 0;
            if (this.imi.cols > this.oX) {
                i = (((this.imi.cols + this.dX) - 1) - this.oX) / this.dX;
            } else {
                i = 0;
            }
            this.cols = i;
            if (this.cols == 0) {
                this.rows = 0;
            }
            this.dXsamples = this.dX * this.imi.channels;
            this.oXsamples = this.oX * this.imi.channels;
        }
    }

    static byte[] paramsForPass(int p) {
        switch (p) {
            case 1:
                return new byte[]{8, 8, 0, 0};
            case 2:
                return new byte[]{8, 8, 4, 0};
            case 3:
                return new byte[]{4, 8, 0, 4};
            case 4:
                return new byte[]{4, 4, 2, 0};
            case 5:
                return new byte[]{2, 4, 0, 2};
            case 6:
                return new byte[]{2, 2, 1, 0};
            case 7:
                return new byte[]{1, 2, 0, 1};
            default:
                throw new PngjExceptionInternal("bad interlace pass" + p);
        }
    }

    /* access modifiers changed from: package-private */
    public int getCurrRowSubimg() {
        return this.currRowSubimg;
    }

    /* access modifiers changed from: package-private */
    public int getCurrRowReal() {
        return this.currRowReal;
    }

    /* access modifiers changed from: package-private */
    public int getPass() {
        return this.pass;
    }

    /* access modifiers changed from: package-private */
    public int getRows() {
        return this.rows;
    }

    /* access modifiers changed from: package-private */
    public int getCols() {
        return this.cols;
    }

    public int getPixelsToRead() {
        return getCols();
    }

    public int getBytesToRead() {
        return ((this.imi.bitspPixel * getPixelsToRead()) + 7) / 8;
    }

    public int getdY() {
        return this.dY;
    }

    public int getdX() {
        return this.dX;
    }

    public int getoY() {
        return this.oY;
    }

    public int getoX() {
        return this.oX;
    }

    public int getTotalRows() {
        int rows2;
        int cols2;
        if (this.totalRows == 0) {
            for (int p = 1; p <= 7; p++) {
                byte[] pp = paramsForPass(p);
                if (this.imi.rows > pp[3]) {
                    rows2 = (((this.imi.rows + pp[1]) - 1) - pp[3]) / pp[1];
                } else {
                    rows2 = 0;
                }
                if (this.imi.cols > pp[2]) {
                    cols2 = (((this.imi.cols + pp[0]) - 1) - pp[2]) / pp[0];
                } else {
                    cols2 = 0;
                }
                if (rows2 > 0 && cols2 > 0) {
                    this.totalRows += rows2;
                }
            }
        }
        return this.totalRows;
    }

    public long getTotalRawBytes() {
        long bytes = 0;
        for (int p = 1; p <= 7; p++) {
            byte[] pp = paramsForPass(p);
            int rows2 = this.imi.rows > pp[3] ? (((this.imi.rows + pp[1]) - 1) - pp[3]) / pp[1] : 0;
            int cols2 = this.imi.cols > pp[2] ? (((this.imi.cols + pp[0]) - 1) - pp[2]) / pp[0] : 0;
            int bytesr = ((this.imi.bitspPixel * cols2) + 7) / 8;
            if (rows2 > 0 && cols2 > 0) {
                bytes += ((long) rows2) * (1 + ((long) bytesr));
            }
        }
        return bytes;
    }

    public int getCurrRowSeq() {
        return this.currRowSeq;
    }
}
