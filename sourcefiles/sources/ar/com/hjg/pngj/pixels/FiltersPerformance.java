package ar.com.hjg.pngj.pixels;

import ar.com.hjg.pngj.FilterType;
import ar.com.hjg.pngj.ImageInfo;
import ar.com.hjg.pngj.PngHelperInternal;
import ar.com.hjg.pngj.PngjExceptionInternal;
import java.util.Arrays;

public class FiltersPerformance {
    public static final double[] FILTER_WEIGHTS_DEFAULT = {0.73d, 1.03d, 0.97d, 1.11d, 1.22d};
    private static final double LOG2NI = (-1.0d / Math.log(2.0d));
    private double[] absum = new double[5];
    private double[] cost = new double[5];
    private double[] entropy = new double[5];
    private double[] filter_weights = {-1.0d, -1.0d, -1.0d, -1.0d, -1.0d};
    private int[] histog = new int[256];
    private final ImageInfo iminfo;
    private boolean initdone = false;
    private int lastprefered = -1;
    private int lastrow = -1;
    private double memoryA = 0.7d;
    private double preferenceForNone = 1.0d;

    public FiltersPerformance(ImageInfo imgInfo) {
        this.iminfo = imgInfo;
    }

    private void init() {
        if (this.filter_weights[0] < 0.0d) {
            System.arraycopy(FILTER_WEIGHTS_DEFAULT, 0, this.filter_weights, 0, 5);
            double wNone = this.filter_weights[0];
            if (this.iminfo.bitDepth == 16) {
                wNone = 1.2d;
            } else if (this.iminfo.alpha) {
                wNone = 0.8d;
            } else if (this.iminfo.indexed || this.iminfo.bitDepth < 8) {
                wNone = 0.4d;
            }
            this.filter_weights[0] = wNone / this.preferenceForNone;
        }
        Arrays.fill(this.cost, 1.0d);
        this.initdone = true;
    }

    public void updateFromFiltered(FilterType ftype, byte[] rowff, int rown) {
        updateFromRawOrFiltered(ftype, rowff, (byte[]) null, (byte[]) null, rown);
    }

    public void updateFromRaw(FilterType ftype, byte[] rowb, byte[] rowbprev, int rown) {
        updateFromRawOrFiltered(ftype, (byte[]) null, rowb, rowbprev, rown);
    }

    private void updateFromRawOrFiltered(FilterType ftype, byte[] rowff, byte[] rowb, byte[] rowbprev, int rown) {
        if (!this.initdone) {
            init();
        }
        if (rown != this.lastrow) {
            Arrays.fill(this.absum, Double.NaN);
            Arrays.fill(this.entropy, Double.NaN);
        }
        this.lastrow = rown;
        if (rowff != null) {
            computeHistogram(rowff);
        } else {
            computeHistogramForFilter(ftype, rowb, rowbprev);
        }
        if (ftype == FilterType.FILTER_NONE) {
            this.entropy[ftype.val] = computeEntropyFromHistogram();
        } else {
            this.absum[ftype.val] = computeAbsFromHistogram();
        }
    }

    public FilterType getPreferred() {
        double val;
        int fi = 0;
        double vali = Double.MAX_VALUE;
        for (int i = 0; i < 5; i++) {
            if (!Double.isNaN(this.absum[i])) {
                val = this.absum[i];
            } else if (!Double.isNaN(this.entropy[i])) {
                val = (Math.pow(2.0d, this.entropy[i]) - 1.0d) * 0.5d;
            }
            double val2 = (this.cost[i] * this.memoryA) + ((1.0d - this.memoryA) * val * this.filter_weights[i]);
            this.cost[i] = val2;
            if (val2 < vali) {
                vali = val2;
                fi = i;
            }
        }
        this.lastprefered = fi;
        return FilterType.getByVal(this.lastprefered);
    }

