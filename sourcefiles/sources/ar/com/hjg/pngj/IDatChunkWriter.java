package ar.com.hjg.pngj;

import ar.com.hjg.pngj.chunks.ChunkHelper;
import ar.com.hjg.pngj.chunks.ChunkRaw;
import java.io.OutputStream;

public class IDatChunkWriter {
    private static final int MAX_LEN_DEFAULT = 32768;
    private int availLen;
    private byte[] buf;
    private int chunksWriten;
    private final int maxChunkLen;
    private int offset;
    private final OutputStream outputStream;
    private long totalBytesWriten;

    public IDatChunkWriter(OutputStream outputStream2) {
        this(outputStream2, 0);
    }

    public IDatChunkWriter(OutputStream outputStream2, int maxChunkLength) {
        this.offset = 0;
        this.totalBytesWriten = 0;
        this.chunksWriten = 0;
        this.outputStream = outputStream2;
        this.maxChunkLen = maxChunkLength <= 0 ? 32768 : maxChunkLength;
        this.buf = new byte[this.maxChunkLen];
        this.availLen = this.maxChunkLen - this.offset;
        postReset();
    }

    public IDatChunkWriter(OutputStream outputStream2, byte[] b) {
        this.offset = 0;
        this.totalBytesWriten = 0;
        this.chunksWriten = 0;
        this.outputStream = outputStream2;
        this.buf = b != null ? b : new byte[32768];
        this.maxChunkLen = b.length;
        this.availLen = this.maxChunkLen - this.offset;
        postReset();
    }

    /* access modifiers changed from: protected */
    public byte[] getChunkId() {
        return ChunkHelper.b_IDAT;
    }

    public final void flush() {
        if (this.offset > 0 && this.offset >= minLenToWrite()) {
            ChunkRaw c = new ChunkRaw(this.offset, getChunkId(), false);
            c.data = this.buf;
            c.writeChunk(this.outputStream);
            this.totalBytesWriten += (long) (c.len + 12);
            this.chunksWriten++;
            this.offset = 0;
            this.availLen = this.maxChunkLen;
            postReset();
        }
    }

    public int getOffset() {
        return this.offset;
    }

    public int getAvailLen() {
        return this.availLen;
    }

    public void incrementOffset(int n) {
        this.offset += n;
        this.availLen -= n;
        if (this.availLen < 0) {
            throw new PngjOutputException("Anomalous situation");
        } else if (this.availLen == 0) {
            flush();
        }
    }

    public void write(byte[] b, int o, int len) {
        while (len > 0) {
            int n = len <= this.availLen ? len : this.availLen;
            System.arraycopy(b, o, this.buf, this.offset, n);
            incrementOffset(n);
            len -= n;
            o += n;
        }
    }

    /* access modifiers changed from: protected */
    public void postReset() {
    }

    /* access modifiers changed from: protected */
    public int minLenToWrite() {
        return 1;
    }

    public void close() {
        flush();
        this.offset = 0;
        this.buf = null;
    }

    public byte[] getBuf() {
        return this.buf;
    }

    public long getTotalBytesWriten() {
        return this.totalBytesWriten;
    }

    public int getChunksWriten() {
        return this.chunksWriten;
    }
}
