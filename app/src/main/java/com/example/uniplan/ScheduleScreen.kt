
package com.example.uniplan

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.uniplan.data.local.LessonEntity
import com.example.uniplan.ui.viewmodel.LessonViewModel

private val weekDays = listOf(
    "Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    viewModel: LessonViewModel
) {

    val lessons by viewModel.lessons.collectAsStateWithLifecycle()

    var selectedDay by rememberSaveable {
        mutableIntStateOf(1)
    }

    var showEditor by remember {
        mutableStateOf(false)
    }

    var editingLesson by remember {
        mutableStateOf<LessonEntity?>(null)
    }

    val dayLessons = lessons.filter {
        it.dayOfWeek == selectedDay
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Расписание") }
            )
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingLesson = null
                    showEditor = true
                }
            ) {
                Text("+")
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {

            Row(
                modifier = Modifier.horizontalScroll(
                    rememberScrollState()
                ),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                weekDays.forEachIndexed { index, day ->

                    FilterChip(
                        selected = selectedDay == index + 1,
                        onClick = {
                            selectedDay = index + 1
                        },
                        label = {
                            Text(day)
                        }
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Занятия: ${weekDays[selectedDay - 1]}",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(Modifier.height(16.dp))

            if (dayLessons.isEmpty()) {

                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("На этот день занятий нет")
                }

            } else {

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {

                    items(
                        items = dayLessons,
                        key = { it.id }
                    ) { lesson ->

                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {

                                Text(
                                    text = "${lesson.startTime} – ${lesson.endTime}",
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Text(
                                    text = lesson.subject,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                if (lesson.room.isNotBlank()) {
                                    Text("Аудитория: ${lesson.room}")
                                }

                                if (lesson.teacher.isNotBlank()) {
                                    Text("Преподаватель: ${lesson.teacher}")
                                }

                                Row {
                                    TextButton(
                                        onClick = {
                                            editingLesson = lesson
                                            showEditor = true
                                        }
                                    ) {
                                        Text("Изменить")
                                    }

                                    TextButton(
                                        onClick = {
                                            viewModel.deleteLesson(lesson)
                                        }
                                    ) {
                                        Text("Удалить")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {

        LessonEditorDialog(
            lesson = editingLesson,
            selectedDay = selectedDay,
            onDismiss = {
                showEditor = false
            },
            onSave = { lesson ->

                viewModel.saveLesson(lesson)
                selectedDay = lesson.dayOfWeek
                showEditor = false
            }
        )
    }
}

@Composable
private fun LessonEditorDialog(
    lesson: LessonEntity?,
    selectedDay: Int,
    onDismiss: () -> Unit,
    onSave: (LessonEntity) -> Unit
) {

    var subject by remember(lesson?.id) {
        mutableStateOf(lesson?.subject ?: "")
    }

    var day by remember(lesson?.id) {
        mutableIntStateOf(lesson?.dayOfWeek ?: selectedDay)
    }

    var start by remember(lesson?.id) {
        mutableStateOf(lesson?.startTime ?: "09:00")
    }

    var end by remember(lesson?.id) {
        mutableStateOf(lesson?.endTime ?: "10:30")
    }

    var room by remember(lesson?.id) {
        mutableStateOf(lesson?.room ?: "")
    }

    var teacher by remember(lesson?.id) {
        mutableStateOf(lesson?.teacher ?: "")
    }

    val timePattern = Regex(
        """^([01]\d|2[0-3]):[0-5]\d$"""
    )

    val isValid =
        subject.isNotBlank() &&
                timePattern.matches(start) &&
                timePattern.matches(end) &&
                start < end

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text(
                if (lesson == null)
                    "Добавить занятие"
                else
                    "Изменить занятие"
            )
        },

        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Предмет") },
                    singleLine = true
                )

                Text("День недели")

                Row(
                    modifier = Modifier.horizontalScroll(
                        rememberScrollState()
                    ),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    weekDays.forEachIndexed { index, name ->
                        FilterChip(
                            selected = day == index + 1,
                            onClick = { day = index + 1 },
                            label = { Text(name) }
                        )
                    }
                }

                OutlinedTextField(
                    value = start,
                    onValueChange = { start = it },
                    label = { Text("Начало (09:00)") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = end,
                    onValueChange = { end = it },
                    label = { Text("Конец (10:30)") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = room,
                    onValueChange = { room = it },
                    label = { Text("Аудитория") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = teacher,
                    onValueChange = { teacher = it },
                    label = { Text("Преподаватель") },
                    singleLine = true
                )

                if (!isValid) {
                    Text(
                        text = "Укажи предмет и правильное время",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },

        confirmButton = {
            TextButton(
                enabled = isValid,
                onClick = {
                    onSave(
                        LessonEntity(
                            id = lesson?.id ?: 0,
                            subject = subject.trim(),
                            dayOfWeek = day,
                            startTime = start,
                            endTime = end,
                            room = room.trim(),
                            teacher = teacher.trim()
                        )
                    )
                }
            ) {
                Text("Сохранить")
            }
        },

        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}
