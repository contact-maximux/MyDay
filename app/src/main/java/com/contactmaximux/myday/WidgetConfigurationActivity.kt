package com.contactmaximux.myday

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView

class WidgetConfigurationActivity : Activity() {
    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)
        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }
        val title = TextView(this).apply { text = "Configure MyDay Widget" }
        val showTasks = Switch(this).apply { text = "Show tasks"; isChecked = true }
        val showCalendar = Switch(this).apply { text = "Show calendar events"; isChecked = true }
        val save = Button(this).apply { text = "Save" }

        save.setOnClickListener {
            val prefs = getSharedPreferences("myday_widget_$appWidgetId", MODE_PRIVATE)
            prefs.edit()
                .putBoolean("show_tasks", showTasks.isChecked)
                .putBoolean("show_calendar", showCalendar.isChecked)
                .apply()

            val result = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            setResult(RESULT_OK, result)

            val manager = AppWidgetManager.getInstance(this)
            MyDayWidgetProvider.updateWidget(this, manager, appWidgetId)
            finish()
        }

        layout.addView(title)
        layout.addView(showTasks)
        layout.addView(showCalendar)
        layout.addView(save)
        setContentView(layout)
    }
}
