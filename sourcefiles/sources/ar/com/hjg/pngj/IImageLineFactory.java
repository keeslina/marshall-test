package ar.com.hjg.pngj;

import ar.com.hjg.pngj.IImageLine;

public interface IImageLineFactory<T extends IImageLine> {
    T createImageLine(ImageInfo imageInfo);
}
