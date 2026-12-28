
package com.example.uniplan

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.uniplan.data.local.TaskEntity
import com.example.uniplan.ui.viewmodel.TaskViewModel

@Composable
fun UniPlanTasksDesign(
    taskViewModel: TaskViewModel
) {

    val tasks by taskViewModel.tasks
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

    val green = if (dark)
        Color(0xFF284B46)
    else
        Color(0xFFD4EDDF)

    val accent = if (dark)
        Color(0xFFC5BCFF)
    else
        Color(0xFF7868C4)

    val pastelColors = if (dark) {
        listOf(
            Color(0xFF39345D),
            Color(0xFF56354F),
            Color(0xFF51432F)
        )
    } else {
        listOf(
            Color(0xFFD4D2FA),
            Color(0xFFF9CBF3),
            Color(0xFFF9E3B2)
        )
    }

    var selectedFilter by rememberSaveable {
        mutableIntStateOf(0)
    }

    var showAddDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var newTask by rememberSaveable {
        mutableStateOf("")
    }

    var deletingTask by remember {
        mutableStateOf<TaskEntity?>(null)
    }

    val completedTasks = tasks.count {
        it.isDone
    }

    val progress = if (tasks.isEmpty()) {
        0f
    } else {
        completedTasks.toFloat() / tasks.size
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(
            durationMillis = 700,
            easing = FastOutSlowInEasing
        ),
        label = "TaskProgress"
    )

    // Фильтрация заданий
    val filteredTasks = when (selectedFilter) {

        1 -> tasks.filter {
            !it.isDone
        }

        2 -> tasks.filter {
            it.isDone
        }

        else -> tasks
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(background),

        contentPadding = PaddingValues(18.dp),

        verticalArrangement =
            Arrangement.spacedBy(14.dp)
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
                        text = "Задания",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = mainText,
                        letterSpacing = (-1).sp
                    )

                    Text(
                        text = "Мои учебные цели",
                        fontSize = 14.sp,
                        color = secondaryText
                    )
                }

                FilledIconButton(
                    onClick = {
                        newTask = ""
                        showAddDialog = true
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

        // Карточка прогресса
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
                        Arrangement.spacedBy(18.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Column(
                            modifier = Modifier.weight(1f),

                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            Text(
                                text = "Мой прогресс",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )

                            Text(
                                text = "${(animatedProgress * 100).toInt()}%",
                                fontSize = 42.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = accent
                            )

                            Text(
                                text = "Выполнено $completedTasks из ${tasks.size}",
                                fontSize = 14.sp,
                                color = secondaryText
                            )
                        }

                        Box(
                            modifier = Modifier.size(82.dp),

                            contentAlignment =
                                Alignment.Center
                        ) {

                            CircularProgressIndicator(
                                progress = {
                                    animatedProgress
                                },

                                modifier = Modifier.fillMaxSize(),

                                color = accent,

                                trackColor = surfaceColor.copy(
                                    alpha = 0.55f
                                ),

                                strokeWidth = 8.dp
                            )

                            Text(
                                text = "✓",
                                fontSize = 32.sp,
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = {
                            animatedProgress
                        },

                        modifier = Modifier.fillMaxWidth(),

                        color = accent,

                        trackColor = surfaceColor.copy(
                            alpha = 0.55f
                        )
                    )
                }
            }
        }

        // Фильтры
        item {

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                listOf(
                    "Все",
                    "Активные",
                    "Готовые"
                ).forEachIndexed { index, title ->

                    val selected =
                        selectedFilter == index

                    val filterColor by animateColorAsState(
                        targetValue = if (selected)
                            Color(0xFFA5A8F8)
                        else
                            surfaceColor,

                        animationSpec = tween(250),

                        label = "FilterColor"
                    )

                    Surface(
                        onClick = {
                            selectedFilter = index
                        },

                        modifier = Modifier.weight(1f),

                        shape = RoundedCornerShape(50),

                        color = filterColor,

                        contentColor = if (selected)
                            Color(0xFF25203D)
                        else
                            mainText
                    ) {

                        Box(
                            modifier = Modifier
                                .padding(vertical = 13.dp),

                            contentAlignment =
                                Alignment.Center
                        ) {

                            Text(
                                text = title,

                                fontSize = 13.sp,

                                fontWeight = if (selected)
                                    FontWeight.Bold
                                else
                                    FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Количество заданий
        item {

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "Мои задания",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = mainText,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "${filteredTasks.size}",
                    fontSize = 16.sp,
                    color = secondaryText
                )
            }
        }

        // Пустой список
        if (filteredTasks.isEmpty()) {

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
                            text = when (selectedFilter) {
                                1 -> "Нет активных заданий"
                                2 -> "Нет выполненных заданий"
                                else -> "Пока нет заданий"
                            },

                            fontSize = 20.sp,

                            fontWeight = FontWeight.SemiBold
                        )

                        OutlinedButton(
                            onClick = {
                                newTask = ""
                                showAddDialog = true
                            }
                        ) {

                            Text("Добавить задание")
                        }
                    }
                }
            }

        } else {

            // Карточки заданий
            items(
                items = filteredTasks,
                key = { it.id }
            ) { task ->

                val cardColor by animateColorAsState(
                    targetValue = if (task.isDone)
                        green
                    else
                        pastelColors[
                            task.id % pastelColors.size
                        ],

                    animationSpec = tween(350),

                    label = "TaskCardColor"
                )

                var expanded by remember {
                    mutableStateOf(false)
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(26.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = cardColor,
                        contentColor = mainText
                    )
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Checkbox(
                            checked = task.isDone,

                            onCheckedChange = {
                                taskViewModel.setCompleted(task.id, !task.isDone)
                            },

                            colors = CheckboxDefaults.colors(
                                checkedColor = Color(0xFF368B69),
                                uncheckedColor = accent,
                                checkmarkColor = Color.White
                            )
                        )

                        Column(
                            modifier = Modifier.weight(1f),

                            verticalArrangement =
                                Arrangement.spacedBy(6.dp)
                        ) {

                            Text(
                                text = task.title,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,

                                textDecoration = if (task.isDone)
                                    TextDecoration.LineThrough
                                else
                                    TextDecoration.None
                            )

                            Surface(
                                shape = CircleShape,

                                color = surfaceColor.copy(
                                    alpha = 0.6f
                                )
                            ) {

                                Text(
                                    text = if (task.isDone)
                                        "Выполнено"
                                    else
                                        "В процессе",

                                    fontSize = 11.sp,

                                    color = secondaryText,

                                    modifier = Modifier.padding(
                                        horizontal = 10.dp,
                                        vertical = 5.dp
                                    )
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

                                        Text(
                                            text = if (task.isDone)
                                                "Вернуть в активные"
                                            else
                                                "Отметить выполненным"
                                        )
                                    },

                                    onClick = {
                                        expanded = false
                                        taskViewModel.setCompleted(task.id, !task.isDone)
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
                                        deletingTask = task
                                    }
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

    // Окно добавления задания
    if (showAddDialog) {

        AlertDialog(
            onDismissRequest = {
                showAddDialog = false
            },

            shape = RoundedCornerShape(30.dp),

            title = {

                Text(
                    text = "Новое задание",
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                OutlinedTextField(
                    value = newTask,

                    onValueChange = {
                        newTask = it
                    },

                    label = {
                        Text("Название задания")
                    },

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(18.dp),

                    minLines = 2
                )
            },

            confirmButton = {

                Button(
                    enabled = newTask.isNotBlank(),

                    onClick = {

                        taskViewModel.addTask(
                            newTask.trim()
                        )

                        newTask = ""
                        selectedFilter = 0
                        showAddDialog = false
                    }
                ) {

                    Text("Добавить")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showAddDialog = false
                    }
                ) {

                    Text("Отмена")
                }
            }
        )
    }

    // Подтверждение удаления
    deletingTask?.let { task ->

        AlertDialog(
            onDismissRequest = {
                deletingTask = null
            },

            shape = RoundedCornerShape(30.dp),

            title = {
                Text("Удалить задание?")
            },

            text = {
                Text(task.title)
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        taskViewModel.deleteTask(task.id)

                        deletingTask = null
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
                        deletingTask = null
                    }
                ) {

                    Text("Отмена")
                }
            }
        )
    }
}
