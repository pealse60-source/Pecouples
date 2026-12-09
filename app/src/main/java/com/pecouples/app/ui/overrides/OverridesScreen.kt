package com.pecouples.app.ui.overrides

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pecouples.app.domain.DayLesson
import com.pecouples.app.ui.theme.PecouplesTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DateFormatter =
    DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.forLanguageTag("ru"))

private const val MILLIS_PER_DAY = 86_400_000L

@Composable
fun OverridesScreen(
    state: OverridesUiState,
    onBack: () -> Unit,
    onDateChange: (LocalDate) -> Unit,
    onSaveOverride: (Int, String, String, String, String) -> Unit,
    onCancelLesson: (DayLesson) -> Unit,
    onResetLesson: (DayLesson) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var editing by remember { mutableStateOf<DayLesson?>(null) }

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
                OverridesHeader(onBack = onBack)
            }

            item(key = "date") {
                DateCard(
                    state = state,
                    onClick = { showDatePicker = true }
                )
            }

            item(key = "hint") {
                Text(
                    text = "Замены действуют только на выбранную дату. " +
                        "Отменённые пары не показываются в расписании и виджете.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            if (!state.isLoading && state.lessons.isEmpty()) {
                item(key = "empty") {
                    OverridesEmptyState()
                }
            } else {
                items(items = state.lessons, key = { it.pairNumber }) { lesson ->
                    LessonCard(
                        lesson = lesson,
                        onEdit = { editing = lesson },
                        onCancel = { onCancelLesson(lesson) },
                        onReset = { onResetLesson(lesson) }
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        OverrideDatePickerDialog(
            selectedDate = state.date,
            onDismiss = { showDatePicker = false },
            onConfirm = { date ->
                onDateChange(date)
                showDatePicker = false
            }
        )
    }

    editing?.let { lesson ->
        EditOverrideDialog(
            lesson = lesson,
            onDismiss = { editing = null },
            onConfirm = { name, room, first, second ->
                onSaveOverride(lesson.pairNumber, name, room, first, second)
                editing = null
            }
        )
    }
}

@Composable
private fun OverridesHeader(onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Назад",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(6.dp))
        Text(
            text = "Замены",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
    Spacer(Modifier.height(2.dp))
}

@Composable
private fun DateCard(state: OverridesUiState, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = formatDate(state.date),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${state.weekNumber} неделя · " +
                        if (state.isEvenWeek) "чётная" else "нечётная",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun LessonCard(
    lesson: DayLesson,
    onEdit: () -> Unit,
    onCancel: () -> Unit,
    onReset: () -> Unit
) {
    val dimmed = lesson.isCanceled
    val titleColor = if (dimmed) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PairBadge(pairNumber = lesson.pairNumber, dimmed = dimmed)
                when {
                    lesson.isCanceled -> {
                        Spacer(Modifier.width(8.dp))
                        StatusBadge(
                            text = "Отменено",
                            container = MaterialTheme.colorScheme.error.copy(alpha = 0.16f),
                            content = MaterialTheme.colorScheme.error
                        )
                    }

                    lesson.isModified -> {
                        Spacer(Modifier.width(8.dp))
                        StatusBadge(
                            text = "Замена",
                            container = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f),
                            content = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = "ауд. ${lesson.room}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = lesson.name,
                style = MaterialTheme.typography.titleLarge,
                color = titleColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textDecoration = if (dimmed) TextDecoration.LineThrough else null
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "${lesson.lesson1Time} | ${lesson.lesson2Time}",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = if (dimmed) Color(0xFF6E6E73) else Color(0xFFE5E5EA),
                maxLines = 1
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                when {
                    lesson.isCanceled -> {
                        TextButton(onClick = onReset) {
                            Text("Вернуть")
                        }
                    }

                    lesson.isModified -> {
                        TextButton(onClick = onEdit) {
                            Text("Изменить")
                        }
                        TextButton(onClick = onReset) {
                            Text("Сбросить")
                        }
                        TextButton(onClick = onCancel) {
                            Text("Отменить")
                        }
                    }

                    else -> {
                        TextButton(onClick = onEdit) {
                            Text("Изменить")
                        }
                        TextButton(onClick = onCancel) {
                            Text("Отменить")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PairBadge(pairNumber: Int, dimmed: Boolean) {
    val color = if (dimmed) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        MaterialTheme.colorScheme.primary
    }
    Surface(
        color = color.copy(alpha = 0.14f),
        contentColor = color,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = "$pairNumber пара",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun StatusBadge(text: String, container: Color, content: Color) {
    Surface(color = container, contentColor = content, shape = RoundedCornerShape(50)) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun OverridesEmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 64.dp, bottom = 24.dp),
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
            text = "На этот день занятий не запланировано",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OverrideDatePickerDialog(
    selectedDate: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = selectedDate.toEpochDay() * MILLIS_PER_DAY
    )
    val pickedDate = datePickerState.selectedDateMillis?.let { millis ->
        Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
    }

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { pickedDate?.let(onConfirm) },
                enabled = pickedDate != null
            ) {
                Text("Готово")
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
                text = "Дата замены",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Выберите день, на который нужно изменить расписание.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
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

@Composable
private fun EditOverrideDialog(
    lesson: DayLesson,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(lesson.name) }
    var room by rememberSaveable { mutableStateOf(lesson.room) }
    var firstTime by rememberSaveable { mutableStateOf(lesson.lesson1Time) }
    var secondTime by rememberSaveable { mutableStateOf(lesson.lesson2Time) }

    val valid = name.isNotBlank() &&
        OverridesViewModel.isValidRange(firstTime) &&
        OverridesViewModel.isValidRange(secondTime)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Пара №${lesson.pairNumber}",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Измените предмет, кабинет или время на выбранную дату.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                OverrideTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Предмет"
                )
                Spacer(Modifier.height(10.dp))
                OverrideTextField(
                    value = room,
                    onValueChange = { room = it },
                    label = "Кабинет"
                )
                Spacer(Modifier.height(10.dp))
                OverrideTextField(
                    value = firstTime,
                    onValueChange = { firstTime = it },
                    label = "1-й звонок",
                    placeholder = "08:00-08:45"
                )
                Spacer(Modifier.height(10.dp))
                OverrideTextField(
                    value = secondTime,
                    onValueChange = { secondTime = it },
                    label = "2-й звонок",
                    placeholder = "08:50-09:35"
                )
                if (!valid) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Заполните предмет и время в формате HH:mm-HH:mm",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name, room, firstTime, secondTime) },
                enabled = valid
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

@Composable
private fun OverrideTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = ""
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = if (placeholder.isEmpty()) null else {
            { Text(placeholder) }
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = Color.Transparent
        )
    )
}

private fun formatDate(date: LocalDate): String =
    date.format(DateFormatter).replaceFirstChar { it.uppercase() }

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun OverridesScreenPreview() {
    PecouplesTheme {
        OverridesScreen(
            state = OverridesUiState(
                date = LocalDate.of(2026, 12, 8),
                weekNumber = 15,
                isEvenWeek = false,
                lessons = listOf(
                    DayLesson(
                        pairNumber = 1,
                        name = "Математика",
                        room = "18",
                        lesson1Time = "08:00-08:45",
                        lesson2Time = "08:50-09:35",
                        isCanceled = false,
                        isModified = false
                    ),
                    DayLesson(
                        pairNumber = 2,
                        name = "История",
                        room = "9",
                        lesson1Time = "09:45-10:30",
                        lesson2Time = "10:35-11:20",
                        isCanceled = false,
                        isModified = true
                    ),
                    DayLesson(
                        pairNumber = 3,
                        name = "Информатика",
                        room = "5",
                        lesson1Time = "12:05-12:50",
                        lesson2Time = "12:55-13:40",
                        isCanceled = true,
                        isModified = false
                    )
                ),
                isLoading = false
            ),
            onBack = {},
            onDateChange = {},
            onSaveOverride = { _, _, _, _, _ -> },
            onCancelLesson = {},
            onResetLesson = {}
        )
    }
}
