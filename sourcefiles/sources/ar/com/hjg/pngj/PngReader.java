package ar.com.hjg.pngj;

import ar.com.hjg.pngj.chunks.ChunkLoadBehaviour;
import ar.com.hjg.pngj.chunks.ChunksList;
import ar.com.hjg.pngj.chunks.PngChunkFCTL;
import ar.com.hjg.pngj.chunks.PngChunkFDAT;
import ar.com.hjg.pngj.chunks.PngMetadata;
import java.io.File;
import java.io.InputStream;
import java.util.zip.Adler32;
import java.util.zip.CRC32;

public class PngReader {
    public static final long MAX_BYTES_METADATA_DEFAULT = 5024024;
    public static final long MAX_CHUNK_SIZE_SKIP = 2024024;
    public static final long MAX_TOTAL_BYTES_READ_DEFAULT = 901001001;
    protected final ChunkSeqReaderPng chunkseq;
    CRC32 idatCrca;
    Adler32 idatCrcb;
    private IImageLineSetFactory<? extends IImageLine> imageLineSetFactory;
    public final ImageInfo imgInfo;
    protected IImageLineSet<? extends IImageLine> imlinesSet;
    public final boolean interlaced;
    protected final PngMetadata metadata;
    protected int rowNum;
    protected final BufferedStreamFeeder streamFeeder;

    public PngReader(InputStream inputStream) {
        this(inputStream, true);
    }

    public PngReader(InputStream inputStream, boolean shouldCloseStream) {
        boolean z = true;
        this.rowNum = -1;
        this.streamFeeder = new BufferedStreamFeeder(inputStream);
        this.streamFeeder.setCloseStream(shouldCloseStream);
        this.chunkseq = createChunkSeqReader();
        try {
            this.streamFeeder.setFailIfNoFeed(true);
            if (!this.streamFeeder.feedFixed(this.chunkseq, 36)) {
                throw new PngjInputException("error reading first 21 bytes");
            }
            this.imgInfo = this.chunkseq.getImageInfo();
            this.interlaced = this.chunkseq.getDeinterlacer() == null ? false : z;
            setMaxBytesMetadata(MAX_BYTES_METADATA_DEFAULT);
            setMaxTotalBytesRead(MAX_TOTAL_BYTES_READ_DEFAULT);
            setSkipChunkMaxSize(MAX_CHUNK_SIZE_SKIP);
            this.chunkseq.addChunkToSkip(PngChunkFDAT.ID);
            this.chunkseq.addChunkToSkip(PngChunkFCTL.ID);
            this.metadata = new PngMetadata(this.chunkseq.chunksList);
            setLineSetFactory(ImageLineSetDefault.getFactoryInt());
            this.rowNum = -1;
        } catch (RuntimeException e) {
            this.streamFeeder.close();
            this.chunkseq.close();
            throw e;
        }
    }

    public PngReader(File file) {
        this(PngHelperInternal.istreamFromFile(file), true);
    }

    /* access modifiers changed from: protected */
    public void readFirstChunks() {
        while (this.chunkseq.currentChunkGroup < 4) {
            if (this.streamFeeder.feed(this.chunkseq) <= 0) {
                throw new PngjInputException("premature ending reading first chunks");
            }
        }
    }

    public void setChunkLoadBehaviour(ChunkLoadBehaviour chunkLoadBehaviour) {
        this.chunkseq.setChunkLoadBehaviour(chunkLoadBehaviour);
    }

    public ChunksList getChunksList() {
        return getChunksList(true);
    }

    public ChunksList getChunksList(boolean forceLoadingOfFirstChunks) {
        if (forceLoadingOfFirstChunks && this.chunkseq.firstChunksNotYetRead()) {
            readFirstChunks();
        }
        return this.chunkseq.chunksList;
    }

    /* access modifiers changed from: package-private */
    public int getCurrentChunkGroup() {
        return this.chunkseq.currentChunkGroup;
    }

