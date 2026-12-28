
package com.example.uniplan

import android.content.Context

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class UniPlanLanguageState(
    val language: String,
    val changeLanguage: (String) -> Unit
)

private val LocalUniPlanLanguage =
    compositionLocalOf<UniPlanLanguageState> {
        error("Language provider not connected")
    }

// Сохранение выбранного языка
@Composable
fun UniPlanLanguageProvider(
    content: @Composable () -> Unit
) {

    val context = LocalContext.current

    val preferences = remember(context) {
        context.getSharedPreferences(
            "uniplan_language",
            Context.MODE_PRIVATE
        )
    }

    var language by rememberSaveable {
        mutableStateOf(
            preferences.getString(
                "language", "ru"
            ) ?: "ru"
        )
    }

    CompositionLocalProvider(
        LocalUniPlanLanguage provides
                UniPlanLanguageState(
                    language = language,

                    changeLanguage = { selected ->

                        language = selected

                        preferences.edit()
                            .putString(
                                "language",
                                selected
                            )
                            .apply()
                    }
                )
    ) {
        content()
    }
}

// Функция перевода текста
@Composable
fun uniText(
    ru: String,
    kk: String,
    en: String
): String {

    return when (
        LocalUniPlanLanguage.current.language
    ) {

        "kk" -> kk

        "en" -> en

        else -> ru
    }
}

// Настройка языка в профиле
@Composable
fun UniPlanLanguageSetting() {

    val state = LocalUniPlanLanguage.current

    var showDialog by remember {
        mutableStateOf(false)
    }

    val currentLanguage = when (state.language) {
        "kk" -> "Қазақша"
        "en" -> "English"
        else -> "Русский"
    }

    Card(
        onClick = {
            showDialog = true
        },

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(24.dp),

        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surface
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(14.dp)
        ) {

            Text(
                text = "文 / A",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = uniText(
                        "Язык приложения",
                        "Қолданба тілі",
                        "App language"
                    ),

                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = currentLanguage,

                    color = MaterialTheme
                        .colorScheme
                        .onSurfaceVariant
                )
            }

            Text("›")
        }
    }

    if (showDialog) {

        AlertDialog(

            onDismissRequest = {
                showDialog = false
            },

            shape = RoundedCornerShape(30.dp),

            title = {

                Text(
                    uniText(
                        "Выберите язык",
                        "Тілді таңдаңыз",
                        "Choose language"
                    )
                )
            },

            text = {

                Column {

                    val languages = listOf(
                        "kk" to "🇰🇿  Қазақша",
                        "ru" to "🇷🇺  Русский",
                        "en" to "🇬🇧  English"
                    )

                    languages.forEach { (code, name) ->

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {

                                    state.changeLanguage(code)

                                    showDialog = false
                                }
                                .padding(vertical = 12.dp),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            RadioButton(
                                selected =
                                    state.language == code,

                                onClick = null
                            )

                            Spacer(
                                Modifier.width(12.dp)
                            )

                            Text(
                                text = name,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        showDialog = false
                    }
                ) {

                    Text(
                        uniText(
                            "Закрыть",
                            "Жабу",
                            "Close"
                        )
                    )
                }
            }
        )
    }
}
