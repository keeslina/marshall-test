package javax.jmdns.impl.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Map;

public class ByteWrangler {
    public static final byte[] EMPTY_TXT = {0};
    public static final int MAX_DATA_LENGTH = 256;
    public static final int MAX_VALUE_LENGTH = 255;
    public static final byte[] NO_VALUE = new byte[0];

    public static void writeUTF(OutputStream out, String str) throws IOException {
        int len = str.length();
        for (int i = 0; i < len; i++) {
            int c = str.charAt(i);
            if (c >= 1 && c <= 127) {
                out.write(c);
            } else if (c > 2047) {
                out.write(((c >> 12) & 15) | 224);
                out.write(((c >> 6) & 63) | 128);
                out.write(((c >> 0) & 63) | 128);
            } else {
                out.write(((c >> 6) & 31) | 192);
                out.write(((c >> 0) & 63) | 128);
            }
        }
    }

    public static String readUTF(byte[] data) {
        return readUTF(data, 0, data.length);
    }

    public static String readUTF(byte[] data, int off, int len) {
        int offset = off;
        StringBuilder sb = new StringBuilder();
        int end = offset + len;
        int offset2 = offset;
        while (offset2 < end) {
            int offset3 = offset2 + 1;
            int ch = data[offset2] & 255;
            switch (ch >> 4) {
                case 0:
                case 1:
                case 2:
                case 3:
                case 4:
                case 5:
                case 6:
                case 7:
                    break;
                case 12:
                case 13:
                    if (offset3 < len) {
                        ch = ((ch & 31) << 6) | (data[offset3] & 63);
                        offset3++;
                        break;
                    } else {
                        return null;
                    }
                case 14:
                    if (offset3 + 2 < len) {
                        int offset4 = offset3 + 1;
                        offset3 = offset4 + 1;
                        ch = ((ch & 15) << 12) | ((data[offset3] & 63) << 6) | (data[offset4] & 63);
                        break;
                    } else {
                        return null;
                    }
                default:
                    if (offset3 + 1 < len) {
                        ch = ((ch & 63) << 4) | (data[offset3] & 15);
                        offset3++;
                        break;
                    } else {
                        return null;
                    }
            }
            sb.append((char) ch);
            offset2 = offset3;
        }
        int i = offset2;
        return sb.toString();
    }

    public static void readProperties(Map<String, byte[]> properties, byte[] textBytes) throws Exception {
        if (textBytes != null) {
            int off = 0;
            while (off < textBytes.length) {
                int off2 = off + 1;
                int len = textBytes[off] & 255;
                if (len == 0 || off2 + len > textBytes.length) {
                    properties.clear();
                    return;
                }
                int i = 0;
                while (i < len && textBytes[off2 + i] != 61) {
                    i++;
                }
                String name = readUTF(textBytes, off2, i);
                if (name == null) {
                    properties.clear();
                    return;
                }
                if (i == len) {
                    properties.put(name, NO_VALUE);
                } else {
                    int i2 = i + 1;
                    byte[] value = new byte[(len - i2)];
                    System.arraycopy(textBytes, off2 + i2, value, 0, len - i2);
                    properties.put(name, value);
                }
                off = off2 + len;
            }
        }
    }

    public static byte[] textFromProperties(Map<String, ?> props) {
        byte[] text = null;
        if (props != null) {
            try {
                ByteArrayOutputStream out = new ByteArrayOutputStream(256);
                for (Map.Entry<String, ?> entry : props.entrySet()) {
                    String key = entry.getKey();
                    Object val = entry.getValue();
                    ByteArrayOutputStream out2 = new ByteArrayOutputStream(100);
                    writeUTF(out2, key);
                    if (val != null) {
                        if (val instanceof String) {
                            out2.write(61);
                            writeUTF(out2, (String) val);
                        } else if (val instanceof byte[]) {
                            byte[] bval = (byte[]) val;
                            if (bval.length > 0) {
                                out2.write(61);
                                out2.write(bval, 0, bval.length);
                            } else {
                                val = null;
                            }
                        } else {
                            throw new IllegalArgumentException("Invalid property value: " + val);
                        }
                    }
                    byte[] data = out2.toByteArray();
                    if (data.length > 255) {
                        throw new IOException("Cannot have individual values larger that 255 chars. Offending value: " + key + (val != null ? "" : "=" + val));
                    }
                    out.write((byte) data.length);
                    out.write(data, 0, data.length);
                }
                text = out.toByteArray();
            } catch (IOException e) {
                throw new RuntimeException("unexpected exception: " + e);
            }
        }
        return (text == null || text.length <= 0) ? EMPTY_TXT : text;
    }

    public static byte[] encodeText(String text) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(256);
        ByteArrayOutputStream out2 = new ByteArrayOutputStream(100);
        writeUTF(out2, text);
        byte[] data = out2.toByteArray();
        if (data.length > 255) {
            throw new IOException("Cannot have individual values larger that 255 chars. Offending value: " + text);
        }
        out.write((byte) data.length);
        out.write(data, 0, data.length);
        byte[] encodedText = out.toByteArray();
        return encodedText.length > 0 ? encodedText : EMPTY_TXT;
    }
}
