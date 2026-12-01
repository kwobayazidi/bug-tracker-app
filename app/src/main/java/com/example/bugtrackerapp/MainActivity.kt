package com.example.bugtrackerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.bugtrackerapp.sync.SyncWorker
import com.example.bugtrackerapp.ui.BugTrackerScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = (application as BugTrackerApp).container.repository

        setContent {
            BugTrackerScreen(
                repository = repo,
                onTriggerSync = {
                    WorkManager.getInstance(this).enqueueUniqueWork(
                        SyncWorker.WORK_NAME,
                        ExistingWorkPolicy.REPLACE,
                        OneTimeWorkRequestBuilder<SyncWorker>().build()
                    )
                }
            )
        }
    }
}