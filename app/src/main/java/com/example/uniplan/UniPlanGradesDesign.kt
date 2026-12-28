
package com.example.uniplan

import android.app.DatePickerDialog

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.uniplan.data.local.GradeEntity
import com.example.uniplan.ui.viewmodel.GradeViewModel

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun gradeDesignNumber(value: Double): String {
    return String.format(
        Locale.forLanguageTag("ru"),
        "%.1f",
        value
    )
}

private fun gradeDesignDate(date: String): String {
    return runCatching {
        LocalDate.parse(date).format(
            DateTimeFormatter.ofPattern("dd.MM.yyyy")
        )
    }.getOrElse { date }
}

@Composable
fun UniPlanGradesDesign(
    gradeViewModel: GradeViewModel,
    onBack: () -> Unit
) {

    BackHandler(onBack = onBack)

    val grades by gradeViewModel.grades
        .collectAsStateWithLifecycle()

    val dark = isSystemInDarkTheme()

    // Фирменные цвета UniPlan
    val background = if (dark)
        Color(0xFF181727)
    else
        Color(0xFFEEEDFC)

    val mainText = if (dark)
        Color(0xFFF5F2FF)
    else
        Color(0xFF191727)

    val secondaryText = if (dark)
        Color(0xFFC3BED4)
    else
        Color(0xFF777389)

    val surfaceColor = if (dark)
        Color(0xFF25243A)
    else
        Color.White

    val lavender = if (dark)
        Color(0xFF39345D)
    else
        Color(0xFFD4D2FA)

    val pink = if (dark)
        Color(0xFF56354F)
    else
        Color(0xFFF9CBF3)

    val peach = if (dark)
        Color(0xFF51432F)
    else
        Color(0xFFF9E3B2)

    val green = if (dark)
        Color(0xFF284B46)
    else
        Color(0xFFD4EDDF)

    val accent = if (dark)
        Color(0xFFC5BCFF)
    else
        Color(0xFF7868C4)

    val pastelColors = listOf(
        lavender, pink, peach, green
    )

    val chartColors = listOf(
        Color(0xFFA5A8F8),
        Color(0xFFF1AFDF),
        Color(0xFFF3D698),
        Color(0xFFABD9C0)
    )

    var showEditor by remember {
        mutableStateOf(false)
    }

    var editingGrade by remember {
        mutableStateOf<GradeEntity?>(null)
    }

    var deletingGrade by remember {
        mutableStateOf<GradeEntity?>(null)
    }

    // Средний балл
    val average = if (grades.isEmpty()) {
        0.0
    } else {
        grades.map { it.score }.average()
    }

    val bestGrade = grades.maxOfOrNull {
        it.score
    }

    // Группировка по предметам
    val groupedGrades = grades
        .groupBy {
            it.subject.trim().lowercase()
        }
        .values
        .sortedBy {
            it.first().subject.lowercase()
        }

    val animatedAverage by animateFloatAsState(
        targetValue = (average / 100.0)
            .toFloat()
            .coerceIn(0f, 1f),

        animationSpec = tween(1000),

        label = "AverageProgress"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(background),

        contentPadding = PaddingValues(18.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        // Заголовок
        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                FilledIconButton(
                    onClick = onBack,

                    colors = IconButtonDefaults
                        .filledIconButtonColors(
                            containerColor = surfaceColor,
                            contentColor = mainText
                        )
                ) {

                    Text("←", fontSize = 25.sp)
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "Успеваемость",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        color = mainText
                    )

                    Text(
                        text = "Мои оценки",
                        color = secondaryText,
                        fontSize = 13.sp
                    )
                }

                FilledIconButton(
                    onClick = {
                        editingGrade = null
                        showEditor = true
                    },

                    modifier = Modifier.size(48.dp),

                    colors = IconButtonDefaults
                        .filledIconButtonColors(
                            containerColor = mainText,
                            contentColor = background
                        )
                ) {

                    Text("+", fontSize = 28.sp)
                }
            }
        }

        // Карточка среднего балла
        item {

            Card(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(30.dp),

                colors = CardDefaults.cardColors(
                    containerColor = lavender,
                    contentColor = mainText
                )
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Column(
                        modifier = Modifier.weight(1f),

                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            text = "Средний балл",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Text(
                            text = if (grades.isEmpty())
                                "—"
                            else
                                gradeDesignNumber(
                                    animatedAverage.toDouble() * 100
                                ),

                            fontSize = 40.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = accent
                        )

                        Text(
                            text = "Из 100 баллов",
                            color = secondaryText,
                            fontSize = 14.sp
                        )
                    }

                    Box(
                        modifier = Modifier.size(100.dp),

                        contentAlignment =
                            Alignment.Center
                    ) {

                        CircularProgressIndicator(
                            progress = {
                                animatedAverage
                            },

                            modifier = Modifier.fillMaxSize(),

                            color = accent,

                            trackColor = surfaceColor.copy(
                                alpha = 0.65f
                            ),

                            strokeWidth = 9.dp
                        )

                        Text(
                            text = if (grades.isEmpty())
                                "—"
                            else
                                gradeDesignNumber(average),

                            fontSize = 20.sp,
                            color = accent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Дополнительная статистика
        item {

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                UniPlanGradeStatCard(
                    modifier = Modifier.weight(1f),
                    symbol = "▥",
                    title = "Всего оценок",
                    value = grades.size.toString(),
                    cardColor = pink,
                    textColor = mainText
                )

                UniPlanGradeStatCard(
                    modifier = Modifier.weight(1f),
                    symbol = "✦",
                    title = "Лучший балл",
                    value = bestGrade?.toString() ?: "—",
                    cardColor = peach,
                    textColor = mainText
                )
            }
        }

        // Столбчатая диаграмма
        if (groupedGrades.isNotEmpty()) {

            item {

                Card(
                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(28.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = surfaceColor,
                        contentColor = mainText
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(18.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = "По предметам",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Средний балл · от 0 до 100",
                            color = secondaryText,
                            fontSize = 12.sp
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(
                                    rememberScrollState()
                                ),

                            horizontalArrangement =
                                Arrangement.spacedBy(12.dp),

                            verticalAlignment =
                                Alignment.Bottom
                        ) {

                            groupedGrades
                                .forEachIndexed { index, group ->

                                    val subject =
                                        group.first().subject

                                    val subjectAverage =
                                        group.map {
                                            it.score
                                        }.average()

                                    UniPlanGradeBar(
                                        subject = subject,
                                        average = subjectAverage,

                                        barColor = chartColors[
                                            index % chartColors.size
                                        ],

                                        textColor = mainText,
                                        secondaryText = secondaryText
                                    )
                                }
                        }
                    }
                }
            }
        }

        // Заголовок списка
        item {

            Text(
                text = "Мои предметы",
                fontSize = 23.sp,
                fontWeight = FontWeight.SemiBold,
                color = mainText
            )
        }

        // Пустой экран
        if (grades.isEmpty()) {

            item {

                Card(
                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(28.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = surfaceColor,
                        contentColor = mainText
                    )
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),

                        horizontalAlignment =
                            Alignment.CenterHorizontally,

                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = "✦",
                            fontSize = 42.sp,
                            color = accent
                        )

                        Text(
                            text = "Пока нет оценок",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Добавь свой первый результат",
                            color = secondaryText,
                            textAlign = TextAlign.Center
                        )

                        Button(
                            onClick = {
                                editingGrade = null
                                showEditor = true
                            }
                        ) {

                            Text("Добавить оценку")
                        }
                    }
                }
            }

        } else {

            // Карточки предметов
            items(
                items = groupedGrades,

                key = {
                    it.first().subject.trim().lowercase()
                }
            ) { group ->

                val index =
                    groupedGrades.indexOf(group)

                val subject =
                    group.first().subject

                val subjectAverage =
                    group.map {
                        it.score
                    }.average()

                Card(
                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(28.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = pastelColors[
                            index % pastelColors.size
                        ],

                        contentColor = mainText
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(18.dp),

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
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = gradeDesignNumber(
                                    subjectAverage
                                ),

                                fontSize = 25.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        LinearProgressIndicator(
                            progress = {
                                (subjectAverage / 100.0)
                                    .toFloat()
                                    .coerceIn(0f, 1f)
                            },

                            modifier = Modifier.fillMaxWidth(),

                            color = accent,

                            trackColor = surfaceColor.copy(
                                alpha = 0.65f
                            )
                        )

                        Text(
                            text = "Оценок: ${group.size}",
                            fontSize = 12.sp,
                            color = secondaryText
                        )

                        group.forEach { grade ->

                            key(grade.id) {

                                var expanded by remember {
                                    mutableStateOf(false)
                                }

                                Surface(
                                    modifier =
                                        Modifier.fillMaxWidth(),

                                    shape =
                                        RoundedCornerShape(18.dp),

                                    color = surfaceColor.copy(
                                        alpha = 0.65f
                                    ),

                                    contentColor = mainText
                                ) {

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),

                                        verticalAlignment =
                                            Alignment.CenterVertically,

                                        horizontalArrangement =
                                            Arrangement.spacedBy(12.dp)
                                    ) {

                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .background(
                                                    surfaceColor,
                                                    CircleShape
                                                ),

                                            contentAlignment =
                                                Alignment.Center
                                        ) {

                                            Text(
                                                text =
                                                    grade.score.toString(),

                                                fontSize = 18.sp,

                                                fontWeight =
                                                    FontWeight.Bold
                                            )
                                        }

                                        Column(
                                            modifier =
                                                Modifier.weight(1f),

                                            verticalArrangement =
                                                Arrangement.spacedBy(4.dp)
                                        ) {

                                            Text(
                                                text = gradeDesignDate(
                                                    grade.date
                                                ),

                                                fontSize = 14.sp,

                                                fontWeight =
                                                    FontWeight.Medium
                                            )

                                            if (
                                                grade.note.isNotBlank()
                                            ) {

                                                Text(
                                                    text = grade.note,
                                                    fontSize = 12.sp,
                                                    color = secondaryText
                                                )
                                            }
                                        }

                                        Box {

                                            IconButton(
                                                onClick = {
                                                    expanded = true
                                                }
                                            ) {

                                                Text(
                                                    "⋯",
                                                    fontSize = 26.sp
                                                )
                                            }

                                            DropdownMenu(
                                                expanded = expanded,

                                                onDismissRequest = {
                                                    expanded = false
                                                }
                                            ) {

                                                DropdownMenuItem(
                                                    text = {
                                                        Text("Изменить")
                                                    },

                                                    onClick = {
                                                        expanded = false
                                                        editingGrade = grade
                                                        showEditor = true
                                                    }
                                                )

                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            "Удалить",
                                                            color =
                                                                MaterialTheme
                                                                    .colorScheme
                                                                    .error
                                                        )
                                                    },

                                                    onClick = {
                                                        expanded = false
                                                        deletingGrade = grade
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(12.dp))
        }
    }

    // Добавление и редактирование
    if (showEditor) {

        UniPlanGradeDesignEditor(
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

            shape = RoundedCornerShape(28.dp),

            title = {
                Text("Удалить оценку?")
            },

            text = {
                Text(
                    "${grade.subject} — ${grade.score} баллов"
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        gradeViewModel.deleteGrade(grade)
                        deletingGrade = null
                    }
                ) {

                    Text(
                        "Удалить",
                        color = MaterialTheme.colorScheme.error
                    )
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

// Маленькая карточка статистики
@Composable
private fun UniPlanGradeStatCard(
    modifier: Modifier,
    symbol: String,
    title: String,
    value: String,
    cardColor: Color,
    textColor: Color
) {

    Card(
        modifier = modifier,

        shape = RoundedCornerShape(26.dp),

        colors = CardDefaults.cardColors(
            containerColor = cardColor,
            contentColor = textColor
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            Text(symbol, fontSize = 26.sp)

            Text(
                text = value,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = title,
                fontSize = 13.sp
            )
        }
    }
}

// Анимированный столбец диаграммы
@Composable
private fun UniPlanGradeBar(
    subject: String,
    average: Double,
    barColor: Color,
    textColor: Color,
    secondaryText: Color
) {

    val animatedHeight by animateFloatAsState(
        targetValue = (average / 100.0)
            .toFloat()
            .coerceIn(0f, 1f),

        animationSpec = tween(900),

        label = "GradeBar"
    )

    Column(
        modifier = Modifier.width(72.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.spacedBy(8.dp)
    ) {

        Text(
            text = gradeDesignNumber(average),
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )

        Box(
            modifier = Modifier
                .height(120.dp)
                .width(36.dp),

            contentAlignment =
                Alignment.BottomCenter
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .background(
                        color = barColor.copy(
                            alpha = 0.15f
                        ),

                        shape = RoundedCornerShape(12.dp)
                    )
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(animatedHeight)
                    .background(
                        barColor,
                        RoundedCornerShape(12.dp)
                    )
            )
        }

        Text(
            text = subject,
            color = secondaryText,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// Окно добавления и редактирования оценки
@Composable
private fun UniPlanGradeDesignEditor(
    grade: GradeEntity?,
    onDismiss: () -> Unit,
    onSave: (GradeEntity) -> Unit
) {

    val context = LocalContext.current

    var subject by remember {
        mutableStateOf(grade?.subject ?: "")
    }

    var scoreText by remember {
        mutableStateOf(
            grade?.score?.toString() ?: ""
        )
    }

    var date by remember {
        mutableStateOf(
            grade?.date ?: LocalDate.now().toString()
        )
    }

    var note by remember {
        mutableStateOf(grade?.note ?: "")
    }

    val score = scoreText.toIntOrNull()

    val valid = subject.isNotBlank() &&
            score != null &&
            score in 0..100

    AlertDialog(
        onDismissRequest = onDismiss,

        shape = RoundedCornerShape(30.dp),

        title = {

            Text(
                text = if (grade == null)
                    "Новая оценка"
                else
                    "Изменить оценку",

                fontWeight = FontWeight.Bold
            )
        },

        text = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(
                        rememberScrollState()
                    ),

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
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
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
                        Text("Балл от 0 до 100")
                    },

                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),

                    isError = scoreText.isNotEmpty() &&
                            (score == null || score !in 0..100),

                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )

                OutlinedButton(
                    onClick = {

                        val selected = runCatching {
                            LocalDate.parse(date)
                        }.getOrElse {
                            LocalDate.now()
                        }

                        DatePickerDialog(
                            context,

                            { _, year, month, day ->

                                date = LocalDate.of(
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
                        "Дата: ${gradeDesignDate(date)}"
                    )
                }

                OutlinedTextField(
                    value = note,

                    onValueChange = {
                        note = it
                    },

                    label = {
                        Text("Заметка")
                    },

                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
            }
        },

        confirmButton = {

            Button(
                enabled = valid,

                onClick = {

                    val result = scoreText.toIntOrNull()

                    if (
                        result != null &&
                        result in 0..100 &&
                        subject.isNotBlank()
                    ) {

                        onSave(
                            GradeEntity(
                                id = grade?.id ?: 0,
                                subject = subject.trim(),
                                score = result,
                                date = date,
                                note = note.trim()
                            )
                        )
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
