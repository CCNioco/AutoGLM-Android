package com.example.autoglm;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.util.Log;
import android.view.Display;
import android.view.WindowManager;
import java.nio.ByteBuffer;

public class ScreenCapture {
    // 加个 TAG 方便看日志
    private static final String TAG = "AutoGLM_ScreenCap";

    private MediaProjectionManager mgr;
    private MediaProjection mProjection;
    private ImageReader mReader;
    private int width, height;

    public static int SCREEN_WIDTH = 1080;
    public static int SCREEN_HEIGHT = 2400;

    public ScreenCapture(Context ctx) {
        mgr = (MediaProjectionManager) ctx.getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        WindowManager wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
        Display d = wm.getDefaultDisplay();

        // ==========================
        // 正确获取【物理屏幕真实分辨率】
        // ==========================
        Point realSize = new Point();
        d.getRealSize(realSize); // 这个才是 720x1440
        width = realSize.x;
        height = realSize.y;

        SCREEN_WIDTH = width;
        SCREEN_HEIGHT = height;

        Log.d(TAG, "✅ 真实物理分辨率：" + width + "x" + height);
    }
    @SuppressLint("WrongConstant")
    public void init(int result, Intent data) {
        mProjection = mgr.getMediaProjection(result, data);
        mReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2);
        mProjection.createVirtualDisplay("AutoGLM", width, height, 1, 0, mReader.getSurface(), null, null);
        Log.d(TAG, "✅ 截图服务启动成功");
    }

    /**
     * 释放资源，停止截图
     */
    public void release() {
        Log.d(TAG, "🔒 释放截图资源...");
        if (mReader != null) {
            mReader.setOnImageAvailableListener(null, null);
            mReader.getSurface().release();
            mReader.close();
            mReader = null;
            Log.d(TAG, "✅ ImageReader 已释放");
        }
        if (mProjection != null) {
            mProjection.stop();
            mProjection = null;
            Log.d(TAG, "✅ MediaProjection 已停止");
        }
    }

    // ✅ 修复：正确截图，不黑屏、不损坏 + 完整日志
    public Bitmap capture() {
        Image image = null;
        try {
            Log.d(TAG, "🖼️ 开始获取截图...");

            image = mReader.acquireNextImage();
            if (image == null) {
                Log.e(TAG, "❌ 截图失败：image == null");
                return null;
            }
            Log.d(TAG, "✅ 获取 Image 成功");

            ByteBuffer buffer = image.getPlanes()[0].getBuffer();
            int pixelStride = image.getPlanes()[0].getPixelStride();
            int rowStride = image.getPlanes()[0].getRowStride();
            int rowPadding = rowStride - pixelStride * width;

            Bitmap bitmap = Bitmap.createBitmap(width + rowPadding / pixelStride, height, Bitmap.Config.ARGB_8888);
            bitmap.copyPixelsFromBuffer(buffer);

            Bitmap result = Bitmap.createBitmap(bitmap, 0, 0, width, height);
            bitmap.recycle();

            Log.d(TAG, "✅ 截图完成，Bitmap 有效");
            return result;

        } catch (Exception e) {
            Log.e(TAG, "❌ 截图发生异常：" + e.getMessage(), e);
            return null;
        } finally {
            if (image != null) {
                image.close();
                Log.d(TAG, "🔒 Image 已关闭");
            }
        }
    }
}