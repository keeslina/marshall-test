package ar.com.hjg.pngj;

import android.support.v7.widget.ActivityChooserView;
import java.io.IOException;
import java.io.InputStream;

public class BufferedStreamFeeder {
    private static final int DEFAULTSIZE = 8192;
    private byte[] buf;
    private boolean closeStream;
    private boolean eof;
    private boolean failIfNoFeed;
    private int offset;
    private int pendinglen;
    private InputStream stream;

    public BufferedStreamFeeder(InputStream is) {
        this(is, 8192);
    }

    public BufferedStreamFeeder(InputStream is, int bufsize) {
        this.eof = false;
        this.closeStream = true;
        this.failIfNoFeed = false;
        this.stream = is;
        this.buf = new byte[(bufsize < 1 ? 8192 : bufsize)];
    }

    public InputStream getStream() {
        return this.stream;
    }

    public int feed(IBytesConsumer consumer) {
        return feed(consumer, ActivityChooserView.ActivityChooserViewAdapter.MAX_ACTIVITY_COUNT_UNLIMITED);
    }

    public int feed(IBytesConsumer consumer, int maxbytes) {
        if (this.pendinglen == 0) {
            refillBuffer();
        }
        int tofeed = (maxbytes < 0 || maxbytes >= this.pendinglen) ? this.pendinglen : maxbytes;
        int n = 0;
        if (tofeed > 0 && (n = consumer.consume(this.buf, this.offset, tofeed)) > 0) {
            this.offset += n;
            this.pendinglen -= n;
        }
        if (n >= 1 || !this.failIfNoFeed) {
            return n;
        }
        throw new PngjInputException("Failed to feed bytes (premature ending?)");
    }

    public long feedAll(IBytesConsumer consumer) {
        int n1;
        long n = 0;
        while (hasMoreToFeed() && (n1 = feed(consumer)) >= 1) {
            n += (long) n1;
        }
        return n;
    }

    public boolean feedFixed(IBytesConsumer consumer, int nbytes) {
        int remain = nbytes;
        while (remain > 0) {
            int n = feed(consumer, remain);
            if (n < 1) {
                return false;
            }
            remain -= n;
        }
        return true;
    }

    /* access modifiers changed from: protected */
    public void refillBuffer() {
        if (this.pendinglen <= 0 && !this.eof) {
            try {
                this.offset = 0;
                this.pendinglen = this.stream.read(this.buf);
                if (this.pendinglen < 0) {
                    close();
                }
            } catch (IOException e) {
                throw new PngjInputException((Throwable) e);
            }
        }
    }

    public boolean hasMoreToFeed() {
        if (!this.eof) {
            refillBuffer();
            if (this.pendinglen <= 0) {
                return false;
            }
            return true;
        } else if (this.pendinglen > 0) {
            return true;
        } else {
            return false;
        }
    }

    public void setCloseStream(boolean closeStream2) {
        this.closeStream = closeStream2;
    }

    public void close() {
        this.eof = true;
        this.buf = null;
        this.pendinglen = 0;
        this.offset = 0;
        if (this.stream != null && this.closeStream) {
            try {
                this.stream.close();
            } catch (Exception e) {
            }
        }
        this.stream = null;
    }

    public void setInputStream(InputStream is) {
        this.stream = is;
        this.eof = false;
    }

    public boolean isEof() {
        return this.eof;
    }

    public void setFailIfNoFeed(boolean failIfNoFeed2) {
        this.failIfNoFeed = failIfNoFeed2;
    }
}
