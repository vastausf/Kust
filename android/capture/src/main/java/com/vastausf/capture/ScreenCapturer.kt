package com.vastausf.capture

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.Image
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import java.nio.ByteBuffer
import javax.inject.Inject
import javax.inject.Singleton

interface ScreenCapturer {
    fun start(resultCode: Int, resultData: Intent, onStopped: () -> Unit)

    fun stop()
}

@Singleton
class MediaProjectionCapturer @Inject constructor(
    private val projectionManager: MediaProjectionManager,
    private val displayMetricsReader: DisplayMetricsReader,
    private val frameSink: FrameSink,
) : ScreenCapturer {
    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null

    private var captureThread: HandlerThread? = null
    private var captureHandler: Handler? = null

    private var onStoppedCallback: (() -> Unit)? = null

    private val projectionCallback = object : MediaProjection.Callback() {
        override fun onStop() {
            Log.i(TAG, "MediaProjection stopped by system or user")

            onStoppedCallback?.invoke()
        }
    }

    override fun start(resultCode: Int, resultData: Intent, onStopped: () -> Unit) {
        onStoppedCallback = onStopped

        val localMediaProjection = projectionManager.getMediaProjection(resultCode, resultData) ?: run {
            Log.e(TAG, "getMediaProjection returned null")

            onStopped()

            return
        }
        mediaProjection = localMediaProjection

        captureThread = HandlerThread("screenCapture").also { it.start() }
        captureHandler = captureThread?.looper?.let(::Handler)

        localMediaProjection.registerCallback(projectionCallback, captureHandler)

        val size = displayMetricsReader.read()
        val reader = ImageReader.newInstance(size.width, size.height, PixelFormat.RGBA_8888, 2)
        reader.setOnImageAvailableListener(::onImageAvailable, captureHandler)
        imageReader = reader

        virtualDisplay = localMediaProjection.createVirtualDisplay(
            "KustDisplay",
            size.width, size.height, size.densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            reader.surface,
            null,
            captureHandler,
        )

        Log.i(TAG, "Capture started: ${size.width}x${size.height}")
    }

    override fun stop() {
        val handler = captureHandler
        val thread = captureThread

        imageReader?.setOnImageAvailableListener(null, null)

        virtualDisplay?.release()
        virtualDisplay = null

        val reader = imageReader
        val projection = mediaProjection
        val cleanup = Runnable {
            frameSink.onEnd()
            reader?.close()
            projection?.unregisterCallback(projectionCallback)
            projection?.stop()
        }

        if (handler != null) {
            handler.post(cleanup)
            thread?.quitSafely()
        } else {
            cleanup.run()
        }

        imageReader = null
        mediaProjection = null
        captureHandler = null
        captureThread = null
        onStoppedCallback = null
    }

    private fun onImageAvailable(reader: ImageReader) {
        var image: Image? = null

        try {
            image = reader.acquireLatestImage() ?: return

            val plane = image.planes[0]
            val bitmap = frameSink.obtainWriteBitmap(image.width, image.height)

            copyToBitmap(plane.buffer, plane.rowStride, image.width, image.height, bitmap)
            frameSink.publish(bitmap)
        } catch (t: Throwable) {
            Log.w(TAG, "onImageAvailable failed", t)
        } finally {
            image?.close()
        }
    }

    private fun copyToBitmap(
        src: ByteBuffer,
        rowStride: Int,
        width: Int,
        height: Int,
        dst: Bitmap,
    ) {
        val rowBytes = width * 4

        if (rowStride == rowBytes) {
            src.rewind()
            dst.copyPixelsFromBuffer(src)
        } else {
            val staging = ByteBuffer.allocate(rowBytes * height)
            val row = ByteArray(rowBytes)

            for (y in 0 until height) {
                src.position(y * rowStride)
                src.get(row, 0, rowBytes)
                staging.put(row)
            }

            staging.rewind()
            dst.copyPixelsFromBuffer(staging)
        }
    }

    companion object {
        private const val TAG = "ScreenCapturer"
    }
}
