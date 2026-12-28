
package com.example.uniplan

import android.content.Context

import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager

import java.util.concurrent.TimeUnit

object ReminderScheduler {

    private const val WORK_NAME =
        "uniplan_daily_reminder"

    fun start(context: Context) {

        val request =
            PeriodicWorkRequestBuilder<ReminderWorker>(
                24,
                TimeUnit.HOURS
            )
                .setInitialDelay(
                    30,
                    TimeUnit.SECONDS
                )
                .build()

        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
    }

    fun stop(context: Context) {

        WorkManager.getInstance(context)
            .cancelUniqueWork(WORK_NAME)
    }
}
