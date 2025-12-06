package com.github.sahasbhop.apngview;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.view.View;
import android.widget.ImageView;
import com.github.sahasbhop.flog.FLog;
import com.nostra13.universalimageloader.core.assist.FailReason;
import com.nostra13.universalimageloader.core.listener.ImageLoadingListener;
import com.nostra13.universalimageloader.utils.DiskCacheUtils;
import com.nostra13.universalimageloader.utils.MemoryCacheUtils;
import java.io.File;

public class ApngImageLoadingListener implements ImageLoadingListener {
    private Context mContext;
    private Uri mUri;

    public ApngImageLoadingListener(Context context, Uri uri) {
        this.mContext = context;
        this.mUri = uri;
    }

    public void onLoadingStarted(String imageUri, View view) {
        view.setTag(this.mUri.toString());
    }

    public void onLoadingComplete(String imageUri, View view, Bitmap loadedImage) {
        Object tag = view.getTag();
        FLog.d("tag: %s", tag);
        if (tag != null && (tag instanceof String)) {
            String actualUri = tag.toString();
            File pngFile = ApngHelper.getCopiedFile(this.mContext, actualUri);
            if (pngFile == null) {
                FLog.w("Can't locate the file!!! %s", actualUri);
            } else if (!pngFile.exists()) {
                FLog.d("Clear cache and reload", new Object[0]);
                MemoryCacheUtils.removeFromCache(actualUri, ApngImageLoader.getInstance().getMemoryCache());
                DiskCacheUtils.removeFromCache(actualUri, ApngImageLoader.getInstance().getDiskCache());
                ApngImageLoader.getInstance().displayImage(actualUri, (ImageView) view, (ImageLoadingListener) this);
            } else if (ApngHelper.isApng(pngFile)) {
                FLog.d("Setup apng drawable", new Object[0]);
                ((ImageView) view).setImageDrawable(new ApngDrawable(this.mContext, loadedImage, Uri.fromFile(pngFile)));
            } else {
                ((ImageView) view).setImageBitmap(loadedImage);
            }
        }
    }

    public void onLoadingCancelled(String imageUri, View view) {
        FLog.d("tag: %s", view.getTag());
        view.setTag((Object) null);
    }

    public void onLoadingFailed(String imageUri, View view, FailReason failReason) {
        FLog.d("tag: %s", view.getTag());
        view.setTag((Object) null);
    }
}
