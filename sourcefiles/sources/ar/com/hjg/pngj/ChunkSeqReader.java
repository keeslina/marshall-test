package ar.com.hjg.pngj;

import ar.com.hjg.pngj.ChunkReader;
import ar.com.hjg.pngj.chunks.ChunkHelper;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Arrays;

public class ChunkSeqReader implements IBytesConsumer {
    protected static final int SIGNATURE_LEN = 8;
    private byte[] buf0;
    private int buf0len;
    private long bytesCount;
    private int chunkCount;
    private ChunkReader curChunkReader;
    private DeflatedChunksSet curReaderDeflatedSet;
    private boolean done;
    private long idatBytes;
    private boolean signatureDone;
    protected final boolean withSignature;

    public ChunkSeqReader() {
        this(true);
    }

    public ChunkSeqReader(boolean withSignature2) {
        boolean z = false;
        this.buf0 = new byte[8];
        this.buf0len = 0;
        this.signatureDone = false;
        this.done = false;
        this.chunkCount = 0;
        this.bytesCount = 0;
        this.withSignature = withSignature2;
        this.signatureDone = !withSignature2 ? true : z;
    }

    public int consume(byte[] buffer, int offset, int len) {
        if (this.done) {
            return -1;
        }
        if (len == 0) {
            return 0;
        }
        if (len < 0) {
            throw new PngjInputException("Bad len: " + len);
        } else if (!this.signatureDone) {
            int read = 8 - this.buf0len;
            if (read > len) {
                read = len;
            }
            System.arraycopy(buffer, offset, this.buf0, this.buf0len, read);
            this.buf0len += read;
            if (this.buf0len == 8) {
                checkSignature(this.buf0);
                this.buf0len = 0;
                this.signatureDone = true;
            }
            int processed = 0 + read;
            this.bytesCount += (long) read;
            return processed;
        } else if (this.curChunkReader == null || this.curChunkReader.isDone()) {
            int read0 = 8 - this.buf0len;
            if (read0 > len) {
                read0 = len;
            }
            System.arraycopy(buffer, offset, this.buf0, this.buf0len, read0);
            this.buf0len += read0;
            int processed2 = 0 + read0;
            this.bytesCount += (long) read0;
            if (this.buf0len != 8) {
                return processed2;
            }
            this.chunkCount++;
            startNewChunk(PngHelperInternal.readInt4fromBytes(this.buf0, 0), ChunkHelper.toString(this.buf0, 4, 4), this.bytesCount - 8);
            this.buf0len = 0;
            return processed2;
        } else {
            int read1 = this.curChunkReader.feedBytes(buffer, offset, len);
            int processed3 = 0 + read1;
            this.bytesCount += (long) read1;
            return processed3;
        }
    }

    public boolean feedAll(byte[] buf, int off, int len) {
        while (len > 0) {
            int n = consume(buf, off, len);
            if (n < 1) {
                return false;
            }
            len -= n;
            off += n;
        }
        return true;
    }

    /* access modifiers changed from: protected */
    public void startNewChunk(int len, String id, long offset) {
        if (id.equals("IDAT")) {
            this.idatBytes += (long) len;
        }
        boolean checkCrc = shouldCheckCrc(len, id);
        boolean skip = shouldSkipContent(len, id);
        boolean isIdatType = isIdatKind(id);
        boolean forCurrentIdatSet = false;
        if (this.curReaderDeflatedSet != null) {
            forCurrentIdatSet = this.curReaderDeflatedSet.ackNextChunkId(id);
        }
        if (!isIdatType || skip) {
            this.curChunkReader = createChunkReaderForNewChunk(id, len, offset, skip);
            if (!checkCrc) {
                this.curChunkReader.setCrcCheck(false);
                return;
            }
            return;
        }
        if (!forCurrentIdatSet) {
            if (this.curReaderDeflatedSet == null || this.curReaderDeflatedSet.isDone()) {
                this.curReaderDeflatedSet = createIdatSet(id);
            } else {
                throw new PngjInputException("new IDAT-like chunk when previous was not done");
            }
        }
        this.curChunkReader = new DeflatedChunkReader(len, id, checkCrc, offset, this.curReaderDeflatedSet) {
            /* access modifiers changed from: protected */
            public void chunkDone() {
                super.chunkDone();
                ChunkSeqReader.this.postProcessChunk(this);
            }
        };
    }

