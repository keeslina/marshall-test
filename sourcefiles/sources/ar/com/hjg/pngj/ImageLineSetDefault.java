package ar.com.hjg.pngj;

import ar.com.hjg.pngj.IImageLine;
import java.util.ArrayList;
import java.util.List;

public abstract class ImageLineSetDefault<T extends IImageLine> implements IImageLineSet<T> {
    protected int currentRow = -1;
    protected T imageLine;
    protected List<T> imageLines;
    protected final ImageInfo imgInfo;
    private final int nlines;
    private final int offset;
    private final boolean singleCursor;
    private final int step;

    /* access modifiers changed from: protected */
    public abstract T createImageLine();

    public ImageLineSetDefault(ImageInfo imgInfo2, boolean singleCursor2, int nlinesx, int noffsetx, int stepx) {
        this.imgInfo = imgInfo2;
        this.singleCursor = singleCursor2;
        if (singleCursor2) {
            this.nlines = 1;
            this.offset = 0;
            this.step = 1;
        } else {
            this.nlines = nlinesx;
            this.offset = noffsetx;
            this.step = stepx;
        }
        createImageLines();
    }

    private void createImageLines() {
        if (this.singleCursor) {
            this.imageLine = createImageLine();
            return;
        }
        this.imageLines = new ArrayList();
        for (int i = 0; i < this.nlines; i++) {
            this.imageLines.add(createImageLine());
        }
    }

    public T getImageLine(int n) {
        this.currentRow = n;
        if (this.singleCursor) {
            return this.imageLine;
        }
        int r = imageRowToMatrixRowStrict(n);
        if (r >= 0) {
            return (IImageLine) this.imageLines.get(r);
        }
        throw new PngjException("Invalid row number");
    }

    public T getImageLineRawNum(int r) {
        if (this.singleCursor) {
            return this.imageLine;
        }
        return (IImageLine) this.imageLines.get(r);
    }

    public boolean hasImageLine(int n) {
        return this.singleCursor ? this.currentRow == n : imageRowToMatrixRowStrict(n) >= 0;
    }

    public int size() {
        return this.nlines;
    }

    public int imageRowToMatrixRowStrict(int imrow) {
        int mrow;
        int imrow2 = imrow - this.offset;
        if (imrow2 < 0 || !(this.step == 1 || imrow2 % this.step == 0)) {
            mrow = -1;
        } else {
            mrow = imrow2 / this.step;
        }
        if (mrow < this.nlines) {
            return mrow;
        }
        return -1;
    }

    public int matrixRowToImageRow(int mrow) {
        return (this.step * mrow) + this.offset;
    }

    public int imageRowToMatrixRow(int imrow) {
        int r = (imrow - this.offset) / this.step;
        if (r < 0) {
            return 0;
        }
        return r >= this.nlines ? this.nlines - 1 : r;
    }

    public static <T extends IImageLine> IImageLineSetFactory<T> createImageLineSetFactoryFromImageLineFactory(final IImageLineFactory<T> ifactory) {
        return new IImageLineSetFactory<T>() {
            public IImageLineSet<T> create(ImageInfo iminfo, boolean singleCursor, int nlines, int noffset, int step) {
                final ImageInfo imageInfo = iminfo;
                return new ImageLineSetDefault<T>(iminfo, singleCursor, nlines, noffset, step) {
                    /* access modifiers changed from: protected */
                    public T createImageLine() {
                        return ifactory.createImageLine(imageInfo);
                    }
                };
            }
        };
    }

    public static IImageLineSetFactory<ImageLineInt> getFactoryInt() {
        return createImageLineSetFactoryFromImageLineFactory(ImageLineInt.getFactory());
    }

    public static IImageLineSetFactory<ImageLineByte> getFactoryByte() {
        return createImageLineSetFactoryFromImageLineFactory(ImageLineByte.getFactory());
    }
}
