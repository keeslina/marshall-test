package ar.com.hjg.pngj.chunks;

import ar.com.hjg.pngj.ImageInfo;
import ar.com.hjg.pngj.PngjExceptionInternal;
import java.io.OutputStream;

public abstract class PngChunk {
    protected int chunkGroup = -1;
    public final boolean crit;
    public final String id;
    protected final ImageInfo imgInfo;
    private boolean priority = false;
    public final boolean pub;
    protected ChunkRaw raw;
    public final boolean safe;

    /* access modifiers changed from: protected */
    public abstract boolean allowsMultiple();

    public abstract ChunkRaw createRawChunk();

    public abstract ChunkOrderingConstraint getOrderingConstraint();

    /* access modifiers changed from: protected */
    public abstract void parseFromRaw(ChunkRaw chunkRaw);

    public enum ChunkOrderingConstraint {
        NONE,
        BEFORE_PLTE_AND_IDAT,
        AFTER_PLTE_BEFORE_IDAT,
        AFTER_PLTE_BEFORE_IDAT_PLTE_REQUIRED,
        BEFORE_IDAT,
        AFTER_IDAT,
        NA;

        public boolean mustGoBeforePLTE() {
            return this == BEFORE_PLTE_AND_IDAT;
        }

        public boolean mustGoBeforeIDAT() {
            return this == BEFORE_IDAT || this == BEFORE_PLTE_AND_IDAT || this == AFTER_PLTE_BEFORE_IDAT;
        }

        public boolean mustGoAfterPLTE() {
            return this == AFTER_PLTE_BEFORE_IDAT || this == AFTER_PLTE_BEFORE_IDAT_PLTE_REQUIRED;
        }

        public boolean mustGoAfterIDAT() {
            return this == AFTER_IDAT;
        }

        public boolean isOk(int currentChunkGroup, boolean hasplte) {
            if (this == NONE) {
                return true;
            }
            if (this == BEFORE_IDAT) {
                if (currentChunkGroup >= 4) {
                    return false;
                }
                return true;
            } else if (this == BEFORE_PLTE_AND_IDAT) {
                if (currentChunkGroup >= 2) {
                    return false;
                }
                return true;
            } else if (this == AFTER_PLTE_BEFORE_IDAT) {
                if (hasplte) {
                    if (currentChunkGroup >= 4) {
                        return false;
                    }
                    return true;
                } else if (currentChunkGroup >= 4 || currentChunkGroup <= 2) {
                    return false;
                } else {
                    return true;
                }
            } else if (this != AFTER_IDAT) {
                return false;
            } else {
                if (currentChunkGroup <= 4) {
                    return false;
                }
                return true;
            }
        }
    }

    public PngChunk(String id2, ImageInfo imgInfo2) {
        this.id = id2;
        this.imgInfo = imgInfo2;
        this.crit = ChunkHelper.isCritical(id2);
        this.pub = ChunkHelper.isPublic(id2);
        this.safe = ChunkHelper.isSafeToCopy(id2);
    }

    /* access modifiers changed from: protected */
    public final ChunkRaw createEmptyChunk(int len, boolean alloc) {
        return new ChunkRaw(len, ChunkHelper.toBytes(this.id), alloc);
    }

    public final int getChunkGroup() {
        return this.chunkGroup;
    }

    /* access modifiers changed from: package-private */
    public final void setChunkGroup(int chunkGroup2) {
        this.chunkGroup = chunkGroup2;
    }

    public boolean hasPriority() {
        return this.priority;
    }

    public void setPriority(boolean priority2) {
        this.priority = priority2;
    }

    /* access modifiers changed from: package-private */
    public final void write(OutputStream os) {
        if (this.raw == null || this.raw.data == null) {
            this.raw = createRawChunk();
        }
        if (this.raw == null) {
            throw new PngjExceptionInternal("null chunk ! creation failed for " + this);
        }
        this.raw.writeChunk(os);
    }

    public ChunkRaw getRaw() {
        return this.raw;
    }

    /* access modifiers changed from: package-private */
    public void setRaw(ChunkRaw raw2) {
        this.raw = raw2;
    }

    public int getLen() {
        if (this.raw != null) {
            return this.raw.len;
        }
        return -1;
    }

    public long getOffset() {
        if (this.raw != null) {
            return this.raw.getOffset();
        }
        return -1;
    }

    public void invalidateRawData() {
        this.raw = null;
    }

    public String toString() {
        return "chunk id= " + this.id + " (len=" + getLen() + " offset=" + getOffset() + ")";
    }
}
