package com.pecouples.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.pecouples.app.data.settings.SettingsRepository

/** One selectable highlight color. */
data class HighlightColorOption(
    val hex: String,
    val label: String
)

/**
 * Highlight colors shared by the settings picker, the main screen and the
 * widget.
 */
object HighlightColors {

    val options: List<HighlightColorOption> = listOf(
        HighlightColorOption("#0A84FF", "Синий"),
        HighlightColorOption("#4CAF50", "Зелёный"),
        HighlightColorOption("#FF453A", "Красный"),
        HighlightColorOption("#FF9F0A", "Оранжевый"),
        HighlightColorOption("#BF5AF2", "Фиолетовый"),
        HighlightColorOption("#30D5C8", "Бирюзовый")
    )

    /** Parses "#RRGGBB", falling back to the default color. */
    fun parse(hex: String): Color {
        val normalized = SettingsRepository.normalizeHighlightColor(hex)
            ?: SettingsRepository.DEFAULT_HIGHLIGHT_COLOR
        val value = normalized.removePrefix("#").toLongOrNull(16) ?: 0x4CAF50L
        return Color(0xFF000000L or value)
    }

    /**
     * Picks black or white text for [background], whichever has the higher
     * contrast ratio, so the lesson stays readable with any highlight color.
     */
    fun contentColorFor(background: Color): Color {
        val luminance = background.luminance()
        val whiteContrast = 1.05f / (luminance + 0.05f)
        val blackContrast = (luminance + 0.05f) / 0.05f
        return if (blackContrast >= whiteContrast) Color.Black else Color.White
    }

    fun mutedContentColorFor(background: Color, alpha: Float = 0.78f): Color =
        contentColorFor(background).copy(alpha = alpha)
}
