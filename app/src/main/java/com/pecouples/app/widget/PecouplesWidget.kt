package com.pecouples.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.pecouples.app.MainActivity
import com.pecouples.app.PecouplesApp
import com.pecouples.app.data.local.entity.Subject
import com.pecouples.app.domain.BusStatus
import com.pecouples.app.ui.theme.HighlightColors
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.CancellationException

private val Background = Color(0xFF000000)
private val Surface = Color(0xFF1C1C1E)
private val SurfaceElevated = Color(0xFF2C2C2E)
private val AccentBlue = Color(0xFF0A84FF)
private val AccentYellow = Color(0xFFFFD60A)
private val TextPrimary = Color(0xFFFFFFFF)
private val TextSecondary = Color(0xFF8E8E93)

private val BusTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

/**
 * Dark Apple Notes-style home screen widget with today's real schedule and
 * the next bus countdown.
 */
class PecouplesWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as PecouplesApp
        val initialData = try {
            loadWidgetData(app)
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            null
        }

        provideContent {
            if (initialData == null) {
                WidgetErrorContent()
            } else {
                val dataFlow = remember { widgetDataFlow(app) }
                val data by dataFlow.collectAsState(initial = initialData)
                WidgetContent(data)
            }
        }
    }
}

@Composable
private fun WidgetContent(data: WidgetData) {
    Column(
        modifier = widgetRootModifier(),
        verticalAlignment = Alignment.Top
    ) {
        WidgetHeader(
            weekNumber = data.weekNumber,
            isEvenWeek = data.isEvenWeek
        )

        Spacer(GlanceModifier.height(4.dp))

        ScheduleCard(
            lessons = data.lessons,
            currentSubjectId = data.currentSubjectId,
            highlightColorHex = data.highlightColor
        )

        Spacer(GlanceModifier.height(4.dp))

        BusCard(status = data.busStatus)
    }
}

@Composable
private fun WidgetErrorContent() {
    Column(
        modifier = widgetRootModifier(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "Pecouples",
            style = TextStyle(
                color = ColorProvider(AccentYellow),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(GlanceModifier.height(8.dp))
        Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(ColorProvider(Surface))
                .cornerRadius(18.dp)
                .padding(12.dp)
        ) {
            Text(
                text = "Не удалось загрузить расписание",
                style = TextStyle(
                    color = ColorProvider(TextPrimary),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 2
            )
            Spacer(GlanceModifier.height(2.dp))
            Text(
                text = "Откройте приложение, чтобы обновить данные",
                style = TextStyle(
                    color = ColorProvider(TextSecondary),
                    fontSize = 10.sp
                ),
                maxLines = 2
            )
        }
    }
}

private fun widgetRootModifier(): GlanceModifier = GlanceModifier
    .fillMaxSize()
    .background(ColorProvider(Background))
    .cornerRadius(26.dp)
    .padding(10.dp)
    .clickable(actionStartActivity(MainActivity::class.java))

@Composable
private fun WidgetHeader(weekNumber: Int, isEvenWeek: Boolean) {
    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Pecouples",
            style = TextStyle(
                color = ColorProvider(AccentYellow),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(GlanceModifier.defaultWeight())
        Text(
            text = "$weekNumber нед · ${if (isEvenWeek) "чёт" else "нечёт"}",
            style = TextStyle(
                color = ColorProvider(TextSecondary),
                fontSize = 10.sp
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun ScheduleCard(
    lessons: List<Subject>,
    currentSubjectId: Long?,
    highlightColorHex: String
) {
    Column(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(ColorProvider(Surface))
            .cornerRadius(18.dp)
            .padding(horizontal = 7.dp, vertical = 5.dp)
    ) {
        if (lessons.isEmpty()) {
            Text(
                text = "Отдыхаем! Пар нет 🎉",
                style = TextStyle(
                    color = ColorProvider(TextSecondary),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                ),
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )
            return@Column
        }

        lessons.forEachIndexed { index, lesson ->
            LessonRow(
                lesson = lesson,
                isCurrent = lesson.id == currentSubjectId,
                highlightColorHex = highlightColorHex
            )
            if (index != lessons.lastIndex) {
                Spacer(GlanceModifier.height(2.dp))
            }
        }
    }
}

@Composable
private fun LessonRow(
    lesson: Subject,
    isCurrent: Boolean,
    highlightColorHex: String
) {
    val highlight = HighlightColors.parse(highlightColorHex)
    val onHighlight = HighlightColors.contentColorFor(highlight)
    val background = if (isCurrent) highlight else Color.Transparent
    val pairColor = if (isCurrent) onHighlight else highlight
    val primaryColor = if (isCurrent) onHighlight else TextPrimary
    val secondaryColor = if (isCurrent) {
        onHighlight.copy(alpha = 0.75f)
    } else {
        TextSecondary
    }
    val timeColor = if (isCurrent) onHighlight.copy(alpha = 0.9f) else Color(0xFFE5E5EA)

    Column(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(ColorProvider(background))
            .cornerRadius(10.dp)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${lesson.pairNumber} пара",
                style = TextStyle(
                    color = ColorProvider(pairColor),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
            Spacer(GlanceModifier.width(6.dp))
            Text(
                text = lesson.name,
                style = TextStyle(
                    color = ColorProvider(primaryColor),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight()
            )
            Spacer(GlanceModifier.width(6.dp))
            Text(
                text = lesson.room,
                style = TextStyle(
                    color = ColorProvider(secondaryColor),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 1
            )
        }
        Text(
            text = "${lesson.lesson1Time} | ${lesson.lesson2Time}",
            style = TextStyle(
                color = ColorProvider(timeColor),
                fontSize = 10.sp
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun BusCard(status: BusStatus) {
    val text = status.toWidgetText()
    val isUrgent = status is BusStatus.LeaveSoon
    val accent = when (status) {
        is BusStatus.LeaveSoon -> AccentBlue
        is BusStatus.Upcoming -> TextPrimary
        BusStatus.NoBuses, BusStatus.NoneToday -> TextSecondary
    }

    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(ColorProvider(SurfaceElevated))
            .cornerRadius(16.dp)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(
            modifier = GlanceModifier
                .size(6.dp)
                .background(ColorProvider(if (isUrgent) AccentBlue else TextSecondary))
                .cornerRadius(3.dp)
        )
        Spacer(GlanceModifier.width(8.dp))
        Text(
            text = text,
            style = TextStyle(
                color = ColorProvider(accent),
                fontSize = 13.sp,
                fontWeight = if (isUrgent) FontWeight.Bold else FontWeight.Medium
            ),
            maxLines = 1,
            modifier = GlanceModifier.defaultWeight()
        )
    }
}

private fun BusStatus.toWidgetText(): String = when (this) {
    is BusStatus.LeaveSoon ->
        if (minutesUntilLeave <= 0) {
            "Выйти сейчас"
        } else {
            "Выйти через $minutesUntilLeave мин"
        }

    is BusStatus.Upcoming ->
        "Следующий автобус в ${departureTime.format(BusTimeFormatter)}"

    BusStatus.NoBuses -> "Автобусы не добавлены"
    BusStatus.NoneToday -> "На сегодня автобусов больше нет"
}
