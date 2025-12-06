package com.apps_lib.multiroom.presets.ir;

import android.util.Base64;
import com.apps_lib.multiroom.presets.IBlobEncoder;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.io.UnsupportedEncodingException;

public class BlobEncoder implements IBlobEncoder {
    public String encodeToString(byte[] dataToEncode) {
        return Base64.encodeToString(dataToEncode, 2);
    }

    public String encodeToString(String stringToEncode) {
        byte[] data = new byte[0];
        try {
            data = stringToEncode.concat("\u0000").getBytes("UTF-8");
        } catch (UnsupportedEncodingException e) {
            ThrowableExtension.printStackTrace(e);
        }
        return encodeToString(data);
    }
}
