package com.example.docvault.reminder

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class DocumentReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {

        val title = inputData.getString("TITLE") ?: "Document Reminder"
        val category = inputData.getString("CATEGORY") ?: ""
        val date = inputData.getString("DATE") ?: ""

        NotificationHelper.show(
            applicationContext,
            "Upcoming Document Expiry",
            "$title ($category) expires on $date"
        )

        return Result.success()
    }
}
