package com.contactmaximux.myday

import android.content.Context

object TaskCache {
    private const val PREFS = "google_tasks_cache"

    fun save(context: Context, titles: List<String>) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString("titles", titles.joinToString("\u001e")).apply()
    }

    fun load(context: Context): List<String> {
        val value = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("titles", "") ?: ""
        return value.split("\u001e").filter { it.isNotBlank() }
    }
}
