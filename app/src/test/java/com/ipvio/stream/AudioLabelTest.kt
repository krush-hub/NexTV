package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * LEG/DUB badge and language picker for the user's exact case:
 * "Street Fighter" (2026) in three provider groups — "FILMES | LEGENDADO",
 * "FILMES | LANÇAMENTO" and "FILMES | 4K". The picker must show
 * "Português" / "Inglês", never the provider group names, and the cover
 * badge must show LEG/DUB — even when the stored audio was lost (old cache).
 */
class AudioLabelTest {
    private val m3u = """
#EXTM3U
#EXTINF:-1 tvg-id="" tvg-name="Street Fighter (2026)" tvg-logo="" group-title="FILMES | LEGENDADO",Street Fighter (2026)
http://h/movie/leg.mp4
#EXTINF:-1 tvg-id="" tvg-name="Street Fighter (2026)" tvg-logo="" group-title="FILMES | LANÇAMENTO",Street Fighter (2026)
http://h/movie/lanc.mp4
#EXTINF:-1 tvg-id="" tvg-name="Street Fighter (2026)" tvg-logo="" group-title="FILMES | 4K",Street Fighter (2026)
http://h/movie/4k.mp4
""".trimIndent()

    private val items = M3uParser.parse(m3u)

    @Test fun selo_legNaCapa() {
        // The LEGENDADO entry must carry audio LEG so the cover badge shows
        val leg = items.first { it.group == "FILMES | LEGENDADO" }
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
        assertTrue("labels must not contain group names: $labels", labels.none { it.contains("FILMES") })
        assertTrue("must offer Inglês: $labels", labels.any { it.startsWith("Inglês") })
        assertTrue("must offer Português: $labels", labels.any { it.startsWith("Português") })
    }

    @Test fun seletor_funcionaComAudioPerdido_cacheAntigo() {
        // Simulate an old cache where the stored audio was lost: audio="" for every variant
        val movie = items.first { it.kind == Kind.MOVIE }
        val alts = Sources.alternatives(movie, items)
        val noAudio = alts.map { it.copy(audio = "", audioAll = "") }
        val vars = Sources.asVariants(noAudio)
        val labels = vars.map { it.label }
        assertTrue("labels must not contain group names even with lost audio: $labels", labels.none { it.contains("FILMES") })
        assertTrue("must offer Inglês even with lost audio: $labels", labels.any { it.startsWith("Inglês") })
        assertTrue("must offer Português even with lost audio: $labels", labels.any { it.startsWith("Português") })
    }
}