    /* access modifiers changed from: protected */
    public ChunkReader createChunkReaderForNewChunk(String id, int len, long offset, boolean skip) {
        return new ChunkReader(len, id, offset, skip ? ChunkReader.ChunkReaderMode.SKIP : ChunkReader.ChunkReaderMode.BUFFER) {
            /* access modifiers changed from: protected */
            public void chunkDone() {
                ChunkSeqReader.this.postProcessChunk(this);
            }

            /* access modifiers changed from: protected */
            public void processData(int offsetinChhunk, byte[] buf, int off, int len) {
                throw new PngjExceptionInternal("should never happen");
            }
        };
    }

    /* access modifiers changed from: protected */
    public void postProcessChunk(ChunkReader chunkR) {
        String cid;
        if (this.chunkCount == 1 && (cid = firstChunkId()) != null && !cid.equals(chunkR.getChunkRaw().id)) {
            throw new PngjInputException("Bad first chunk: " + chunkR.getChunkRaw().id + " expected: " + firstChunkId());
        } else if (chunkR.getChunkRaw().id.equals(endChunkId())) {
            this.done = true;
        }
    }

    /* access modifiers changed from: protected */
    public DeflatedChunksSet createIdatSet(String id) {
        return new DeflatedChunksSet(id, 1024, 1024);
    }

    /* access modifiers changed from: protected */
    public boolean isIdatKind(String id) {
        return false;
    }

    /* access modifiers changed from: protected */
    public boolean shouldSkipContent(int len, String id) {
        return false;
    }

    /* access modifiers changed from: protected */
    public boolean shouldCheckCrc(int len, String id) {
        return true;
    }

    /* access modifiers changed from: protected */
    public void checkSignature(byte[] buf) {
        if (!Arrays.equals(buf, PngHelperInternal.getPngIdSignature())) {
            throw new PngjInputException("Bad PNG signature");
        }
    }

    public boolean isSignatureDone() {
        return this.signatureDone;
    }

    public boolean isDone() {
        return this.done;
    }

    public long getBytesCount() {
        return this.bytesCount;
    }

    public int getChunkCount() {
        return this.chunkCount;
    }

    public ChunkReader getCurChunkReader() {
        return this.curChunkReader;
    }

    public DeflatedChunksSet getCurReaderDeflatedSet() {
        return this.curReaderDeflatedSet;
    }

    public void close() {
        if (this.curReaderDeflatedSet != null) {
            this.curReaderDeflatedSet.close();
        }
        this.done = true;
    }

    public boolean isAtChunkBoundary() {
        return this.bytesCount == 0 || this.bytesCount == 8 || this.done || this.curChunkReader == null || this.curChunkReader.isDone();
    }

    /* access modifiers changed from: protected */
    public String firstChunkId() {
        return "IHDR";
    }

    public long getIdatBytes() {
        return this.idatBytes;
    }

    /* access modifiers changed from: protected */
    public String endChunkId() {
        return "IEND";
    }

    public void feedFromFile(File f) {
        try {
            feedFromInputStream(new FileInputStream(f), true);
        } catch (FileNotFoundException e) {
            throw new PngjInputException(e.getMessage());
        }
    }

    public void feedFromInputStream(InputStream is, boolean closeStream) {
        BufferedStreamFeeder sf = new BufferedStreamFeeder(is);
        sf.setCloseStream(closeStream);
        try {
            sf.feedAll(this);
        } finally {
            close();
            sf.close();
        }
    }

    public void feedFromInputStream(InputStream is) {
        feedFromInputStream(is, true);
    }
}
