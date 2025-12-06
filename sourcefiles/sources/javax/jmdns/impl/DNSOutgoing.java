package javax.jmdns.impl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;
import javax.jmdns.impl.constants.DNSConstants;

public final class DNSOutgoing extends DNSMessage {
    private static final int HEADER_SIZE = 12;
    public static boolean USE_DOMAIN_NAME_COMPRESSION = true;
    private final MessageOutputStream _additionalsAnswersBytes;
    private final MessageOutputStream _answersBytes;
    private final MessageOutputStream _authoritativeAnswersBytes;
    private InetSocketAddress _destination;
    private int _maxUDPPayload;
    Map<String, Integer> _names;
    private final MessageOutputStream _questionsBytes;

    public static class MessageOutputStream extends ByteArrayOutputStream {
        private final int _offset;
        private final DNSOutgoing _out;

        MessageOutputStream(int size, DNSOutgoing out) {
            this(size, out, 0);
        }

        MessageOutputStream(int size, DNSOutgoing out, int offset) {
            super(size);
            this._out = out;
            this._offset = offset;
        }

        /* access modifiers changed from: package-private */
        public void writeByte(int value) {
            write(value & 255);
        }

        /* access modifiers changed from: package-private */
        public void writeBytes(String str, int off, int len) {
            for (int i = 0; i < len; i++) {
                writeByte(str.charAt(off + i));
            }
        }

        /* access modifiers changed from: package-private */
        public void writeBytes(byte[] data) {
            if (data != null) {
                writeBytes(data, 0, data.length);
            }
        }

        /* access modifiers changed from: package-private */
        public void writeBytes(byte[] data, int off, int len) {
            for (int i = 0; i < len; i++) {
                writeByte(data[off + i]);
            }
        }

        /* access modifiers changed from: package-private */
        public void writeShort(int value) {
            writeByte(value >> 8);
            writeByte(value);
        }

        /* access modifiers changed from: package-private */
        public void writeInt(int value) {
            writeShort(value >> 16);
            writeShort(value);
        }

        /* access modifiers changed from: package-private */
        public void writeUTF(String str, int off, int len) {
            int utflen = 0;
            for (int i = 0; i < len; i++) {
                int ch = str.charAt(off + i);
                if (ch >= 1 && ch <= 127) {
                    utflen++;
                } else if (ch > 2047) {
                    utflen += 3;
                } else {
                    utflen += 2;
                }
            }
            writeByte(utflen);
            for (int i2 = 0; i2 < len; i2++) {
                int ch2 = str.charAt(off + i2);
                if (ch2 >= 1 && ch2 <= 127) {
                    writeByte(ch2);
                } else if (ch2 > 2047) {
                    writeByte(((ch2 >> 12) & 15) | 224);
                    writeByte(((ch2 >> 6) & 63) | 128);
                    writeByte(((ch2 >> 0) & 63) | 128);
                } else {
                    writeByte(((ch2 >> 6) & 31) | 192);
                    writeByte(((ch2 >> 0) & 63) | 128);
                }
            }
        }

        /* access modifiers changed from: package-private */
        public void writeName(String name) {
            writeName(name, true);
        }

        /* access modifiers changed from: package-private */
        public void writeName(String name, boolean useCompression) {
            String aName = name;
            while (true) {
                int n = aName.indexOf(46);
                if (n < 0) {
                    n = aName.length();
                }
                if (n <= 0) {
                    writeByte(0);
                    return;
                }
                String label = aName.substring(0, n);
                if (!useCompression || !DNSOutgoing.USE_DOMAIN_NAME_COMPRESSION) {
                    writeUTF(label, 0, label.length());
                } else {
                    Integer offset = this._out._names.get(aName);
                    if (offset != null) {
                        int val = offset.intValue();
                        writeByte((val >> 8) | 192);
                        writeByte(val & 255);
                        return;
                    }
                    this._out._names.put(aName, Integer.valueOf(size() + this._offset));
                    writeUTF(label, 0, label.length());
                }
                aName = aName.substring(n);
                if (aName.startsWith(".")) {
                    aName = aName.substring(1);
                }
            }
        }

