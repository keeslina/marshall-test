package com.github.sahasbhop.apngview;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.SystemClock;
import android.view.View;
import android.widget.ImageView;
import ar.com.hjg.pngj.PngReaderApng;
import ar.com.hjg.pngj.chunks.PngChunk;
import ar.com.hjg.pngj.chunks.PngChunkACTL;
import ar.com.hjg.pngj.chunks.PngChunkFCTL;
import com.github.sahasbhop.apngview.assist.ApngExtractFrames;
import com.github.sahasbhop.apngview.assist.AssistUtil;
import com.github.sahasbhop.apngview.assist.PngImageLoader;
import com.github.sahasbhop.flog.FLog;
import com.nostra13.universalimageloader.core.DisplayImageOptions;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.io.FileUtils;

public class ApngDrawable extends Drawable implements Animatable, Runnable {
    private static final float DELAY_FACTOR = 1000.0f;
    private Bitmap baseBitmap;
    private File baseFile;
    private int baseHeight;
    private int baseWidth;
    private Bitmap[] bitmapArray;
    private int currentFrame = -1;
    private int currentLoop = 0;
    private DisplayImageOptions displayImageOptions;
    private ArrayList<PngChunkFCTL> fctlArrayList = new ArrayList<>();
    private PngImageLoader imageLoader;
    private boolean isPrepared = false;
    private boolean isRunning = false;
    private float mScaling = 0.0f;
    private int numFrames;
    private int numPlays;
    private Paint paint = new Paint();
    private final Uri sourceUri;
    private String workingPath;

    public interface ApngCallback {
        void onStart();

        void onStop();
    }

    public ApngDrawable(Context context, Bitmap bitmap, Uri uri) {
        this.paint.setAntiAlias(true);
        this.displayImageOptions = new DisplayImageOptions.Builder().cacheInMemory(false).cacheOnDisk(true).build();
        this.workingPath = AssistUtil.getWorkingDir(context).getPath();
        this.sourceUri = uri;
        this.imageLoader = PngImageLoader.getInstance();
        this.baseBitmap = bitmap;
        this.baseWidth = bitmap.getWidth();
        this.baseHeight = bitmap.getHeight();
        if (ApngImageLoader.enableDebugLog) {
            FLog.d("Uri: %s", this.sourceUri);
        }
        if (ApngImageLoader.enableDebugLog) {
            FLog.d("Bitmap size: %dx%d", Integer.valueOf(this.baseWidth), Integer.valueOf(this.baseHeight));
        }
    }

    public static ApngDrawable getFromView(View view) {
        if (view == null || !(view instanceof ImageView)) {
            return null;
        }
        Drawable drawable = ((ImageView) view).getDrawable();
        if (drawable == null || !(drawable instanceof ApngDrawable)) {
            return null;
        }
        return (ApngDrawable) drawable;
    }

    public int getNumPlays() {
        return this.numPlays;
    }

    public void setNumPlays(int numPlays2) {
        this.numPlays = numPlays2;
    }

    public int getNumFrames() {
        return this.numFrames;
    }

    public void start() {
        if (!isRunning()) {
            this.isRunning = true;
            this.currentFrame = 0;
            if (!this.isPrepared) {
                if (ApngImageLoader.enableVerboseLog) {
                    FLog.v("Prepare", new Object[0]);
                }
                prepare();
            }
            if (this.isPrepared) {
                if (ApngImageLoader.enableVerboseLog) {
                    FLog.v("Run", new Object[0]);
                }
                run();
                return;
            }
            stop();
        }
    }

    public void stop() {
        if (isRunning()) {
            this.currentLoop = 0;
            unscheduleSelf(this);
            this.isRunning = false;
        }
    }

    public boolean isRunning() {
        return this.isRunning;
    }

    public void run() {
        if (this.currentFrame < 0) {
            this.currentFrame = 0;
        } else if (this.currentFrame > this.fctlArrayList.size() - 1) {
            this.currentFrame = 0;
        }
        PngChunkFCTL pngChunk = this.fctlArrayList.get(this.currentFrame);
        scheduleSelf(this, SystemClock.uptimeMillis() + ((long) Math.round((((float) pngChunk.getDelayNum()) * DELAY_FACTOR) / ((float) pngChunk.getDelayDen()))));
        invalidateSelf();
    }

