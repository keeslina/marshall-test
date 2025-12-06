package ar.com.hjg.pngj;

import ar.com.hjg.pngj.pixels.PixelsWriter;
import ar.com.hjg.pngj.pixels.PixelsWriterMultiple;
import java.io.File;
import java.io.OutputStream;

public class PngWriterHc extends PngWriter {
    public PngWriterHc(File file, ImageInfo imgInfo, boolean allowoverwrite) {
        super(file, imgInfo, allowoverwrite);
        setFilterType(FilterType.FILTER_SUPER_ADAPTIVE);
    }

    public PngWriterHc(File file, ImageInfo imgInfo) {
        super(file, imgInfo);
    }

    public PngWriterHc(OutputStream outputStream, ImageInfo imgInfo) {
        super(outputStream, imgInfo);
    }

    /* access modifiers changed from: protected */
    public PixelsWriter createPixelsWriter(ImageInfo imginfo) {
        return new PixelsWriterMultiple(imginfo);
    }

    public PixelsWriterMultiple getPixelWriterMultiple() {
        return (PixelsWriterMultiple) this.pixelsWriter;
    }
}
