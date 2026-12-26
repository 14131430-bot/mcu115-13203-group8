package com.example.pocketflagshipstore.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.pocketflagshipstore.service.FootprintTrackingService

class FootprintReceiver(
    private val onUpdateListener: ((pageName: String, seconds: Int) -> Unit)? = null
) : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == FootprintTrackingService.ACTION_FOOTPRINT_UPDATE) {
            val seconds = intent.getIntExtra(FootprintTrackingService.EXTRA_SECONDS, 0)
            val pageName = intent.getStringExtra(FootprintTrackingService.EXTRA_PAGE_NAME) ?: "Unknown"
            Log.d("FootprintReceiver", "Tracked $pageName for $seconds seconds")
            onUpdateListener?.invoke(pageName, seconds)
        }
    }
}
