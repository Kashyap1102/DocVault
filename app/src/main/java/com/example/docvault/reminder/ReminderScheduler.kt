import android.content.Context
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.docvault.data.local.entity.ScannedDocument
import com.example.docvault.reminder.DocumentReminderWorker
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.concurrent.TimeUnit

object ReminderScheduler {

    fun schedule(
        context: Context,
        documentId: Long,
        document: ScannedDocument
    ) {

        val reminderDate = document.importantDate!!
            .minusDays(document.reminderDaysBefore.toLong())

        val delayMillis = ChronoUnit.MILLIS.between(
            Instant.now(),
            reminderDate.atStartOfDay(ZoneId.systemDefault()).toInstant()
        )

        if (delayMillis <= 0) return

        val workRequest = OneTimeWorkRequestBuilder<DocumentReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    "DOC_ID" to documentId,
                    "TITLE" to document.title,
                    "CATEGORY" to document.category.name,
                    "DATE" to document.importantDate.toString()
                )
            )
            .build()

        WorkManager.getInstance(context).enqueue(workRequest)
    }
}
