
package com.example.uniplan

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.widget.Toast

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.draw.clip
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.uniplan.ui.viewmodel.TaskViewModel
import com.example.uniplan.ui.viewmodel.GradeViewModel

import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun UniPlanProfileDesign(
    taskViewModel: TaskViewModel,
    gradeViewModel: GradeViewModel,
    onOpenGrades: () -> Unit
) {

    val context = LocalContext.current
    val dark = isSystemInDarkTheme()

    val tasks by taskViewModel.tasks
        .collectAsStateWithLifecycle()

    val grades by gradeViewModel.grades
        .collectAsStateWithLifecycle()

    // Фирменные цвета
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

    val accent = if (dark)
        Color(0xFFC5BCFF)
    else
        Color(0xFF6559A8)

    // Существующие данные профиля
    val preferences = remember {
        context.getSharedPreferences(
            "uniplan_profile",
            Context.MODE_PRIVATE
        )
    }

    var studentName by rememberSaveable {
        mutableStateOf(
            preferences.getString(
                "student_name", ""
            ).orEmpty()
        )
    }

    var university by rememberSaveable {
        mutableStateOf(
            preferences.getString(
                "university", ""
            ).orEmpty()
        )
    }

    var specialty by rememberSaveable {
        mutableStateOf(
            preferences.getString(
                "specialty", ""
            ).orEmpty()
        )
    }

    var course by rememberSaveable {
        mutableIntStateOf(
            preferences.all["course"]
                ?.toString()
                ?.toIntOrNull()
                ?.coerceIn(1, 6) ?: 1
        )
    }

    var showEditor by rememberSaveable {
        mutableStateOf(false)
    }

    var showNotifications by rememberSaveable {
        mutableStateOf(false)
    }

    // Средний балл
    val average = if (grades.isEmpty()) {
        "—"
    } else {
        String.format(
            Locale.forLanguageTag("ru"),
            "%.1f",
            grades.map { it.score }.average()
        )
    }

    // Прогресс заданий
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
        animationSpec = tween(800),
        label = "ProfileProgress"
    )

    // Анимация маскота
    val transition = rememberInfiniteTransition(
        label = "ProfileMascot"
    )

    val floating by transition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,

        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1800,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),

        label = "ProfileFloating"
    )

    // Управление уведомлениями
    var startAfterPermission by rememberSaveable {
        mutableStateOf(false)
    }

    fun notificationAction(start: Boolean) {

        if (!NotificationManagerCompat
                .from(context)
                .areNotificationsEnabled()
        ) {

            Toast.makeText(
                context,
                "Разреши уведомления в настройках Android",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        if (start) {

            ReminderScheduler.start(context)

            Toast.makeText(
                context,
                "Автоматические напоминания включены",
                Toast.LENGTH_SHORT
            ).show()

        } else {

            NotificationHelper.showNotification(
                context,
                "UniPlan",
                "Уведомления успешно работают!"
            )
        }
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {

                notificationAction(
                    startAfterPermission
                )

            } else {

                Toast.makeText(
                    context,
                    "Разрешение не получено",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    fun requestNotifications(start: Boolean) {

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            startAfterPermission = start

            permissionLauncher.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )

        } else {

            notificationAction(start)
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

            Text(
                text = "Профиль",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = mainText,
                letterSpacing = (-1).sp
            )
        }

        // Главная карточка профиля
        item {

            Card(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(32.dp),

                colors = CardDefaults.cardColors(
                    containerColor = lavender,
                    contentColor = mainText
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    // Маскот UniPlan
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp),

                        contentAlignment =
                            Alignment.Center
                    ) {

                        Box(
                            modifier = Modifier
                                .size(155.dp)
                                .background(
                                    color = surfaceColor.copy(
                                        alpha = 0.40f
                                    ),
                                    shape = CircleShape
                                )
                        )

                        Text(
                            text = "✦",
                            fontSize = 30.sp,
                            color = accent,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(18.dp)
                        )

                        Text(
                            text = "✧",
                            fontSize = 26.sp,
                            color = accent,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(14.dp)
                        )

                        Image(
                            painter = painterResource(
                                R.drawable.uniplan_mascot
                            ),

                            contentDescription =
                                "Маскот UniPlan",

                            contentScale = ContentScale.Fit,

                            modifier = Modifier
                                .size(190.dp)
                                .graphicsLayer {
                                    translationY =
                                        floating.dp.toPx()
                                }
                        )
                    }

                    Text(
                        text = studentName.ifBlank {
                            "Студент UniPlan"
                        },

                        fontSize = 27.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = specialty.ifBlank {
                            "Укажи специальность"
                        },

                        color = secondaryText,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center
                    )

                    if (university.isNotBlank()) {

                        Text(
                            text = university,
                            color = secondaryText,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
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
                            text = "$course курс",

                            modifier = Modifier.padding(
                                horizontal = 16.dp,
                                vertical = 7.dp
                            ),

                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Button(
                        onClick = {
                            showEditor = true
                        },

                        shape = CircleShape,

                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = if (dark)
                                Color(0xFF25203D)
                            else
                                Color.White
                        )
                    ) {

                        Text("Редактировать профиль")
                    }
                }
            }
        }

        // Заголовок статистики
        item {

            Text(
                text = "Мои достижения",
                fontSize = 23.sp,
                fontWeight = FontWeight.SemiBold,
                color = mainText
            )
        }

        // Карточки статистики
        item {

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Card(
                    onClick = onOpenGrades,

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

                        Text(
                            text = "✦",
                            fontSize = 26.sp
                        )

                        Text(
                            text = average,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Средний балл",
                            fontSize = 14.sp
                        )

                        Text(
                            text = "Оценок: ${grades.size}",
                            color = secondaryText,
                            fontSize = 12.sp
                        )
                    }
                }

                Card(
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

                        Text(
                            text = "✓",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "${(animatedProgress * 100).roundToInt()}%",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Прогресс",
                            fontSize = 14.sp
                        )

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
        }

        // Настройки

        item {

            Text(
                text = "Настройки",
                fontSize = 23.sp,
                fontWeight = FontWeight.SemiBold,
                color = mainText
            )
        }

        item {
            UniPlanLanguageSetting()
        }


        item {

            UniPlanProfileAction(
                symbol = "▥",
                title = "Мои оценки",
                subtitle = "Успеваемость и статистика",
                iconColor = lavender,
                surfaceColor = surfaceColor,
                mainText = mainText,
                secondaryText = secondaryText,
                onClick = onOpenGrades
            )
        }

        item {

            UniPlanProfileAction(
                symbol = "◉",
                title = "Уведомления",
                subtitle = "Учебные напоминания",
                iconColor = pink,
                surfaceColor = surfaceColor,
                mainText = mainText,
                secondaryText = secondaryText,

                onClick = {
                    showNotifications = true
                }
            )
        }

        item {

            UniPlanProfileAction(
                symbol = "◐",
                title = "Оформление",

                subtitle = if (dark)
                    "Тёмная системная тема"
                else
                    "Светлая системная тема",

                iconColor = peach,
                surfaceColor = surfaceColor,
                mainText = mainText,
                secondaryText = secondaryText,

                onClick = {

                    context.startActivity(
                        Intent(
                            Settings.ACTION_DISPLAY_SETTINGS
                        )
                    )
                }
            )
        }


        item {

            Image(
                painter = painterResource(
                    R.drawable.uniplan_logo
                ),

                contentDescription = "UniPlan Logo",

                contentScale = ContentScale.Fit,

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .aspectRatio(1.5f)
                    .clip(RoundedCornerShape(24.dp))
            )
        }

    }

    // Редактирование личных данных
    if (showEditor) {

        UniPlanProfileEditor(
            studentName = studentName,
            university = university,
            specialty = specialty,
            course = course,

            onDismiss = {
                showEditor = false
            },

            onSave = { name, uni, spec, year ->

                studentName = name
                university = uni
                specialty = spec
                course = year

                val editor = preferences.edit()
                    .putString("student_name", name)
                    .putString("university", uni)
                    .putString("specialty", spec)

                // Сохраняем прежний тип поля курса
                if (preferences.all["course"] is String) {

                    editor.putString(
                        "course",
                        year.toString()
                    )

                } else {

                    editor.putInt("course", year)
                }

                editor.apply()

                showEditor = false

                Toast.makeText(
                    context,
                    "Профиль сохранён",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    // Окно настроек уведомлений
    if (showNotifications) {

        AlertDialog(
            onDismissRequest = {
                showNotifications = false
            },

            shape = RoundedCornerShape(30.dp),

            title = {
                Text("Уведомления")
            },

            text = {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    Text(
                        "Напоминания об экзаменах и заданиях"
                    )

                    Button(
                        onClick = {
                            requestNotifications(true)
                        },

                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text("Включить напоминания")
                    }

                    OutlinedButton(
                        onClick = {

                            ReminderScheduler.stop(context)

                            Toast.makeText(
                                context,
                                "Напоминания отключены",
                                Toast.LENGTH_SHORT
                            ).show()
                        },

                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text("Отключить напоминания")
                    }

                    OutlinedButton(
                        onClick = {
                            requestNotifications(false)
                        },

                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text("Проверить уведомления")
                    }

                    TextButton(
                        onClick = {

                            val intent = Intent(
                                Settings.ACTION_APP_NOTIFICATION_SETTINGS
                            ).apply {

                                putExtra(
                                    Settings.EXTRA_APP_PACKAGE,
                                    context.packageName
                                )
                            }

                            context.startActivity(intent)
                        },

                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text("Настройки Android")
                    }
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        showNotifications = false
                    }
                ) {

                    Text("Готово")
                }
            }
        )
    }
}

// Карточка настройки
@Composable
private fun UniPlanProfileAction(
    symbol: String,
    title: String,
    subtitle: String,
    iconColor: Color,
    surfaceColor: Color,
    mainText: Color,
    secondaryText: Color,
    onClick: () -> Unit
) {

    Card(
        onClick = onClick,

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(24.dp),

        colors = CardDefaults.cardColors(
            containerColor = surfaceColor,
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
                        iconColor,
                        RoundedCornerShape(17.dp)
                    ),

                contentAlignment =
                    Alignment.Center
            ) {

                Text(
                    text = symbol,
                    color = mainText,
                    fontSize = 26.sp
                )
            }

            Column(
                modifier = Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(5.dp)
            ) {

                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = secondaryText
                )
            }

            Text(
                text = "›",
                color = secondaryText,
                fontSize = 28.sp
            )
        }
    }
}

