package com.vastausf.capture

import android.graphics.Bitmap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.graphics.createBitmap

interface FrameSink {
    fun obtainWriteBitmap(width: Int, height: Int): Bitmap

    fun publish(bitmap: Bitmap)

    fun onEnd()
}

interface FrameSource {
    val frames: StateFlow<Bitmap?>
}

@Singleton
class FrameBus @Inject constructor() : FrameSink, FrameSource {
    private val pool = arrayOfNulls<Bitmap>(2)
    private var writeIndex = 0

    private val _frames = MutableStateFlow<Bitmap?>(null)
    override val frames: StateFlow<Bitmap?> = _frames.asStateFlow()

    @Synchronized
    override fun obtainWriteBitmap(width: Int, height: Int): Bitmap {
        val existing = pool[writeIndex]

        return if (existing != null && existing.width == width && existing.height == height) {
            existing
        } else {
            createBitmap(width, height).also { pool[writeIndex] = it }
        }
    }

    @Synchronized
    override fun publish(bitmap: Bitmap) {
        _frames.value = bitmap

        writeIndex = 1 - writeIndex
    }

    @Synchronized
    override fun onEnd() {
        _frames.value = null
    }
}