    public final void computeHistogramForFilter(FilterType filterType, byte[] rowb, byte[] rowbprev) {
        Arrays.fill(this.histog, 0);
        int imax = this.iminfo.bytesPerRow;
        switch (filterType) {
            case FILTER_NONE:
                for (int i = 1; i <= imax; i++) {
                    int[] iArr = this.histog;
                    byte b = rowb[i] & 255;
                    iArr[b] = iArr[b] + 1;
                }
                return;
            case FILTER_PAETH:
                for (int i2 = 1; i2 <= imax; i2++) {
                    int[] iArr2 = this.histog;
                    int filterRowPaeth = PngHelperInternal.filterRowPaeth(rowb[i2], 0, rowbprev[i2] & 255, 0);
                    iArr2[filterRowPaeth] = iArr2[filterRowPaeth] + 1;
                }
                int j = 1;
                int i3 = this.iminfo.bytesPixel + 1;
                while (i3 <= imax) {
                    int[] iArr3 = this.histog;
                    int filterRowPaeth2 = PngHelperInternal.filterRowPaeth(rowb[i3], rowb[j] & 255, rowbprev[i3] & 255, rowbprev[j] & 255);
                    iArr3[filterRowPaeth2] = iArr3[filterRowPaeth2] + 1;
                    i3++;
                    j++;
                }
                return;
            case FILTER_SUB:
                for (int i4 = 1; i4 <= this.iminfo.bytesPixel; i4++) {
                    int[] iArr4 = this.histog;
                    byte b2 = rowb[i4] & 255;
                    iArr4[b2] = iArr4[b2] + 1;
                }
                int j2 = 1;
                int i5 = this.iminfo.bytesPixel + 1;
                while (i5 <= imax) {
                    int[] iArr5 = this.histog;
                    int i6 = (rowb[i5] - rowb[j2]) & 255;
                    iArr5[i6] = iArr5[i6] + 1;
                    i5++;
                    j2++;
                }
                return;
            case FILTER_UP:
                for (int i7 = 1; i7 <= this.iminfo.bytesPerRow; i7++) {
                    int[] iArr6 = this.histog;
                    int i8 = (rowb[i7] - rowbprev[i7]) & 255;
                    iArr6[i8] = iArr6[i8] + 1;
                }
                return;
            case FILTER_AVERAGE:
                for (int i9 = 1; i9 <= this.iminfo.bytesPixel; i9++) {
                    int[] iArr7 = this.histog;
                    int i10 = ((rowb[i9] & 255) - ((rowbprev[i9] & 255) / 2)) & 255;
                    iArr7[i10] = iArr7[i10] + 1;
                }
                int j3 = 1;
                int i11 = this.iminfo.bytesPixel + 1;
                while (i11 <= imax) {
                    int[] iArr8 = this.histog;
                    int i12 = ((rowb[i11] & 255) - (((rowbprev[i11] & 255) + (rowb[j3] & 255)) / 2)) & 255;
                    iArr8[i12] = iArr8[i12] + 1;
                    i11++;
                    j3++;
                }
                return;
            default:
                throw new PngjExceptionInternal("Bad filter:" + filterType);
        }
    }

    public void computeHistogram(byte[] rowff) {
        Arrays.fill(this.histog, 0);
        for (int i = 1; i < this.iminfo.bytesPerRow; i++) {
            int[] iArr = this.histog;
            byte b = rowff[i] & 255;
            iArr[b] = iArr[b] + 1;
        }
    }

    public double computeAbsFromHistogram() {
        int s = 0;
        for (int i = 1; i < 128; i++) {
            s += this.histog[i] * i;
        }
        int i2 = 128;
        for (int j = 128; j > 0; j--) {
            s += this.histog[i2] * j;
            i2++;
        }
        return ((double) s) / ((double) this.iminfo.bytesPerRow);
    }

    public final double computeEntropyFromHistogram() {
        double s = 1.0d / ((double) this.iminfo.bytesPerRow);
        double ls = Math.log(s);
        double h = 0.0d;
        for (int x : this.histog) {
            if (x > 0) {
                h += (Math.log((double) x) + ls) * ((double) x);
            }
        }
        double h2 = h * LOG2NI * s;
        if (h2 < 0.0d) {
            return 0.0d;
        }
        return h2;
    }

    public void setPreferenceForNone(double preferenceForNone2) {
        this.preferenceForNone = preferenceForNone2;
    }

    public void tuneMemory(double m) {
        if (m == 0.0d) {
            this.memoryA = 0.0d;
        } else {
            this.memoryA = Math.pow(this.memoryA, 1.0d / m);
        }
    }

    public void setFilterWeights(double[] weights) {
        System.arraycopy(weights, 0, this.filter_weights, 0, 5);
    }
}
