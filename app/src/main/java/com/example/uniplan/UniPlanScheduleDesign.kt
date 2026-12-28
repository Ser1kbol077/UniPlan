
package com.example.uniplan

import android.app.TimePickerDialog

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape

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

import com.example.uniplan.data.local.LessonEntity
import com.example.uniplan.ui.viewmodel.LessonViewModel

import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale

private val shortDays = listOf(
    "Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"
)

private val fullDays = listOf(
    "Понедельник",
    "Вторник",
    "Среда",
    "Четверг",
    "Пятница",
    "Суббота",
    "Воскресенье"
)

@Composable
fun UniPlanScheduleDesign(
    lessonViewModel: LessonViewModel
) {

    val lessons by lessonViewModel.lessons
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

    val pastelColors = if (dark) {
        listOf(
            Color(0xFF39345D),
            Color(0xFF56354F),
            Color(0xFF51432F),
            Color(0xFF284B46)
        )
    } else {
        listOf(
            Color(0xFFD4D2FA),
            Color(0xFFF9CBF3),
            Color(0xFFF9E3B2),
            Color(0xFFD4EDDF)
        )
    }

    val today = LocalDate.now().dayOfWeek.value

    var selectedDay by rememberSaveable {
        mutableIntStateOf(today)
    }

    var showEditor by remember {
        mutableStateOf(false)
    }

    var editingLesson by remember {
        mutableStateOf<LessonEntity?>(null)
    }

    var deletingLesson by remember {
        mutableStateOf<LessonEntity?>(null)
    }

    val dayLessons = lessons
        .filter { it.dayOfWeek == selectedDay }
        .sortedBy { it.startTime }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(background),

        contentPadding = PaddingValues(18.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        // Заголовок расписания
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
                        text = "Расписание",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = mainText,
                        letterSpacing = (-1).sp
                    )

                    Text(
                        text = "Моя учебная неделя",
                        fontSize = 14.sp,
                        color = secondaryText
                    )
                }

                FilledIconButton(
                    onClick = {
                        editingLesson = null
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

                    Text(
                        text = "+",
                        fontSize = 28.sp
                    )
                }
            }
        }

        // Выбор дня недели
        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(5.dp)
            ) {

                shortDays.forEachIndexed { index, day ->

                    val dayNumber = index + 1

                    val selected =
                        selectedDay == dayNumber

                    Surface(
                        onClick = {
                            selectedDay = dayNumber
                        },

                        modifier = Modifier.weight(1f),

                        shape = RoundedCornerShape(20.dp),

                        color = if (selected)
                            Color(0xFFA5A8F8)
                        else
                            surfaceColor,

                        contentColor = if (selected)
                            Color(0xFF25203D)
                        else
                            mainText
                    ) {

                        Column(
                            modifier = Modifier
                                .padding(vertical = 16.dp),

                            horizontalAlignment =
                                Alignment.CenterHorizontally,

                            verticalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {

                            Text(
                                text = day,
                                fontSize = 13.sp,

                                fontWeight = if (selected)
                                    FontWeight.Bold
                                else
                                    FontWeight.Medium
                            )

                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(
                                        color = if (selected)
                                            Color(0xFF413584)
                                        else if (dayNumber == today)
                                            Color(0xFFA5A8F8)
                                        else
                                            secondaryText.copy(
                                                alpha = 0.25f
                                            ),

                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }
            }
        }

        // Название выбранного дня
        item {

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = fullDays[selectedDay - 1],
                    fontSize = 22.sp,
                    color = mainText,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "Занятий: ${dayLessons.size}",
                    color = secondaryText,
                    fontSize = 13.sp
                )
            }
        }

        // Если занятий нет
        if (dayLessons.isEmpty()) {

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
                            color = Color(0xFFA5A8F8)
                        )

                        Text(
                            text = "Нет занятий",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Свободный день",
                            color = secondaryText
                        )

                        OutlinedButton(
                            onClick = {
                                editingLesson = null
                                showEditor = true
                            }
                        ) {
                            Text("Добавить занятие")
                        }
                    }
                }
            }

        } else {

            // Карточки предметов
            items(
                items = dayLessons,
                key = { it.id }
            ) { lesson ->

                val index = dayLessons.indexOf(lesson)

                Card(
                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(28.dp),

                    colors = CardDefaults.cardColors(
                        containerColor =
                            pastelColors[index % pastelColors.size],

                        contentColor = mainText
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Text(
                                text = "${lesson.startTime} — ${lesson.endTime}",
                                color = mainText.copy(alpha = 0.75f),
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )

                            // Меню карточки
                            var expanded by remember {
                                mutableStateOf(false)
                            }

                            Box {

                                IconButton(
                                    onClick = {
                                        expanded = true
                                    }
                                ) {

                                    Text(
                                        text = "⋯",
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold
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
                                            editingLesson = lesson
                                            showEditor = true
                                        }
                                    )

                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "Удалить",
                                                color = MaterialTheme
                                                    .colorScheme.error
                                            )
                                        },

                                        onClick = {
                                            expanded = false
                                            deletingLesson = lesson
                                        }
                                    )
                                }
                            }
                        }

                        Text(
                            text = lesson.subject,
                            fontSize = 25.sp,
                            lineHeight = 30.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        if (lesson.teacher.isNotBlank()) {

                            Text(
                                text = lesson.teacher,
                                fontSize = 14.sp,
                                color = mainText.copy(
                                    alpha = 0.75f
                                )
                            )
                        }

                        if (lesson.room.isNotBlank()) {

                            Surface(
                                shape = CircleShape,

                                color = surfaceColor.copy(
                                    alpha = 0.70f
                                ),

                                contentColor = mainText
                            ) {

                                Text(
                                    text = "Аудитория ${lesson.room}",

                                    modifier = Modifier.padding(
                                        horizontal = 14.dp,
                                        vertical = 8.dp
                                    ),

                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Добавление и редактирование
    if (showEditor) {

        UniPlanLessonDialog(
            lesson = editingLesson,

            defaultDay = selectedDay,

            onDismiss = {
                showEditor = false
                editingLesson = null
            },

            onSave = { lesson ->

                lessonViewModel.saveLesson(lesson)

                selectedDay = lesson.dayOfWeek

                showEditor = false
                editingLesson = null
            }
        )
    }

    // Подтверждение удаления
    deletingLesson?.let { lesson ->

        AlertDialog(
            onDismissRequest = {
                deletingLesson = null
            },

            title = {
                Text("Удалить занятие?")
            },

            text = {
                Text(lesson.subject)
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        lessonViewModel.deleteLesson(lesson)

                        deletingLesson = null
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
                        deletingLesson = null
                    }
                ) {
                    Text("Отмена")
                }
            }
        )
    }
}

// Окно добавления занятия
@Composable
private fun UniPlanLessonDialog(
    lesson: LessonEntity?,
    defaultDay: Int,
    onDismiss: () -> Unit,
    onSave: (LessonEntity) -> Unit
) {

    var subject by remember {
        mutableStateOf(lesson?.subject ?: "")
    }

    var teacher by remember {
        mutableStateOf(lesson?.teacher ?: "")
    }

    var room by remember {
        mutableStateOf(lesson?.room ?: "")
    }

    var day by remember {
        mutableIntStateOf(
            lesson?.dayOfWeek ?: defaultDay
        )
    }

    var startTime by remember {
        mutableStateOf(
            lesson?.startTime ?: "09:00"
        )
    }

    var endTime by remember {
        mutableStateOf(
            lesson?.endTime ?: "10:30"
        )
    }

    var dayMenu by remember {
        mutableStateOf(false)
    }

    val validTime = runCatching {
        LocalTime.parse(startTime)
            .isBefore(LocalTime.parse(endTime))
    }.getOrDefault(false)

    AlertDialog(

        onDismissRequest = onDismiss,

        shape = RoundedCornerShape(30.dp),

        title = {

            Text(
                text = if (lesson == null)
                    "Новое занятие"
                else
                    "Изменить занятие",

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

                Box {

                    OutlinedButton(
                        onClick = {
                            dayMenu = true
                        },

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(16.dp)
                    ) {

                        Text(fullDays[day - 1] + " ▾")
                    }

                    DropdownMenu(
                        expanded = dayMenu,

                        onDismissRequest = {
                            dayMenu = false
                        }
                    ) {

                        fullDays.forEachIndexed { index, name ->

                            DropdownMenuItem(
                                text = {
                                    Text(name)
                                },

                                onClick = {
                                    day = index + 1
                                    dayMenu = false
                                }
                            )
                        }
                    }
                }

                UniPlanTimeButton(
                    label = "Начало",
                    time = startTime,
                    onTimeSelected = {
                        startTime = it
                    }
                )

                UniPlanTimeButton(
                    label = "Конец",
                    time = endTime,
                    onTimeSelected = {
                        endTime = it
                    }
                )

                if (!validTime) {

                    Text(
                        text = "Время окончания должно быть позже начала",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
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
                    value = teacher,
                    onValueChange = {
                        teacher = it
                    },
                    label = {
                        Text("Преподаватель")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
            }
        },

        confirmButton = {

            Button(
                enabled = subject.isNotBlank() && validTime,

                onClick = {

                    onSave(
                        LessonEntity(
                            id = lesson?.id ?: 0,
                            subject = subject.trim(),
                            dayOfWeek = day,
                            startTime = startTime,
                            endTime = endTime,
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

// Выбор времени занятия
@Composable
private fun UniPlanTimeButton(
    label: String,
    time: String,
    onTimeSelected: (String) -> Unit
) {

    val context = LocalContext.current

    OutlinedButton(
        onClick = {

            val selectedTime = runCatching {
                LocalTime.parse(time)
            }.getOrElse {
                LocalTime.of(9, 0)
            }

            TimePickerDialog(
                context,

                { _, hour, minute ->

                    onTimeSelected(
                        String.format(
                            Locale.ROOT,
                            "%02d:%02d",
                            hour,
                            minute
                        )
                    )
                },

                selectedTime.hour,
                selectedTime.minute,
                true

            ).show()
        },

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(16.dp)
    ) {

        Text("$label: $time")
    }
}