    public PngMetadata getMetadata() {
        if (this.chunkseq.firstChunksNotYetRead()) {
            readFirstChunks();
        }
        return this.metadata;
    }

    public IImageLine readRow() {
        return readRow(this.rowNum + 1);
    }

    public boolean hasMoreRows() {
        return this.rowNum < getCurImgInfo().rows + -1;
    }

    public IImageLine readRow(int nrow) {
        if (this.chunkseq.firstChunksNotYetRead()) {
            readFirstChunks();
        }
        if (!this.interlaced) {
            if (this.imlinesSet == null) {
                this.imlinesSet = createLineSet(true, -1, 0, 1);
            }
            IImageLine line = this.imlinesSet.getImageLine(nrow);
            if (nrow == this.rowNum) {
                return line;
            }
            if (nrow < this.rowNum) {
                throw new PngjInputException("rows must be read in increasing order: " + nrow);
            }
            while (this.rowNum < nrow) {
                while (!this.chunkseq.getIdatSet().isRowReady()) {
                    if (this.streamFeeder.feed(this.chunkseq) < 1) {
                        throw new PngjInputException("premature ending");
                    }
                }
                this.rowNum++;
                this.chunkseq.getIdatSet().updateCrcs(this.idatCrca, this.idatCrcb);
                if (this.rowNum == nrow) {
                    line.readFromPngRaw(this.chunkseq.getIdatSet().getUnfilteredRow(), getCurImgInfo().bytesPerRow + 1, 0, 1);
                    line.endReadFromPngRaw();
                }
                this.chunkseq.getIdatSet().advanceToNextRow();
            }
            return line;
        }
        if (this.imlinesSet == null) {
            this.imlinesSet = createLineSet(false, getCurImgInfo().rows, 0, 1);
            loadAllInterlaced(getCurImgInfo().rows, 0, 1);
        }
        this.rowNum = nrow;
        return this.imlinesSet.getImageLine(nrow);
    }

    public IImageLineSet<? extends IImageLine> readRows() {
        return readRows(getCurImgInfo().rows, 0, 1);
    }

    public IImageLineSet<? extends IImageLine> readRows(int nRows, int rowOffset, int rowStep) {
        if (this.chunkseq.firstChunksNotYetRead()) {
            readFirstChunks();
        }
        if (nRows < 0) {
            nRows = (getCurImgInfo().rows - rowOffset) / rowStep;
        }
        if (rowStep < 1 || rowOffset < 0 || nRows == 0 || (nRows * rowStep) + rowOffset > getCurImgInfo().rows) {
            throw new PngjInputException("bad args");
        } else if (this.rowNum >= rowOffset) {
            throw new PngjInputException("readRows cannot be mixed with readRow");
        } else {
            this.imlinesSet = createLineSet(false, nRows, rowOffset, rowStep);
            if (!this.interlaced) {
                int m = -1;
                while (m < nRows - 1) {
                    while (!this.chunkseq.getIdatSet().isRowReady()) {
                        if (this.streamFeeder.feed(this.chunkseq) < 1) {
                            throw new PngjInputException("Premature ending");
                        }
                    }
                    this.rowNum++;
                    this.chunkseq.getIdatSet().updateCrcs(this.idatCrca, this.idatCrcb);
                    m = (this.rowNum - rowOffset) / rowStep;
                    if (this.rowNum >= rowOffset && (rowStep * m) + rowOffset == this.rowNum) {
                        IImageLine line = this.imlinesSet.getImageLine(this.rowNum);
                        line.readFromPngRaw(this.chunkseq.getIdatSet().getUnfilteredRow(), getCurImgInfo().bytesPerRow + 1, 0, 1);
                        line.endReadFromPngRaw();
                    }
                    this.chunkseq.getIdatSet().advanceToNextRow();
                }
            } else {
                loadAllInterlaced(nRows, rowOffset, rowStep);
            }
            this.chunkseq.getIdatSet().done();
            return this.imlinesSet;
        }
    }

