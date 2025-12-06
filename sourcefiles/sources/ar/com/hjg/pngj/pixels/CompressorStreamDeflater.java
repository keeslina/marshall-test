package ar.com.hjg.pngj.pixels;

import ar.com.hjg.pngj.IDatChunkWriter;
import ar.com.hjg.pngj.PngjOutputException;
import java.util.zip.Deflater;

public class CompressorStreamDeflater extends CompressorStream {
    protected byte[] buf1;
    protected Deflater deflater;
    protected boolean deflaterIsOwn;

    public CompressorStreamDeflater(IDatChunkWriter idatCw, int maxBlockLen, long totalLen, Deflater def) {
        super(idatCw, maxBlockLen, totalLen);
        Deflater deflater2;
        this.deflaterIsOwn = true;
        if (def == null) {
            deflater2 = new Deflater();
        } else {
            deflater2 = def;
        }
        this.deflater = deflater2;
        this.deflaterIsOwn = def == null;
    }

    public CompressorStreamDeflater(IDatChunkWriter idatCw, int maxBlockLen, long totalLen) {
        this(idatCw, maxBlockLen, totalLen, (Deflater) null);
    }

    public CompressorStreamDeflater(IDatChunkWriter idatCw, int maxBlockLen, long totalLen, int deflaterCompLevel, int deflaterStrategy) {
        this(idatCw, maxBlockLen, totalLen, new Deflater(deflaterCompLevel));
        this.deflaterIsOwn = true;
        this.deflater.setStrategy(deflaterStrategy);
    }

    public void mywrite(byte[] data, int off, int len) {
        if (this.deflater.finished() || this.done || this.closed) {
            throw new PngjOutputException("write beyond end of stream");
        }
        this.deflater.setInput(data, off, len);
        this.bytesIn += (long) len;
        while (!this.deflater.needsInput()) {
            deflate();
        }
    }

    /* access modifiers changed from: protected */
    public void deflate() {
        byte[] buf;
        int off;
        int n;
        if (this.idatChunkWriter != null) {
            buf = this.idatChunkWriter.getBuf();
            off = this.idatChunkWriter.getOffset();
            n = this.idatChunkWriter.getAvailLen();
        } else {
            if (this.buf1 == null) {
                this.buf1 = new byte[4096];
            }
            buf = this.buf1;
            off = 0;
            n = this.buf1.length;
        }
        int len = this.deflater.deflate(buf, off, n);
        if (len > 0) {
            if (this.idatChunkWriter != null) {
                this.idatChunkWriter.incrementOffset(len);
            }
            this.bytesOut += (long) len;
        }
    }

    public void done() {
        if (!this.done) {
            if (!this.deflater.finished()) {
                this.deflater.finish();
                while (!this.deflater.finished()) {
                    deflate();
                }
            }
            this.done = true;
            if (this.idatChunkWriter != null) {
                this.idatChunkWriter.close();
            }
        }
    }

    public void close() {
        done();
        try {
            if (this.deflaterIsOwn) {
                this.deflater.end();
            }
        } catch (Exception e) {
        }
        super.close();
    }

    public void reset() {
        this.deflater.reset();
        super.reset();
    }
}
