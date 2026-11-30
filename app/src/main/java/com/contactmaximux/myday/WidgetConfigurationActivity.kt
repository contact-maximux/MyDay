package com.contactmaximux.myday

import android.accounts.Account
import android.content.Intent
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
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.launch

class WidgetConfigurationActivity : ComponentActivity() {
    private lateinit var status: TextView

    private val signInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != RESULT_OK || result.data == null) {
            status.text = "Google sign-in cancelled or did not return an account (result ${result.resultCode})"
            return@registerForActivityResult
        }

        val signInTask = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = signInTask.getResult(ApiException::class.java)
            val androidAccount = account.account
            if (androidAccount == null) {
                status.text = "Google sign-in succeeded, but no account was returned"
                return@registerForActivityResult
            }
            status.text = "Signed in; loading Google Tasks…"
            refreshTasks(androidAccount)
        } catch (error: ApiException) {
            status.text = "Google sign-in failed (${error.statusCode}): ${error.message ?: "unknown error"}"
        } catch (error: Exception) {
            status.text = "Google sign-in failed: ${error.message ?: error.javaClass.simpleName}"
        }
    }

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
            status.text = "Opening Google sign-in…"
            val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestScopes(Scope("https://www.googleapis.com/auth/tasks.readonly"))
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

    private fun refreshTasks(account: Account) {
        lifecycleScope.launch {
            runCatching {
                GoogleTasksRepository(this@WidgetConfigurationActivity).getIncompleteTasks(account)
            }.onSuccess { tasks ->
                TaskCache.save(this@WidgetConfigurationActivity, tasks.mapNotNull { it.title }.take(20))
                GoogleTasksPreferences.setSignedIn(this@WidgetConfigurationActivity, true)
                status.text = "Google Tasks connected"
                val manager = android.appwidget.AppWidgetManager.getInstance(this@WidgetConfigurationActivity)
                val ids = manager.getAppWidgetIds(
                    android.content.ComponentName(this@WidgetConfigurationActivity, MyDayWidgetProvider::class.java)
                )
                ids.forEach { MyDayWidgetProvider.updateWidget(this@WidgetConfigurationActivity, manager, it) }
            }.onFailure { error ->
                GoogleTasksPreferences.setSignedIn(this@WidgetConfigurationActivity, false)
                status.text = "Could not load Google Tasks: ${error.message ?: error.javaClass.simpleName}"
            }
        }
    }
}
