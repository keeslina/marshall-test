package org.xbill.DNS;

import android.support.v7.widget.ActivityChooserView;
import java.util.HashMap;

class Mnemonic {
    static final int CASE_LOWER = 3;
    static final int CASE_SENSITIVE = 1;
    static final int CASE_UPPER = 2;
    private static Integer[] cachedInts = new Integer[64];
    private String description;
    private int max = ActivityChooserView.ActivityChooserViewAdapter.MAX_ACTIVITY_COUNT_UNLIMITED;
    private boolean numericok;
    private String prefix;
    private HashMap strings = new HashMap();
    private HashMap values = new HashMap();
    private int wordcase;

    static {
        for (int i = 0; i < cachedInts.length; i++) {
            cachedInts[i] = new Integer(i);
        }
    }

    public Mnemonic(String description2, int wordcase2) {
        this.description = description2;
        this.wordcase = wordcase2;
    }

    public void setMaximum(int max2) {
        this.max = max2;
    }

    public void setPrefix(String prefix2) {
        this.prefix = sanitize(prefix2);
    }

    public void setNumericAllowed(boolean numeric) {
        this.numericok = numeric;
    }

    public static Integer toInteger(int val) {
        if (val < 0 || val >= cachedInts.length) {
            return new Integer(val);
        }
        return cachedInts[val];
    }

    public void check(int val) {
        if (val < 0 || val > this.max) {
            throw new IllegalArgumentException(new StringBuffer().append(this.description).append(" ").append(val).append("is out of range").toString());
        }
    }

    private String sanitize(String str) {
        if (this.wordcase == 2) {
            return str.toUpperCase();
        }
        if (this.wordcase == 3) {
            return str.toLowerCase();
        }
        return str;
    }

    private int parseNumeric(String s) {
        try {
            int val = Integer.parseInt(s);
            if (val < 0 || val > this.max) {
                return -1;
            }
            return val;
        } catch (NumberFormatException e) {
        }
    }

    public void add(int val, String str) {
        check(val);
        Integer value = toInteger(val);
        String str2 = sanitize(str);
        this.strings.put(str2, value);
        this.values.put(value, str2);
    }

    public void addAlias(int val, String str) {
        check(val);
        Integer value = toInteger(val);
        this.strings.put(sanitize(str), value);
    }

    public void addAll(Mnemonic source) {
        if (this.wordcase != source.wordcase) {
            throw new IllegalArgumentException(new StringBuffer().append(source.description).append(": wordcases do not match").toString());
        }
        this.strings.putAll(source.strings);
        this.values.putAll(source.values);
    }

    public String getText(int val) {
        check(val);
        String str = (String) this.values.get(toInteger(val));
        if (str != null) {
            return str;
        }
        String str2 = Integer.toString(val);
        return this.prefix != null ? new StringBuffer().append(this.prefix).append(str2).toString() : str2;
    }

    public int getValue(String str) {
        int val;
        String str2 = sanitize(str);
        Integer value = (Integer) this.strings.get(str2);
        if (value != null) {
            return value.intValue();
        }
        if (this.prefix != null && str2.startsWith(this.prefix) && (val = parseNumeric(str2.substring(this.prefix.length()))) >= 0) {
            return val;
        }
        if (this.numericok) {
            return parseNumeric(str2);
        }
        return -1;
    }
}
