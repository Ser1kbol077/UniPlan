
package com.example.uniplan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.uniplan.ui.viewmodel.TaskViewModel
import com.example.uniplan.ui.viewmodel.LessonViewModel
import com.example.uniplan.ui.viewmodel.ExamViewModel
import java.time.LocalDate
import com.example.uniplan.ui.viewmodel.GradeViewModel
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween










@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniPlanMainScreen(
    taskViewModel: TaskViewModel,
    lessonViewModel: LessonViewModel,
    examViewModel: ExamViewModel,
    gradeViewModel: GradeViewModel
) {

    var selectedTab by rememberSaveable {
        mutableIntStateOf(0)
    }

    var showGrades by rememberSaveable {
        mutableStateOf(false)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,

        bottomBar = {
            UniPlanNavigation(
                selectedTab = selectedTab,
                onTabSelected = { index ->
                    selectedTab = index
                    showGrades = false
                }
            )
        }

    ) { padding ->

        Crossfade(
            targetState = selectedTab,


            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding),


            animationSpec = tween(300),

            label = "ScreenTransition"

        ) { tab ->

            when (tab) {

                0 -> UniPlanHomeDesign(
                    taskViewModel = taskViewModel,
                    lessonViewModel = lessonViewModel,
                    examViewModel = examViewModel,

                    onOpenTasks = {
                        selectedTab = 2
                    },

                    onOpenSchedule = {
                        selectedTab = 1
                    },

                    onOpenExams = {
                        selectedTab = 3
                    }
                )


                1 -> UniPlanScheduleDesign(lessonViewModel)

                2 -> UniPlanTasksDesign(taskViewModel)

                3 -> UniPlanExamsDesign(examViewModel)



                4 -> {
                    if (showGrades) {


                        UniPlanGradesDesign(
                            gradeViewModel = gradeViewModel,

                            onBack = {
                                showGrades = false
                            }
                        )

                    } else {

                        UniPlanProfileDesign(
                            taskViewModel = taskViewModel,
                            gradeViewModel = gradeViewModel,

                            onOpenGrades = {
                                showGrades = true
                            }
                        )
                    }
                }


                else -> Unit
            }
        }
    }
}





@Composable
fun HomeScreen(
    taskViewModel: TaskViewModel,
    lessonViewModel: LessonViewModel,
    examViewModel: ExamViewModel,
    onOpenTasks: () -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenExams: () -> Unit
) {



    val tasks by taskViewModel.tasks
        .collectAsStateWithLifecycle()

    val completed = tasks.count { it.isDone }

    val progress = if (tasks.isEmpty()) {
        0f
    } else {
        completed.toFloat() / tasks.size
    }


    val pendingTasks = tasks
        .filter { !it.isDone }
        .take(3)


    val exams by examViewModel.exams
        .collectAsStateWithLifecycle()

    val today = LocalDate.now().toString()

    val upcomingExams = exams
        .filter {
            !it.isCompleted && it.examDate >= today
        }
        .sortedWith(
            compareBy({ it.examDate }, { it.examTime })
        )
        .take(3)


// Получаем занятия из Room Database
    val lessons by lessonViewModel.lessons
        .collectAsStateWithLifecycle()

// Определяем сегодняшний день недели
// Понедельник = 1, воскресенье = 7
    val todayDayOfWeek = LocalDate.now().dayOfWeek.value

// Получаем пары на сегодня
    val todayLessons = lessons
        .filter {
            it.dayOfWeek == todayDayOfWeek
        }
        .sortedBy {
            it.startTime
        }




    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        Text(
            text = "UniPlan",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Добро пожаловать!",
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = "Планируй учёбу и достигай целей",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.elevatedCardColors(
                containerColor =
                    MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "Мой прогресс",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Выполнено $completed из ${tasks.size}"
                )

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "${(progress * 100).toInt()}% выполнено"
                )
            }
        }


// Заголовок расписания
        Text(
            text = "Расписание на сегодня",
            style = MaterialTheme.typography.titleLarge
        )

// Карточка сегодняшних занятий
        ElevatedCard(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                if (todayLessons.isEmpty()) {

                    Text(
                        text = "Сегодня занятий нет",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                } else {

                    todayLessons.forEach { lesson ->

                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {

                            Text(
                                text = lesson.subject,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = "${lesson.startTime} – ${lesson.endTime}",
                                color = MaterialTheme.colorScheme.primary
                            )

                            if (lesson.room.isNotBlank()) {
                                Text(
                                    text = "Аудитория: ${lesson.room}"
                                )
                            }

                            if (lesson.teacher.isNotBlank()) {
                                Text(
                                    text = "Преподаватель: ${lesson.teacher}"
                                )
                            }
                        }

                        HorizontalDivider()
                    }
                }

                Button(
                    onClick = onOpenSchedule,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Открыть расписание")
                }
            }
        }



        Text(
            text = "Ближайшие экзамены",
            style = MaterialTheme.typography.titleLarge
        )

        ElevatedCard(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                if (upcomingExams.isEmpty()) {

                    Text("Ближайших экзаменов нет")

                } else {

                    upcomingExams.forEach { exam ->

                        Text(
                            text = exam.subject,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = "${exam.examDate} • ${exam.examTime}",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Button(
                    onClick = onOpenExams,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Открыть экзамены")
                }
            }
        }
    }
}

@Composable
fun PlaceholderScreen(
    title: String,
    description: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = description,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
