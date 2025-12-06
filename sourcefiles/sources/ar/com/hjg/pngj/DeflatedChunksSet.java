package ar.com.hjg.pngj;

import java.util.zip.Inflater;

public class DeflatedChunksSet {
    private boolean callbackMode;
    int chunkNum;
    public final String chunkid;
    private DeflatedChunkReader curChunk;
    int firstChunqSeqNum;
    private Inflater inf;
    private final boolean infOwn;
    private long nBytesIn;
    private long nBytesOut;
    protected byte[] row;
    private int rowfilled;
    private int rowlen;
    private int rown;
    State state;

    private enum State {
        WAITING_FOR_INPUT,
        ROW_READY,
        WORK_DONE,
        TERMINATED;

        public boolean isDone() {
            return this == WORK_DONE || this == TERMINATED;
        }

        public boolean isTerminated() {
            return this == TERMINATED;
        }
    }

    public DeflatedChunksSet(String chunkid2, int initialRowLen, int maxRowLen, Inflater inflater, byte[] buffer) {
        this.state = State.WAITING_FOR_INPUT;
        this.callbackMode = true;
        this.nBytesIn = 0;
        this.nBytesOut = 0;
        this.chunkNum = -1;
        this.firstChunqSeqNum = -1;
        this.chunkid = chunkid2;
        this.rowlen = initialRowLen;
        if (initialRowLen < 1 || maxRowLen < initialRowLen) {
            throw new PngjException("bad inital row len " + initialRowLen);
        }
        if (inflater != null) {
            this.inf = inflater;
            this.infOwn = false;
        } else {
            this.inf = new Inflater();
            this.infOwn = true;
        }
        this.row = (buffer == null || buffer.length < initialRowLen) ? new byte[maxRowLen] : buffer;
        this.rown = -1;
        this.state = State.WAITING_FOR_INPUT;
        try {
            prepareForNextRow(initialRowLen);
        } catch (RuntimeException e) {
            close();
            throw e;
        }
    }

    public DeflatedChunksSet(String chunkid2, int initialRowLen, int maxRowLen) {
        this(chunkid2, initialRowLen, maxRowLen, (Inflater) null, (byte[]) null);
    }

    /* access modifiers changed from: protected */
    public void appendNewChunk(DeflatedChunkReader cr) {
        if (!this.chunkid.equals(cr.getChunkRaw().id)) {
            throw new PngjInputException("Bad chunk inside IdatSet, id:" + cr.getChunkRaw().id + ", expected:" + this.chunkid);
        }
        this.curChunk = cr;
        this.chunkNum++;
        if (this.firstChunqSeqNum >= 0) {
            cr.setSeqNumExpected(this.chunkNum + this.firstChunqSeqNum);
        }
    }

    /* access modifiers changed from: protected */
    public void processBytes(byte[] buf, int off, int len) {
        this.nBytesIn += (long) len;
        if (len >= 1 && !this.state.isDone()) {
            if (this.state == State.ROW_READY) {
                throw new PngjInputException("this should only be called if waitingForMoreInput");
            } else if (this.inf.needsDictionary() || !this.inf.needsInput()) {
                throw new RuntimeException("should not happen");
            } else {
                this.inf.setInput(buf, off, len);
                if (isCallbackMode()) {
                    while (inflateData()) {
                        prepareForNextRow(processRowCallback());
                        if (isDone()) {
                            processDoneCallback();
                        }
                    }
                    return;
                }
                inflateData();
            }
        }
    }

