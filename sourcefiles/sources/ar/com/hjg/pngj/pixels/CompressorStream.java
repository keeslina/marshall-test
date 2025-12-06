package ar.com.hjg.pngj.pixels;

import ar.com.hjg.pngj.IDatChunkWriter;
import java.io.OutputStream;

public abstract class CompressorStream extends OutputStream {
    protected int block = -1;
    public final int blockLen;
    protected long bytesIn = 0;
    protected long bytesOut = 0;
    boolean closed = false;
    protected boolean done = false;
    private byte[] firstBytes;
    protected IDatChunkWriter idatChunkWriter;
    protected boolean storeFirstByte = false;
    public final long totalbytes;

    public abstract void done();

    public abstract void mywrite(byte[] bArr, int i, int i2);

    public CompressorStream(IDatChunkWriter idatCw, int blockLen2, long totalbytes2) {
        this.idatChunkWriter = idatCw;
        blockLen2 = blockLen2 < 0 ? 4096 : blockLen2;
        totalbytes2 = totalbytes2 < 0 ? Long.MAX_VALUE : totalbytes2;
        if (blockLen2 < 1 || totalbytes2 < 1) {
            throw new RuntimeException(" maxBlockLen or totalLen invalid");
        }
        this.blockLen = blockLen2;
        this.totalbytes = totalbytes2;
    }

    public void close() {
        done();
        if (this.idatChunkWriter != null) {
            this.idatChunkWriter.close();
        }
        this.closed = true;
    }

    public final void write(byte[] data) {
        write(data, 0, data.length);
    }

    public final void write(byte[] data, int off, int len) {
        this.block++;
        if (len <= this.blockLen) {
            mywrite(data, off, len);
            if (this.storeFirstByte && this.block < this.firstBytes.length) {
                this.firstBytes[this.block] = data[off];
            }
        } else {
            while (len > 0) {
                mywrite(data, off, this.blockLen);
                off += this.blockLen;
                len -= this.blockLen;
            }
        }
        if (this.bytesIn >= this.totalbytes) {
            done();
        }
    }

    public final double getCompressionRatio() {
        if (this.bytesOut == 0) {
            return 1.0d;
        }
        return ((double) this.bytesOut) / ((double) this.bytesIn);
    }

    public final long getBytesRaw() {
        return this.bytesIn;
    }

    public final long getBytesCompressed() {
        return this.bytesOut;
    }

    public boolean isClosed() {
        return this.closed;
    }

    public boolean isDone() {
        return this.done;
    }

    public byte[] getFirstBytes() {
        return this.firstBytes;
    }

    public void setStoreFirstByte(boolean storeFirstByte2, int nblocks) {
        this.storeFirstByte = storeFirstByte2;
        if (!this.storeFirstByte) {
            this.firstBytes = null;
        } else if (this.firstBytes == null || this.firstBytes.length < nblocks) {
            this.firstBytes = new byte[nblocks];
        }
    }

    public void reset() {
        done();
        this.bytesIn = 0;
        this.bytesOut = 0;
        this.block = -1;
        this.done = false;
    }

    public void write(int i) {
        write(new byte[]{(byte) i});
    }
}
