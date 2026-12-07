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
 * Rules (Rodrigo, 2026-12-07): every movie/series cover gets at least one
 * badge. No LEG/DUB tag means the dubbed (Portuguese) version, so an
 * untagged movie is DUB; a movie with a LEG variant and an untagged one
 * is LEG/DUB (two badges). The same title with different punctuation
 * ("Coyote vs Acme" vs "Coyote vs. ACME") is one movie, not two.
 */
class AudioLabelTest {
    // Exact #EXTINF lines from the live playlist (logo omitted)
    private val m3u = """
#EXTM3U
#EXTINF:-1 tvg-name="Street Fighter (2026)" group-title="LANÇAMENTOS 2026",Street Fighter (2026)
http://h/movie/lanc.mp4
#EXTINF:-1 tvg-name="Street Fighter [LEG] (2026)" group-title="FILMES | LEGENDADOS",Street Fighter [LEG] (2026)
http://h/movie/leg.mp4
#EXTINF:-1 tvg-name="Coyote vs Acme (2026)" group-title="LANÇAMENTOS 2026",Coyote vs Acme (2026)
http://h/movie/coyote1.mp4
#EXTINF:-1 tvg-name="Coyote vs. ACME [LEG] (2026)" group-title="FILMES | LEGENDADOS",Coyote vs. ACME [LEG] (2026)
http://h/movie/coyote2.mp4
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

    @Test fun selo_dubQuandoSoPortugues() {
        // A movie with no LEG/DUB tag is the dubbed (Portuguese) version: badge DUB
        val lanc = items.first { it.group == "LANÇAMENTOS 2026" && it.title.startsWith("Street Fighter") }
        assertEquals("DUB", lanc.audio)
        assertEquals("LEG/DUB", lanc.audioAll) // the movie also has a LEG variant
    }

    @Test fun selo_legEDubQuandoTemOsDois() {
        // Street Fighter has a LEG variant and a dubbed one: badge LEG/DUB (two badges)
        val leg = items.first { it.group == "FILMES | LEGENDADOS" && it.title.startsWith("Street Fighter") }
        assertEquals("LEG", leg.audio)
        assertEquals("LEG/DUB", leg.audioAll)
        // Every movie gets a badge
        for (item in items) {
            val badge = item.audioAll.ifEmpty { item.audio }.ifEmpty { M3uParser.audioTag(item.group) }
            assertTrue("every movie must have a badge: ${item.title}", badge.isNotEmpty())
        }
    }

    @Test fun selo_legNaCapa() {
        // The LEGENDADOS entry must carry audio LEG so the cover badge shows
        val leg = items.first { it.group == "FILMES | LEGENDADOS" && it.title.startsWith("Street Fighter") }
        assertEquals("LEG", leg.audio)
        // Badge label = audioAll, else audio, else derived from the group
        val badge = leg.audioAll.ifEmpty { leg.audio }.ifEmpty { M3uParser.audioTag(leg.group) }
        assertEquals("LEG/DUB", badge)
    }

    @Test fun mk_ignoraPontuacao_eDedup() {
        // "Coyote vs Acme" and "Coyote vs. ACME" are the same movie: same mk, one poster
        val coyotes = items.filter { it.title.lowercase().contains("coyote") }
        assertEquals(2, coyotes.size)
        assertEquals(coyotes[0].mk, coyotes[1].mk)
        val deduped = PlaylistLogic.firstPerKey(coyotes) { it.mk + "|" + it.lang }
        assertEquals(1, deduped.size)
        // The single poster carries both versions
        assertEquals("LEG/DUB", deduped[0].audioAll)
    }

    @Test fun seletor_mostraPortuguesIngles_naoGrupo() {
        val movie = items.first { it.kind == Kind.MOVIE && it.title.startsWith("Street Fighter") }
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
        val movie = items.first { it.kind == Kind.MOVIE && it.title.startsWith("Street Fighter") }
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
