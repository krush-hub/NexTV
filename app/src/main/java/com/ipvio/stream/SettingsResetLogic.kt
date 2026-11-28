package com.ipvio.stream

/**
 * Which stored preference keys belong to which settings tab (tab ids = position in the settings list).
 *
 * A tab reset removes only the keys of its own tab, so resetting one tab can never change another tab
 * (before, every tab ran the same global reset and also wiped the design).
 * Pure Kotlin without Android imports, so it can be unit tested.
 *
 * Only preferences are listed here. User data (playlists, favorites, history, API keys, parental PIN,
 * the custom XMLTV address, reminders) is never reset by a tab reset.
 */
object SettingsResetLogic {
    const val GENERAL = 0
    const val VIEW = 1
    const val PLAYER = 2

    /** Tabs that end with their own "reset this page" button. */
    val RESETTABLE: IntRange = GENERAL..PLAYER

    fun hasReset(page: Int): Boolean = page in RESETTABLE

    /** Keys in the preference file `ipvio_settings` (object `AppSettings`), per tab. */
    private val appSettingsKeyMap: Map<Int, Set<String>> = mapOf(
        GENERAL to setOf("sys_kb"),
        VIEW to setOf("grid_cols", "grid_rows", "card_w"),
        PLAYER to setOf(
            "seek_step", "skip_intro", "show_info", "auto_next", "hide_sec", "show_end", "auto_skip", "auto_outro",
            "clock_on", "clock_pos", "clock_opacity", "clock_size", "clock_bg", "clock_bg_op",
            "buf_mode", "buf_learned", "auto_fps"
        )
    )

    /** Keys in the preference file `ipvio_general` (object `General`), per tab. */
    private val generalKeyMap: Map<Int, Set<String>> = mapOf(
        // Language, timezone and time format live on the General page now (former "Language & Region" tab)
        GENERAL to setOf("auto_start", "start_tab", "resume_live", "resume_vod", "confirm_exit", "lang", "tz_id", "time_fmt"),
        VIEW to setOf("card_size", "card_art", "preview_style", "hero_sec", "per_row", "kino_per_row"),
        PLAYER to setOf("aspect")
    )

    /** Keys of `ipvio_settings` that the reset of [page] removes. */
    fun appSettingsKeys(page: Int): Set<String> = appSettingsKeyMap[page] ?: emptySet()

    /** Keys of `ipvio_general` that the reset of [page] removes. */
    fun generalKeys(page: Int): Set<String> = generalKeyMap[page] ?: emptySet()
}
