
package com.example.uniplan

import com.example.uniplan.repository.LessonRepository
import com.example.uniplan.repository.ExamRepository
import com.example.uniplan.ui.viewmodel.ExamViewModel
import com.example.uniplan.ui.viewmodel.LessonViewModel
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.uniplan.data.local.UniPlanDatabase
import com.example.uniplan.data.repository.TaskRepository
import com.example.uniplan.ui.viewmodel.TaskViewModel
import com.example.uniplan.data.local.ExamDao
import com.example.uniplan.repository.GradeRepository
import com.example.uniplan.ui.viewmodel.GradeViewModel
import com.example.uniplan.ui.theme.UniPlanDesignTheme
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.activity.enableEdgeToEdge







class MainActivity : ComponentActivity() {

    // База данных заданий
    private val repository by lazy {
        val database = UniPlanDatabase.getInstance(
            applicationContext
        )
        TaskRepository(database.taskDao())
    }

    // База данных расписания
    private val lessonRepository by lazy {
        val database = UniPlanDatabase.getInstance(
            applicationContext
        )
        LessonRepository(database.lessonDao())
    }

    // База данных экзаменов
    private val examRepository by lazy {
        val database = UniPlanDatabase.getInstance(
            applicationContext
        )
        ExamRepository(database.examDao())
    }

    private val gradeRepository by lazy {
        val database = UniPlanDatabase.getInstance(
            applicationContext
        )

        GradeRepository(database.gradeDao())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.createChannel(this)



        setContent {

            UniPlanDesignTheme {

                val taskViewModel: TaskViewModel = viewModel(
                    factory = TaskViewModel.factory(repository)
                )

                val lessonViewModel: LessonViewModel = viewModel(
                    factory = LessonViewModel.factory(lessonRepository)
                )

                val examViewModel: ExamViewModel = viewModel(
                    factory = ExamViewModel.factory(examRepository)
                )

                val gradeViewModel: GradeViewModel = viewModel(
                    factory = GradeViewModel.factory(gradeRepository)
                )



                UniPlanLanguageProvider {

                    UniPlanEntry {

                        UniPlanMainScreen(
                            taskViewModel = taskViewModel,
                            lessonViewModel = lessonViewModel,
                            examViewModel = examViewModel,
                            gradeViewModel = gradeViewModel
                        )
                    }
                }


            }
        }

    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniPlanScreen(
    taskViewModel: TaskViewModel
) {

    // Загружаем задания из базы данных
    val tasks by taskViewModel.tasks.collectAsStateWithLifecycle()

    var showDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var newTitle by rememberSaveable {
        mutableStateOf("")
    }

    val completedCount = tasks.count { it.isDone }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("UniPlan")
                }
            )
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    showDialog = true
                }
            ) {
                Text(
                    "+",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Мои задания",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Выполнено $completedCount из ${tasks.size}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(16.dp))

            if (tasks.isEmpty()) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Заданий пока нет. Нажми +")
                }

            } else {

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {

                    items(
                        items = tasks,
                        key = { it.id }
                    ) { task ->

                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Checkbox(
                                    checked = task.isDone,
                                    onCheckedChange = { checked ->
                                        taskViewModel.setCompleted(
                                            task.id,
                                            checked
                                        )
                                    }
                                )

                                Text(
                                    text = task.title,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 4.dp),
                                    textDecoration =
                                        if (task.isDone)
                                            TextDecoration.LineThrough
                                        else
                                            TextDecoration.None
                                )

                                TextButton(
                                    onClick = {
                                        taskViewModel.deleteTask(
                                            task.id
                                        )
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

    // Окно добавления задания
    if (showDialog) {

        AlertDialog(
            onDismissRequest = {
                showDialog = false
                newTitle = ""
            },

            title = {
                Text("Новое задание")
            },

            text = {
                OutlinedTextField(
                    value = newTitle,
                    onValueChange = {
                        newTitle = it
                    },
                    label = {
                        Text("Название задания")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },

            confirmButton = {
                TextButton(
                    enabled = newTitle.isNotBlank(),
                    onClick = {
                        taskViewModel.addTask(newTitle)
                        newTitle = ""
                        showDialog = false
                    }
                ) {
                    Text("Добавить")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        showDialog = false
                        newTitle = ""
                    }
                ) {
                    Text("Отмена")
                }
            }
        )
    }
}
