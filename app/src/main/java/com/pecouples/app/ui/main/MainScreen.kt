package com.pecouples.app.ui.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pecouples.app.data.local.entity.Subject
import com.pecouples.app.ui.theme.HighlightColors
import com.pecouples.app.ui.theme.PecouplesTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay

private val DateFormatter =
    DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.forLanguageTag("ru"))

@Composable
fun MainScreen(
    state: MainUiState,
    onOpenOverrides: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val highlightColor = HighlightColors.parse(state.highlightColor)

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
                    onOverridesClick = onOpenOverrides,
                    onSettingsClick = onOpenSettings
                )
            }

            if (state.subjects.isEmpty()) {
                item(key = "empty") {
                    AnimatedEmptyState()
                }
            } else {
                itemsIndexed(
                    items = state.subjects,
                    key = { _, subject -> subject.id }
                ) { index, subject ->
                    AnimatedSubjectCard(
                        subject = subject,
                        isCurrent = subject.id == state.currentSubjectId,
                        highlightColor = highlightColor,
                        index = index
                    )
                }
            }
        }
    }
}

@Composable
private fun Header(
    state: MainUiState,
    onOverridesClick: () -> Unit,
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
                onClick = onOverridesClick,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Замены",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(2.dp))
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
private fun SubjectCard(
    subject: Subject,
    isCurrent: Boolean,
    highlightColor: Color
) {
    val containerColor = if (isCurrent) {
        highlightColor
    } else {
        MaterialTheme.colorScheme.surface
    }
    val primaryTextColor = if (isCurrent) {
        HighlightColors.contentColorFor(highlightColor)
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val secondaryTextColor = if (isCurrent) {
        HighlightColors.mutedContentColorFor(highlightColor)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val timeColor = if (isCurrent) {
        primaryTextColor.copy(alpha = 0.9f)
    } else {
        Color(0xFFE5E5EA)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = containerColor
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PairBadge(
                    pairNumber = subject.pairNumber,
                    isCurrent = isCurrent,
                    highlightColor = highlightColor
                )
                if (isCurrent) {
                    Spacer(Modifier.width(8.dp))
                    NowBadge(contentColor = primaryTextColor)
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = "ауд. ${subject.room}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = secondaryTextColor,
                    maxLines = 1
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = subject.name,
                style = MaterialTheme.typography.titleLarge,
                color = primaryTextColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "${subject.lesson1Time} | ${subject.lesson2Time}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = timeColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PairBadge(
    pairNumber: Int,
    isCurrent: Boolean,
    highlightColor: Color
) {
    val contentColor = if (isCurrent) {
        HighlightColors.contentColorFor(highlightColor)
    } else {
        highlightColor
    }
    Surface(
        color = contentColor.copy(alpha = 0.16f),
        contentColor = contentColor,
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
private fun NowBadge(contentColor: Color) {
    Surface(
        color = contentColor.copy(alpha = 0.18f),
        contentColor = contentColor,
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
                    .background(contentColor)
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
private fun AnimatedSubjectCard(
    subject: Subject,
    isCurrent: Boolean,
    highlightColor: Color,
    index: Int
) {
    var visible by remember(subject.id) { mutableStateOf(false) }

    LaunchedEffect(subject.id) {
        delay(index.coerceAtMost(8) * 55L)
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = 320)) +
            slideInVertically(animationSpec = tween(durationMillis = 320)) { height ->
                height / 5
            }
    ) {
        SubjectCard(
            subject = subject,
            isCurrent = isCurrent,
            highlightColor = highlightColor
        )
    }
}

@Composable
private fun AnimatedEmptyState() {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = 420))
    ) {
        EmptyState()
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 72.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "🎉",
            fontSize = 52.sp
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Отдыхаем!",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Пар нет 🎉",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Хорошего дня",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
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
                semesterStart = LocalDate.of(2026, 9, 1),
                subjects = listOf(
                    Subject(
                        id = 1,
                        name = "Математический анализ",
                        dayOfWeek = 2,
                        pairNumber = 1,
                        lesson1Time = "08:00-08:45",
                        lesson2Time = "08:50-09:35",
                        room = "301",
                        isEvenWeek = false,
                        isOddWeek = true
                    ),
                    Subject(
                        id = 2,
                        name = "Программирование",
                        dayOfWeek = 2,
                        pairNumber = 2,
                        lesson1Time = "09:45-10:30",
                        lesson2Time = "10:35-11:20",
                        room = "412",
                        isEvenWeek = false,
                        isOddWeek = true
                    ),
                    Subject(
                        id = 3,
                        name = "Физика",
                        dayOfWeek = 2,
                        pairNumber = 3,
                        lesson1Time = "12:05-12:50",
                        lesson2Time = "12:55-13:40",
                        room = "205",
                        isEvenWeek = false,
                        isOddWeek = true
                    )
                ),
                currentSubjectId = 2
            ),
            onOpenOverrides = {},
            onOpenSettings = {}
        )
    }
}
