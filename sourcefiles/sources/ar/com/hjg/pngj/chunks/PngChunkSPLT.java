package ar.com.hjg.pngj.chunks;

import ar.com.hjg.pngj.ImageInfo;
import ar.com.hjg.pngj.PngHelperInternal;
import ar.com.hjg.pngj.PngjException;
import ar.com.hjg.pngj.chunks.PngChunk;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class PngChunkSPLT extends PngChunkMultiple {
    public static final String ID = "sPLT";
    private String palName;
    private int[] palette;
    private int sampledepth;

    public PngChunkSPLT(ImageInfo info) {
        super("sPLT", info);
    }

    public PngChunk.ChunkOrderingConstraint getOrderingConstraint() {
        return PngChunk.ChunkOrderingConstraint.BEFORE_IDAT;
    }

    public ChunkRaw createRawChunk() {
        try {
            ByteArrayOutputStream ba = new ByteArrayOutputStream();
            ba.write(ChunkHelper.toBytes(this.palName));
            ba.write(0);
            ba.write((byte) this.sampledepth);
            int nentries = getNentries();
            for (int n = 0; n < nentries; n++) {
                for (int i = 0; i < 4; i++) {
                    if (this.sampledepth == 8) {
                        PngHelperInternal.writeByte((OutputStream) ba, (byte) this.palette[(n * 5) + i]);
                    } else {
                        PngHelperInternal.writeInt2(ba, this.palette[(n * 5) + i]);
                    }
                }
                PngHelperInternal.writeInt2(ba, this.palette[(n * 5) + 4]);
            }
            byte[] b = ba.toByteArray();
            ChunkRaw chunk = createEmptyChunk(b.length, false);
            chunk.data = b;
            return chunk;
        } catch (IOException e) {
            throw new PngjException((Throwable) e);
        }
    }

    public void parseFromRaw(ChunkRaw c) {
        int r;
        int g;
        int b;
        int a;
        int t;
        int t2 = -1;
        int i = 0;
        while (true) {
            if (i >= c.data.length) {
                break;
            } else if (c.data[i] == 0) {
                t2 = i;
                break;
            } else {
                i++;
            }
        }
        if (t2 <= 0 || t2 > c.data.length - 2) {
            throw new PngjException("bad sPLT chunk: no separator found");
        }
        this.palName = ChunkHelper.toString(c.data, 0, t2);
        this.sampledepth = PngHelperInternal.readInt1fromByte(c.data, t2 + 1);
        int t3 = t2 + 2;
        int nentries = (c.data.length - t3) / (this.sampledepth == 8 ? 6 : 10);
        this.palette = new int[(nentries * 5)];
        int i2 = 0;
        int ne = 0;
        int t4 = t3;
        while (i2 < nentries) {
            if (this.sampledepth == 8) {
                int t5 = t4 + 1;
                r = PngHelperInternal.readInt1fromByte(c.data, t4);
                int t6 = t5 + 1;
                g = PngHelperInternal.readInt1fromByte(c.data, t5);
                int t7 = t6 + 1;
                b = PngHelperInternal.readInt1fromByte(c.data, t6);
                a = PngHelperInternal.readInt1fromByte(c.data, t7);
                t = t7 + 1;
            } else {
                r = PngHelperInternal.readInt2fromBytes(c.data, t4);
                int t8 = t4 + 2;
                g = PngHelperInternal.readInt2fromBytes(c.data, t8);
                int t9 = t8 + 2;
                b = PngHelperInternal.readInt2fromBytes(c.data, t9);
                int t10 = t9 + 2;
                a = PngHelperInternal.readInt2fromBytes(c.data, t10);
                t = t10 + 2;
            }
            int f = PngHelperInternal.readInt2fromBytes(c.data, t);
            int ne2 = ne + 1;
            this.palette[ne] = r;
            int ne3 = ne2 + 1;
            this.palette[ne2] = g;
            int ne4 = ne3 + 1;
            this.palette[ne3] = b;
            int ne5 = ne4 + 1;
            this.palette[ne4] = a;
            this.palette[ne5] = f;
            i2++;
            ne = ne5 + 1;
            t4 = t + 2;
        }
    }

    public int getNentries() {
        return this.palette.length / 5;
    }

    public String getPalName() {
        return this.palName;
    }

    public void setPalName(String palName2) {
        this.palName = palName2;
    }

    public int getSampledepth() {
        return this.sampledepth;
    }

    public void setSampledepth(int sampledepth2) {
        this.sampledepth = sampledepth2;
    }

    public int[] getPalette() {
        return this.palette;
    }

    public void setPalette(int[] palette2) {
        this.palette = palette2;
    }
}
