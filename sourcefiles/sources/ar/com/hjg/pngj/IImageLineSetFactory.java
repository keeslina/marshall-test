package ar.com.hjg.pngj;

import ar.com.hjg.pngj.IImageLine;

public interface IImageLineSetFactory<T extends IImageLine> {
    IImageLineSet<T> create(ImageInfo imageInfo, boolean z, int i, int i2, int i3);
}
