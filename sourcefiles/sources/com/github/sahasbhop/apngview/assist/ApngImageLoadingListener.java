package com.github.sahasbhop.apngview.assist;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.view.View;
import android.widget.ImageView;
import com.github.sahasbhop.apngview.ApngDrawable;
import com.github.sahasbhop.apngview.ApngImageLoader;
import com.github.sahasbhop.apngview.R;
import com.github.sahasbhop.flog.FLog;
import com.nostra13.universalimageloader.core.assist.FailReason;
import com.nostra13.universalimageloader.core.listener.ImageLoadingListener;
import com.nostra13.universalimageloader.utils.DiskCacheUtils;
import com.nostra13.universalimageloader.utils.MemoryCacheUtils;
import java.io.File;

public class ApngImageLoadingListener implements ImageLoadingListener {
    private ApngImageLoaderCallback callback;
    private Context context;
    private Uri uri;

    public ApngImageLoadingListener(Context context2, Uri uri2, ApngImageLoaderCallback callback2) {
        this.context = context2;
        this.uri = uri2;
        this.callback = callback2;
    }

    public void onLoadingStarted(String imageUri, View view) {
        if (view != null) {
            view.setTag(R.id.tag_image, this.uri.toString());
        }
    }

    public void onLoadingComplete(String imageUri, View view, Bitmap loadedImage) {
        if (view != null) {
            Object tag = view.getTag(R.id.tag_image);
            if (ApngImageLoader.enableDebugLog) {
                FLog.d("tag: %s", tag);
            }
            if (tag != null && (tag instanceof String)) {
                String actualUri = tag.toString();
                File pngFile = AssistUtil.getCopiedFile(this.context, actualUri);
                if (pngFile == null) {
                    if (ApngImageLoader.enableDebugLog) {
                        FLog.w("Can't locate the file!!! %s", actualUri);
                    }
                } else if (!pngFile.exists()) {
                    if (ApngImageLoader.enableDebugLog) {
                        FLog.d("Clear cache and reload", new Object[0]);
                    }
                    MemoryCacheUtils.removeFromCache(actualUri, ApngImageLoader.getInstance().getMemoryCache());
                    DiskCacheUtils.removeFromCache(actualUri, ApngImageLoader.getInstance().getDiskCache());
                    ApngImageLoader.getInstance().displayImage(actualUri, (ImageView) view, (ImageLoadingListener) this);
                } else if (AssistUtil.isApng(pngFile)) {
                    if (ApngImageLoader.enableDebugLog) {
                        FLog.d("Setup apng drawable", new Object[0]);
                    }
                    ((ImageView) view).setImageDrawable(new ApngDrawable(this.context, loadedImage, Uri.fromFile(pngFile)));
                } else {
                    ((ImageView) view).setImageBitmap(loadedImage);
                }
            }
            if (shouldForward()) {
                this.callback.onLoadFinish(true, imageUri, view);
            }
        }
    }

    public void onLoadingCancelled(String imageUri, View view) {
        if (view != null) {
            Object tag = view.getTag(R.id.tag_image);
            if (ApngImageLoader.enableDebugLog) {
                FLog.d("tag: %s", tag);
            }
            view.setTag(R.id.tag_image, (Object) null);
            if (shouldForward()) {
                this.callback.onLoadFinish(false, imageUri, view);
            }
        }
    }

    public void onLoadingFailed(String imageUri, View view, FailReason failReason) {
        if (view != null) {
            Object tag = view.getTag(R.id.tag_image);
            if (ApngImageLoader.enableDebugLog) {
                FLog.d("tag: %s", tag);
            }
            view.setTag(R.id.tag_image, (Object) null);
            if (shouldForward()) {
                this.callback.onLoadFinish(false, imageUri, view);
            }
        }
    }

    private boolean shouldForward() {
        return this.callback != null;
    }
}