    public void draw(Canvas canvas) {
        if (ApngImageLoader.enableVerboseLog) {
            FLog.v("Current frame: %d", Integer.valueOf(this.currentFrame));
        }
        if (this.currentFrame <= 0) {
            drawBaseBitmap(canvas);
        } else {
            drawAnimateBitmap(canvas, this.currentFrame);
        }
        if (this.numPlays > 0 && this.currentLoop >= this.numPlays) {
            stop();
        }
        if (this.numPlays > 0 && this.currentFrame == this.numFrames - 1) {
            this.currentLoop++;
            if (ApngImageLoader.enableVerboseLog) {
                FLog.v("Loop count: %d/%d", Integer.valueOf(this.currentLoop), Integer.valueOf(this.numPlays));
            }
        }
        this.currentFrame++;
    }

    public void setAlpha(int alpha) {
        this.paint.setAlpha(alpha);
    }

    public void setColorFilter(ColorFilter cf) {
        this.paint.setColorFilter(cf);
    }

    public int getOpacity() {
        return -3;
    }

    public void recycleBitmaps() {
        if (this.bitmapArray != null) {
            for (int i = 1; i < this.bitmapArray.length; i++) {
                if (this.bitmapArray[i] != null) {
                    this.bitmapArray[i].recycle();
                    this.bitmapArray[i] = null;
                }
            }
        }
    }

    private void readApngInformation(File baseFile2) {
        PngReaderApng reader = new PngReaderApng(baseFile2);
        reader.end();
        List<PngChunk> pngChunks = reader.getChunksList().getChunks();
        for (int i = 0; i < pngChunks.size(); i++) {
            PngChunk chunk = pngChunks.get(i);
            if (chunk instanceof PngChunkACTL) {
                this.numFrames = ((PngChunkACTL) chunk).getNumFrames();
                if (ApngImageLoader.enableDebugLog) {
                    FLog.d("numFrames: %d", Integer.valueOf(this.numFrames));
                }
                if (this.numPlays <= 0) {
                    this.numPlays = ((PngChunkACTL) chunk).getNumPlays();
                    if (ApngImageLoader.enableDebugLog) {
                        FLog.d("numPlays: %d (media info)", Integer.valueOf(this.numPlays));
                    }
                } else if (ApngImageLoader.enableDebugLog) {
                    FLog.d("numPlays: %d (user defined)", Integer.valueOf(this.numPlays));
                }
            } else if (chunk instanceof PngChunkFCTL) {
                this.fctlArrayList.add((PngChunkFCTL) chunk);
            }
        }
        this.bitmapArray = new Bitmap[this.fctlArrayList.size()];
    }

    private void drawBaseBitmap(Canvas canvas) {
        if (this.mScaling == 0.0f) {
            int width = canvas.getWidth();
            int height = canvas.getHeight();
            if (ApngImageLoader.enableVerboseLog) {
                FLog.v("Canvas: %dx%d", Integer.valueOf(width), Integer.valueOf(height));
            }
            float scalingByWidth = ((float) canvas.getWidth()) / ((float) this.baseWidth);
            if (ApngImageLoader.enableVerboseLog) {
                FLog.v("scalingByWidth: %.2f", Float.valueOf(scalingByWidth));
            }
            float scalingByHeight = ((float) canvas.getHeight()) / ((float) this.baseHeight);
            if (ApngImageLoader.enableVerboseLog) {
                FLog.v("scalingByHeight: %.2f", Float.valueOf(scalingByHeight));
            }
            if (scalingByWidth > scalingByHeight) {
                scalingByWidth = scalingByHeight;
            }
            this.mScaling = scalingByWidth;
            if (ApngImageLoader.enableVerboseLog) {
                FLog.v("mScaling: %.2f", Float.valueOf(this.mScaling));
            }
        }
        canvas.drawBitmap(this.baseBitmap, (Rect) null, new RectF(0.0f, 0.0f, this.mScaling * ((float) this.baseWidth), this.mScaling * ((float) this.baseHeight)), this.paint);
        if (this.bitmapArray != null) {
            this.bitmapArray[0] = this.baseBitmap;
        }
    }

