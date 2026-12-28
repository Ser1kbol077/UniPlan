
package com.example.uniplan

import android.content.Context

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

import android.Manifest
import android.os.Build
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onOpenGrades: () -> Unit
) {


    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->

        if (granted) {

            NotificationHelper.showNotification(
                context,
                "UniPlan",
                "Уведомления успешно подключены!"
            )

        } else {

            Toast.makeText(
                context,
                "Разреши уведомления в настройках Android",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // Хранилище данных профиля
    val preferences = remember(context) {
        context.getSharedPreferences(
            "uniplan_profile",
            Context.MODE_PRIVATE
        )
    }

    // Имя студента
    var studentName by rememberSaveable {
        mutableStateOf(
            preferences.getString("student_name", "") ?: ""
        )
    }

    // Университет
    var university by rememberSaveable {
        mutableStateOf(
            preferences.getString("university", "") ?: ""
        )
    }

    // Специальность
    var specialty by rememberSaveable {
        mutableStateOf(
            preferences.getString("specialty", "") ?: ""
        )
    }

    // Курс
    var course by rememberSaveable {
        mutableStateOf(
            preferences.getString("course", "1") ?: "1"
        )
    }

    var saved by rememberSaveable {
        mutableStateOf(false)
    }

    val courseNumber = course.toIntOrNull()

    val canSave =
        studentName.isNotBlank() &&
                university.isNotBlank() &&
                specialty.isNotBlank() &&
                courseNumber != null &&
                courseNumber in 1..6

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Мой профиль")
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),

            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Данные студента",
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = "Заполни информацию о себе",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedButton(
                onClick = onOpenGrades,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Мои оценки")
            }

            OutlinedButton(
                onClick = {

                    if (
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {

                        permissionLauncher.launch(
                            Manifest.permission.POST_NOTIFICATIONS
                        )

                    } else {

                        NotificationHelper.showNotification(
                            context,
                            "UniPlan",
                            "Уведомления успешно работают!"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Проверить уведомления")
            }

            Button(
                onClick = {

                    ReminderScheduler.start(context)

                    Toast.makeText(
                        context,
                        "Автоматические напоминания включены",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Включить напоминания")
            }

            OutlinedButton(
                onClick = {

                    ReminderScheduler.stop(context)

                    Toast.makeText(
                        context,
                        "Напоминания отключены",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Отключить напоминания")
            }



            ElevatedCard(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    OutlinedTextField(
                        value = studentName,
                        onValueChange = {
                            studentName = it
                            saved = false
                        },
                        label = { Text("Имя студента") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = university,
                        onValueChange = {
                            university = it
                            saved = false
                        },
                        label = { Text("Университет") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = specialty,
                        onValueChange = {
                            specialty = it
                            saved = false
                        },
                        label = { Text("Специальность") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = course,
                        onValueChange = { value ->
                            if (
                                value.length <= 2 &&
                                value.all { it.isDigit() }
                            ) {
                                course = value
                                saved = false
                            }
                        },
                        label = { Text("Курс (1–6)") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (
                        courseNumber == null ||
                        courseNumber !in 1..6
                    ) {
                        Text(
                            text = "Укажи курс от 1 до 6",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Button(
                onClick = {

                    preferences.edit()
                        .putString(
                            "student_name",
                            studentName.trim()
                        )
                        .putString(
                            "university",
                            university.trim()
                        )
                        .putString(
                            "specialty",
                            specialty.trim()
                        )
                        .putString(
                            "course",
                            course
                        )
                        .apply()

                    saved = true
                },
                enabled = canSave,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Сохранить профиль")
            }

            OutlinedButton(
                onClick = onOpenGrades,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Мои оценки")
            }

            if (saved) {
                Text(
                    text = "Данные профиля сохранены",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
