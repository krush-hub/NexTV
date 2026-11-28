package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsResetLogicTest {
    private val pages = SettingsResetLogic.RESETTABLE.toList()

    @Test fun resettablePages_areTheFourSettingsTabs() {
        assertEquals((0..3).toList(), pages)
        assertTrue(SettingsResetLogic.hasReset(SettingsResetLogic.PLAYER))
        // Playlists, profiles, about and reset-all have no per-tab reset
        assertFalse(SettingsResetLogic.hasReset(4))
        assertFalse(SettingsResetLogic.hasReset(9))
        assertFalse(SettingsResetLogic.hasReset(13))
        assertFalse(SettingsResetLogic.hasReset(-1))
    }

    @Test fun noKey_belongsToTwoTabs() {
        // The bug: resetting one tab also reset other tabs. Every key must have exactly one owner per file.
        for (keysOf in listOf(SettingsResetLogic::appSettingsKeys, SettingsResetLogic::generalKeys)) {
            val seen = HashMap<String, Int>()
            for (p in pages) for (k in keysOf(p)) {
                val other = seen.put(k, p)
                assertTrue("key $k is owned by tabs $other and $p", other == null)
            }
        }
    }

    @Test fun userData_isNeverInATabReset() {
        val all = pages.flatMap { SettingsResetLogic.appSettingsKeys(it) + SettingsResetLogic.generalKeys(it) }
        // search history, the one-time migration versions and the parental control must survive a tab reset
        assertFalse(all.any { it == "search_hist" || it.endsWith("_ver") || it.startsWith("parental_") })
    }

    @Test fun unknownPage_hasNoKeys() {
        assertTrue(SettingsResetLogic.appSettingsKeys(9).isEmpty())
        assertTrue(SettingsResetLogic.generalKeys(-1).isEmpty())
    }
}
