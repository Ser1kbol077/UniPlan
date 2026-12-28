
package com.example.uniplan

import android.content.Context

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.uniplan.ui.viewmodel.TaskViewModel
import com.example.uniplan.ui.viewmodel.LessonViewModel
import com.example.uniplan.ui.viewmodel.ExamViewModel

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun UniPlanHomeDesign(
    taskViewModel: TaskViewModel,
    lessonViewModel: LessonViewModel,
    examViewModel: ExamViewModel,
    onOpenTasks: () -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenExams: () -> Unit
) {

    val tasks by taskViewModel.tasks
        .collectAsStateWithLifecycle()

    val lessons by lessonViewModel.lessons
        .collectAsStateWithLifecycle()

    val exams by examViewModel.exams
        .collectAsStateWithLifecycle()

    val context = LocalContext.current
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

    val cardColor = if (dark)
        Color(0xFF25243A)
    else
        Color.White

    val accent = if (dark)
        Color(0xFFC5BCFF)
    else
        Color(0xFF6559A8)

    // Имя студента из профиля
    val preferences = context.getSharedPreferences(
        "uniplan_profile",
        Context.MODE_PRIVATE
    )

    val studentName = preferences
        .getString("student_name", "")
        .orEmpty()
        .trim()

    // Сегодняшняя дата
    val today = LocalDate.now()

    val dateText = today.format(
        DateTimeFormatter.ofPattern(
            "EEEE, d MMMM",
            Locale.forLanguageTag("ru")
        )
    )

    val todayLessons = lessons.filter {
        it.dayOfWeek == today.dayOfWeek.value
    }.sortedBy {
        it.startTime
    }

    val upcomingExams = exams.filter {
        !it.isCompleted &&
                it.examDate >= today.toString()
    }.sortedWith(
        compareBy(
            { it.examDate },
            { it.examTime }
        )
    )

    val completedTasks = tasks.count {
        it.isDone
    }

    val progress = if (tasks.isEmpty()) {
        0f
    } else {
        completedTasks.toFloat() / tasks.size
    }

    // Анимация прогресса
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(1000),
        label = "HomeProgress"
    )

    // Плавное покачивание маскота
    val transition = rememberInfiniteTransition(
        label = "HomeMascot"
    )

    val floating by transition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                1800,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "MascotFloating"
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

            Column {

                Text(
                    text = "UniPlan",
                    color = mainText,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-1).sp
                )

                Text(
                    text = dateText.replaceFirstChar {
                        it.uppercase()
                    },
                    fontSize = 14.sp,
                    color = secondaryText
                )
            }
        }

        // Карточка приветствия с маскотом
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
                        .padding(18.dp),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        Text(
                            text = if (studentName.isBlank())
                                "Привет!"
                            else
                                "Привет,\n$studentName!",

                            fontSize = 25.sp,
                            lineHeight = 30.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Планируй.\nУчись. Достигай.",
                            color = secondaryText,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = cardColor.copy(
                                alpha = 0.75f
                            )
                        ) {

                            Text(
                                text = "Мой учебный день",
                                color = mainText,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 8.dp
                                )
                            )
                        }
                    }

                    Image(
                        painter = painterResource(
                            R.drawable.uniplan_mascot
                        ),

                        contentDescription =
                            "Маскот UniPlan",

                        contentScale = ContentScale.Fit,

                        modifier = Modifier
                            .width(135.dp)
                            .height(165.dp)
                            .graphicsLayer {
                                translationY =
                                    floating.dp.toPx()
                            }
                    )
                }
            }
        }

        item {

            Text(
                text = "Моя учёба",
                fontSize = 23.sp,
                fontWeight = FontWeight.SemiBold,
                color = mainText
            )
        }

        // Карточки заданий и экзаменов
        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Card(
                    onClick = onOpenTasks,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(26.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = pink,
                        contentColor = mainText
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.SpaceBetween
                        ) {

                            Text(
                                "✓",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text("↗", fontSize = 22.sp)
                        }

                        Text(
                            text = "$completedTasks/${tasks.size}",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Задания",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )

                        LinearProgressIndicator(
                            progress = { animatedProgress },

                            modifier = Modifier.fillMaxWidth(),

                            color = accent,

                            trackColor = cardColor.copy(
                                alpha = 0.65f
                            )
                        )
                    }
                }

                Card(
                    onClick = onOpenExams,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(26.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = peach,
                        contentColor = mainText
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.SpaceBetween
                        ) {

                            Text(
                                "✦",
                                fontSize = 24.sp
                            )

                            Text("↗", fontSize = 22.sp)
                        }

                        Text(
                            text = upcomingExams.size.toString(),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Экзамены",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Text(
                            text = "Предстоящие",
                            color = secondaryText,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Расписание
        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "Сегодня",
                    color = mainText,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )

                TextButton(
                    onClick = onOpenSchedule
                ) {

                    Text(
                        text = "Все пары →",
                        color = accent
                    )
                }
            }
        }

        if (todayLessons.isEmpty()) {

            item {

                Card(
                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(24.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = cardColor,
                        contentColor = mainText
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(6.dp)
                    ) {

                        Text(
                            text = "Сегодня нет занятий",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 17.sp
                        )

                        Text(
                            text = "Время отдохнуть!",
                            color = secondaryText,
                            fontSize = 14.sp
                        )
                    }
                }
            }

        } else {

            todayLessons.forEachIndexed { index, lesson ->

                item {

                    Card(
                        onClick = onOpenSchedule,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),

                        colors = CardDefaults.cardColors(
                            containerColor = cardColor,
                            contentColor = mainText
                        )
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),

                            verticalAlignment =
                                Alignment.CenterVertically,

                            horizontalArrangement =
                                Arrangement.spacedBy(14.dp)
                        ) {

                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .background(
                                        color = if (index % 2 == 0)
                                            lavender
                                        else
                                            pink,

                                        shape =
                                            RoundedCornerShape(16.dp)
                                    ),

                                contentAlignment =
                                    Alignment.Center
                            ) {

                                Text(
                                    text = lesson.subject
                                        .take(1)
                                        .uppercase(),

                                    color = mainText,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement =
                                    Arrangement.spacedBy(5.dp)
                            ) {

                                Text(
                                    text = lesson.subject,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Text(
                                    text = "${lesson.startTime} — ${lesson.endTime}",
                                    fontSize = 13.sp,
                                    color = secondaryText
                                )

                                if (lesson.room.isNotBlank()) {

                                    Text(
                                        text = "Аудитория ${lesson.room}",
                                        fontSize = 12.sp,
                                        color = secondaryText
                                    )
                                }
                            }

                            Text(
                                text = "›",
                                fontSize = 26.sp,
                                color = secondaryText
                            )
                        }
                    }
                }
            }
        }

        // Ближайшие экзамены
        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "Ближайшие экзамены",
                    fontSize = 20.sp,
                    color = mainText,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )

                TextButton(
                    onClick = onOpenExams
                ) {
                    Text("Все →", color = accent)
                }
            }
        }

        if (upcomingExams.isEmpty()) {

            item {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = cardColor,
                        contentColor = mainText
                    )
                ) {

                    Text(
                        text = "Ближайших экзаменов нет",
                        modifier = Modifier.padding(20.dp),
                        fontSize = 15.sp
                    )
                }
            }

        } else {

            upcomingExams.take(3).forEach { exam ->

                item {

                    val examDate = runCatching {
                        LocalDate.parse(exam.examDate)
                            .format(
                                DateTimeFormatter.ofPattern(
                                    "dd.MM.yyyy"
                                )
                            )
                    }.getOrElse {
                        exam.examDate
                    }

                    Card(
                        onClick = onOpenExams,
                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(24.dp),

                        colors = CardDefaults.cardColors(
                            containerColor = lavender,
                            contentColor = mainText
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(18.dp),

                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            Text(
                                text = exam.subject,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                text = "$examDate · ${exam.examTime}",
                                color = secondaryText,
                                fontSize = 14.sp
                            )

                            if (exam.room.isNotBlank()) {

                                Text(
                                    text = "Аудитория ${exam.room}",
                                    color = secondaryText,
                                    fontSize = 13.sp
                                )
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
}
