package com.shihab.arabicclock.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ClockTickReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.Default).launch {
            try {
                ArabicClockWidget().updateAll(appContext)
            } catch (error: Throwable) {
                Log.w(TAG, "Widget refresh failed", error)
            } finally {
                TickScheduler.scheduleIfNeeded(appContext)
                pendingResult.finish()
            }
        }
    }

    private companion object {
        const val TAG = "ClockTickReceiver"
    }
}
