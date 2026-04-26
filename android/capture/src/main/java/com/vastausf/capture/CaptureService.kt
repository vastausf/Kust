package com.vastausf.capture

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class CaptureService : Service() {
    @Inject
    lateinit var captureNotifications: CaptureNotifications
    @Inject
    lateinit var screenCapturer: ScreenCapturer

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()

        captureNotifications.ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = captureNotifications.buildNotification()

        startForeground(
            CaptureNotifications.NOTIFICATION_ID,
            notification,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION,
        )

        val resultCode = intent?.getIntExtra(EXTRA_RESULT_CODE, 0) ?: 0
        val resultData = intent?.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
        if (resultCode == 0 || resultData == null) {
            stopSelf()

            return START_NOT_STICKY
        }

        screenCapturer.start(resultCode, resultData, onStopped = ::stopSelf)

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        screenCapturer.stop()

        super.onDestroy()
    }

    companion object {
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_RESULT_DATA = "result_data"

        fun newIntent(context: Context, resultCode: Int, data: Intent) =
            Intent(context, CaptureService::class.java).apply {
                putExtra(EXTRA_RESULT_CODE, resultCode)
                putExtra(EXTRA_RESULT_DATA, data)
            }
    }
}