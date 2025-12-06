package ar.com.hjg.pngj;

import ar.com.hjg.pngj.chunks.PngChunk;
import ar.com.hjg.pngj.chunks.PngChunkACTL;
import ar.com.hjg.pngj.chunks.PngChunkFCTL;
import ar.com.hjg.pngj.chunks.PngChunkFDAT;
import java.io.File;
import java.io.InputStream;
import java.util.List;

public class PngReaderApng extends PngReaderByte {
    protected PngChunkACTL actlChunk;
    private Boolean apngKind = null;
    /* access modifiers changed from: private */
    public PngChunkFCTL fctlChunk;
    private boolean firsIdatApngFrame = false;
    protected int frameNum = -1;

    public PngReaderApng(File file) {
        super(file);
        dontSkipChunk(PngChunkFCTL.ID);
    }

    public PngReaderApng(InputStream inputStream) {
        super(inputStream);
        dontSkipChunk(PngChunkFCTL.ID);
    }

    public boolean isApng() {
        boolean z;
        boolean z2 = true;
        if (this.apngKind == null) {
            this.actlChunk = (PngChunkACTL) getChunksList().getById1(PngChunkACTL.ID);
            if (this.actlChunk != null) {
                z = true;
            } else {
                z = false;
            }
            this.apngKind = Boolean.valueOf(z);
            if (this.fctlChunk == null) {
                z2 = false;
            }
            this.firsIdatApngFrame = z2;
        }
        return this.apngKind.booleanValue();
    }

    /* JADX WARNING: Removed duplicated region for block: B:24:0x006a A[LOOP:1: B:24:0x006a->B:29:0x0086, LOOP_START] */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public void advanceToFrame(int r5) {
        /*
            r4 = this;
            r1 = 1
            r2 = 0
            int r0 = r4.frameNum
            if (r5 >= r0) goto L_0x000e
            ar.com.hjg.pngj.PngjInputException r0 = new ar.com.hjg.pngj.PngjInputException
            java.lang.String r1 = "Cannot go backwards"
            r0.<init>((java.lang.String) r1)
            throw r0
        L_0x000e:
            int r0 = r4.getApngNumFrames()
            if (r5 < r0) goto L_0x002d
            ar.com.hjg.pngj.PngjInputException r0 = new ar.com.hjg.pngj.PngjInputException
            java.lang.StringBuilder r1 = new java.lang.StringBuilder
            r1.<init>()
            java.lang.String r2 = "Frame out of range "
            java.lang.StringBuilder r1 = r1.append(r2)
            java.lang.StringBuilder r1 = r1.append(r5)
            java.lang.String r1 = r1.toString()
            r0.<init>((java.lang.String) r1)
            throw r0
        L_0x002d:
            int r0 = r4.frameNum
            if (r5 <= r0) goto L_0x0056
            java.lang.String r0 = "IDAT"
            r4.addChunkToSkip(r0)
            java.lang.String r0 = "fdAT"
            r4.addChunkToSkip(r0)
        L_0x003b:
            int r0 = r4.frameNum
            if (r0 >= r5) goto L_0x0089
            r0 = r1
        L_0x0040:
            ar.com.hjg.pngj.ChunkSeqReaderPng r3 = r4.chunkseq
            boolean r3 = r3.isDone()
            if (r3 != 0) goto L_0x008b
            r3 = r1
        L_0x0049:
            r0 = r0 & r3
            if (r0 == 0) goto L_0x0056
            ar.com.hjg.pngj.BufferedStreamFeeder r0 = r4.streamFeeder
            ar.com.hjg.pngj.ChunkSeqReaderPng r3 = r4.chunkseq
            int r0 = r0.feed(r3)
            if (r0 > 0) goto L_0x003b
        L_0x0056:
            int r0 = r4.frameNum
            if (r5 != r0) goto L_0x008d
            java.lang.String r0 = "IDAT"
            r4.dontSkipChunk(r0)
            java.lang.String r0 = "fdAT"
            r4.dontSkipChunk(r0)
            r0 = -1
            r4.rowNum = r0
            r0 = 0
            r4.imlinesSet = r0
        L_0x006a:
            ar.com.hjg.pngj.ChunkSeqReaderPng r0 = r4.chunkseq
            boolean r0 = r0.isDone()
            if (r0 != 0) goto L_0x0088
            ar.com.hjg.pngj.ChunkSeqReaderPng r0 = r4.chunkseq
            ar.com.hjg.pngj.ChunkReader r0 = r0.getCurChunkReader()
            boolean r0 = r0.isFromDeflatedSet()
            if (r0 != 0) goto L_0x0088
            ar.com.hjg.pngj.BufferedStreamFeeder r0 = r4.streamFeeder
            ar.com.hjg.pngj.ChunkSeqReaderPng r1 = r4.chunkseq
            int r0 = r0.feed(r1)
            if (r0 > 0) goto L_0x006a
        L_0x0088:
            return
        L_0x0089:
            r0 = r2
            goto L_0x0040
        L_0x008b:
            r3 = r2
            goto L_0x0049
        L_0x008d:
            ar.com.hjg.pngj.PngjInputException r0 = new ar.com.hjg.pngj.PngjInputException
            java.lang.StringBuilder r1 = new java.lang.StringBuilder
            r1.<init>()
            java.lang.String r2 = "unexpected error seeking from frame "
            java.lang.StringBuilder r1 = r1.append(r2)
            java.lang.StringBuilder r1 = r1.append(r5)
            java.lang.String r1 = r1.toString()
            r0.<init>((java.lang.String) r1)
            throw r0
        */
        throw new UnsupportedOperationException("Method not decompiled: ar.com.hjg.pngj.PngReaderApng.advanceToFrame(int):void");
    }

