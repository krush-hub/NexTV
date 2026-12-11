package com.ipvio.stream

/**
 * "Neu hinzugefügt" (#22): newest first by the provider's added date. Without any date (older caches, M3U lists)
 * the list keeps the old order (last entry of the playlist first), so nothing changes for those playlists.
 * Pure logic, no Android, testable.
 */
object RecentSortLogic {
    fun <T> newestFirst(items: List<T>, added: (T) -> Long): List<T> =
        if (items.any { added(it) > 0L }) items.sortedByDescending(added) else items.asReversed()

    /** The N most recently added titles (banner slides, "Neu hinzugefügt" rows): newest first by the provider's
     * added date, last entries of the playlist first without dates — the same rule as [newestFirst]. */
    fun <T> newest(items: List<T>, n: Int, added: (T) -> Long): List<T> = newestFirst(items, added).take(n)
}
