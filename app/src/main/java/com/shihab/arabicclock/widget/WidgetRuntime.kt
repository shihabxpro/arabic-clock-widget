package com.shihab.arabicclock.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

suspend fun updateAllWidgets(context: Context) {
    DigitalClockWidget().updateAll(context)
    AnalogClockWidget().updateAll(context)
    DateWidget().updateAll(context)
}

suspend fun refreshWidgets(context: Context) {
    updateAllWidgets(context)
    TickScheduler.scheduleIfNeeded(context)
}

object TickScheduler {

    const val ACTION_TICK = "com.shihab.arabicclock.action.TICK"
    private const val REQUEST_CODE = 4211

    private val receivers = listOf(
        DigitalClockWidgetReceiver::class.java,
        AnalogClockWidgetReceiver::class.java,
        DateWidgetReceiver::class.java,
    )

    fun hasWidgets(context: Context): Boolean {
        val manager = AppWidgetManager.getInstance(context) ?: return false
        return receivers.any { receiver ->
            manager.getAppWidgetIds(ComponentName(context, receiver)).isNotEmpty()
        }
    }

    fun scheduleIfNeeded(context: Context) {
        if (!hasWidgets(context)) {
            cancel(context)
            return
        }
        val manager = context.getSystemService(AlarmManager::class.java) ?: return
        val now = System.currentTimeMillis()
        val nextMinute = now - now % 60_000L + 60_000L
        val pendingIntent = pendingIntent(context)

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !manager.canScheduleExactAlarms()) {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextMinute, pendingIntent)
            } else {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextMinute, pendingIntent)
            }
        } catch (security: SecurityException) {
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextMinute + 60_000L, pendingIntent)
        }
    }

    fun cancel(context: Context) {
        val manager = context.getSystemService(AlarmManager::class.java) ?: return
        manager.cancel(pendingIntent(context))
    }

    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, ClockTickReceiver::class.java).setAction(ACTION_TICK)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}

class ClockTickReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            try {
                refreshWidgets(context)
            } finally {
                pending.finish()
            }
        }
    }
}
