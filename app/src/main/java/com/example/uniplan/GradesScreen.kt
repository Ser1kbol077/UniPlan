
package com.example.uniplan

import android.app.DatePickerDialog

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.uniplan.data.local.GradeEntity
import com.example.uniplan.ui.viewmodel.GradeViewModel

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val gradeLocale = Locale.forLanguageTag("ru")

private val gradeDateFormatter =
    DateTimeFormatter.ofPattern("dd.MM.yyyy")

private fun displayGradeDate(date: String): String {
    return runCatching {
        LocalDate.parse(date).format(gradeDateFormatter)
    }.getOrElse { date }
}

private fun formatAverage(value: Double): String {
    return String.format(
        gradeLocale,
        "%.1f",
        value
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GradesScreen(
    gradeViewModel: GradeViewModel,
    onBack: () -> Unit
) {

    BackHandler(onBack = onBack)

    val grades by gradeViewModel.grades
        .collectAsStateWithLifecycle()

    var showEditor by remember {
        mutableStateOf(false)
    }

    var editingGrade by remember {
        mutableStateOf<GradeEntity?>(null)
    }

    var deletingGrade by remember {
        mutableStateOf<GradeEntity?>(null)
    }

    // Общий средний балл
    val average = if (grades.isEmpty()) {
        0.0
    } else {
        grades.map { it.score }.average()
    }

    // Группировка оценок по предметам
    val groupedGrades = grades
        .groupBy { it.subject.trim() }
        .toList()
        .sortedBy { it.first.lowercase() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Мои оценки")
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("←")
                    }
                }
            )
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingGrade = null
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

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Моя успеваемость",
                style = MaterialTheme.typography.headlineSmall
            )

            // Статистика
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                ElevatedCard(
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Text("Средний балл")

                        Text(
                            text = formatAverage(average),
                            style =
                                MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text("из 100")
                    }
                }

                ElevatedCard(
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Text("Всего оценок")

                        Text(
                            text = grades.size.toString(),
                            style =
                                MaterialTheme.typography.headlineMedium
                        )

                        Text("записей")
                    }
                }
            }

            if (grades.isEmpty()) {

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            text = "Оценок пока нет",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(
                            "Нажми +, чтобы добавить первую оценку."
                        )
                    }
                }

            } else {

                Text(
                    text = "Оценки по предметам",
                    style = MaterialTheme.typography.titleLarge
                )

                groupedGrades.forEach { (subject, subjectGrades) ->

                    val subjectAverage =
                        subjectGrades.map { it.score }.average()

                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Text(
                                    text = subject,
                                    modifier = Modifier.weight(1f),
                                    style =
                                        MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    text = formatAverage(subjectAverage),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            LinearProgressIndicator(
                                progress = {
                                    (subjectAverage / 100.0).toFloat()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            subjectGrades.forEach { grade ->

                                HorizontalDivider()

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement =
                                            Arrangement.spacedBy(4.dp)
                                    ) {

                                        Text(
                                            text = "${grade.score}/100",
                                            style =
                                                MaterialTheme.typography.titleMedium
                                        )

                                        Text(
                                            text = displayGradeDate(grade.date),
                                            style =
                                                MaterialTheme.typography.bodySmall
                                        )

                                        if (grade.note.isNotBlank()) {
                                            Text(
                                                text = grade.note,
                                                style =
                                                    MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }

                                    TextButton(
                                        onClick = {
                                            editingGrade = grade
                                            showEditor = true
                                        }
                                    ) {
                                        Text("Изм.")
                                    }

                                    TextButton(
                                        onClick = {
                                            deletingGrade = grade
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

            Spacer(Modifier.height(90.dp))
        }
    }

    // Окно добавления или изменения оценки
    if (showEditor) {

        GradeEditorDialog(
            grade = editingGrade,

            onDismiss = {
                showEditor = false
                editingGrade = null
            },

            onSave = { grade ->
                gradeViewModel.saveGrade(grade)
                showEditor = false
                editingGrade = null
            }
        )
    }

    // Подтверждение удаления
    deletingGrade?.let { grade ->

        AlertDialog(
            onDismissRequest = {
                deletingGrade = null
            },

            title = {
                Text("Удалить оценку?")
            },

            text = {
                Text("Оценка будет удалена из базы данных.")
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        gradeViewModel.deleteGrade(grade)
                        deletingGrade = null
                    }
                ) {
                    Text("Удалить")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        deletingGrade = null
                    }
                ) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
private fun GradeEditorDialog(
    grade: GradeEntity?,
    onDismiss: () -> Unit,
    onSave: (GradeEntity) -> Unit
) {

    val context = LocalContext.current

    var subject by remember(grade?.id) {
        mutableStateOf(grade?.subject ?: "")
    }

    var scoreText by remember(grade?.id) {
        mutableStateOf(grade?.score?.toString() ?: "")
    }

    var dateText by remember(grade?.id) {
        mutableStateOf(
            grade?.date ?: LocalDate.now().toString()
        )
    }

    var note by remember(grade?.id) {
        mutableStateOf(grade?.note ?: "")
    }

    val score = scoreText.toIntOrNull()

    val isValid =
        subject.isNotBlank() &&
                score != null &&
                score in 0..100

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text(
                if (grade == null)
                    "Добавить оценку"
                else
                    "Изменить оценку"
            )
        },

        text = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
                    .verticalScroll(rememberScrollState()),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                OutlinedTextField(
                    value = subject,
                    onValueChange = {
                        subject = it
                    },
                    label = {
                        Text("Предмет")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = scoreText,

                    onValueChange = { value ->
                        if (
                            value.length <= 3 &&
                            value.all { it.isDigit() }
                        ) {
                            scoreText = value
                        }
                    },

                    label = {
                        Text("Оценка от 0 до 100")
                    },

                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),

                    singleLine = true,
                    isError = scoreText.isNotEmpty() &&
                            (score == null || score !in 0..100),

                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = {

                        val selected = runCatching {
                            LocalDate.parse(dateText)
                        }.getOrElse {
                            LocalDate.now()
                        }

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
                        "Дата: ${displayGradeDate(dateText)}"
                    )
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = {
                        note = it
                    },
                    label = {
                        Text("Заметка (необязательно)")
                    },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },

        confirmButton = {

            TextButton(
                enabled = isValid,

                onClick = {
                    score?.let { validScore ->

                        if (
                            subject.isNotBlank() &&
                            validScore in 0..100
                        ) {

                            onSave(
                                GradeEntity(
                                    id = grade?.id ?: 0,
                                    subject = subject.trim(),
                                    score = validScore,
                                    date = dateText,
                                    note = note.trim()
                                )
                            )
                        }
                    }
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
