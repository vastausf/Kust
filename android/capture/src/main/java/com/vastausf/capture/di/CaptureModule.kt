package com.vastausf.capture.di

import android.app.NotificationManager
import android.content.Context
import android.media.projection.MediaProjectionManager
import android.view.WindowManager
import com.vastausf.capture.FrameBus
import com.vastausf.capture.FrameSink
import com.vastausf.capture.FrameSource
import com.vastausf.capture.MediaProjectionCapturer
import com.vastausf.capture.ScreenCapturer
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CaptureModule {
    @Binds
    @Singleton
    abstract fun bindScreenCapturer(instance: MediaProjectionCapturer): ScreenCapturer

    @Binds
    @Singleton
    abstract fun bindFrameSink(frameBus: FrameBus): FrameSink

    @Binds
    @Singleton
    abstract fun bindFrameSource(frameBus: FrameBus): FrameSource

    companion object {
        @Provides
        @Singleton
        fun provideMediaProjectionManager(
            @ApplicationContext
            context: Context,
        ): MediaProjectionManager {
            return requireNotNull(context.getSystemService(MediaProjectionManager::class.java)) {
                "MediaProjectionManager is not available"
            }
        }

        @Provides
        @Singleton
        fun provideNotificationManager(
            @ApplicationContext
            context: Context,
        ): NotificationManager {
            return requireNotNull(context.getSystemService(NotificationManager::class.java)) {
                "NotificationManager is not available"
            }
        }

        @Provides
        @Singleton
        fun provideWindowManager(
            @ApplicationContext
            context: Context,
        ): WindowManager {
            return requireNotNull(context.getSystemService(WindowManager::class.java)) {
                "WindowManager is not available"
            }
        }
    }
}