    /* JADX WARNING: No exception handlers in catch block: Catch:{  } */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    private boolean inflateData() {
        /*
            r9 = this;
            r3 = 0
            ar.com.hjg.pngj.DeflatedChunksSet$State r4 = r9.state     // Catch:{ RuntimeException -> 0x000f }
            ar.com.hjg.pngj.DeflatedChunksSet$State r5 = ar.com.hjg.pngj.DeflatedChunksSet.State.ROW_READY     // Catch:{ RuntimeException -> 0x000f }
            if (r4 != r5) goto L_0x0014
            ar.com.hjg.pngj.PngjException r3 = new ar.com.hjg.pngj.PngjException     // Catch:{ RuntimeException -> 0x000f }
            java.lang.String r4 = "invalid state"
            r3.<init>((java.lang.String) r4)     // Catch:{ RuntimeException -> 0x000f }
            throw r3     // Catch:{ RuntimeException -> 0x000f }
        L_0x000f:
            r0 = move-exception
            r9.close()
            throw r0
        L_0x0014:
            ar.com.hjg.pngj.DeflatedChunksSet$State r4 = r9.state     // Catch:{ RuntimeException -> 0x000f }
            boolean r4 = r4.isDone()     // Catch:{ RuntimeException -> 0x000f }
            if (r4 == 0) goto L_0x001d
        L_0x001c:
            return r3
        L_0x001d:
            r2 = 0
            byte[] r4 = r9.row     // Catch:{ RuntimeException -> 0x000f }
            if (r4 == 0) goto L_0x0029
            byte[] r4 = r9.row     // Catch:{ RuntimeException -> 0x000f }
            int r4 = r4.length     // Catch:{ RuntimeException -> 0x000f }
            int r5 = r9.rowlen     // Catch:{ RuntimeException -> 0x000f }
            if (r4 >= r5) goto L_0x002f
        L_0x0029:
            int r4 = r9.rowlen     // Catch:{ RuntimeException -> 0x000f }
            byte[] r4 = new byte[r4]     // Catch:{ RuntimeException -> 0x000f }
            r9.row = r4     // Catch:{ RuntimeException -> 0x000f }
        L_0x002f:
            int r4 = r9.rowfilled     // Catch:{ RuntimeException -> 0x000f }
            int r5 = r9.rowlen     // Catch:{ RuntimeException -> 0x000f }
            if (r4 >= r5) goto L_0x0057
            java.util.zip.Inflater r4 = r9.inf     // Catch:{ RuntimeException -> 0x000f }
            boolean r4 = r4.finished()     // Catch:{ RuntimeException -> 0x000f }
            if (r4 != 0) goto L_0x0057
            java.util.zip.Inflater r4 = r9.inf     // Catch:{ DataFormatException -> 0x006d }
            byte[] r5 = r9.row     // Catch:{ DataFormatException -> 0x006d }
            int r6 = r9.rowfilled     // Catch:{ DataFormatException -> 0x006d }
            int r7 = r9.rowlen     // Catch:{ DataFormatException -> 0x006d }
            int r8 = r9.rowfilled     // Catch:{ DataFormatException -> 0x006d }
            int r7 = r7 - r8
            int r2 = r4.inflate(r5, r6, r7)     // Catch:{ DataFormatException -> 0x006d }
            int r4 = r9.rowfilled     // Catch:{ RuntimeException -> 0x000f }
            int r4 = r4 + r2
            r9.rowfilled = r4     // Catch:{ RuntimeException -> 0x000f }
            long r4 = r9.nBytesOut     // Catch:{ RuntimeException -> 0x000f }
            long r6 = (long) r2     // Catch:{ RuntimeException -> 0x000f }
            long r4 = r4 + r6
            r9.nBytesOut = r4     // Catch:{ RuntimeException -> 0x000f }
        L_0x0057:
            r1 = 0
            int r4 = r9.rowfilled     // Catch:{ RuntimeException -> 0x000f }
            int r5 = r9.rowlen     // Catch:{ RuntimeException -> 0x000f }
            if (r4 != r5) goto L_0x0076
            ar.com.hjg.pngj.DeflatedChunksSet$State r1 = ar.com.hjg.pngj.DeflatedChunksSet.State.ROW_READY     // Catch:{ RuntimeException -> 0x000f }
        L_0x0060:
            r9.state = r1     // Catch:{ RuntimeException -> 0x000f }
            ar.com.hjg.pngj.DeflatedChunksSet$State r4 = r9.state     // Catch:{ RuntimeException -> 0x000f }
            ar.com.hjg.pngj.DeflatedChunksSet$State r5 = ar.com.hjg.pngj.DeflatedChunksSet.State.ROW_READY     // Catch:{ RuntimeException -> 0x000f }
            if (r4 != r5) goto L_0x001c
            r9.preProcessRow()     // Catch:{ RuntimeException -> 0x000f }
            r3 = 1
            goto L_0x001c
        L_0x006d:
            r0 = move-exception
            ar.com.hjg.pngj.PngjInputException r3 = new ar.com.hjg.pngj.PngjInputException     // Catch:{ RuntimeException -> 0x000f }
            java.lang.String r4 = "error decompressing zlib stream "
            r3.<init>(r4, r0)     // Catch:{ RuntimeException -> 0x000f }
            throw r3     // Catch:{ RuntimeException -> 0x000f }
        L_0x0076:
            java.util.zip.Inflater r4 = r9.inf     // Catch:{ RuntimeException -> 0x000f }
            boolean r4 = r4.finished()     // Catch:{ RuntimeException -> 0x000f }
            if (r4 != 0) goto L_0x0081
            ar.com.hjg.pngj.DeflatedChunksSet$State r1 = ar.com.hjg.pngj.DeflatedChunksSet.State.WAITING_FOR_INPUT     // Catch:{ RuntimeException -> 0x000f }
            goto L_0x0060
        L_0x0081:
            int r4 = r9.rowfilled     // Catch:{ RuntimeException -> 0x000f }
            if (r4 <= 0) goto L_0x0088
            ar.com.hjg.pngj.DeflatedChunksSet$State r1 = ar.com.hjg.pngj.DeflatedChunksSet.State.ROW_READY     // Catch:{ RuntimeException -> 0x000f }
            goto L_0x0060
        L_0x0088:
            ar.com.hjg.pngj.DeflatedChunksSet$State r1 = ar.com.hjg.pngj.DeflatedChunksSet.State.WORK_DONE     // Catch:{ RuntimeException -> 0x000f }
            goto L_0x0060
        */
        throw new UnsupportedOperationException("Method not decompiled: ar.com.hjg.pngj.DeflatedChunksSet.inflateData():boolean");
    }

