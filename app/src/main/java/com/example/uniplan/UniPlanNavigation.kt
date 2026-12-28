
package com.example.uniplan

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.graphicsLayer

import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp



@Composable
fun UniPlanNavigation(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {

    val dark = isSystemInDarkTheme()


    val navigationTitles = listOf(

        uniText(
            "Главная",
            "Басты бет",
            "Home"
        ),

        uniText(
            "Пары",
            "Кесте",
            "Schedule"
        ),

        uniText(
            "Задания",
            "Тапсырмалар",
            "Tasks"
        ),

        uniText(
            "Экзамены",
            "Емтихандар",
            "Exams"
        ),

        uniText(
            "Профиль",
            "Профиль",
            "Profile"
        )
    )


    val backgroundColor = if (dark)
        Color(0xFF181727)
    else
        Color(0xFFEEEDFC)

    val navigationColor = if (dark)
        Color(0xFF25243A)
    else
        Color.White

    val selectedColor = if (dark)
        Color(0xFFD4CCFF)
    else
        Color(0xFF413584)

    val unselectedColor = if (dark)
        Color(0xFFAAA5BF)
    else
        Color(0xFF888397)

    val indicatorColor = if (dark)
        Color(0xFF49416D)
    else
        Color(0xFFD4D2FA)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .navigationBarsPadding()
            .padding(
                horizontal = 12.dp,
                vertical = 8.dp
            )
    ) {

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = navigationColor,
            shadowElevation = 5.dp
        ) {

            NavigationBar(
                containerColor = navigationColor,
                tonalElevation = 0.dp,
                windowInsets = WindowInsets(0, 0, 0, 0)
            ) {

                navigationTitles.forEachIndexed { index, title ->

                    val selected = selectedTab == index

                    val scale by animateFloatAsState(
                        targetValue = if (selected) 1.12f else 1f,
                        animationSpec = tween(250),
                        label = "NavigationScale"
                    )

                    val iconColor by animateColorAsState(
                        targetValue = if (selected)
                            selectedColor
                        else
                            unselectedColor,

                        animationSpec = tween(250),
                        label = "NavigationColor"
                    )

                    NavigationBarItem(
                        selected = selected,

                        onClick = {
                            onTabSelected(index)
                        },

                        icon = {

                            UniPlanNavigationIcon(
                                index = index,
                                color = iconColor,

                                modifier = Modifier
                                    .size(24.dp)
                                    .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                    }
                            )
                        },

                        label = {
                            Text(
                                text = title,
                                fontSize = 10.sp,

                                fontWeight = if (selected)
                                    FontWeight.SemiBold
                                else
                                    FontWeight.Normal,

                                maxLines = 1
                            )
                        },

                        alwaysShowLabel = true,

                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = selectedColor,
                            selectedTextColor = selectedColor,
                            indicatorColor = indicatorColor,
                            unselectedIconColor = unselectedColor,
                            unselectedTextColor = unselectedColor
                        )
                    )
                }
            }
        }
    }
}

// Собственные минималистичные иконки
@Composable
private fun UniPlanNavigationIcon(
    index: Int,
    color: Color,
    modifier: Modifier = Modifier
) {

    Canvas(modifier = modifier) {

        withTransform({

            scale(
                scaleX = size.width / 24f,
                scaleY = size.height / 24f,
                pivot = Offset.Zero
            )

        }) {

            val outline = Stroke(
                width = 1.8f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )

            fun line(
                x1: Float,
                y1: Float,
                x2: Float,
                y2: Float
            ) {

                drawLine(
                    color = color,
                    start = Offset(x1, y1),
                    end = Offset(x2, y2),
                    strokeWidth = 1.8f,
                    cap = StrokeCap.Round
                )
            }

            when (index) {

                // Главная
                0 -> {

                    val house = Path().apply {

                        moveTo(3f, 10f)
                        lineTo(12f, 3f)
                        lineTo(21f, 10f)
                        lineTo(21f, 20f)
                        lineTo(15f, 20f)
                        lineTo(15f, 14f)
                        lineTo(9f, 14f)
                        lineTo(9f, 20f)
                        lineTo(3f, 20f)
                        close()
                    }

                    drawPath(
                        path = house,
                        color = color,
                        style = outline
                    )
                }

                // Расписание
                1 -> {

                    drawRoundRect(
                        color = color,
                        topLeft = Offset(3f, 5f),
                        size = Size(18f, 16f),
                        cornerRadius = CornerRadius(3f),
                        style = outline
                    )

                    line(7f, 2f, 7f, 7f)
                    line(17f, 2f, 17f, 7f)
                    line(3f, 10f, 21f, 10f)

                    for (x in listOf(7f, 12f, 17f)) {

                        drawCircle(
                            color = color,
                            radius = 1.1f,
                            center = Offset(x, 14f)
                        )

                        drawCircle(
                            color = color,
                            radius = 1.1f,
                            center = Offset(x, 18f)
                        )
                    }
                }

                // Задания
                2 -> {

                    for (y in listOf(5f, 12f, 19f)) {

                        line(3f, y, 5f, y + 2f)
                        line(5f, y + 2f, 8f, y - 2f)

                        line(12f, y, 21f, y)
                    }
                }

                // Экзамены
                3 -> {

                    val cap = Path().apply {

                        moveTo(2f, 9f)
                        lineTo(12f, 4f)
                        lineTo(22f, 9f)
                        lineTo(12f, 14f)
                        close()
                    }

                    drawPath(
                        path = cap,
                        color = color,
                        style = outline
                    )

                    val bottom = Path().apply {

                        moveTo(6f, 11f)
                        lineTo(6f, 17f)

                        quadraticBezierTo(
                            12f, 22f,
                            18f, 17f
                        )

                        lineTo(18f, 11f)
                    }

                    drawPath(
                        path = bottom,
                        color = color,
                        style = outline
                    )

                    line(22f, 9f, 22f, 16f)
                }

                // Профиль
                4 -> {

                    drawCircle(
                        color = color,
                        radius = 4f,
                        center = Offset(12f, 7f),
                        style = outline
                    )

                    val body = Path().apply {

                        moveTo(4f, 21f)
                        lineTo(4f, 19f)

                        cubicTo(
                            4f, 12f,
                            20f, 12f,
                            20f, 19f
                        )

                        lineTo(20f, 21f)
                        close()
                    }

                    drawPath(
                        path = body,
                        color = color,
                        style = outline
                    )
                }
            }
        }
    }
}
