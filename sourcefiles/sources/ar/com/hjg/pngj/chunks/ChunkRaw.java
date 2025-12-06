package ar.com.hjg.pngj.chunks;

import ar.com.hjg.pngj.PngHelperInternal;
import ar.com.hjg.pngj.PngjBadCrcException;
import ar.com.hjg.pngj.PngjException;
import ar.com.hjg.pngj.PngjOutputException;
import java.io.ByteArrayInputStream;
import java.io.OutputStream;
import java.util.zip.CRC32;

public class ChunkRaw {
    private CRC32 crcengine;
    public byte[] crcval;
    public byte[] data;
    public final String id;
    public final byte[] idbytes;
    public final int len;
    private long offset;

    public ChunkRaw(int len2, String id2, boolean alloc) {
        this.data = null;
        this.offset = 0;
        this.crcval = new byte[4];
        this.len = len2;
        this.id = id2;
        this.idbytes = ChunkHelper.toBytes(id2);
        for (int i = 0; i < 4; i++) {
            if (this.idbytes[i] < 65 || this.idbytes[i] > 122 || (this.idbytes[i] > 90 && this.idbytes[i] < 97)) {
                throw new PngjException("Bad id chunk: must be ascii letters " + id2);
            }
        }
        if (alloc) {
            allocData();
        }
    }

    public ChunkRaw(int len2, byte[] idbytes2, boolean alloc) {
        this(len2, ChunkHelper.toString(idbytes2), alloc);
    }

    public void allocData() {
        if (this.data == null || this.data.length < this.len) {
            this.data = new byte[this.len];
        }
    }

    private void computeCrcForWriting() {
        this.crcengine = new CRC32();
        this.crcengine.update(this.idbytes, 0, 4);
        if (this.len > 0) {
            this.crcengine.update(this.data, 0, this.len);
        }
        PngHelperInternal.writeInt4tobytes((int) this.crcengine.getValue(), this.crcval, 0);
    }

    public void writeChunk(OutputStream os) {
        writeChunkHeader(os);
        if (this.len > 0) {
            if (this.data == null) {
                throw new PngjOutputException("cannot write chunk, raw chunk data is null [" + this.id + "]");
            }
            PngHelperInternal.writeBytes(os, this.data, 0, this.len);
        }
        computeCrcForWriting();
        writeChunkCrc(os);
    }

    public void writeChunkHeader(OutputStream os) {
        if (this.idbytes.length != 4) {
            throw new PngjOutputException("bad chunkid [" + this.id + "]");
        }
        PngHelperInternal.writeInt4(os, this.len);
        PngHelperInternal.writeBytes(os, this.idbytes);
    }

    public void writeChunkCrc(OutputStream os) {
        PngHelperInternal.writeBytes(os, this.crcval, 0, 4);
    }

    public void checkCrc() {
        int crcComputed = (int) this.crcengine.getValue();
        int crcExpected = PngHelperInternal.readInt4fromBytes(this.crcval, 0);
        if (crcComputed != crcExpected) {
            throw new PngjBadCrcException("chunk: " + toString() + " expected=" + crcExpected + " read=" + crcComputed);
        }
    }

    public void updateCrc(byte[] buf, int off, int len2) {
        if (this.crcengine == null) {
            this.crcengine = new CRC32();
        }
        this.crcengine.update(buf, off, len2);
    }

    /* access modifiers changed from: package-private */
    public ByteArrayInputStream getAsByteStream() {
        return new ByteArrayInputStream(this.data);
    }

    public long getOffset() {
        return this.offset;
    }

    public void setOffset(long offset2) {
        this.offset = offset2;
    }

    public String toString() {
        return "chunkid=" + ChunkHelper.toString(this.idbytes) + " len=" + this.len;
    }

    public int hashCode() {
        return (((this.id == null ? 0 : this.id.hashCode()) + 31) * 31) + ((int) (this.offset ^ (this.offset >>> 32)));
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        ChunkRaw other = (ChunkRaw) obj;
        if (this.id == null) {
            if (other.id != null) {
                return false;
            }
        } else if (!this.id.equals(other.id)) {
            return false;
        }
        if (this.offset != other.offset) {
            return false;
        }
        return true;
    }
}
