package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * LEG/DUB badge and language picker for the user's exact case, with the
 * REAL provider data (fetched from the live playlist 2026-12-07):
 * "Street Fighter (2026)" in "LANÇAMENTOS 2026" and
 * "Street Fighter [LEG] (2026)" in "FILMES | LEGENDADOS" (plural!).
 *
 * Root cause found 2026-12-07: the audio regex did not match the plural
 * group names ("LEGENDADOS"/"DUBLADOS"), so the LEG/DUB detection failed
 * whenever the audio had to be derived from the group (old cache, or the
 * asVariants/badge fallback). The picker then fell back to the group names
 * and the badge stayed empty.
 */
class AudioLabelTest {
    // Exact #EXTINF lines from the live playlist (logo omitted)
    private val m3u = """
#EXTM3U
#EXTINF:-1 tvg-name="Street Fighter (2026)" group-title="LANÇAMENTOS 2026",Street Fighter (2026)
http://h/movie/lanc.mp4
#EXTINF:-1 tvg-name="Street Fighter [LEG] (2026)" group-title="FILMES | LEGENDADOS",Street Fighter [LEG] (2026)
http://h/movie/leg.mp4
""".trimIndent()

    private val items = M3uParser.parse(m3u)

    @Test fun audioTag_reconhecePlural() {
        // The provider uses the plural in group names — the regex must match it
        assertEquals("LEG", M3uParser.audioTag("FILMES | LEGENDADOS"))
        assertEquals("DUB", M3uParser.audioTag("FILMES | DUBLADOS"))
        assertEquals("LEG", M3uParser.audioTag("FILMES | LEGENDADO"))
        assertEquals("DUB", M3uParser.audioTag("FILMES | DUBLADO"))
        assertEquals("LEG", M3uParser.audioTag("Street Fighter [LEG] (2026)"))
        assertEquals("", M3uParser.audioTag("LANÇAMENTOS 2026"))
    }

    @Test fun selo_legNaCapa() {
        // The LEGENDADOS entry must carry audio LEG so the cover badge shows
        val leg = items.first { it.group == "FILMES | LEGENDADOS" }
        assertEquals("LEG", leg.audio)
        // Badge label = audioAll, else audio, else derived from the group
        val badge = leg.audioAll.ifEmpty { leg.audio }.ifEmpty { M3uParser.audioTag(leg.group) }
        assertEquals("LEG", badge)
    }

    @Test fun seletor_mostraPortuguesIngles_naoGrupo() {
        val movie = items.first { it.kind == Kind.MOVIE }
        val alts = Sources.alternatives(movie, items)
        val vars = Sources.asVariants(alts)
        val labels = vars.map { it.label }
        // Must be language names, never the provider group names
        assertTrue("labels must not contain group names: $labels", labels.none { it.contains("FILMES") || it.contains("LANÇAMENTOS") })
        assertTrue("must offer Inglês: $labels", labels.any { it.startsWith("Inglês") })
        assertTrue("must offer Português: $labels", labels.any { it.startsWith("Português") })
    }

    @Test fun seletor_funcionaComAudioPerdido_cacheAntigo() {
        // Simulate an old cache where the stored audio was lost: audio="" for every
        // variant, so the language has to be derived from the group alone
        // ("FILMES | LEGENDADOS" plural, "LANÇAMENTOS 2026").
        val movie = items.first { it.kind == Kind.MOVIE }
        val alts = Sources.alternatives(movie, items)
        val noAudio = alts.map { it.copy(audio = "", audioAll = "") }
        val vars = Sources.asVariants(noAudio)
        val labels = vars.map { it.label }
        assertTrue("labels must not contain group names even with lost audio: $labels", labels.none { it.contains("FILMES") || it.contains("LANÇAMENTOS") })
        assertTrue("must offer Inglês even with lost audio: $labels", labels.any { it.startsWith("Inglês") })
        assertTrue("must offer Português even with lost audio: $labels", labels.any { it.startsWith("Português") })
        // The badge must also be derivable from the group alone
        val leg = noAudio.first { it.group == "FILMES | LEGENDADOS" }
        val badge = leg.audioAll.ifEmpty { leg.audio }.ifEmpty { M3uParser.audioTag(leg.group) }
        assertEquals("LEG", badge)
    }
}
