package com.contactmaximux.myday

import android.accounts.Account
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import kotlinx.coroutines.launch

class WidgetConfigurationActivity : ComponentActivity() {
    private val signInLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        runCatching { task.result }.onSuccess { account ->
            GoogleTasksPreferences.setSignedIn(this, true)
            refreshTasks(account.account)
        }.onFailure {
            status.text = "Google Tasks sign-in failed"
        }
    }

    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }
        val title = TextView(this).apply { text = "Configure MyDay Widget" }
        val showTasks = Switch(this).apply { text = "Show Google Tasks"; isChecked = true }
        val showCalendar = Switch(this).apply { text = "Show calendar events"; isChecked = true }
        status = TextView(this).apply {
            text = if (GoogleTasksPreferences.isSignedIn(this@WidgetConfigurationActivity))
                "Google Tasks connected" else "Google Tasks not connected"
        }
        val signIn = Button(this).apply { text = "Connect Google Tasks" }
        val save = Button(this).apply { text = "Save" }

        signIn.setOnClickListener {
            val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestScopes(com.google.android.gms.common.api.Scope("https://www.googleapis.com/auth/tasks.readonly"))
                .build()
            val client = GoogleSignIn.getClient(this, options)
            signInLauncher.launch(client.signInIntent)
        }

        save.setOnClickListener {
            val prefs = getSharedPreferences("myday_widget", MODE_PRIVATE)
            prefs.edit()
                .putBoolean("show_tasks", showTasks.isChecked)
                .putBoolean("show_calendar", showCalendar.isChecked)
                .apply()
            finish()
        }

        layout.addView(title)
        layout.addView(showTasks)
        layout.addView(showCalendar)
        layout.addView(status)
        layout.addView(signIn)
        layout.addView(save)
        setContentView(layout)
    }

    private fun refreshTasks(account: Account?) {
        if (account == null) return
        lifecycleScope.launch {
            runCatching {
                GoogleTasksRepository(this@WidgetConfigurationActivity).getIncompleteTasks(account)
            }.onSuccess { tasks ->
                TaskCache.save(this@WidgetConfigurationActivity, tasks.mapNotNull { it.title }.take(20))
                status.text = "Google Tasks connected"
                val manager = android.appwidget.AppWidgetManager.getInstance(this@WidgetConfigurationActivity)
                val ids = manager.getAppWidgetIds(android.content.ComponentName(this@WidgetConfigurationActivity, MyDayWidgetProvider::class.java))
                ids.forEach { MyDayWidgetProvider.updateWidget(this@WidgetConfigurationActivity, manager, it) }
            }.onFailure {
                status.text = "Could not load Google Tasks"
            }
        }
    }
}