    private void drawAnimateBitmap(Canvas canvas, int frameIndex) {
        if (this.bitmapArray != null && this.bitmapArray.length > frameIndex) {
            if (this.bitmapArray[frameIndex] == null) {
                this.bitmapArray[frameIndex] = createAnimateBitmap(frameIndex);
            }
            if (this.bitmapArray[frameIndex] != null) {
                canvas.drawBitmap(this.bitmapArray[frameIndex], (Rect) null, new RectF(0.0f, 0.0f, this.mScaling * ((float) this.bitmapArray[frameIndex].getWidth()), this.mScaling * ((float) this.bitmapArray[frameIndex].getHeight())), this.paint);
            }
        }
    }

    private Bitmap createAnimateBitmap(int frameIndex) {
        if (ApngImageLoader.enableVerboseLog) {
            FLog.v("ENTER", new Object[0]);
        }
        Bitmap bitmap = null;
        PngChunkFCTL previousChunk = frameIndex > 0 ? this.fctlArrayList.get(frameIndex - 1) : null;
        if (previousChunk != null) {
            bitmap = handleDisposeOperation(frameIndex, this.baseFile, previousChunk);
        }
        Bitmap frameBitmap = this.imageLoader.loadImageSync(Uri.fromFile(new File(new File(this.workingPath, ApngExtractFrames.getFileName(this.baseFile, frameIndex)).getPath())).toString(), this.displayImageOptions);
        PngChunkFCTL chunk = this.fctlArrayList.get(frameIndex);
        Bitmap redrawnBitmap = handleBlendingOperation(chunk.getxOff(), chunk.getyOff(), chunk.getBlendOp(), frameBitmap, bitmap);
        if (ApngImageLoader.enableVerboseLog) {
            FLog.v("EXIT", new Object[0]);
        }
        return redrawnBitmap;
    }

    private Bitmap handleDisposeOperation(int frameIndex, File baseFile2, PngChunkFCTL previousChunk) {
        byte disposeOp = previousChunk.getDisposeOp();
        int offsetX = previousChunk.getxOff();
        int offsetY = previousChunk.getyOff();
        switch (disposeOp) {
            case 0:
                if (frameIndex > 0) {
                    return this.bitmapArray[frameIndex - 1];
                }
                return null;
            case 1:
                Bitmap bitmap = frameIndex > 0 ? this.bitmapArray[frameIndex - 1] : null;
                if (bitmap == null) {
                    return bitmap;
                }
                Bitmap frameBitmap = this.imageLoader.loadImageSync(Uri.fromFile(new File(new File(this.workingPath, ApngExtractFrames.getFileName(baseFile2, frameIndex - 1)).getPath())).toString(), this.displayImageOptions);
                if (ApngImageLoader.enableVerboseLog) {
                    FLog.v("Create a new bitmap", new Object[0]);
                }
                Bitmap tempBitmap = Bitmap.createBitmap(this.baseWidth, this.baseHeight, Bitmap.Config.ARGB_8888);
                Canvas tempCanvas = new Canvas(tempBitmap);
                tempCanvas.drawBitmap(bitmap, 0.0f, 0.0f, (Paint) null);
                tempCanvas.clipRect(offsetX, offsetY, frameBitmap.getWidth() + offsetX, frameBitmap.getHeight() + offsetY);
                tempCanvas.drawColor(0, PorterDuff.Mode.CLEAR);
                tempCanvas.clipRect(0, 0, this.baseWidth, this.baseHeight);
                return tempBitmap;
            case 2:
                if (frameIndex <= 1) {
                    return null;
                }
                int i = frameIndex - 2;
                while (i >= 0) {
                    PngChunkFCTL tempPngChunk = this.fctlArrayList.get(i);
                    int tempDisposeOp = tempPngChunk.getDisposeOp();
                    int tempOffsetX = tempPngChunk.getxOff();
                    int tempOffsetY = tempPngChunk.getyOff();
                    Bitmap frameBitmap2 = this.imageLoader.loadImageSync(Uri.fromFile(new File(new File(this.workingPath, ApngExtractFrames.getFileName(baseFile2, i)).getPath())).toString(), this.displayImageOptions);
                    if (tempDisposeOp == 2) {
                        i--;
                    } else if (tempDisposeOp == 0) {
                        return this.bitmapArray[i];
                    } else {
                        if (tempDisposeOp != 1) {
                            return null;
                        }
                        if (ApngImageLoader.enableVerboseLog) {
                            FLog.v("Create a new bitmap", new Object[0]);
                        }
                        Bitmap tempBitmap2 = Bitmap.createBitmap(this.baseWidth, this.baseHeight, Bitmap.Config.ARGB_8888);
                        Canvas tempCanvas2 = new Canvas(tempBitmap2);
                        tempCanvas2.drawBitmap(this.bitmapArray[i], 0.0f, 0.0f, (Paint) null);
                        tempCanvas2.clipRect(tempOffsetX, tempOffsetY, frameBitmap2.getWidth() + tempOffsetX, frameBitmap2.getHeight() + tempOffsetY);
                        tempCanvas2.drawColor(0, PorterDuff.Mode.CLEAR);
                        tempCanvas2.clipRect(0, 0, this.baseWidth, this.baseHeight);
                        return tempBitmap2;
                    }
                }
                return null;
            default:
                return null;
        }
    }