        /* access modifiers changed from: package-private */
        public void writeQuestion(DNSQuestion question) {
            writeName(question.getName());
            writeShort(question.getRecordType().indexValue());
            writeShort(question.getRecordClass().indexValue());
        }

        /* access modifiers changed from: package-private */
        public void writeRecord(DNSRecord rec, long now) {
            int i;
            writeName(rec.getName());
            writeShort(rec.getRecordType().indexValue());
            int indexValue = rec.getRecordClass().indexValue();
            if (!rec.isUnique() || !this._out.isMulticast()) {
                i = 0;
            } else {
                i = 32768;
            }
            writeShort(i | indexValue);
            writeInt(now == 0 ? rec.getTTL() : rec.getRemainingTTL(now));
            MessageOutputStream record = new MessageOutputStream(512, this._out, this._offset + size() + 2);
            rec.write(record);
            byte[] byteArray = record.toByteArray();
            writeShort(byteArray.length);
            write(byteArray, 0, byteArray.length);
        }
    }

    public DNSOutgoing(int flags) {
        this(flags, true, DNSConstants.MAX_MSG_TYPICAL);
    }

    public DNSOutgoing(int flags, boolean multicast) {
        this(flags, multicast, DNSConstants.MAX_MSG_TYPICAL);
    }

    public DNSOutgoing(int flags, boolean multicast, int senderUDPPayload) {
        super(flags, 0, multicast);
        this._names = new HashMap();
        this._maxUDPPayload = senderUDPPayload > 0 ? senderUDPPayload : DNSConstants.MAX_MSG_TYPICAL;
        this._questionsBytes = new MessageOutputStream(senderUDPPayload, this);
        this._answersBytes = new MessageOutputStream(senderUDPPayload, this);
        this._authoritativeAnswersBytes = new MessageOutputStream(senderUDPPayload, this);
        this._additionalsAnswersBytes = new MessageOutputStream(senderUDPPayload, this);
    }

    public InetSocketAddress getDestination() {
        return this._destination;
    }

    public void setDestination(InetSocketAddress destination) {
        this._destination = destination;
    }

    public int availableSpace() {
        return ((((this._maxUDPPayload - 12) - this._questionsBytes.size()) - this._answersBytes.size()) - this._authoritativeAnswersBytes.size()) - this._additionalsAnswersBytes.size();
    }

    public void addQuestion(DNSQuestion rec) throws IOException {
        MessageOutputStream record = new MessageOutputStream(512, this);
        record.writeQuestion(rec);
        byte[] byteArray = record.toByteArray();
        record.close();
        if (byteArray.length < availableSpace()) {
            this._questions.add(rec);
            this._questionsBytes.write(byteArray, 0, byteArray.length);
            return;
        }
        throw new IOException("message full");
    }

    public void addAnswer(DNSIncoming in, DNSRecord rec) throws IOException {
        if (in == null || !rec.suppressedBy(in)) {
            addAnswer(rec, 0);
        }
    }

    public void addAnswer(DNSRecord rec, long now) throws IOException {
        if (rec == null) {
            return;
        }
        if (now == 0 || !rec.isExpired(now)) {
            MessageOutputStream record = new MessageOutputStream(512, this);
            record.writeRecord(rec, now);
            byte[] byteArray = record.toByteArray();
            record.close();
            if (byteArray.length < availableSpace()) {
                this._answers.add(rec);
                this._answersBytes.write(byteArray, 0, byteArray.length);
                return;
            }
            throw new IOException("message full");
        }
    }

    public void addAuthorativeAnswer(DNSRecord rec) throws IOException {
        MessageOutputStream record = new MessageOutputStream(512, this);
        record.writeRecord(rec, 0);
        byte[] byteArray = record.toByteArray();
        record.close();
        if (byteArray.length < availableSpace()) {
            this._authoritativeAnswers.add(rec);
            this._authoritativeAnswersBytes.write(byteArray, 0, byteArray.length);
            return;
        }
        throw new IOException("message full");
    }