    public boolean hasExtraStillImage() {
        return isApng() && !this.firsIdatApngFrame;
    }

    public int getApngNumFrames() {
        if (isApng()) {
            return this.actlChunk.getNumFrames();
        }
        return 0;
    }

    public int getApngNumPlays() {
        if (isApng()) {
            return this.actlChunk.getNumPlays();
        }
        return -1;
    }

    public IImageLine readRow() {
        return super.readRow();
    }

    public boolean hasMoreRows() {
        return super.hasMoreRows();
    }

    public IImageLine readRow(int nrow) {
        return super.readRow(nrow);
    }

    public IImageLineSet<? extends IImageLine> readRows() {
        return super.readRows();
    }

    public IImageLineSet<? extends IImageLine> readRows(int nRows, int rowOffset, int rowStep) {
        return super.readRows(nRows, rowOffset, rowStep);
    }

    public void readSkippingAllRows() {
        super.readSkippingAllRows();
    }

    /* access modifiers changed from: protected */
    public ChunkSeqReaderPng createChunkSeqReader() {
        return new ChunkSeqReaderPng(false) {
            public boolean shouldSkipContent(int len, String id) {
                return super.shouldSkipContent(len, id);
            }

            /* access modifiers changed from: protected */
            public boolean isIdatKind(String id) {
                return id.equals("IDAT") || id.equals(PngChunkFDAT.ID);
            }

            /* access modifiers changed from: protected */
            public DeflatedChunksSet createIdatSet(String id) {
                IdatSet ids = new IdatSet(id, getCurImgInfo(), this.deinterlacer);
                ids.setCallbackMode(this.callbackMode);
                return ids;
            }

            /* access modifiers changed from: protected */
            public void startNewChunk(int len, String id, long offset) {
                super.startNewChunk(len, id, offset);
            }

            /* access modifiers changed from: protected */
            public void postProcessChunk(ChunkReader chunkR) {
                super.postProcessChunk(chunkR);
                if (chunkR.getChunkRaw().id.equals(PngChunkFCTL.ID)) {
                    PngReaderApng.this.frameNum++;
                    List<PngChunk> chunkslist = PngReaderApng.this.chunkseq.getChunks();
                    PngChunkFCTL unused = PngReaderApng.this.fctlChunk = (PngChunkFCTL) chunkslist.get(chunkslist.size() - 1);
                    if (chunkR.getChunkRaw().getOffset() != PngReaderApng.this.fctlChunk.getRaw().getOffset()) {
                        throw new PngjInputException("something went wrong");
                    }
                    PngReaderApng.this.getChunkseq().updateCurImgInfo(PngReaderApng.this.fctlChunk.getEquivImageInfo());
                }
            }

            /* access modifiers changed from: protected */
            public boolean countChunkTypeAsAncillary(String id) {
                return super.countChunkTypeAsAncillary(id) && !id.equals(Boolean.valueOf(id.equals(PngChunkFDAT.ID)));
            }
        };
    }

    public int getFrameNum() {
        return this.frameNum;
    }

    public void end() {
        super.end();
    }

    public PngChunkFCTL getFctl() {
        return this.fctlChunk;
    }
}