    /* access modifiers changed from: protected */
    public void preProcessRow() {
    }

    /* access modifiers changed from: protected */
    public int processRowCallback() {
        throw new PngjInputException("not implemented");
    }

    /* access modifiers changed from: protected */
    public void processDoneCallback() {
    }

    public byte[] getInflatedRow() {
        return this.row;
    }

    public void prepareForNextRow(int len) {
        this.rowfilled = 0;
        this.rown++;
        if (len < 1) {
            this.rowlen = 0;
            done();
        } else if (this.inf.finished()) {
            this.rowlen = 0;
            done();
        } else {
            this.state = State.WAITING_FOR_INPUT;
            this.rowlen = len;
            if (!this.callbackMode) {
                inflateData();
            }
        }
    }

    public boolean isWaitingForMoreInput() {
        return this.state == State.WAITING_FOR_INPUT;
    }

    public boolean isRowReady() {
        return this.state == State.ROW_READY;
    }

    public boolean isDone() {
        return this.state.isDone();
    }

    public boolean isTerminated() {
        return this.state.isTerminated();
    }

    public boolean ackNextChunkId(String id) {
        if (this.state.isTerminated()) {
            return false;
        }
        if (id.equals(this.chunkid)) {
            return true;
        }
        if (allowOtherChunksInBetween(id)) {
            return true;
        }
        if (!this.state.isDone()) {
            throw new PngjInputException("Unexpected chunk " + id + " while " + this.chunkid + " set is not done");
        } else if (isTerminated()) {
            return false;
        } else {
            terminate();
            return false;
        }
    }

    /* access modifiers changed from: protected */
    public void terminate() {
        close();
    }

    public void close() {
        try {
            if (!this.state.isTerminated()) {
                this.state = State.TERMINATED;
            }
            if (this.infOwn && this.inf != null) {
                this.inf.end();
                this.inf = null;
            }
        } catch (Exception e) {
        }
    }

    public void done() {
        if (!isDone()) {
            this.state = State.WORK_DONE;
        }
    }

    public int getRowLen() {
        return this.rowlen;
    }

    public int getRowFilled() {
        return this.rowfilled;
    }

    public int getRown() {
        return this.rown;
    }

    public boolean allowOtherChunksInBetween(String id) {
        return false;
    }

    public boolean isCallbackMode() {
        return this.callbackMode;
    }

    public void setCallbackMode(boolean callbackMode2) {
        this.callbackMode = callbackMode2;
    }

    public long getBytesIn() {
        return this.nBytesIn;
    }

    public long getBytesOut() {
        return this.nBytesOut;
    }

    public String toString() {
        return new StringBuilder("idatSet : " + this.curChunk.getChunkRaw().id + " state=" + this.state + " rows=" + this.rown + " bytes=" + this.nBytesIn + "/" + this.nBytesOut).toString();
    }
}
