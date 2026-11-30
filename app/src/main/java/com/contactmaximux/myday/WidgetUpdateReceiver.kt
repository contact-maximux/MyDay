package com.contactmaximux.myday

import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class WidgetUpdateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(android.content.ComponentName(context, MyDayWidgetProvider::class.java))
        ids.forEach { MyDayWidgetProvider.updateWidget(context, manager, it) }
    }
}
