package com.pecouples.app.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pecouples.app.data.local.entity.Subject
import com.pecouples.app.data.settings.SettingsRepository
import com.pecouples.app.domain.ScheduleLogic
import com.pecouples.app.ui.theme.PecouplesTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DateFormatter =
    DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.forLanguageTag("ru"))

private const val MILLIS_PER_DAY = 86_400_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    state: MainUiState,
    onSemesterStartChange: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSettings by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                Header(
                    state = state,
                    onSettingsClick = { showSettings = true }
                )
            }

            if (state.subjects.isEmpty()) {
                item(key = "empty") {
                    EmptyState()
                }
            } else {
                items(items = state.subjects, key = { it.id }) { subject ->
                    SubjectCard(
                        subject = subject,
                        isCurrent = subject.id == state.currentSubjectId
                    )
                }
            }
        }
    }

    if (showSettings) {
        SemesterSettingsDialog(
            semesterStart = state.semesterStart,
            today = state.date,
            onDismiss = { showSettings = false },
            onConfirm = { selectedDate ->
                onSemesterStartChange(selectedDate)
                showSettings = false
            }
        )
    }
}

@Composable
private fun Header(
    state: MainUiState,
    onSettingsClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "PECOUPLES",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Настройки",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Сегодня",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = formatDate(state.date),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(Modifier.width(10.dp))
            WeekBadge(
                weekNumber = state.weekNumber,
                isEvenWeek = state.isEvenWeek
            )
        }

        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun WeekBadge(weekNumber: Int, isEvenWeek: Boolean) {
    Surface(
        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f),
        contentColor = MaterialTheme.colorScheme.secondary,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = "$weekNumber неделя · ${if (isEvenWeek) "чётная" else "нечётная"}",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun SubjectCard(subject: Subject, isCurrent: Boolean) {
    val containerColor = if (isCurrent) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surface
    }
    val primaryTextColor = if (isCurrent) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val secondaryTextColor = if (isCurrent) {
        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = containerColor
    ) {
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
            Column(modifier = Modifier.width(56.dp)) {
                Text(
                    text = subject.startTime,
                    style = MaterialTheme.typography.titleMedium,
                    color = primaryTextColor
                )
                Text(
                    text = subject.endTime,
                    style = MaterialTheme.typography.bodySmall,
                    color = secondaryTextColor
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = subject.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = primaryTextColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isCurrent) {
                        Spacer(Modifier.width(8.dp))
                        NowBadge()
                    }
                }

                Spacer(Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    MetaText(
                        text = "ауд. ${subject.room}",
                        color = secondaryTextColor
                    )
                    Dot(color = secondaryTextColor)
                    MetaText(
                        text = subject.teacher,
                        color = secondaryTextColor,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }
        }
    }
}

@Composable
private fun NowBadge() {
    Surface(
        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onPrimary)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = "Сейчас",
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun MetaText(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
private fun Dot(color: Color) {
    Box(
        modifier = Modifier
            .padding(horizontal = 6.dp)
            .size(3.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 72.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.DateRange,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.size(44.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Пар нет",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "На сегодня занятий не запланировано",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SemesterSettingsDialog(
    semesterStart: LocalDate,
    today: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = semesterStart.toEpochDay() * MILLIS_PER_DAY
    )
    val selectedDate = datePickerState.selectedDateMillis?.let { millis ->
        Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
    }
    val previewWeek = selectedDate?.let { ScheduleLogic.weekNumber(it, today) }

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { selectedDate?.let(onConfirm) },
                enabled = selectedDate != null
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        },
        colors = DatePickerDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Начало семестра",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "От этой даты считается чётность учебных недель.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (previewWeek != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Сейчас была бы $previewWeek неделя · " +
                        if (previewWeek % 2 == 0) "чётная" else "нечётная",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(Modifier.height(12.dp))
            DatePicker(
                state = datePickerState,
                title = null,
                headline = null,
                showModeToggle = false,
                colors = DatePickerDefaults.colors(
                    containerColor = Color.Transparent
                )
            )
        }
    }
}

private fun formatDate(date: LocalDate): String =
    date.format(DateFormatter).replaceFirstChar { it.uppercase() }

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun MainScreenPreview() {
    PecouplesTheme {
        MainScreen(
            state = MainUiState(
                date = LocalDate.of(2026, 12, 8),
                weekNumber = 15,
                isEvenWeek = false,
                semesterStart = SettingsRepository.DEFAULT_SEMESTER_START,
                subjects = listOf(
                    Subject(
                        id = 1,
                        name = "Математический анализ",
                        dayOfWeek = 2,
                        startTime = "09:00",
                        endTime = "10:30",
                        room = "301",
                        teacher = "Иванов И. И.",
                        isEvenWeek = false,
                        isOddWeek = true
                    ),
                    Subject(
                        id = 2,
                        name = "Программирование",
                        dayOfWeek = 2,
                        startTime = "10:45",
                        endTime = "12:15",
                        room = "412",
                        teacher = "Петрова А. С.",
                        isEvenWeek = false,
                        isOddWeek = true
                    ),
                    Subject(
                        id = 3,
                        name = "Физика",
                        dayOfWeek = 2,
                        startTime = "13:00",
                        endTime = "14:30",
                        room = "205",
                        teacher = "Сидоров П. П.",
                        isEvenWeek = false,
                        isOddWeek = true
                    )
                ),
                currentSubjectId = 2
            ),
            onSemesterStartChange = {}
        )
    }
}
