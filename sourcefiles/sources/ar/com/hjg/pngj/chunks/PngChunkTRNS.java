package ar.com.hjg.pngj.chunks;

import ar.com.hjg.pngj.ImageInfo;
import ar.com.hjg.pngj.PngHelperInternal;
import ar.com.hjg.pngj.PngjException;
import ar.com.hjg.pngj.chunks.PngChunk;

public class PngChunkTRNS extends PngChunkSingle {
    public static final String ID = "tRNS";
    private int blue;
    private int gray;
    private int green;
    private int[] paletteAlpha = new int[0];
    private int red;

    public PngChunkTRNS(ImageInfo info) {
        super("tRNS", info);
    }

    public PngChunk.ChunkOrderingConstraint getOrderingConstraint() {
        return PngChunk.ChunkOrderingConstraint.AFTER_PLTE_BEFORE_IDAT;
    }

    public ChunkRaw createRawChunk() {
        if (this.imgInfo.greyscale) {
            ChunkRaw c = createEmptyChunk(2, true);
            PngHelperInternal.writeInt2tobytes(this.gray, c.data, 0);
            return c;
        } else if (this.imgInfo.indexed) {
            ChunkRaw c2 = createEmptyChunk(this.paletteAlpha.length, true);
            for (int n = 0; n < c2.len; n++) {
                c2.data[n] = (byte) this.paletteAlpha[n];
            }
            return c2;
        } else {
            ChunkRaw c3 = createEmptyChunk(6, true);
            PngHelperInternal.writeInt2tobytes(this.red, c3.data, 0);
            PngHelperInternal.writeInt2tobytes(this.green, c3.data, 0);
            PngHelperInternal.writeInt2tobytes(this.blue, c3.data, 0);
            return c3;
        }
    }

    public void parseFromRaw(ChunkRaw c) {
        if (this.imgInfo.greyscale) {
            this.gray = PngHelperInternal.readInt2fromBytes(c.data, 0);
        } else if (this.imgInfo.indexed) {
            int nentries = c.data.length;
            this.paletteAlpha = new int[nentries];
            for (int n = 0; n < nentries; n++) {
                this.paletteAlpha[n] = c.data[n] & 255;
            }
        } else {
            this.red = PngHelperInternal.readInt2fromBytes(c.data, 0);
            this.green = PngHelperInternal.readInt2fromBytes(c.data, 2);
            this.blue = PngHelperInternal.readInt2fromBytes(c.data, 4);
        }
    }

    public void setRGB(int r, int g, int b) {
        if (this.imgInfo.greyscale || this.imgInfo.indexed) {
            throw new PngjException("only rgb or rgba images support this");
        }
        this.red = r;
        this.green = g;
        this.blue = b;
    }

    public int[] getRGB() {
        if (this.imgInfo.greyscale || this.imgInfo.indexed) {
            throw new PngjException("only rgb or rgba images support this");
        }
        return new int[]{this.red, this.green, this.blue};
    }

    public int getRGB888() {
        if (!this.imgInfo.greyscale && !this.imgInfo.indexed) {
            return (this.red << 16) | (this.green << 8) | this.blue;
        }
        throw new PngjException("only rgb or rgba images support this");
    }

    public void setGray(int g) {
        if (!this.imgInfo.greyscale) {
            throw new PngjException("only grayscale images support this");
        }
        this.gray = g;
    }

    public int getGray() {
        if (this.imgInfo.greyscale) {
            return this.gray;
        }
        throw new PngjException("only grayscale images support this");
    }

    public void setEntryPalAlpha(int idx, int val) {
        this.paletteAlpha[idx] = val;
    }

    public void setNentriesPalAlpha(int len) {
        this.paletteAlpha = new int[len];
    }

    public void setPalAlpha(int[] palAlpha) {
        if (!this.imgInfo.indexed) {
            throw new PngjException("only indexed images support this");
        }
        this.paletteAlpha = palAlpha;
    }

    public int[] getPalletteAlpha() {
        return this.paletteAlpha;
    }

    public void setIndexEntryAsTransparent(int palAlphaIndex) {
        if (!this.imgInfo.indexed) {
            throw new PngjException("only indexed images support this");
        }
        this.paletteAlpha = new int[]{palAlphaIndex + 1};
        for (int i = 0; i < palAlphaIndex; i++) {
            this.paletteAlpha[i] = 255;
        }
        this.paletteAlpha[palAlphaIndex] = 0;
    }
}
