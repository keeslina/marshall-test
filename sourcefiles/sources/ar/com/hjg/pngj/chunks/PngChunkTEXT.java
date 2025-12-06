package ar.com.hjg.pngj.chunks;

import ar.com.hjg.pngj.ImageInfo;
import ar.com.hjg.pngj.PngjException;

public class PngChunkTEXT extends PngChunkTextVar {
    public static final String ID = "tEXt";

    public PngChunkTEXT(ImageInfo info) {
        super("tEXt", info);
    }

    public PngChunkTEXT(ImageInfo info, String key, String val) {
        super("tEXt", info);
        setKeyVal(key, val);
    }

    public ChunkRaw createRawChunk() {
        if (this.key == null || this.key.trim().length() == 0) {
            throw new PngjException("Text chunk key must be non empty");
        }
        byte[] b = ChunkHelper.toBytes(this.key + "\u0000" + this.val);
        ChunkRaw chunk = createEmptyChunk(b.length, false);
        chunk.data = b;
        return chunk;
    }

    public void parseFromRaw(ChunkRaw c) {
        int i = 0;
        while (i < c.data.length && c.data[i] != 0) {
            i++;
        }
        this.key = ChunkHelper.toString(c.data, 0, i);
        int i2 = i + 1;
        this.val = i2 < c.data.length ? ChunkHelper.toString(c.data, i2, c.data.length - i2) : "";
    }
}