    public void addAdditionalAnswer(DNSIncoming in, DNSRecord rec) throws IOException {
        MessageOutputStream record = new MessageOutputStream(512, this);
        record.writeRecord(rec, 0);
        byte[] byteArray = record.toByteArray();
        record.close();
        if (byteArray.length < availableSpace()) {
            this._additionals.add(rec);
            this._additionalsAnswersBytes.write(byteArray, 0, byteArray.length);
            return;
        }
        throw new IOException("message full");
    }

    public byte[] data() {
        long now = System.currentTimeMillis();
        this._names.clear();
        MessageOutputStream message = new MessageOutputStream(this._maxUDPPayload, this);
        message.writeShort(this._multicast ? 0 : getId());
        message.writeShort(getFlags());
        message.writeShort(getNumberOfQuestions());
        message.writeShort(getNumberOfAnswers());
        message.writeShort(getNumberOfAuthorities());
        message.writeShort(getNumberOfAdditionals());
        for (DNSQuestion question : this._questions) {
            message.writeQuestion(question);
        }
        for (DNSRecord record : this._answers) {
            message.writeRecord(record, now);
        }
        for (DNSRecord record2 : this._authoritativeAnswers) {
            message.writeRecord(record2, now);
        }
        for (DNSRecord record3 : this._additionals) {
            message.writeRecord(record3, now);
        }
        byte[] result = message.toByteArray();
        try {
            message.close();
        } catch (IOException e) {
        }
        return result;
    }

    /* access modifiers changed from: package-private */
    public String print(boolean dump) {
        StringBuilder sb = new StringBuilder();
        sb.append(print());
        if (dump) {
            sb.append(print(data()));
        }
        return sb.toString();
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(isQuery() ? "dns[query:" : "dns[response:");
        sb.append(" id=0x");
        sb.append(Integer.toHexString(getId()));
        if (getFlags() != 0) {
            sb.append(", flags=0x");
            sb.append(Integer.toHexString(getFlags()));
            if (isResponse()) {
                sb.append(":r");
            }
            if (isAuthoritativeAnswer()) {
                sb.append(":aa");
            }
            if (isTruncated()) {
                sb.append(":tc");
            }
        }
        if (getNumberOfQuestions() > 0) {
            sb.append(", questions=");
            sb.append(getNumberOfQuestions());
        }
        if (getNumberOfAnswers() > 0) {
            sb.append(", answers=");
            sb.append(getNumberOfAnswers());
        }
        if (getNumberOfAuthorities() > 0) {
            sb.append(", authorities=");
            sb.append(getNumberOfAuthorities());
        }
        if (getNumberOfAdditionals() > 0) {
            sb.append(", additionals=");
            sb.append(getNumberOfAdditionals());
        }
        if (getNumberOfQuestions() > 0) {
            sb.append("\nquestions:");
            for (DNSQuestion question : this._questions) {
                sb.append("\n\t");
                sb.append(question);
            }
        }
        if (getNumberOfAnswers() > 0) {
            sb.append("\nanswers:");
            for (DNSRecord record : this._answers) {
                sb.append("\n\t");
                sb.append(record);
            }
        }
        if (getNumberOfAuthorities() > 0) {
            sb.append("\nauthorities:");
            for (DNSRecord record2 : this._authoritativeAnswers) {
                sb.append("\n\t");
                sb.append(record2);
            }
        }
        if (getNumberOfAdditionals() > 0) {
            sb.append("\nadditionals:");
            for (DNSRecord record3 : this._additionals) {
                sb.append("\n\t");
                sb.append(record3);
            }
        }
        sb.append("\nnames=");
        sb.append(this._names);
        sb.append("]");
        return sb.toString();
    }

    public int getMaxUDPPayload() {
        return this._maxUDPPayload;
    }
}
