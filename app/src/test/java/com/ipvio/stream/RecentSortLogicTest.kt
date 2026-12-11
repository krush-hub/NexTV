package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

/** #22: "Neu hinzugefügt" sorts by the provider's added date, falls back to the old order without dates. */
class RecentSortLogicTest {

    private data class T(val name: String, val added: Long)

    @Test
    fun withDates_newestFirst() {
        val list = listOf(T("a", 100), T("b", 300), T("c", 200))
        assertEquals(listOf("b", "c", "a"), RecentSortLogic.newestFirst(list) { it.added }.map { it.name })
    }

    @Test
    fun withoutDates_keepsOldOrderReversed() {
        val list = listOf(T("a", 0), T("b", 0), T("c", 0))
        assertEquals(listOf("c", "b", "a"), RecentSortLogic.newestFirst(list) { it.added }.map { it.name })
    }

    @Test
    fun mixedDates_unknownDatesGoLast() {
        val list = listOf(T("a", 0), T("b", 50), T("c", 0))
        // Stable sort: the entries without a date keep their order among themselves
        assertEquals(listOf("b", "a", "c"), RecentSortLogic.newestFirst(list) { it.added }.map { it.name })
    }

    @Test
    fun newest_takesNewestFirst() {
        // Banner slides / "Neu hinzugefügt" rows: the N most recently added, by the provider's added date
        val list = listOf(T("a", 100), T("b", 300), T("c", 200), T("d", 400))
        assertEquals(listOf("d", "b"), RecentSortLogic.newest(list, 2) { it.added }.map { it.name })
    }

    @Test
    fun newest_withoutDates_takesLastEntriesReversed() {
        // Without any date the old rule stays: the last entries of the playlist first
        val list = listOf(T("a", 0), T("b", 0), T("c", 0), T("d", 0))
        assertEquals(listOf("d", "c"), RecentSortLogic.newest(list, 2) { it.added }.map { it.name })
    }

    @Test
    fun slidesAreTheFiltersFirstSix() {
        // The banner slides are the first 6 of the "Newly added" filter order (BrowseScreen sort 0):
        // same titles, same order — no backdrop gate may drop a title. newest() IS newestFirst().take(n).
        val list = listOf(T("a", 100), T("b", 500), T("c", 300), T("d", 400), T("e", 200), T("f", 600), T("g", 50))
        val filter = RecentSortLogic.newestFirst(list) { it.added }.take(6).map { it.name }
        assertEquals(listOf("f", "b", "d", "c", "e", "a"), filter)
        assertEquals(filter, RecentSortLogic.newest(list, 6) { it.added }.map { it.name })
    }
}
