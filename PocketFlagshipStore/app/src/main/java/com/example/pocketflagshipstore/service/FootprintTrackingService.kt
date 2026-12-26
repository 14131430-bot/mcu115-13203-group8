package com.example.pocketflagshipstore.service

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.Handler
import android.os.IBinder
import android.os.Looper

class FootprintTrackingService : Service() {

    private val binder = FootprintBinder()
    private val handler = Handler(Looper.getMainLooper())
    private var isTracking = false
    private var secondsElapsed = 0
    private var currentPage: String = "App Home"

    companion object {
        const val ACTION_FOOTPRINT_UPDATE = "com.example.pocketflagshipstore.FOOTPRINT_UPDATE"
        const val EXTRA_SECONDS = "extra_seconds"
        const val EXTRA_PAGE_NAME = "extra_page_name"
    }

    inner class FootprintBinder : Binder() {
        fun getService(): FootprintTrackingService = this@FootprintTrackingService
    }

    private val timerRunnable = object : Runnable {
        override fun run() {
            if (isTracking) {
                secondsElapsed++
                broadcastUpdate()
                handler.postDelayed(this, 1000)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val page = intent?.getStringExtra(EXTRA_PAGE_NAME)
        if (!page.isNullOrEmpty()) {
            startTrackingPage(page)
        }
        return START_STICKY
    }

    fun startTrackingPage(pageName: String) {
        currentPage = pageName
        secondsElapsed = 0
        isTracking = true
        handler.removeCallbacks(timerRunnable)
        handler.post(timerRunnable)
    }

    fun stopTracking(): Int {
        isTracking = false
        handler.removeCallbacks(timerRunnable)
        return secondsElapsed
    }

    private fun broadcastUpdate() {
        val intent = Intent(ACTION_FOOTPRINT_UPDATE).apply {
            putExtra(EXTRA_SECONDS, secondsElapsed)
            putExtra(EXTRA_PAGE_NAME, currentPage)
        }
        sendBroadcast(intent)
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onDestroy() {
        stopTracking()
        super.onDestroy()
    }
}
