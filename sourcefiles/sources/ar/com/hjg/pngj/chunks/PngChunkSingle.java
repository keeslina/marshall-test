package ar.com.hjg.pngj.chunks;

import ar.com.hjg.pngj.ImageInfo;

public abstract class PngChunkSingle extends PngChunk {
    protected PngChunkSingle(String id, ImageInfo imgInfo) {
        super(id, imgInfo);
    }

    public final boolean allowsMultiple() {
        return false;
    }

    public int hashCode() {
        return (this.id == null ? 0 : this.id.hashCode()) + 31;
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        PngChunkSingle other = (PngChunkSingle) obj;
        if (this.id == null) {
            if (other.id != null) {
                return false;
            }
            return true;
        } else if (!this.id.equals(other.id)) {
            return false;
        } else {
            return true;
        }
    }
}
