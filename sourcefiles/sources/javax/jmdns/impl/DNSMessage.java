package javax.jmdns.impl;

import android.support.v7.widget.helper.ItemTouchHelper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import javax.jmdns.impl.constants.DNSConstants;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;

public abstract class DNSMessage {
    public static final boolean MULTICAST = true;
    public static final boolean UNICAST = false;
    protected final List<DNSRecord> _additionals = Collections.synchronizedList(new LinkedList());
    protected final List<DNSRecord> _answers = Collections.synchronizedList(new LinkedList());
    protected final List<DNSRecord> _authoritativeAnswers = Collections.synchronizedList(new LinkedList());
    private int _flags;
    private int _id;
    boolean _multicast;
    protected final List<DNSQuestion> _questions = Collections.synchronizedList(new LinkedList());

    protected DNSMessage(int flags, int id, boolean multicast) {
        this._flags = flags;
        this._id = id;
        this._multicast = multicast;
    }

    public int getId() {
        if (this._multicast) {
            return 0;
        }
        return this._id;
    }

    public void setId(int id) {
        this._id = id;
    }

    public int getFlags() {
        return this._flags;
    }

    public void setFlags(int flags) {
        this._flags = flags;
    }

    public boolean isMulticast() {
        return this._multicast;
    }

    public Collection<? extends DNSQuestion> getQuestions() {
        return this._questions;
    }

    public int getNumberOfQuestions() {
        return getQuestions().size();
    }

    public List<DNSRecord> getAllAnswers() {
        List<DNSRecord> aList = new ArrayList<>(this._answers.size() + this._authoritativeAnswers.size() + this._additionals.size());
        aList.addAll(this._answers);
        aList.addAll(this._authoritativeAnswers);
        aList.addAll(this._additionals);
        return aList;
    }

    public Collection<? extends DNSRecord> getAnswers() {
        return this._answers;
    }

    public int getNumberOfAnswers() {
        return getAnswers().size();
    }

    public Collection<? extends DNSRecord> getAuthorities() {
        return this._authoritativeAnswers;
    }

    public int getNumberOfAuthorities() {
        return getAuthorities().size();
    }

    public Collection<? extends DNSRecord> getAdditionals() {
        return this._additionals;
    }

    public int getNumberOfAdditionals() {
        return getAdditionals().size();
    }

    public boolean isValidResponseCode() {
        return (this._flags & 15) == 0;
    }

    public int getOperationCode() {
        return (this._flags & DNSConstants.FLAGS_OPCODE) >> 11;
    }

    public boolean isTruncated() {
        return (this._flags & 512) != 0;
    }

    public boolean isAuthoritativeAnswer() {
        return (this._flags & 1024) != 0;
    }

    public boolean isQuery() {
        return (this._flags & 32768) == 0;
    }

    public boolean isResponse() {
        return (this._flags & 32768) == 32768;
    }

    public boolean isEmpty() {
        return ((getNumberOfQuestions() + getNumberOfAnswers()) + getNumberOfAuthorities()) + getNumberOfAdditionals() == 0;
    }

    /* access modifiers changed from: package-private */
    public String print() {
        StringBuilder sb = new StringBuilder(ItemTouchHelper.Callback.DEFAULT_DRAG_ANIMATION_DURATION);
        sb.append(toString());
        sb.append(IOUtils.LINE_SEPARATOR_UNIX);
        for (DNSQuestion question : this._questions) {
            sb.append("\tquestion:      ");
            sb.append(question);
            sb.append(IOUtils.LINE_SEPARATOR_UNIX);
        }
        for (DNSRecord answer : this._answers) {
            sb.append("\tanswer:        ");
            sb.append(answer);
            sb.append(IOUtils.LINE_SEPARATOR_UNIX);
        }
        for (DNSRecord answer2 : this._authoritativeAnswers) {
            sb.append("\tauthoritative: ");
            sb.append(answer2);
            sb.append(IOUtils.LINE_SEPARATOR_UNIX);
        }
        for (DNSRecord answer3 : this._additionals) {
            sb.append("\tadditional:    ");
            sb.append(answer3);
            sb.append(IOUtils.LINE_SEPARATOR_UNIX);
        }
        return sb.toString();
    }

    /* access modifiers changed from: protected */
    public String print(byte[] data) {
        char c;
        StringBuilder sb = new StringBuilder(4000);
        int off = 0;
        int len = data.length;
        while (true) {
            if (off >= len) {
                break;
            }
            int n = Math.min(32, len - off);
            if (off < 16) {
                sb.append(' ');
            }
            if (off < 256) {
                sb.append(' ');
            }
            if (off < 4096) {
                sb.append(' ');
            }
            sb.append(Integer.toHexString(off));
            sb.append(':');
            int index = 0;
            while (index < n) {
                if (index % 8 == 0) {
                    sb.append(' ');
                }
                sb.append(Integer.toHexString((data[off + index] & 240) >> 4));
                sb.append(Integer.toHexString((data[off + index] & 15) >> 0));
                index++;
            }
            if (index < 32) {
                for (int i = index; i < 32; i++) {
                    if (i % 8 == 0) {
                        sb.append(' ');
                    }
                    sb.append("  ");
                }
            }
            sb.append("    ");
            for (int index2 = 0; index2 < n; index2++) {
                if (index2 % 8 == 0) {
                    sb.append(' ');
                }
                int ch = data[off + index2] & 255;
                if (ch <= 32 || ch >= 127) {
                    c = FilenameUtils.EXTENSION_SEPARATOR;
                } else {
                    c = (char) ch;
                }
                sb.append(c);
            }
            sb.append(IOUtils.LINE_SEPARATOR_UNIX);
            if (off + 32 >= 2048) {
                sb.append("....\n");
                break;
            }
            off += 32;
        }
        return sb.toString();
    }
}
