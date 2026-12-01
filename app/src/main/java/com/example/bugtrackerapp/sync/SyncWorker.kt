package com.example.bugtrackerapp.sync


import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bugtrackerapp.BugTrackerApp
import java.io.IOException

class SyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val repo = (applicationContext as BugTrackerApp).container.repository
        val pending = repo.getPendingTickets()
        if (pending.isEmpty()) return Result.success()

        return try {
            pending.forEach { ticket -> repo.pushTicket(ticket) }
            Result.success()
        } catch (e: IOException) {
            if (runAttemptCount >= MAX_RETRIES) {
                Log.w(TAG, "Giving up after $MAX_RETRIES attempts", e)
                Result.failure()
            } else {
                Log.i(TAG, "Transient error, retrying (attempt ${runAttemptCount + 1})", e)
                Result.retry()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Non-transient sync error", e)
            Result.failure()
        }
    }

    companion object {
        private const val TAG = "SyncWorker"
        const val MAX_RETRIES = 5
        const val WORK_NAME = "issue_sync"
    }
}