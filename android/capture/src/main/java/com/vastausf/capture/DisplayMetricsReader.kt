package com.vastausf.capture

import android.content.Context
import android.view.WindowManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

data class DisplaySize(
    val width: Int,
    val height: Int,
    val densityDpi: Int,
)

@Singleton
class DisplayMetricsReader @Inject constructor(
    @param:ApplicationContext
    private val context: Context,
    private val windowManager: WindowManager,
) {
    fun read(): DisplaySize {
        val bounds = windowManager.currentWindowMetrics.bounds

        return DisplaySize(
            width = bounds.width(),
            height = bounds.height(),
            densityDpi = context.resources.configuration.densityDpi,
        )
    }
}
