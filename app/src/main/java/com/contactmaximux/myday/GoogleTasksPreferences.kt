package com.contactmaximux.myday

import android.content.Context

object GoogleTasksPreferences {
    private const val PREFS = "google_tasks_prefs"

    fun isSignedIn(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("signed_in", false)

    fun setSignedIn(context: Context, signedIn: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean("signed_in", signedIn).apply()
    }
}
