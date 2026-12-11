package com.ipvio.stream

/**
 * Diagnostic output for loading playlists (logcat tag "NexTV-PL"). Only numbers and category names:
 * no addresses, no user names, no passwords.
 * Read on the PC with: adb logcat -s NexTV-PL
 */
object PlaylistDiag {
    const val TAG = "NexTV-PL"

    /** Short summary of a list: entries per kind and the live categories (number, first and last in alphabetical order). */
    fun summary(items: List<Item>): String {
        var live = 0
        var movies = 0
        var series = 0
        var datedMovies = 0
        var datedSeries = 0
        val liveCats = HashSet<String>()
        for (i in items) when (i.kind) {
            Kind.LIVE -> { live++; liveCats.add(i.group) }
            Kind.MOVIE -> { movies++; if (i.added > 0L) datedMovies++ }
            Kind.SERIES -> { series++; if (i.added > 0L) datedSeries++ }
        }
        val sorted = liveCats.sorted()
        // dated* = titles with the provider's "added" date; 0 means the list came without dates (M3U),
        // so "Neu hinzugefügt" can only fall back to playlist order.
        return "live=$live movies=$movies series=$series datedMovies=$datedMovies datedSeries=$datedSeries liveCategories=${liveCats.size}" +
            " first=\"${sorted.firstOrNull().orEmpty()}\" last=\"${sorted.lastOrNull().orEmpty()}\""
    }

    fun log(step: String, msg: String) {
        runCatching { android.util.Log.i(TAG, "$step: $msg") }
    }
}
