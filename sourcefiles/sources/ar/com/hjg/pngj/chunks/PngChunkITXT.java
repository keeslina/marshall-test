package ar.com.hjg.pngj.chunks;

import ar.com.hjg.pngj.ImageInfo;
import ar.com.hjg.pngj.PngjException;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class PngChunkITXT extends PngChunkTextVar {
    public static final String ID = "iTXt";
    private boolean compressed = false;
    private String langTag = "";
    private String translatedTag = "";

    public PngChunkITXT(ImageInfo info) {
        super("iTXt", info);
    }

    public ChunkRaw createRawChunk() {
        int i = 1;
        if (this.key == null || this.key.trim().length() == 0) {
            throw new PngjException("Text chunk key must be non empty");
        }
        try {
            ByteArrayOutputStream ba = new ByteArrayOutputStream();
            ba.write(ChunkHelper.toBytes(this.key));
            ba.write(0);
            if (!this.compressed) {
                i = 0;
            }
            ba.write(i);
            ba.write(0);
            ba.write(ChunkHelper.toBytes(this.langTag));
            ba.write(0);
            ba.write(ChunkHelper.toBytesUTF8(this.translatedTag));
            ba.write(0);
            byte[] textbytes = ChunkHelper.toBytesUTF8(this.val);
            if (this.compressed) {
                textbytes = ChunkHelper.compressBytes(textbytes, true);
            }
            ba.write(textbytes);
            byte[] b = ba.toByteArray();
            ChunkRaw chunk = createEmptyChunk(b.length, false);
            chunk.data = b;
            return chunk;
        } catch (IOException e) {
            throw new PngjException((Throwable) e);
        }
    }

    public void parseFromRaw(ChunkRaw c) {
        boolean z;
        int nullsFound = 0;
        int[] nullsIdx = new int[3];
        int i = 0;
        while (i < c.data.length) {
            if (c.data[i] == 0) {
                nullsIdx[nullsFound] = i;
                nullsFound++;
                if (nullsFound == 1) {
                    i += 2;
                }
                if (nullsFound == 3) {
                    break;
                }
            }
            i++;
        }
        if (nullsFound != 3) {
            throw new PngjException("Bad formed PngChunkITXT chunk");
        }
        this.key = ChunkHelper.toString(c.data, 0, nullsIdx[0]);
        int i2 = nullsIdx[0] + 1;
        if (c.data[i2] == 0) {
            z = false;
        } else {
            z = true;
        }
        this.compressed = z;
        int i3 = i2 + 1;
        if (!this.compressed || c.data[i3] == 0) {
            this.langTag = ChunkHelper.toString(c.data, i3, nullsIdx[1] - i3);
            this.translatedTag = ChunkHelper.toStringUTF8(c.data, nullsIdx[1] + 1, (nullsIdx[2] - nullsIdx[1]) - 1);
            int i4 = nullsIdx[2] + 1;
            if (this.compressed) {
                this.val = ChunkHelper.toStringUTF8(ChunkHelper.compressBytes(c.data, i4, c.data.length - i4, false));
            } else {
                this.val = ChunkHelper.toStringUTF8(c.data, i4, c.data.length - i4);
            }
        } else {
            throw new PngjException("Bad formed PngChunkITXT chunk - bad compression method ");
        }
    }

    public boolean isCompressed() {
        return this.compressed;
    }

    public void setCompressed(boolean compressed2) {
        this.compressed = compressed2;
    }

    public String getLangtag() {
        return this.langTag;
    }

    public void setLangtag(String langtag) {
        this.langTag = langtag;
    }

    public String getTranslatedTag() {
        return this.translatedTag;
    }

    public void setTranslatedTag(String translatedTag2) {
        this.translatedTag = translatedTag2;
    }
}
