package javax.jmdns.impl.constants;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public enum DNSRecordClass {
    CLASS_UNKNOWN("?", 0),
    CLASS_IN("in", 1),
    CLASS_CS("cs", 2),
    CLASS_CH("ch", 3),
    CLASS_HS("hs", 4),
    CLASS_NONE("none", 254),
    CLASS_ANY("any", 255);
    
    public static final int CLASS_MASK = 32767;
    public static final int CLASS_UNIQUE = 32768;
    public static final boolean NOT_UNIQUE = false;
    public static final boolean UNIQUE = true;
    private static Logger logger;
    private final String _externalName;
    private final int _index;

    static {
        logger = LoggerFactory.getLogger(DNSRecordClass.class.getName());
    }

    private DNSRecordClass(String name, int index) {
        this._externalName = name;
        this._index = index;
    }

    public String externalName() {
        return this._externalName;
    }

    public int indexValue() {
        return this._index;
    }

    public boolean isUnique(int index) {
        return (this == CLASS_UNKNOWN || (32768 & index) == 0) ? false : true;
    }

    public static DNSRecordClass classForName(String name) {
        if (name != null) {
            String aName = name.toLowerCase();
            for (DNSRecordClass aClass : values()) {
                if (aClass._externalName.equals(aName)) {
                    return aClass;
                }
            }
        }
        logger.warn("Could not find record class for name: {}", (Object) name);
        return CLASS_UNKNOWN;
    }

    public static DNSRecordClass classForIndex(int index) {
        int maskedIndex = index & CLASS_MASK;
        for (DNSRecordClass aClass : values()) {
            if (aClass._index == maskedIndex) {
                return aClass;
            }
        }
        logger.warn("Could not find record class for index: {}", (Object) Integer.valueOf(index));
        return CLASS_UNKNOWN;
    }

    public String toString() {
        return name() + " index " + indexValue();
    }
}
