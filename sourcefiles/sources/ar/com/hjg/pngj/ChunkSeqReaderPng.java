package ar.com.hjg.pngj;

import ar.com.hjg.pngj.ChunkReader;
import ar.com.hjg.pngj.chunks.ChunkFactory;
import ar.com.hjg.pngj.chunks.ChunkHelper;
import ar.com.hjg.pngj.chunks.ChunkLoadBehaviour;
import ar.com.hjg.pngj.chunks.ChunksList;
import ar.com.hjg.pngj.chunks.PngChunk;
import ar.com.hjg.pngj.chunks.PngChunkIHDR;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ChunkSeqReaderPng extends ChunkSeqReader {
    private long bytesAncChunksLoaded = 0;
    protected final boolean callbackMode;
    private boolean checkCrc = true;
    private IChunkFactory chunkFactory;
    private ChunkLoadBehaviour chunkLoadBehaviour = ChunkLoadBehaviour.LOAD_CHUNK_ALWAYS;
    protected ChunksList chunksList = null;
    private Set<String> chunksToSkip = new HashSet();
    protected ImageInfo curImageInfo;
    protected int currentChunkGroup = -1;
    protected Deinterlacer deinterlacer;
    protected ImageInfo imageInfo;
    private boolean includeNonBufferedChunks = false;
    private long maxBytesMetadata = 0;
    private long maxTotalBytesRead = 0;
    private long skipChunkMaxSize = 0;

    public ChunkSeqReaderPng(boolean callbackMode2) {
        this.callbackMode = callbackMode2;
        this.chunkFactory = new ChunkFactory();
    }

    private void updateAndCheckChunkGroup(String id) {
        if (id.equals("IHDR")) {
            if (this.currentChunkGroup < 0) {
                this.currentChunkGroup = 0;
                return;
            }
            throw new PngjInputException("unexpected chunk " + id);
        } else if (id.equals("PLTE")) {
            if (this.currentChunkGroup == 0 || this.currentChunkGroup == 1) {
                this.currentChunkGroup = 2;
                return;
            }
            throw new PngjInputException("unexpected chunk " + id);
        } else if (id.equals("IDAT")) {
            if (this.currentChunkGroup < 0 || this.currentChunkGroup > 4) {
                throw new PngjInputException("unexpected chunk " + id);
            }
            this.currentChunkGroup = 4;
        } else if (id.equals("IEND")) {
            if (this.currentChunkGroup >= 4) {
                this.currentChunkGroup = 6;
                return;
            }
            throw new PngjInputException("unexpected chunk " + id);
        } else if (this.currentChunkGroup <= 1) {
            this.currentChunkGroup = 1;
        } else if (this.currentChunkGroup <= 3) {
            this.currentChunkGroup = 3;
        } else {
            this.currentChunkGroup = 5;
        }
    }

    public boolean shouldSkipContent(int len, String id) {
        if (super.shouldSkipContent(len, id)) {
            return true;
        }
        if (ChunkHelper.isCritical(id)) {
            return false;
        }
        if (this.maxTotalBytesRead > 0 && ((long) len) + getBytesCount() > this.maxTotalBytesRead) {
            throw new PngjInputException("Maximum total bytes to read exceeeded: " + this.maxTotalBytesRead + " offset:" + getBytesCount() + " len=" + len);
        } else if (this.chunksToSkip.contains(id)) {
            return true;
        } else {
            if (this.skipChunkMaxSize > 0 && ((long) len) > this.skipChunkMaxSize) {
                return true;
            }
            if (this.maxBytesMetadata > 0 && ((long) len) > this.maxBytesMetadata - this.bytesAncChunksLoaded) {
                return true;
            }
            switch (this.chunkLoadBehaviour) {
                case LOAD_CHUNK_IF_SAFE:
                    if (!ChunkHelper.isSafeToCopy(id)) {
                        return true;
                    }
                    break;
                case LOAD_CHUNK_NEVER:
                    return true;
            }
            return false;
        }
    }

    public long getBytesChunksLoaded() {
        return this.bytesAncChunksLoaded;
    }

    public int getCurrentChunkGroup() {
        return this.currentChunkGroup;
    }

    public void setChunksToSkip(String... chunksToSkip2) {
        this.chunksToSkip.clear();
        for (String c : chunksToSkip2) {
            this.chunksToSkip.add(c);
        }
    }

    public void addChunkToSkip(String chunkToSkip) {
        this.chunksToSkip.add(chunkToSkip);
    }

    public void dontSkipChunk(String chunkToSkip) {
        this.chunksToSkip.remove(chunkToSkip);
    }

    public boolean firstChunksNotYetRead() {
        return getCurrentChunkGroup() < 4;
    }

    /* access modifiers changed from: protected */
    public void postProcessChunk(ChunkReader chunkR) {
        super.postProcessChunk(chunkR);
        if (chunkR.getChunkRaw().id.equals("IHDR")) {
            PngChunkIHDR ch = new PngChunkIHDR((ImageInfo) null);
            ch.parseFromRaw(chunkR.getChunkRaw());
            this.imageInfo = ch.createImageInfo();
            this.curImageInfo = this.imageInfo;
            if (ch.isInterlaced()) {
                this.deinterlacer = new Deinterlacer(this.curImageInfo);
            }
            this.chunksList = new ChunksList(this.imageInfo);
        }
        if (chunkR.mode == ChunkReader.ChunkReaderMode.BUFFER && countChunkTypeAsAncillary(chunkR.getChunkRaw().id)) {
            this.bytesAncChunksLoaded += (long) chunkR.getChunkRaw().len;
        }
        if (chunkR.mode == ChunkReader.ChunkReaderMode.BUFFER || this.includeNonBufferedChunks) {
            this.chunksList.appendReadChunk(this.chunkFactory.createChunk(chunkR.getChunkRaw(), getImageInfo()), this.currentChunkGroup);
        }
        if (isDone()) {
            processEndPng();
        }
    }

    /* access modifiers changed from: protected */
    public boolean countChunkTypeAsAncillary(String id) {
        return !ChunkHelper.isCritical(id);
    }

    /* access modifiers changed from: protected */
    public DeflatedChunksSet createIdatSet(String id) {
        IdatSet ids = new IdatSet(id, getCurImgInfo(), this.deinterlacer);
        ids.setCallbackMode(this.callbackMode);
        return ids;
    }

    public IdatSet getIdatSet() {
        DeflatedChunksSet c = getCurReaderDeflatedSet();
        if (c instanceof IdatSet) {
            return (IdatSet) c;
        }
        return null;
    }

    /* access modifiers changed from: protected */
    public boolean isIdatKind(String id) {
        return id.equals("IDAT");
    }

    public int consume(byte[] buf, int off, int len) {
        return super.consume(buf, off, len);
    }

    public void setChunkFactory(IChunkFactory chunkFactory2) {
        this.chunkFactory = chunkFactory2;
    }

    /* access modifiers changed from: protected */
    public void processEndPng() {
    }

    public ImageInfo getImageInfo() {
        return this.imageInfo;
    }

    public boolean isInterlaced() {
        return this.deinterlacer != null;
    }

    public Deinterlacer getDeinterlacer() {
        return this.deinterlacer;
    }

    /* access modifiers changed from: protected */
    public void startNewChunk(int len, String id, long offset) {
        updateAndCheckChunkGroup(id);
        super.startNewChunk(len, id, offset);
    }

    public void close() {
        if (this.currentChunkGroup != 6) {
            this.currentChunkGroup = 6;
        }
        super.close();
    }

    public List<PngChunk> getChunks() {
        return this.chunksList.getChunks();
    }

    public void setMaxTotalBytesRead(long maxTotalBytesRead2) {
        this.maxTotalBytesRead = maxTotalBytesRead2;
    }

    public long getSkipChunkMaxSize() {
        return this.skipChunkMaxSize;
    }

    public void setSkipChunkMaxSize(long skipChunkMaxSize2) {
        this.skipChunkMaxSize = skipChunkMaxSize2;
    }

    public long getMaxBytesMetadata() {
        return this.maxBytesMetadata;
    }

    public void setMaxBytesMetadata(long maxBytesMetadata2) {
        this.maxBytesMetadata = maxBytesMetadata2;
    }

    public long getMaxTotalBytesRead() {
        return this.maxTotalBytesRead;
    }

    /* access modifiers changed from: protected */
    public boolean shouldCheckCrc(int len, String id) {
        return this.checkCrc;
    }

    public boolean isCheckCrc() {
        return this.checkCrc;
    }

    public void setCheckCrc(boolean checkCrc2) {
        this.checkCrc = checkCrc2;
    }

    public boolean isCallbackMode() {
        return this.callbackMode;
    }

    public Set<String> getChunksToSkip() {
        return this.chunksToSkip;
    }

    public void setChunkLoadBehaviour(ChunkLoadBehaviour chunkLoadBehaviour2) {
        this.chunkLoadBehaviour = chunkLoadBehaviour2;
    }

    public ImageInfo getCurImgInfo() {
        return this.curImageInfo;
    }

    public void updateCurImgInfo(ImageInfo iminfo) {
        if (!iminfo.equals(this.curImageInfo)) {
            this.curImageInfo = iminfo;
        }
        if (this.deinterlacer != null) {
            this.deinterlacer = new Deinterlacer(this.curImageInfo);
        }
    }

    public void setIncludeNonBufferedChunks(boolean includeNonBufferedChunks2) {
        this.includeNonBufferedChunks = includeNonBufferedChunks2;
    }
}