    public void setLineSetFactory(IImageLineSetFactory<? extends IImageLine> factory) {
        this.imageLineSetFactory = factory;
    }

    /* access modifiers changed from: protected */
    public IImageLineSet<? extends IImageLine> createLineSet(boolean singleCursor, int nlines, int noffset, int step) {
        return this.imageLineSetFactory.create(getCurImgInfo(), singleCursor, nlines, noffset, step);
    }

    /* access modifiers changed from: protected */
    public void loadAllInterlaced(int nRows, int rowOffset, int rowStep) {
        IdatSet idat = this.chunkseq.getIdatSet();
        int nread = 0;
        while (true) {
            if (this.chunkseq.getIdatSet().isRowReady() || this.streamFeeder.feed(this.chunkseq) <= 0) {
                if (!this.chunkseq.getIdatSet().isRowReady()) {
                    throw new PngjInputException("Premature ending?");
                }
                this.chunkseq.getIdatSet().updateCrcs(this.idatCrca, this.idatCrcb);
                int rowNumreal = idat.rowinfo.rowNreal;
                if (this.imlinesSet.hasImageLine(rowNumreal)) {
                    this.imlinesSet.getImageLine(rowNumreal).readFromPngRaw(idat.getUnfilteredRow(), idat.rowinfo.buflen, idat.rowinfo.oX, idat.rowinfo.dX);
                    nread++;
                }
                idat.advanceToNextRow();
                if (nread >= nRows && idat.isDone()) {
                    idat.done();
                    int i = 0;
                    int j = rowOffset;
                    while (i < nRows) {
                        this.imlinesSet.getImageLine(j).endReadFromPngRaw();
                        i++;
                        j += rowStep;
                    }
                    return;
                }
            }
        }
    }

    public void readSkippingAllRows() {
        this.chunkseq.addChunkToSkip("IDAT");
        this.chunkseq.addChunkToSkip(PngChunkFDAT.ID);
        if (this.chunkseq.firstChunksNotYetRead()) {
            readFirstChunks();
        }
        end();
    }

    public void setMaxTotalBytesRead(long maxTotalBytesToRead) {
        this.chunkseq.setMaxTotalBytesRead(maxTotalBytesToRead);
    }

    public void setMaxBytesMetadata(long maxBytesMetadata) {
        this.chunkseq.setMaxBytesMetadata(maxBytesMetadata);
    }

    public void setSkipChunkMaxSize(long skipChunkMaxSize) {
        this.chunkseq.setSkipChunkMaxSize(skipChunkMaxSize);
    }

    public void setChunksToSkip(String... chunksToSkip) {
        this.chunkseq.setChunksToSkip(chunksToSkip);
    }

    public void addChunkToSkip(String chunkToSkip) {
        this.chunkseq.addChunkToSkip(chunkToSkip);
    }

    public void dontSkipChunk(String chunkToSkip) {
        this.chunkseq.dontSkipChunk(chunkToSkip);
    }

    public void setShouldCloseStream(boolean shouldCloseStream) {
        this.streamFeeder.setCloseStream(shouldCloseStream);
    }

