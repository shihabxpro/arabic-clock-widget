package com.shihab.arabicclock.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import com.shihab.arabicclock.data.WidgetFace

fun receiverClass(face: WidgetFace): Class<*> = when (face) {
    WidgetFace.Digital -> DigitalClockWidgetReceiver::class.java
    WidgetFace.Analog -> AnalogClockWidgetReceiver::class.java
    WidgetFace.Date -> DateWidgetReceiver::class.java
}

fun canPinWidgets(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
    val manager = context.getSystemService(AppWidgetManager::class.java) ?: return false
    return manager.isRequestPinAppWidgetSupported
}

/** Returns false when the launcher cannot host a pin request. */
fun requestPinWidget(context: Context, face: WidgetFace): Boolean {
    if (!canPinWidgets(context)) return false
    val manager = context.getSystemService(AppWidgetManager::class.java) ?: return false
    val provider = ComponentName(context, receiverClass(face))
    return manager.requestPinAppWidget(provider, null, null)
}
