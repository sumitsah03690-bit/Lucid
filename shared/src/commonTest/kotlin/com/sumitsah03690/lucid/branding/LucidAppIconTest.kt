package com.sumitsah03690.lucid.branding

import com.metrolist.shared.settings.Settings
import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LucidAppIconTest {
    @Test
    fun pickerOffersTheLucidSetInOrder() {
        assertEquals(
            listOf("DEFAULT", "AMBER", "CRIMSON", "MONOCHROME", "RAINBOWS", "VIOLET", "LEGACY"),
            LucidAppIcon.available(easterEggUnlocked = false).map { it.name },
        )
    }

    @Test
    fun easterEggAppearsOnlyOnceUnlocked() {
        assertFalse(LucidAppIcon.EASTER_EGG in LucidAppIcon.available(easterEggUnlocked = false))
        assertEquals(LucidAppIcon.EASTER_EGG, LucidAppIcon.available(easterEggUnlocked = true).last())
        assertEquals(LucidAppIcon.DEFAULT, LucidAppIcon.fromPreference("EASTER_EGG", easterEggUnlocked = false))
        assertEquals(LucidAppIcon.EASTER_EGG, LucidAppIcon.fromPreference("EASTER_EGG", easterEggUnlocked = true))
    }

    @Test
    fun removedUpstreamIconsFallBackToDefault() {
        val removed =
            listOf(
                "ORIGINAL",
                "ARCTIC_HAZE",
                "LAVENDER_LEAP",
                "METROMALLOW",
                "PRIDE_SPECIAL",
                "STATIC",
                "ZENITH_BLACK",
                "ZENITH_WHITE",
                "GRADIENT",
                "",
            )
        for (value in removed) {
            assertEquals(LucidAppIcon.DEFAULT, LucidAppIcon.fromPreference(value, easterEggUnlocked = true), value)
        }
        assertEquals(LucidAppIcon.VIOLET, LucidAppIcon.fromPreference("VIOLET", easterEggUnlocked = false))
    }

    @Test
    fun unlockIsStoredOnTheDeviceAndStaysOutOfBackups() {
        val stored = MapSettings()
        val settings = Settings(stored)
        settings.appIcon = "EASTER_EGG"
        assertEquals(LucidAppIcon.DEFAULT, settings.lucidAppIcon)

        settings.lucidEasterEggUnlocked = true
        assertEquals(LucidAppIcon.EASTER_EGG, Settings(stored).lucidAppIcon)

        val keys = settings.exportBackupSettings().entries.map { it.key }
        assertTrue("appIcon" in keys)
        assertFalse("lucidEasterEggUnlocked" in keys)
    }

    @Test
    fun seventhTapCompletesARoundAndTheCountStartsAgain() {
        val taps = LucidVersionTaps()
        repeat(6) { assertFalse(taps.tap()) }
        assertTrue(taps.tap())
        repeat(6) { assertFalse(taps.tap()) }
        assertTrue(taps.tap())
    }
}