    /* JADX WARNING: Removed duplicated region for block: B:9:0x0028 A[Catch:{ all -> 0x003e }, LOOP:0: B:9:0x0028->B:12:0x0038, LOOP_START] */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public void end() {
        /*
            r2 = this;
            ar.com.hjg.pngj.ChunkSeqReaderPng r0 = r2.chunkseq     // Catch:{ all -> 0x003e }
            boolean r0 = r0.firstChunksNotYetRead()     // Catch:{ all -> 0x003e }
            if (r0 == 0) goto L_0x000b
            r2.readFirstChunks()     // Catch:{ all -> 0x003e }
        L_0x000b:
            ar.com.hjg.pngj.ChunkSeqReaderPng r0 = r2.chunkseq     // Catch:{ all -> 0x003e }
            ar.com.hjg.pngj.IdatSet r0 = r0.getIdatSet()     // Catch:{ all -> 0x003e }
            if (r0 == 0) goto L_0x0028
            ar.com.hjg.pngj.ChunkSeqReaderPng r0 = r2.chunkseq     // Catch:{ all -> 0x003e }
            ar.com.hjg.pngj.IdatSet r0 = r0.getIdatSet()     // Catch:{ all -> 0x003e }
            boolean r0 = r0.isDone()     // Catch:{ all -> 0x003e }
            if (r0 != 0) goto L_0x0028
            ar.com.hjg.pngj.ChunkSeqReaderPng r0 = r2.chunkseq     // Catch:{ all -> 0x003e }
            ar.com.hjg.pngj.IdatSet r0 = r0.getIdatSet()     // Catch:{ all -> 0x003e }
            r0.done()     // Catch:{ all -> 0x003e }
        L_0x0028:
            ar.com.hjg.pngj.ChunkSeqReaderPng r0 = r2.chunkseq     // Catch:{ all -> 0x003e }
            boolean r0 = r0.isDone()     // Catch:{ all -> 0x003e }
            if (r0 != 0) goto L_0x003a
            ar.com.hjg.pngj.BufferedStreamFeeder r0 = r2.streamFeeder     // Catch:{ all -> 0x003e }
            ar.com.hjg.pngj.ChunkSeqReaderPng r1 = r2.chunkseq     // Catch:{ all -> 0x003e }
            int r0 = r0.feed(r1)     // Catch:{ all -> 0x003e }
            if (r0 > 0) goto L_0x0028
        L_0x003a:
            r2.close()
            return
        L_0x003e:
            r0 = move-exception
            r2.close()
            throw r0
        */
        throw new UnsupportedOperationException("Method not decompiled: ar.com.hjg.pngj.PngReader.end():void");
    }

    public void close() {
        try {
            if (this.chunkseq != null) {
                this.chunkseq.close();
            }
        } catch (Exception e) {
            PngHelperInternal.LOGGER.warning("error closing chunk sequence:" + e.getMessage());
        }
        if (this.streamFeeder != null) {
            this.streamFeeder.close();
        }
    }

    public boolean isInterlaced() {
        return this.interlaced;
    }

    public void setCrcCheckDisabled() {
        this.chunkseq.setCheckCrc(false);
    }

    public ChunkSeqReaderPng getChunkseq() {
        return this.chunkseq;
    }

    /* access modifiers changed from: protected */
    public ChunkSeqReaderPng createChunkSeqReader() {
        return new ChunkSeqReaderPng(false);
    }

    public void prepareSimpleDigestComputation() {
        if (this.idatCrca == null) {
            this.idatCrca = new CRC32();
        } else {
            this.idatCrca.reset();
        }
        if (this.idatCrcb == null) {
            this.idatCrcb = new Adler32();
        } else {
            this.idatCrcb.reset();
        }
        this.imgInfo.updateCrc(this.idatCrca);
        this.idatCrcb.update((byte) this.imgInfo.rows);
    }

    /* access modifiers changed from: package-private */
    public long getSimpleDigest() {
        if (this.idatCrca == null) {
            return 0;
        }
        return this.idatCrca.getValue() ^ (this.idatCrcb.getValue() << 31);
    }

    public String getSimpleDigestHex() {
        return String.format("%016X", new Object[]{Long.valueOf(getSimpleDigest())});
    }

    public String toString() {
        return this.imgInfo.toString() + " interlaced=" + this.interlaced;
    }

    public String toStringCompact() {
        return this.imgInfo.toStringBrief() + (this.interlaced ? "i" : "");
    }

    public ImageInfo getImgInfo() {
        return this.imgInfo;
    }

    public ImageInfo getCurImgInfo() {
        return this.chunkseq.getCurImgInfo();
    }
}
