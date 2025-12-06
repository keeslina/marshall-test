package ar.com.hjg.pngj;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

final class PngHelperInternal2 {
    PngHelperInternal2() {
    }

    static OutputStream ostreamFromFile(File f, boolean allowoverwrite) {
        if (!f.exists() || allowoverwrite) {
            try {
                return new FileOutputStream(f);
            } catch (Exception e) {
                throw new PngjInputException("Could not open for write" + f, e);
            }
        } else {
            throw new PngjOutputException("File already exists: " + f);
        }
    }
}
