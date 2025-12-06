package ar.com.hjg.pngj;

import ar.com.hjg.pngj.ChunkReader;
import ar.com.hjg.pngj.chunks.ChunkRaw;
import java.util.ArrayList;
import java.util.List;

public class ChunkSeqSkipping extends ChunkSeqReader {
    private List<ChunkRaw> chunks;
    private boolean skip;

    public ChunkSeqSkipping(boolean skipAll) {
        super(true);
        this.chunks = new ArrayList();
        this.skip = true;
        this.skip = skipAll;
    }

    public ChunkSeqSkipping() {
        this(true);
    }

    /* access modifiers changed from: protected */
    public ChunkReader createChunkReaderForNewChunk(String id, int len, long offset, boolean skip2) {
        return new ChunkReader(len, id, offset, skip2 ? ChunkReader.ChunkReaderMode.SKIP : ChunkReader.ChunkReaderMode.PROCESS) {
            /* access modifiers changed from: protected */
            public void chunkDone() {
                ChunkSeqSkipping.this.postProcessChunk(this);
            }

            /* access modifiers changed from: protected */
            public void processData(int offsetinChhunk, byte[] buf, int off, int len) {
                ChunkSeqSkipping.this.processChunkContent(getChunkRaw(), offsetinChhunk, buf, off, len);
            }
        };
    }

    /* access modifiers changed from: protected */
    public void processChunkContent(ChunkRaw chunkRaw, int offsetinChhunk, byte[] buf, int off, int len) {
    }

    /* access modifiers changed from: protected */
    public void postProcessChunk(ChunkReader chunkR) {
        super.postProcessChunk(chunkR);
        this.chunks.add(chunkR.getChunkRaw());
    }

    /* access modifiers changed from: protected */
    public boolean shouldSkipContent(int len, String id) {
        return this.skip;
    }

    /* access modifiers changed from: protected */
    public boolean isIdatKind(String id) {
        return false;
    }

    public List<ChunkRaw> getChunks() {
        return this.chunks;
    }
}
