package android.databinding;

public class DynamicUtil {
    public static int safeUnbox(Integer boxed) {
        if (boxed == null) {
            return 0;
        }
        return boxed.intValue();
    }

    public static long safeUnbox(Long boxed) {
        if (boxed == null) {
            return 0;
        }
        return boxed.longValue();
    }

    public static short safeUnbox(Short boxed) {
        if (boxed == null) {
            return 0;
        }
        return boxed.shortValue();
    }

    public static byte safeUnbox(Byte boxed) {
        if (boxed == null) {
            return 0;
        }
        return boxed.byteValue();
    }

    public static char safeUnbox(Character boxed) {
        if (boxed == null) {
            return 0;
        }
        return boxed.charValue();
    }

    public static double safeUnbox(Double boxed) {
        if (boxed == null) {
            return 0.0d;
        }
        return boxed.doubleValue();
    }

    public static float safeUnbox(Float boxed) {
        if (boxed == null) {
            return 0.0f;
        }
        return boxed.floatValue();
    }

    public static boolean safeUnbox(Boolean boxed) {
        if (boxed == null) {
            return false;
        }
        return boxed.booleanValue();
    }
}
