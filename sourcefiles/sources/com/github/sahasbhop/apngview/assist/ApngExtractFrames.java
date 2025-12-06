package com.github.sahasbhop.apngview.assist;

import ar.com.hjg.pngj.ChunkReader;
import ar.com.hjg.pngj.ChunkSeqReaderPng;
import ar.com.hjg.pngj.ImageInfo;
import ar.com.hjg.pngj.PngHelperInternal;
import ar.com.hjg.pngj.PngReader;
import ar.com.hjg.pngj.PngjException;
import ar.com.hjg.pngj.chunks.ChunkHelper;
import ar.com.hjg.pngj.chunks.ChunkRaw;
import ar.com.hjg.pngj.chunks.PngChunk;
import ar.com.hjg.pngj.chunks.PngChunkACTL;
import ar.com.hjg.pngj.chunks.PngChunkFCTL;
import ar.com.hjg.pngj.chunks.PngChunkFDAT;
import ar.com.hjg.pngj.chunks.PngChunkIEND;
import ar.com.hjg.pngj.chunks.PngChunkIHDR;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Locale;
import org.apache.commons.io.FilenameUtils;

public class ApngExtractFrames {

    static class PngReaderBuffered extends PngReader {
        File dest;
        FileOutputStream fo = null;
        int frameIndex = -1;
        ImageInfo frameInfo;
        private File orig;

        public PngReaderBuffered(File file) {
            super(file);
            this.orig = file;
        }

        /* access modifiers changed from: protected */
        public ChunkSeqReaderPng createChunkSeqReader() {
            return new ChunkSeqReaderPng(false) {
                public boolean shouldSkipContent(int len, String id) {
                    return false;
                }

                /* access modifiers changed from: protected */
                public boolean isIdatKind(String id) {
                    return false;
                }

                /* access modifiers changed from: protected */
                public void postProcessChunk(ChunkReader chunkR) {
                    super.postProcessChunk(chunkR);
                    try {
                        String id = chunkR.getChunkRaw().id;
                        PngChunk lastChunk = this.chunksList.getChunks().get(this.chunksList.getChunks().size() - 1);
                        if (id.equals(PngChunkFCTL.ID)) {
                            PngReaderBuffered.this.frameIndex++;
                            PngReaderBuffered.this.frameInfo = ((PngChunkFCTL) lastChunk).getEquivImageInfo();
                            PngReaderBuffered.this.startNewFile();
                        }
                        if (id.equals(PngChunkFDAT.ID) || id.equals("IDAT")) {
                            if (!id.equals("IDAT")) {
                                ChunkRaw crawi = new ChunkRaw(chunkR.getChunkRaw().len - 4, ChunkHelper.b_IDAT, true);
                                System.arraycopy(chunkR.getChunkRaw().data, 4, crawi.data, 0, crawi.data.length);
                                crawi.writeChunk(PngReaderBuffered.this.fo);
                            } else if (PngReaderBuffered.this.fo != null) {
                                chunkR.getChunkRaw().writeChunk(PngReaderBuffered.this.fo);
                            }
                            chunkR.getChunkRaw().data = null;
                        }
                        if (id.equals("IEND") && PngReaderBuffered.this.fo != null) {
                            PngReaderBuffered.this.endFile();
                        }
                    } catch (Exception e) {
                        throw new PngjException((Throwable) e);
                    }
                }
            };
        }

        /* access modifiers changed from: private */
        public void startNewFile() throws Exception {
            if (this.fo != null) {
                endFile();
            }
            this.dest = createOutputName();
            this.fo = new FileOutputStream(this.dest);
            this.fo.write(PngHelperInternal.getPngIdSignature());
            new PngChunkIHDR(this.frameInfo).createRawChunk().writeChunk(this.fo);
            for (PngChunk chunk : getChunksList(false).getChunks()) {
                String id = chunk.id;
                if (!id.equals("IHDR") && !id.equals(PngChunkFCTL.ID) && !id.equals(PngChunkACTL.ID)) {
                    if (!id.equals("IDAT")) {
                        chunk.getRaw().writeChunk(this.fo);
                    } else {
                        return;
                    }
                }
            }
        }

        /* access modifiers changed from: private */
        public void endFile() throws IOException {
            new PngChunkIEND((ImageInfo) null).createRawChunk().writeChunk(this.fo);
            this.fo.close();
            this.fo = null;
        }

        private File createOutputName() {
            return new File(this.orig.getParent(), ApngExtractFrames.getFileName(this.orig, this.frameIndex));
        }
    }

    public static String getFileName(File sourceFile, int frameIndex) {
        String filename = sourceFile.getName();
        String baseName = FilenameUtils.getBaseName(filename);
        String extension = FilenameUtils.getExtension(filename);
        return String.format(Locale.ENGLISH, "%s_%03d.%s", new Object[]{baseName, Integer.valueOf(frameIndex), extension});
    }

    public static int process(File orig) {
        PngReaderBuffered pngr = new PngReaderBuffered(orig);
        pngr.end();
        return pngr.frameIndex + 1;
    }
}
