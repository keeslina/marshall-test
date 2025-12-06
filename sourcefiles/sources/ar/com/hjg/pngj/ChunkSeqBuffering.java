package ar.com.hjg.pngj;

public class ChunkSeqBuffering extends ChunkSeqReader {
    protected boolean checkCrc = true;

    /* access modifiers changed from: protected */
    public boolean isIdatKind(String id) {
        return false;
    }

    /* access modifiers changed from: protected */
    public boolean shouldCheckCrc(int len, String id) {
        return this.checkCrc;
    }

    public void setCheckCrc(boolean checkCrc2) {
        this.checkCrc = checkCrc2;
    }
}
