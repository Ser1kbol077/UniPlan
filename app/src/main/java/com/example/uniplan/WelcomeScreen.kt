
package com.example.uniplan

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.*

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.isSystemInDarkTheme

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import kotlinx.coroutines.delay

@Composable
fun WelcomeScreen(
    onContinue: () -> Unit
) {

    val darkTheme = isSystemInDarkTheme()

    var visible by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        delay(100)
        visible = true
    }

    // Плавное появление
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(1000),
        label = "WelcomeAlpha"
    )

    // Увеличение маскота
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.75f,
        animationSpec = tween(
            durationMillis = 1100,
            easing = FastOutSlowInEasing
        ),
        label = "MascotScale"
    )

    // Бесконечная анимация маскота
    val infiniteTransition = rememberInfiniteTransition(
        label = "MascotAnimation"
    )

    val floating by infiniteTransition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,

        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1800,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),

        label = "MascotFloating"
    )

    val rotation by infiniteTransition.animateFloat(
        initialValue = -2f,
        targetValue = 2f,

        animationSpec = infiniteRepeatable(
            animation = tween(2400),
            repeatMode = RepeatMode.Reverse
        ),

        label = "MascotRotation"
    )

    val backgroundColors = if (darkTheme) {
        listOf(
            Color(0xFF28233F),
            Color(0xFF382C50),
            Color(0xFF211E35)
        )
    } else {
        listOf(
            Color(0xFFDAD7FA),
            Color(0xFFF6D5EF),
            Color(0xFFECEAFF)
        )
    }

    val textColor = if (darkTheme) {
        Color(0xFFF5F1FF)
    } else {
        Color(0xFF201D32)
    }

    val secondaryText = if (darkTheme) {
        Color(0xFFC7C1DD)
    } else {
        Color(0xFF777189)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = backgroundColors
                )
            )
            .safeDrawingPadding()
    ) {

        val screenHeight = maxHeight

        val mascotHeight = (screenHeight * 0.43f)
            .coerceIn(190.dp, 350.dp)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = screenHeight)
                .padding(
                    horizontal = 24.dp,
                    vertical = 20.dp
                )
                .graphicsLayer {
                    this.alpha = alpha
                },

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.SpaceEvenly
        ) {

            // Название приложения
            Text(
                text = "UniPlan",
                color = textColor,
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-1).sp
            )


            Text(
                text = uniText(
                    "Твой учебный помощник",
                    "Сіздің оқу көмекшіңіз",
                    "Your study companion"
                ),
                color = secondaryText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp,
                textAlign = TextAlign.Center
            )


            Spacer(Modifier.height(16.dp))

            // Маскот и декоративные элементы
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(mascotHeight),

                contentAlignment = Alignment.Center
            ) {

                // Мягкое свечение за маскотом
                Box(
                    modifier = Modifier
                        .fillMaxHeight(0.76f)
                        .aspectRatio(1f)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(
                                        alpha = 0.45f
                                    ),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        )
                )

                // Декоративная звезда
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 26.dp)
                        .size(52.dp)
                        .graphicsLayer {
                            rotationZ = -12f
                        },

                    shape = RoundedCornerShape(18.dp),

                    color = Color.White.copy(
                        alpha = 0.45f
                    )
                ) {
                    Box(
                        contentAlignment =
                            Alignment.Center
                    ) {
                        Text(
                            text = "✦",
                            fontSize = 30.sp,
                            color = Color(0xFF9384DD)
                        )
                    }
                }

                // Декоративная галочка
                Surface(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(48.dp)
                        .graphicsLayer {
                            rotationZ = 12f
                        },

                    shape = RoundedCornerShape(16.dp),

                    color = Color(0xFFF6CBE9)
                ) {
                    Box(
                        contentAlignment =
                            Alignment.Center
                    ) {
                        Text(
                            text = "✓",
                            color = Color(0xFF9A5685),
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp
                        )
                    }
                }

                // Наш 3D-маскот
                Image(
                    painter = painterResource(
                        id = R.drawable.uniplan_mascot
                    ),

                    contentDescription =
                        "Маскот UniPlan",

                    contentScale = ContentScale.Fit,

                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.88f)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            rotationZ = rotation
                            translationY = floating.dp.toPx()
                        }
                )
            }

            Spacer(Modifier.height(12.dp))

            // Полупрозрачная карточка
            Surface(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(32.dp),

                color = if (darkTheme) {
                    Color(0xFF49415F).copy(alpha = 0.9f)
                } else {
                    Color.White.copy(alpha = 0.65f)
                }
            ) {

                Column(
                    modifier = Modifier.padding(24.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = uniText(
                            "Добро\nпожаловать!",
                            "Қош\nкелдіңіз!",
                            "Welcome!"
                        ),
                        color = textColor,
                        fontSize = 32.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )



                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = uniText(
                                "Планируй.",
                                "Жоспарла.",
                                "Plan."
                            ),
                            color = if (darkTheme)
                                Color(0xFFC5BCFF)
                            else
                                Color(0xFF6759B5),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(Modifier.width(7.dp))

                        Text(

                            text = uniText(
                                "Учись.",
                                "Оқы.",
                                "Study."
                            ),

                            color = if (darkTheme)
                                Color(0xFFF5BCDF)
                            else
                                Color(0xFF98618E),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(Modifier.width(7.dp))

                        Text(

                            text = uniText(
                                "Достигай.",
                                "Жетістікке жет.",
                                "Achieve."
                            ),

                            color = if (darkTheme)
                                Color(0xFFC5BCFF)
                            else
                                Color(0xFF6759B5),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                }
            }

            Spacer(Modifier.height(24.dp))

            // Главная кнопка
            Button(
                onClick = onContinue,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp),

                shape = RoundedCornerShape(32.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF7060C7),
                    contentColor = Color.White
                )
            ) {

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = uniText(
                            "Начать",
                            "Бастау",
                            "Get started"
                        ),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "→",
                        fontSize = 24.sp,
                        modifier = Modifier.align(
                            Alignment.CenterEnd
                        )
                    )
                }
            }

            Spacer(Modifier.height(12.dp))


        }
    }
}

// Плавный переход между экранами
@Composable
fun UniPlanEntry(
    content: @Composable () -> Unit
) {

    var showWelcome by rememberSaveable {
        mutableStateOf(true)
    }

    Crossfade(
        targetState = showWelcome,
        animationSpec = tween(550),
        label = "WelcomeTransition"
    ) { welcome ->

        if (welcome) {

            WelcomeScreen(
                onContinue = {
                    showWelcome = false
                }
            )

        } else {

            content()
        }
    }
}