    private void prepare() {
        String imagePath = getImagePathFromUri();
        if (imagePath != null) {
            this.baseFile = new File(imagePath);
            if (this.baseFile.exists()) {
                if (ApngImageLoader.enableDebugLog) {
                    FLog.d("Extracting PNGs..", new Object[0]);
                }
                ApngExtractFrames.process(this.baseFile);
                if (ApngImageLoader.enableDebugLog) {
                    FLog.d("Extracting complete", new Object[0]);
                }
                if (ApngImageLoader.enableDebugLog) {
                    FLog.d("Read APNG information..", new Object[0]);
                }
                readApngInformation(this.baseFile);
                this.isPrepared = true;
            }
        }
    }

    private String getImagePathFromUri() {
        if (this.sourceUri == null) {
            return null;
        }
        try {
            File file = new File(this.workingPath, this.sourceUri.getLastPathSegment());
            if (!file.exists()) {
                if (ApngImageLoader.enableVerboseLog) {
                    FLog.v("Copy file from %s to %s", this.sourceUri.getPath(), file.getPath());
                }
                FileUtils.copyFile(new File(this.sourceUri.getPath()), file);
            }
            return file.getPath();
        } catch (Exception e) {
            FLog.e("Error: %s", e.toString());
            return null;
        }
    }

    private Bitmap handleBlendingOperation(int offsetX, int offsetY, byte blendOp, Bitmap frameBitmap, Bitmap baseBitmap2) {
        if (ApngImageLoader.enableVerboseLog) {
            FLog.v("Create a new bitmap", new Object[0]);
        }
        Bitmap redrawnBitmap = Bitmap.createBitmap(this.baseWidth, this.baseHeight, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(redrawnBitmap);
        if (baseBitmap2 != null) {
            canvas.drawBitmap(baseBitmap2, 0.0f, 0.0f, (Paint) null);
            if (blendOp == 0) {
                canvas.clipRect(offsetX, offsetY, frameBitmap.getWidth() + offsetX, frameBitmap.getHeight() + offsetY);
                canvas.drawColor(0, PorterDuff.Mode.CLEAR);
                canvas.clipRect(0, 0, this.baseWidth, this.baseHeight);
            }
        }
        canvas.drawBitmap(frameBitmap, (float) offsetX, (float) offsetY, (Paint) null);
        return redrawnBitmap;
    }
}
