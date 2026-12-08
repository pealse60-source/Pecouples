package com.pecouples.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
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
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.pecouples.app.MainActivity

private val Background = Color(0xFF000000)
private val Surface = Color(0xFF1C1C1E)
private val SurfaceElevated = Color(0xFF2C2C2E)
private val AccentBlue = Color(0xFF0A84FF)
private val AccentYellow = Color(0xFFFFD60A)
private val TextPrimary = Color(0xFFFFFFFF)
private val TextSecondary = Color(0xFF8E8E93)
private val Divider = Color(0xFF38383A)

/**
 * Placeholder schedule data for the widget. Real schedule and bus logic will be
 * connected on the next stage.
 */
private data class WidgetLesson(
    val time: String,
    val name: String,
    val room: String
)

private val PlaceholderLessons = listOf(
    WidgetLesson(time = "09:00", name = "Математический анализ", room = "301"),
    WidgetLesson(time = "10:45", name = "Программирование", room = "412"),
    WidgetLesson(time = "13:00", name = "Физика", room = "205")
)

private const val NEXT_BUS_TIME = "08:15"

/**
 * Dark Apple Notes-style home screen widget for Pecouples.
 */
class PecouplesWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            WidgetContent()
        }
    }
}

@Composable
private fun WidgetContent() {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(Background))
            .cornerRadius(26.dp)
            .padding(16.dp)
            .clickable(actionStartActivity(MainActivity::class.java)),
        verticalAlignment = Alignment.Top
    ) {
        WidgetHeader()

        Spacer(GlanceModifier.height(10.dp))

        ScheduleCard()

        Spacer(GlanceModifier.height(8.dp))

        BusCard()
    }
}

@Composable
private fun WidgetHeader() {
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
            text = "Сегодня",
            style = TextStyle(
                color = ColorProvider(TextSecondary),
                fontSize = 11.sp
            )
        )
    }
}

@Composable
private fun ScheduleCard() {
    Column(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(ColorProvider(Surface))
            .cornerRadius(18.dp)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        PlaceholderLessons.forEachIndexed { index, lesson ->
            LessonRow(lesson = lesson)
            if (index != PlaceholderLessons.lastIndex) {
                DividerLine()
            }
        }
    }
}

@Composable
private fun LessonRow(lesson: WidgetLesson) {
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = lesson.time,
            style = TextStyle(
                color = ColorProvider(AccentBlue),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            ),
            modifier = GlanceModifier.width(42.dp)
        )
        Spacer(GlanceModifier.width(8.dp))
        Text(
            text = lesson.name,
            style = TextStyle(
                color = ColorProvider(TextPrimary),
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
                color = ColorProvider(TextSecondary),
                fontSize = 11.sp
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun DividerLine() {
    Spacer(
        modifier = GlanceModifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .height(1.dp)
            .background(ColorProvider(Divider))
    )
}

@Composable
private fun BusCard() {
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(ColorProvider(SurfaceElevated))
            .cornerRadius(16.dp)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(
            modifier = GlanceModifier
                .size(6.dp)
                .background(ColorProvider(AccentBlue))
                .cornerRadius(3.dp)
        )
        Spacer(GlanceModifier.width(8.dp))
        Text(
            text = "Следующий автобус",
            style = TextStyle(
                color = ColorProvider(TextSecondary),
                fontSize = 11.sp
            ),
            maxLines = 1,
            modifier = GlanceModifier.defaultWeight()
        )
        Spacer(GlanceModifier.width(8.dp))
        Text(
            text = NEXT_BUS_TIME,
            style = TextStyle(
                color = ColorProvider(AccentBlue),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}
