
package com.example.uniplan

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.core.app.NotificationManagerCompat

import com.example.uniplan.data.local.UniPlanDatabase

import kotlinx.coroutines.flow.first
import java.time.LocalDate

class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {

        // Проверяем разрешение на уведомления
        if (!NotificationManagerCompat
                .from(applicationContext)
                .areNotificationsEnabled()
        ) {
            return Result.success()
        }

        val database = UniPlanDatabase.getInstance(
            applicationContext
        )

        // Получаем задания
        val tasks = database.taskDao()
            .getAllTasks()
            .first()

        val pendingTasks = tasks.count {
            !it.isDone
        }

        // Получаем экзамены
        val exams = database.examDao()
            .getAllExams()
            .first()

        val tomorrow = LocalDate.now()
            .plusDays(1)
            .toString()

        val upcomingExams = exams.filter {
            !it.isCompleted &&
                    it.examDate == tomorrow
        }

        val messages = mutableListOf<String>()

        upcomingExams.forEach { exam ->

            messages.add(
                "Завтра: ${exam.subject} " +
                        "в ${exam.examTime}"
            )
        }

        if (pendingTasks > 0) {

            messages.add(
                "Невыполненных заданий: $pendingTasks"
            )
        }

        // Отправляем уведомление
        if (messages.isNotEmpty()) {

            NotificationHelper.showNotification(
                applicationContext,
                "Напоминание UniPlan",
                messages.joinToString("\n")
            )
        }

        return Result.success()
    }
}