// Окно редактирования профиля
@Composable
private fun UniPlanProfileEditor(
    studentName: String,
    university: String,
    specialty: String,
    course: Int,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int) -> Unit
) {

    var name by rememberSaveable {
        mutableStateOf(studentName)
    }

    var uni by rememberSaveable {
        mutableStateOf(university)
    }

    var spec by rememberSaveable {
        mutableStateOf(specialty)
    }

    var year by rememberSaveable {
        mutableIntStateOf(course)
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    AlertDialog(
        onDismissRequest = onDismiss,

        shape = RoundedCornerShape(30.dp),

        title = {

            Text(
                text = "Личные данные",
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
                    value = name,
                    onValueChange = {
                        name = it
                    },
                    label = {
                        Text("Имя студента")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )

                OutlinedTextField(
                    value = uni,
                    onValueChange = {
                        uni = it
                    },
                    label = {
                        Text("Университет")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )

                OutlinedTextField(
                    value = spec,
                    onValueChange = {
                        spec = it
                    },
                    label = {
                        Text("Специальность")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )

                Box {

                    OutlinedButton(
                        onClick = {
                            expanded = true
                        },

                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text("$year курс ▾")
                    }

                    DropdownMenu(
                        expanded = expanded,

                        onDismissRequest = {
                            expanded = false
                        }
                    ) {

                        (1..6).forEach { number ->

                            DropdownMenuItem(
                                text = {
                                    Text("$number курс")
                                },

                                onClick = {
                                    year = number
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        },

        confirmButton = {

            Button(
                enabled = name.isNotBlank(),

                onClick = {

                    onSave(
                        name.trim(),
                        uni.trim(),
                        spec.trim(),
                        year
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
