
package com.example.uniplan

import android.app.DatePickerDialog
import android.app.TimePickerDialog

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.uniplan.data.local.ExamEntity
import com.example.uniplan.ui.viewmodel.ExamViewModel

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val examLocale = Locale.forLanguageTag("ru")

private val examDateFormat =
    DateTimeFormatter.ofPattern("d MMMM yyyy", examLocale)

private val examMonthFormat =
    DateTimeFormatter.ofPattern("LLLL yyyy", examLocale)

private val examWeekDays = listOf(
    "Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamsScreen(
    viewModel: ExamViewModel
) {

    val exams by viewModel.exams.collectAsStateWithLifecycle()

    var selectedDateText by rememberSaveable {
        mutableStateOf(LocalDate.now().toString())
    }

    var monthText by rememberSaveable {
        mutableStateOf(YearMonth.now().toString())
    }

    var showEditor by remember {
        mutableStateOf(false)
    }

    var editingExam by remember {
        mutableStateOf<ExamEntity?>(null)
    }

    val selectedDate = LocalDate.parse(selectedDateText)
    val visibleMonth = YearMonth.parse(monthText)
    val today = LocalDate.now()

    val markedDates = exams.map {
        it.examDate
    }.toSet()

    val selectedExams = exams.filter {
        it.examDate == selectedDateText
    }

    val upcomingExams = exams.filter {
        !it.isCompleted && it.examDate >= today.toString()
    }.take(5)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text("Календарь экзаменов")
                }
            )
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingExam = null
                    showEditor = true
                }
            ) {
                Text(
                    "+",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.elevatedCardColors(
                    containerColor =
                        MaterialTheme.colorScheme.primaryContainer
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        "Мои экзамены",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        "Всего: ${exams.size}  •  " +
                                "Сдано: ${exams.count { it.isCompleted }}"
                    )
                }
            }

            // Календарь месяца
            ElevatedCard(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        IconButton(
                            onClick = {
                                monthText = visibleMonth
                                    .minusMonths(1)
                                    .toString()
                            }
                        ) {
                            Text("‹", style =
                                MaterialTheme.typography.headlineMedium)
                        }

                        Text(
                            text = visibleMonth.atDay(1)
                                .format(examMonthFormat)
                                .replaceFirstChar {
                                    it.titlecase(examLocale)
                                },
                            style = MaterialTheme.typography.titleMedium
                        )

                        IconButton(
                            onClick = {
                                monthText = visibleMonth
                                    .plusMonths(1)
                                    .toString()
                            }
                        ) {
                            Text("›", style =
                                MaterialTheme.typography.headlineMedium)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        examWeekDays.forEach { name ->
                            Text(
                                text = name,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelMedium,
                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    val offset =
                        visibleMonth.atDay(1).dayOfWeek.value - 1

                    val weeks =
                        (offset + visibleMonth.lengthOfMonth() + 6) / 7

                    repeat(weeks) { week ->

                        Row(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            repeat(7) { column ->

                                val number =
                                    week * 7 + column - offset + 1

                                val date =
                                    if (number in 1..visibleMonth.lengthOfMonth()) {
                                        visibleMonth.atDay(number)
                                    } else {
                                        null
                                    }

                                ExamCalendarDay(
                                    date = date,
                                    modifier = Modifier.weight(1f),
                                    selected = date == selectedDate,
                                    today = date == today,
                                    marked = date != null &&
                                            markedDates.contains(date.toString()),
                                    onClick = {
                                        if (date != null) {
                                            selectedDateText = date.toString()
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = "Экзамены на " +
                        selectedDate.format(examDateFormat),
                style = MaterialTheme.typography.titleLarge
            )

            if (selectedExams.isEmpty()) {

                Text(
                    "На выбранную дату экзаменов нет",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

            } else {

                selectedExams.forEach { exam ->

                    ExamCard(
                        exam = exam,
                        onEdit = {
                            editingExam = exam
                            showEditor = true
                        },
                        onToggle = {
                            viewModel.toggleCompleted(exam)
                        },
                        onDelete = {
                            viewModel.deleteExam(exam)
                        }
                    )
                }
            }

            Text(
                "Ближайшие экзамены",
                style = MaterialTheme.typography.titleLarge
            )

            if (upcomingExams.isEmpty()) {

                Text(
                    "Предстоящих экзаменов пока нет",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

            } else {

                upcomingExams.forEach { exam ->

                    ExamCard(
                        exam = exam,
                        onEdit = {
                            editingExam = exam
                            showEditor = true
                        },
                        onToggle = {
                            viewModel.toggleCompleted(exam)
                        },
                        onDelete = {
                            viewModel.deleteExam(exam)
                        }
                    )
                }
            }

            Spacer(Modifier.height(80.dp))
        }
    }

    if (showEditor) {

        ExamEditorDialog(
            exam = editingExam,
            initialDate = selectedDate,

            onDismiss = {
                showEditor = false
            },

            onSave = { exam ->

                viewModel.saveExam(exam)

                selectedDateText = exam.examDate

                monthText = YearMonth.from(
                    LocalDate.parse(exam.examDate)
                ).toString()

                showEditor = false
            }
        )
    }
}

@Composable
private fun ExamCalendarDay(
    date: LocalDate?,
    modifier: Modifier,
    selected: Boolean,
    today: Boolean,
    marked: Boolean,
    onClick: () -> Unit
) {

    val background = when {
        selected -> MaterialTheme.colorScheme.primary
        today -> MaterialTheme.colorScheme.primaryContainer
        else -> Color.Transparent
    }

    val textColor =
        if (selected)
            MaterialTheme.colorScheme.onPrimary
        else
            MaterialTheme.colorScheme.onSurface

    Column(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .then(
                if (date != null)
                    Modifier.clickable { onClick() }
                else
                    Modifier
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        if (date != null) {

            Text(
                text = date.dayOfMonth.toString(),
                color = textColor,
                style = MaterialTheme.typography.bodyMedium
            )

            if (marked) {

                Spacer(Modifier.height(3.dp))

                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .background(
                            color = if (selected)
                                MaterialTheme.colorScheme.onPrimary
                            else
                                MaterialTheme.colorScheme.primary,
                            shape = CircleShape
                        )
                )

            } else {
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ExamCard(
    exam: ExamEntity,
    onEdit: () -> Unit,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {

    ElevatedCard(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = exam.subject,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = LocalDate.parse(exam.examDate)
                    .format(examDateFormat) + " • " + exam.examTime,
                color = MaterialTheme.colorScheme.primary
            )

            if (exam.room.isNotBlank()) {
                Text("Аудитория: ${exam.room}")
            }

            if (exam.notes.isNotBlank()) {
                Text("Заметки: ${exam.notes}")
            }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Checkbox(
                    checked = exam.isCompleted,
                    onCheckedChange = {
                        onToggle()
                    }
                )

                Text(
                    text = "Сдан",
                    modifier = Modifier.weight(1f)
                )

                TextButton(onClick = onEdit) {
                    Text("Изменить")
                }

                TextButton(onClick = onDelete) {
                    Text("Удалить")
                }
            }
        }
    }
}

@Composable
private fun ExamEditorDialog(
    exam: ExamEntity?,
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onSave: (ExamEntity) -> Unit
) {

    val context = LocalContext.current

    var subject by remember(exam?.id) {
        mutableStateOf(exam?.subject ?: "")
    }

    var dateText by remember(exam?.id) {
        mutableStateOf(exam?.examDate ?: initialDate.toString())
    }

    var time by remember(exam?.id) {
        mutableStateOf(exam?.examTime ?: "09:00")
    }

    var room by remember(exam?.id) {
        mutableStateOf(exam?.room ?: "")
    }

    var notes by remember(exam?.id) {
        mutableStateOf(exam?.notes ?: "")
    }

    var completed by remember(exam?.id) {
        mutableStateOf(exam?.isCompleted ?: false)
    }

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text(
                if (exam == null)
                    "Новый экзамен"
                else
                    "Редактировать экзамен"
            )
        },

        text = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Название предмета") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = {

                        val selected = LocalDate.parse(dateText)

                        DatePickerDialog(
                            context,
                            { _, year, month, day ->
                                dateText = LocalDate.of(
                                    year,
                                    month + 1,
                                    day
                                ).toString()
                            },
                            selected.year,
                            selected.monthValue - 1,
                            selected.dayOfMonth
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        "Дата: " + LocalDate.parse(dateText)
                            .format(examDateFormat)
                    )
                }

                OutlinedButton(
                    onClick = {

                        val parts = time.split(":")

                        TimePickerDialog(
                            context,
                            { _, hour, minute ->
                                time = String.format(
                                    Locale.ROOT,
                                    "%02d:%02d",
                                    hour,
                                    minute
                                )
                            },
                            parts[0].toInt(),
                            parts[1].toInt(),
                            true
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Время: $time")
                }

                OutlinedTextField(
                    value = room,
                    onValueChange = { room = it },
                    label = { Text("Аудитория") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Заметки") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Checkbox(
                        checked = completed,
                        onCheckedChange = {
                            completed = it
                        }
                    )

                    Text("Экзамен сдан")
                }
            }
        },

        confirmButton = {

            TextButton(
                enabled = subject.isNotBlank(),
                onClick = {

                    onSave(
                        ExamEntity(
                            id = exam?.id ?: 0,
                            subject = subject.trim(),
                            examDate = dateText,
                            examTime = time,
                            room = room.trim(),
                            notes = notes.trim(),
                            isCompleted = completed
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
