package com.contactmaximux.myday

import android.accounts.Account
import android.content.Context
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.tasks.Tasks
import com.google.api.services.tasks.TasksScopes
import com.google.api.services.tasks.model.Task
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GoogleTasksRepository(private val context: Context) {
    fun isConfigured(account: Account?): Boolean = account != null

    suspend fun getIncompleteTasks(account: Account): List<Task> = withContext(Dispatchers.IO) {
        val credential = GoogleAccountCredential.usingOAuth2(context, listOf(TasksScopes.TASKS_READONLY))
        credential.selectedAccount = account

        val service = Tasks.Builder(NetHttpTransport(), GsonFactory.getDefaultInstance(), credential)
            .setApplicationName("MyDay")
            .build()

        val taskLists = service.tasklists().list().setMaxResults(100).execute().items ?: emptyList()

        taskLists.flatMap { taskList ->
            service.tasks().list(taskList.id)
                .setShowCompleted(false)
                .setShowHidden(false)
                .setMaxResults(50)
                .execute()
                .items
                ?: emptyList()
        }.filter { it.status != "completed" }
    }
}
