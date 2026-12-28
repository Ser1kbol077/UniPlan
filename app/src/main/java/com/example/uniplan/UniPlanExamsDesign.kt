
package com.example.uniplan

import android.app.DatePickerDialog
import android.app.TimePickerDialog

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.uniplan.data.local.ExamEntity
import com.example.uniplan.ui.viewmodel.ExamViewModel

import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

private val examDesignLocale =
    Locale.forLanguageTag("ru")

@Composable
fun UniPlanExamsDesign(
    examViewModel: ExamViewModel
) {

    val exams by examViewModel.exams
        .collectAsStateWithLifecycle()

    val dark = isSystemInDarkTheme()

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

    val today = LocalDate.now()

    var selectedDateText by rememberSaveable {
        mutableStateOf(today.toString())
    }

    var monthText by rememberSaveable {
        mutableStateOf(
            YearMonth.from(today).toString()
        )
    }

    val selectedDate =
        LocalDate.parse(selectedDateText)

    val currentMonth =
        YearMonth.parse(monthText)

    var showEditor by remember {
        mutableStateOf(false)
    }

    var editingExam by remember {
        mutableStateOf<ExamEntity?>(null)
    }

    var deletingExam by remember {
        mutableStateOf<ExamEntity?>(null)
    }

    var showAll by rememberSaveable {
        mutableStateOf(false)
    }

    // Предстоящие экзамены
    val upcomingExams = exams.filter {

        !it.isCompleted &&
                it.examDate >= today.toString()

    }.sortedWith(
        compareBy(
            { it.examDate },
            { it.examTime }
        )
    )

    val nearestExam = upcomingExams.firstOrNull()

    val remainingDays = nearestExam?.let {

        runCatching {

            ChronoUnit.DAYS.between(
                today,
                LocalDate.parse(it.examDate)
            )

        }.getOrNull()
    }

    val visibleExams = if (showAll) {

        exams.sortedWith(
            compareBy(
                { it.examDate },
                { it.examTime }
            )
        )

    } else {

        exams.filter {
            it.examDate == selectedDateText
        }.sortedBy {
            it.examTime
        }
    }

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
                    Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "Экзамены",
                        fontSize = 32.sp,
                        color = mainText,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1).sp
                    )

                    Text(
                        text = "Моя сессия",
                        fontSize = 14.sp,
                        color = secondaryText
                    )
                }

                FilledIconButton(

                    onClick = {
                        editingExam = null
                        showEditor = true
                    },

                    modifier = Modifier.size(52.dp),

                    shape = CircleShape,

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

        // Карточка ближайшего экзамена
        item {

            Card(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(30.dp),

                colors = CardDefaults.cardColors(
                    containerColor = lavender,
                    contentColor = mainText
                )
            ) {

                Column(
                    modifier = Modifier.padding(22.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    Text(
                        text = "Ближайший экзамен",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )

                    if (
                        nearestExam != null &&
                        remainingDays != null
                    ) {

                        Text(
                            text = when (remainingDays) {

                                0L -> "Сегодня"

                                1L -> "Завтра"

                                else -> "$remainingDays дн."
                            },

                            fontSize = 36.sp,
                            color = accent,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Text(
                            text = nearestExam.subject,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "Время: ${nearestExam.examTime}",
                            color = secondaryText,
                            fontSize = 14.sp
                        )

                    } else {

                        Text(
                            text = "Экзаменов нет",
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Календарь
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
                    modifier = Modifier.padding(12.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        IconButton(
                            onClick = {

                                monthText = currentMonth
                                    .minusMonths(1)
                                    .toString()
                            }
                        ) {

                            Text(
                                text = "‹",
                                fontSize = 32.sp,
                                color = accent
                            )
                        }

                        Text(
                            text = currentMonth.format(
                                DateTimeFormatter.ofPattern(
                                    "LLLL yyyy",
                                    examDesignLocale
                                )
                            ).replaceFirstChar {
                                it.uppercase()
                            },

                            modifier = Modifier.weight(1f),

                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,

                            textAlign = androidx.compose.ui
                                .text.style.TextAlign.Center
                        )

                        IconButton(
                            onClick = {

                                monthText = currentMonth
                                    .plusMonths(1)
                                    .toString()
                            }
                        ) {

                            Text(
                                text = "›",
                                fontSize = 32.sp,
                                color = accent
                            )
                        }
                    }

                    // Дни недели
                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        listOf(
                            "Пн", "Вт", "Ср",
                            "Чт", "Пт", "Сб", "Вс"
                        ).forEach { day ->

                            Box(
                                modifier = Modifier.weight(1f),

                                contentAlignment =
                                    Alignment.Center
                            ) {

                                Text(
                                    text = day,
                                    color = secondaryText,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    // Плавная смена месяцев
                    Crossfade(
                        targetState = currentMonth,
                        label = "CalendarMonth"
                    ) { month ->

                        val firstDay =
                            month.atDay(1)

                        val offset =
                            firstDay.dayOfWeek.value - 1

                        val daysCount =
                            month.lengthOfMonth()

                        val weeks =
                            (offset + daysCount + 6) / 7

                        Column(
                            verticalArrangement =
                                Arrangement.spacedBy(4.dp)
                        ) {

                            repeat(weeks) { week ->

                                Row(
                                    modifier =
                                        Modifier.fillMaxWidth()
                                ) {

                                    repeat(7) { column ->

                                        val day =
                                            week * 7 +
                                                    column -
                                                    offset + 1

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp),

                                            contentAlignment =
                                                Alignment.Center
                                        ) {

                                            if (
                                                day in 1..daysCount
                                            ) {

                                                val date =
                                                    month.atDay(day)

                                                val selected =
                                                    date == selectedDate

                                                val hasExam =
                                                    exams.any {

                                                        it.examDate ==
                                                                date.toString() &&
                                                                !it.isCompleted
                                                    }

                                                val isToday =
                                                    date == today

                                                val dayColor =
                                                    when {

                                                        selected ->
                                                            Color(0xFFA5A8F8)

                                                        hasExam ->
                                                            pink

                                                        isToday ->
                                                            lavender

                                                        else ->
                                                            Color.Transparent
                                                    }

                                                Surface(
                                                    onClick = {

                                                        selectedDateText =
                                                            date.toString()

                                                        showAll = false
                                                    },

                                                    modifier =
                                                        Modifier.size(38.dp),

                                                    shape = CircleShape,

                                                    color = dayColor,

                                                    contentColor =
                                                        if (selected)
                                                            Color(0xFF25203D)
                                                        else
                                                            mainText
                                                ) {

                                                    Column(
                                                        horizontalAlignment =
                                                            Alignment.CenterHorizontally,

                                                        verticalArrangement =
                                                            Arrangement.Center
                                                    ) {

                                                        Text(
                                                            text = day.toString(),

                                                            fontSize = 14.sp,

                                                            fontWeight =
                                                                if (selected || isToday)
                                                                    FontWeight.Bold
                                                                else
                                                                    FontWeight.Normal
                                                        )

                                                        if (hasExam) {

                                                            Box(
                                                                modifier = Modifier
                                                                    .padding(top = 2.dp)
                                                                    .size(4.dp)
                                                                    .background(
                                                                        Color(0xFFB05294),
                                                                        CircleShape
                                                                    )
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

                    TextButton(
                        onClick = {

                            selectedDateText =
                                today.toString()

                            monthText =
                                YearMonth.from(today)
                                    .toString()

                            showAll = false
                        },

                        modifier = Modifier.align(
                            Alignment.CenterHorizontally
                        )
                    ) {

                        Text("Сегодня", color = accent)
                    }
                }
            }
        }

        // Заголовок списка
        item {

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = if (showAll) {

                        "Все экзамены"

                    } else {

                        selectedDate.format(
                            DateTimeFormatter.ofPattern(
                                "d MMMM",
                                examDesignLocale
                            )
                        )
                    },

                    modifier = Modifier.weight(1f),

                    color = mainText,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.SemiBold
                )

                TextButton(
                    onClick = {
                        showAll = !showAll
                    }
                ) {

                    Text(
                        text = if (showAll)
                            "По дате"
                        else
                            "Все →",

                        color = accent
                    )
                }
            }
        }

        // Пустой список
        if (visibleExams.isEmpty()) {

            item {

                Card(
                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(26.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = surfaceColor,
                        contentColor = mainText
                    )
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(25.dp),

                        horizontalAlignment =
                            Alignment.CenterHorizontally,

                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        Text(
                            text = "✦",
                            fontSize = 40.sp,
                            color = accent
                        )

                        Text(
                            text = "Нет экзаменов",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedButton(
                            onClick = {
                                editingExam = null
                                showEditor = true
                            }
                        ) {

                            Text("Добавить экзамен")
                        }
                    }
                }
            }

        } else {

            items(
                items = visibleExams,
                key = { it.id }
            ) { exam ->

                var expanded by remember {
                    mutableStateOf(false)
                }

                val colors = listOf(
                    lavender, pink, peach
                )

                val cardColor =
                    if (exam.isCompleted)
                        green
                    else
                        colors[exam.id % colors.size]

                Card(
                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(28.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = cardColor,
                        contentColor = mainText
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(18.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),

                            verticalAlignment =
                                Alignment.CenterVertically,

                            horizontalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {

                            Surface(
                                shape = RoundedCornerShape(18.dp),

                                color = surfaceColor.copy(
                                    alpha = 0.75f
                                ),

                                contentColor = mainText
                            ) {

                                Column(
                                    modifier =
                                        Modifier.padding(14.dp),

                                    horizontalAlignment =
                                        Alignment.CenterHorizontally
                                ) {

                                    Text(
                                        text = exam.examDate
                                            .takeLast(2),

                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        text = runCatching {

                                            LocalDate.parse(
                                                exam.examDate
                                            ).format(
                                                DateTimeFormatter.ofPattern(
                                                    "MMM",
                                                    examDesignLocale
                                                )
                                            )

                                        }.getOrElse { "" },

                                        fontSize = 12.sp
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),

                                verticalArrangement =
                                    Arrangement.spacedBy(6.dp)
                            ) {

                                Text(
                                    text = exam.subject,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "Время: ${exam.examTime}",
                                    fontSize = 13.sp
                                )

                                if (exam.room.isNotBlank()) {

                                    Text(
                                        text = "Аудитория ${exam.room}",
                                        fontSize = 13.sp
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
                                        text = "⋯",
                                        fontSize = 28.sp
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
                                            editingExam = exam
                                            showEditor = true
                                        }
                                    )

                                    DropdownMenuItem(
                                        text = {

                                            Text(
                                                if (exam.isCompleted)
                                                    "Вернуть в активные"
                                                else
                                                    "Экзамен сдан"
                                            )
                                        },

                                        onClick = {

                                            expanded = false

                                            examViewModel.saveExam(
                                                exam.copy(
                                                    isCompleted =
                                                        !exam.isCompleted
                                                )
                                            )
                                        }
                                    )

                                    DropdownMenuItem(
                                        text = {

                                            Text(
                                                "Удалить",
                                                color = MaterialTheme
                                                    .colorScheme.error
                                            )
                                        },

                                        onClick = {

                                            expanded = false
                                            deletingExam = exam
                                        }
                                    )
                                }
                            }
                        }

                        if (exam.notes.isNotBlank()) {

                            Text(
                                text = exam.notes,
                                fontSize = 13.sp
                            )
                        }

                        Surface(
                            shape = CircleShape,

                            color = surfaceColor.copy(
                                alpha = 0.65f
                            ),

                            contentColor = mainText
                        ) {

                            Text(
                                text = if (exam.isCompleted)
                                    "✓ Экзамен сдан"
                                else
                                    "Подготовка",

                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 7.dp
                                ),

                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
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

        UniPlanExamDesignDialog(

            exam = editingExam,

            defaultDate = selectedDateText,

            onDismiss = {
                showEditor = false
                editingExam = null
            },

            onSave = { exam ->

                examViewModel.saveExam(exam)

                selectedDateText = exam.examDate

                monthText = YearMonth.from(
                    LocalDate.parse(exam.examDate)
                ).toString()

                showAll = false
                showEditor = false
                editingExam = null
            }
        )
    }

    // Подтверждение удаления
    deletingExam?.let { exam ->

        AlertDialog(
            onDismissRequest = {
                deletingExam = null
            },

            title = {
                Text("Удалить экзамен?")
            },

            text = {
                Text(exam.subject)
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        examViewModel.deleteExam(exam)

                        deletingExam = null
                    }
                ) {

                    Text(
                        text = "Удалить",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        deletingExam = null
                    }
                ) {

                    Text("Отмена")
                }
            }
        )
    }
}

// Окно добавления экзамена
@Composable
private fun UniPlanExamDesignDialog(
    exam: ExamEntity?,
    defaultDate: String,
    onDismiss: () -> Unit,
    onSave: (ExamEntity) -> Unit
) {

    val context = LocalContext.current

    var subject by remember {
        mutableStateOf(exam?.subject ?: "")
    }

    var date by remember {
        mutableStateOf(
            exam?.examDate ?: defaultDate
        )
    }

    var time by remember {
        mutableStateOf(
            exam?.examTime ?: "09:00"
        )
    }

    var room by remember {
        mutableStateOf(exam?.room ?: "")
    }

    var notes by remember {
        mutableStateOf(exam?.notes ?: "")
    }

    AlertDialog(

        onDismissRequest = onDismiss,

        shape = RoundedCornerShape(30.dp),

        title = {

            Text(
                text = if (exam == null)
                    "Новый экзамен"
                else
                    "Изменить экзамен",

                fontWeight = FontWeight.Bold
            )
        },

        text = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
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

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(16.dp)
                )

                // Выбор даты
                OutlinedButton(
                    onClick = {

                        val selected =
                            LocalDate.parse(date)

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
                        "Дата: " + LocalDate.parse(date)
                            .format(
                                DateTimeFormatter.ofPattern(
                                    "dd.MM.yyyy"
                                )
                            )
                    )
                }

                // Выбор времени
                OutlinedButton(
                    onClick = {

                        val selected =
                            LocalTime.parse(time)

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

                            selected.hour,
                            selected.minute,
                            true

                        ).show()
                    },

                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text("Время: $time")
                }

                OutlinedTextField(
                    value = room,

                    onValueChange = {
                        room = it
                    },

                    label = {
                        Text("Аудитория")
                    },

                    singleLine = true,

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(16.dp)
                )

                OutlinedTextField(
                    value = notes,

                    onValueChange = {
                        notes = it
                    },

                    label = {
                        Text("Заметки")
                    },

                    minLines = 2,

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(16.dp)
                )
            }
        },

        confirmButton = {

            Button(
                enabled = subject.isNotBlank(),

                onClick = {

                    onSave(
                        ExamEntity(
                            id = exam?.id ?: 0,
                            subject = subject.trim(),
                            examDate = date,
                            examTime = time,
                            room = room.trim(),
                            notes = notes.trim(),
                            isCompleted =
                                exam?.isCompleted ?: false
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
