package ar.com.hjg.pngj.chunks;

import ar.com.hjg.pngj.ImageInfo;
import ar.com.hjg.pngj.PngHelperInternal;
import ar.com.hjg.pngj.PngjException;
import ar.com.hjg.pngj.PngjInputException;
import ar.com.hjg.pngj.chunks.PngChunk;
import java.io.ByteArrayInputStream;

public class PngChunkIHDR extends PngChunkSingle {
    public static final String ID = "IHDR";
    private int bitspc;
    private int colormodel;
    private int cols;
    private int compmeth;
    private int filmeth;
    private int interlaced;
    private int rows;

    public PngChunkIHDR(ImageInfo info) {
        super("IHDR", info);
        if (info != null) {
            fillFromInfo(info);
        }
    }

    public PngChunk.ChunkOrderingConstraint getOrderingConstraint() {
        return PngChunk.ChunkOrderingConstraint.NA;
    }

    public ChunkRaw createRawChunk() {
        ChunkRaw c = new ChunkRaw(13, ChunkHelper.b_IHDR, true);
        PngHelperInternal.writeInt4tobytes(this.cols, c.data, 0);
        int offset = 0 + 4;
        PngHelperInternal.writeInt4tobytes(this.rows, c.data, offset);
        int offset2 = offset + 4;
        int offset3 = offset2 + 1;
        c.data[offset2] = (byte) this.bitspc;
        int offset4 = offset3 + 1;
        c.data[offset3] = (byte) this.colormodel;
        int offset5 = offset4 + 1;
        c.data[offset4] = (byte) this.compmeth;
        int offset6 = offset5 + 1;
        c.data[offset5] = (byte) this.filmeth;
        int i = offset6 + 1;
        c.data[offset6] = (byte) this.interlaced;
        return c;
    }

    public void parseFromRaw(ChunkRaw c) {
        if (c.len != 13) {
            throw new PngjException("Bad IDHR len " + c.len);
        }
        ByteArrayInputStream st = c.getAsByteStream();
        this.cols = PngHelperInternal.readInt4(st);
        this.rows = PngHelperInternal.readInt4(st);
        this.bitspc = PngHelperInternal.readByte(st);
        this.colormodel = PngHelperInternal.readByte(st);
        this.compmeth = PngHelperInternal.readByte(st);
        this.filmeth = PngHelperInternal.readByte(st);
        this.interlaced = PngHelperInternal.readByte(st);
    }

    public int getCols() {
        return this.cols;
    }

    public void setCols(int cols2) {
        this.cols = cols2;
    }

    public int getRows() {
        return this.rows;
    }

    public void setRows(int rows2) {
        this.rows = rows2;
    }

    public int getBitspc() {
        return this.bitspc;
    }

    public void setBitspc(int bitspc2) {
        this.bitspc = bitspc2;
    }

    public int getColormodel() {
        return this.colormodel;
    }

    public void setColormodel(int colormodel2) {
        this.colormodel = colormodel2;
    }

    public int getCompmeth() {
        return this.compmeth;
    }

    public void setCompmeth(int compmeth2) {
        this.compmeth = compmeth2;
    }

    public int getFilmeth() {
        return this.filmeth;
    }

    public void setFilmeth(int filmeth2) {
        this.filmeth = filmeth2;
    }

    public int getInterlaced() {
        return this.interlaced;
    }

    public void setInterlaced(int interlaced2) {
        this.interlaced = interlaced2;
    }

    public boolean isInterlaced() {
        return getInterlaced() == 1;
    }

    public void fillFromInfo(ImageInfo info) {
        setCols(this.imgInfo.cols);
        setRows(this.imgInfo.rows);
        setBitspc(this.imgInfo.bitDepth);
        int colormodel2 = 0;
        if (this.imgInfo.alpha) {
            colormodel2 = 0 + 4;
        }
        if (this.imgInfo.indexed) {
            colormodel2++;
        }
        if (!this.imgInfo.greyscale) {
            colormodel2 += 2;
        }
        setColormodel(colormodel2);
        setCompmeth(0);
        setFilmeth(0);
        setInterlaced(0);
    }

    public ImageInfo createImageInfo() {
        boolean alpha;
        boolean palette;
        boolean grayscale;
        check();
        if ((getColormodel() & 4) != 0) {
            alpha = true;
        } else {
            alpha = false;
        }
        if ((getColormodel() & 1) != 0) {
            palette = true;
        } else {
            palette = false;
        }
        if (getColormodel() == 0 || getColormodel() == 4) {
            grayscale = true;
        } else {
            grayscale = false;
        }
        return new ImageInfo(getCols(), getRows(), getBitspc(), alpha, grayscale, palette);
    }

    public void check() {
        if (this.cols < 1 || this.rows < 1 || this.compmeth != 0 || this.filmeth != 0) {
            throw new PngjInputException("bad IHDR: col/row/compmethod/filmethod invalid");
        } else if (this.bitspc != 1 && this.bitspc != 2 && this.bitspc != 4 && this.bitspc != 8 && this.bitspc != 16) {
            throw new PngjInputException("bad IHDR: bitdepth invalid");
        } else if (this.interlaced < 0 || this.interlaced > 1) {
            throw new PngjInputException("bad IHDR: interlace invalid");
        } else {
            switch (this.colormodel) {
                case 0:
                    return;
                case 2:
                case 4:
                case 6:
                    if (this.bitspc != 8 && this.bitspc != 16) {
                        throw new PngjInputException("bad IHDR: bitdepth invalid");
                    }
                    return;
                case 3:
                    if (this.bitspc == 16) {
                        throw new PngjInputException("bad IHDR: bitdepth invalid");
                    }
                    return;
                default:
                    throw new PngjInputException("bad IHDR: invalid colormodel");
            }
        }
    }
}
