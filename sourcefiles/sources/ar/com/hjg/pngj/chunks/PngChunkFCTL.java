package ar.com.hjg.pngj.chunks;

import ar.com.hjg.pngj.ImageInfo;
import ar.com.hjg.pngj.PngHelperInternal;
import ar.com.hjg.pngj.chunks.PngChunk;

public class PngChunkFCTL extends PngChunkMultiple {
    public static final byte APNG_BLEND_OP_OVER = 1;
    public static final byte APNG_BLEND_OP_SOURCE = 0;
    public static final byte APNG_DISPOSE_OP_BACKGROUND = 1;
    public static final byte APNG_DISPOSE_OP_NONE = 0;
    public static final byte APNG_DISPOSE_OP_PREVIOUS = 2;
    public static final String ID = "fcTL";
    private byte blendOp;
    private int delayDen;
    private int delayNum;
    private byte disposeOp;
    private int height;
    private int seqNum;
    private int width;
    private int xOff;
    private int yOff;

    public PngChunkFCTL(ImageInfo info) {
        super(ID, info);
    }

    public ImageInfo getEquivImageInfo() {
        return new ImageInfo(this.width, this.height, this.imgInfo.bitDepth, this.imgInfo.alpha, this.imgInfo.greyscale, this.imgInfo.indexed);
    }

    public PngChunk.ChunkOrderingConstraint getOrderingConstraint() {
        return PngChunk.ChunkOrderingConstraint.NONE;
    }

    public ChunkRaw createRawChunk() {
        ChunkRaw c = createEmptyChunk(8, true);
        PngHelperInternal.writeInt4tobytes(this.seqNum, c.data, 0);
        int off = 0 + 4;
        PngHelperInternal.writeInt4tobytes(this.width, c.data, off);
        int off2 = off + 4;
        PngHelperInternal.writeInt4tobytes(this.height, c.data, off2);
        int off3 = off2 + 4;
        PngHelperInternal.writeInt4tobytes(this.xOff, c.data, off3);
        int off4 = off3 + 4;
        PngHelperInternal.writeInt4tobytes(this.yOff, c.data, off4);
        int off5 = off4 + 4;
        PngHelperInternal.writeInt2tobytes(this.delayNum, c.data, off5);
        int off6 = off5 + 2;
        PngHelperInternal.writeInt2tobytes(this.delayDen, c.data, off6);
        int off7 = off6 + 2;
        c.data[off7] = this.disposeOp;
        c.data[off7 + 1] = this.blendOp;
        return c;
    }

    public void parseFromRaw(ChunkRaw chunk) {
        this.seqNum = PngHelperInternal.readInt4fromBytes(chunk.data, 0);
        int off = 0 + 4;
        this.width = PngHelperInternal.readInt4fromBytes(chunk.data, off);
        int off2 = off + 4;
        this.height = PngHelperInternal.readInt4fromBytes(chunk.data, off2);
        int off3 = off2 + 4;
        this.xOff = PngHelperInternal.readInt4fromBytes(chunk.data, off3);
        int off4 = off3 + 4;
        this.yOff = PngHelperInternal.readInt4fromBytes(chunk.data, off4);
        int off5 = off4 + 4;
        this.delayNum = PngHelperInternal.readInt2fromBytes(chunk.data, off5);
        int off6 = off5 + 2;
        this.delayDen = PngHelperInternal.readInt2fromBytes(chunk.data, off6);
        int off7 = off6 + 2;
        this.disposeOp = chunk.data[off7];
        this.blendOp = chunk.data[off7 + 1];
    }

    public int getSeqNum() {
        return this.seqNum;
    }

    public void setSeqNum(int seqNum2) {
        this.seqNum = seqNum2;
    }

    public int getWidth() {
        return this.width;
    }

    public void setWidth(int width2) {
        this.width = width2;
    }

    public int getHeight() {
        return this.height;
    }

    public void setHeight(int height2) {
        this.height = height2;
    }

    public int getxOff() {
        return this.xOff;
    }

    public void setxOff(int xOff2) {
        this.xOff = xOff2;
    }

    public int getyOff() {
        return this.yOff;
    }

    public void setyOff(int yOff2) {
        this.yOff = yOff2;
    }

    public int getDelayNum() {
        return this.delayNum;
    }

    public void setDelayNum(int delayNum2) {
        this.delayNum = delayNum2;
    }

    public int getDelayDen() {
        return this.delayDen;
    }

    public void setDelayDen(int delayDen2) {
        this.delayDen = delayDen2;
    }

    public byte getDisposeOp() {
        return this.disposeOp;
    }

    public void setDisposeOp(byte disposeOp2) {
        this.disposeOp = disposeOp2;
    }

    public byte getBlendOp() {
        return this.blendOp;
    }

    public void setBlendOp(byte blendOp2) {
        this.blendOp = blendOp2;
    }
}
