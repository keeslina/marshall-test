package com.github.sahasbhop.apngview;

import android.content.Context;
import android.net.Uri;
import android.view.View;
import android.widget.ImageView;
import com.github.sahasbhop.apngview.assist.ApngImageDownloader;
import com.github.sahasbhop.apngview.assist.ApngImageLoaderCallback;
import com.github.sahasbhop.apngview.assist.ApngImageLoadingListener;
import com.github.sahasbhop.apngview.assist.PngImageLoader;
import com.nostra13.universalimageloader.cache.memory.impl.LruMemoryCache;
import com.nostra13.universalimageloader.core.DisplayImageOptions;
import com.nostra13.universalimageloader.core.ImageLoader;
import com.nostra13.universalimageloader.core.ImageLoaderConfiguration;
import com.nostra13.universalimageloader.core.listener.ImageLoadingListener;

public class ApngImageLoader extends ImageLoader {
    public static boolean enableDebugLog = false;
    public static boolean enableVerboseLog = false;
    private static ApngImageLoader singleton;
    private Context context;

    public static ApngImageLoader getInstance() {
        if (singleton == null) {
            synchronized (ApngImageLoader.class) {
                if (singleton == null) {
                    singleton = new ApngImageLoader();
                }
            }
        }
        return singleton;
    }

    protected ApngImageLoader() {
    }

    public void init(Context context2) {
        init(context2, (ImageLoaderConfiguration) null, (ImageLoaderConfiguration) null);
    }

    public void init(Context context2, ImageLoaderConfiguration commonImageLoaderConfiguration, ImageLoaderConfiguration apngComponentImageLoaderConfiguration) {
        this.context = context2.getApplicationContext();
        if (commonImageLoaderConfiguration == null) {
            commonImageLoaderConfiguration = getDefaultCommonImageLoaderConfiguration();
        }
        if (apngComponentImageLoaderConfiguration == null) {
            apngComponentImageLoaderConfiguration = getDefaultApngComponentImageLoaderConfiguration(this.context);
        }
        PngImageLoader.getInstance().init(commonImageLoaderConfiguration);
        super.init(apngComponentImageLoaderConfiguration);
    }

    public void setEnableVerboseLog(boolean enableVerboseLog2) {
        enableVerboseLog = enableVerboseLog2;
    }

    public void setEnableDebugLog(boolean enableDebugLog2) {
        enableDebugLog = enableDebugLog2;
    }

    public void displayImage(String uri, ImageView imageView) {
        displayApng(uri, imageView, (ApngConfig) null);
    }

    public void displayImage(String uri, ImageView imageView, DisplayImageOptions options) {
        displayApng(uri, imageView, options, (ApngConfig) null);
    }

    public void displayApng(String uri, ImageView imageView, ApngConfig config) {
        super.displayImage(uri, imageView, (ImageLoadingListener) new ApngImageLoadingListener(this.context, Uri.parse(uri), getAutoPlayHandler(config)));
    }

    public void displayApng(String uri, ImageView imageView, DisplayImageOptions options, ApngConfig config) {
        super.displayImage(uri, imageView, options, (ImageLoadingListener) new ApngImageLoadingListener(this.context, Uri.parse(uri), getAutoPlayHandler(config)));
    }

    private ImageLoaderConfiguration getDefaultApngComponentImageLoaderConfiguration(Context context2) {
        return new ImageLoaderConfiguration.Builder(context2).memoryCache(new LruMemoryCache(2097152)).memoryCacheSize(2097152).diskCacheSize(52428800).diskCacheFileCount(100).imageDownloader(new ApngImageDownloader(context2)).defaultDisplayImageOptions(new DisplayImageOptions.Builder().cacheInMemory(false).cacheOnDisk(true).build()).build();
    }

    private ImageLoaderConfiguration getDefaultCommonImageLoaderConfiguration() {
        return new ImageLoaderConfiguration.Builder(this.context).memoryCache(new LruMemoryCache(2097152)).memoryCacheSize(2097152).diskCacheSize(52428800).diskCacheFileCount(100).build();
    }

    private ApngImageLoaderCallback getAutoPlayHandler(final ApngConfig config) {
        if (config == null || !config.autoPlay) {
            return null;
        }
        return new ApngImageLoaderCallback() {
            public void onLoadFinish(boolean success, String imageUri, View view) {
                ApngDrawable apngDrawable;
                if (success && (apngDrawable = ApngDrawable.getFromView(view)) != null) {
                    if (config.numPlays > 0) {
                        apngDrawable.setNumPlays(config.numPlays);
                    }
                    apngDrawable.start();
                }
            }
        };
    }

    public static class ApngConfig {
        public boolean autoPlay = false;
        public int numPlays = 0;

        public ApngConfig(int numPlays2, boolean autoPlay2) {
            this.numPlays = numPlays2;
            this.autoPlay = autoPlay2;
        }
    }
}
