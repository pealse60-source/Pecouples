package com.pecouples.app.data.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SettingsRepositoryTest {

    @Test
    fun `highlight color is normalized to uppercase`() {
        assertEquals("#4CAF50", SettingsRepository.normalizeHighlightColor("#4caf50"))
    }

    @Test
    fun `invalid highlight color is rejected`() {
        assertNull(SettingsRepository.normalizeHighlightColor("green"))
        assertNull(SettingsRepository.normalizeHighlightColor("#12345"))
        assertNull(SettingsRepository.normalizeHighlightColor(""))
    }

    @Test
    fun `default highlight color is valid`() {
        assertEquals(
            "#4CAF50",
            SettingsRepository.normalizeHighlightColor(
                SettingsRepository.DEFAULT_HIGHLIGHT_COLOR
            )
        )
    }
}
