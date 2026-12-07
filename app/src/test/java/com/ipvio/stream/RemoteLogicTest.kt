package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteLogicTest {
    @Test fun json_text_wird_maskiert() {
        assertEquals("\"a\\\"b\\\\c\\nd\"", RemoteLogic.q("a\"b\\c\nd"))
        assertEquals("\"\\u0001\"", RemoteLogic.q("\u0001"))
        assertEquals("\"Café – 4K\"", RemoteLogic.q("Café – 4K"))
    }

    @Test fun titel_und_folgen_als_json() {
        assertEquals("{\"id\":\"x1\",\"t\":\"Ein \\\"Film\\\"\",\"y\":2020,\"q\":\"4K\",\"g\":\"Kino\"}", RemoteLogic.item("x1", "Ein \"Film\"", 2020, "4K", "Kino"))
        assertEquals("{\"id\":\"x\",\"t\":\"T\",\"y\":0,\"q\":\"\",\"g\":\"\"}", RemoteLogic.item("x", "T", null, null, ""))
        assertEquals("[]", RemoteLogic.arr(emptyList()))
        assertEquals("[1,2]", RemoteLogic.arr(listOf("1", "2")))
        assertEquals("{\"s\":2,\"n\":5,\"t\":\"Titel\"}", RemoteLogic.episode(2, 5, "Titel"))
    }

    @Test fun zustand_und_uhr() {
        assertEquals("{\"a\":false,\"t\":\"\",\"pl\":false,\"pos\":0,\"dur\":0,\"live\":false}", RemoteLogic.state(false, "", false, 0, 0, false))
        assertEquals("1:05", RemoteLogic.clock(65))
        assertEquals("1:01:05", RemoteLogic.clock(3665))
        assertEquals("0:00", RemoteLogic.clock(-4))
        assertEquals(600, RemoteLogic.clampSkip(99999))
        assertEquals(-30, RemoteLogic.clampSkip(-30))
    }

    @Test fun seite_hat_alle_aufrufe_und_keine_ungeloesten_platzhalter() {
        for (li in listOf(0, 1, 2, 9)) {
            val p = RemoteLogic.page(li)
            assertTrue(p.startsWith("<!doctype html>"))
            for (a in listOf("'search'", "'cats'", "'channels'", "'eps'", "'play'", "'detail'", "'ctl'", "'state'")) assertTrue("$li $a", p.contains(a))
            assertFalse("Platzhalter offen", p.contains("\${"))
            // Never insert the provider's title as HTML
            assertFalse(p.contains("innerHTML=it") || p.contains("innerHTML=a"))
        }
        assertTrue(RemoteLogic.page(0).contains("Pause / Weiter"))
        assertTrue(RemoteLogic.page(1).contains("Pause / Play"))
        assertTrue(RemoteLogic.page(9).contains("lang=\"nl\""))
    }

    @Test fun page_sends_the_access_code_with_the_list_import() {
        for (li in listOf(0, 1, 9)) {
            assertTrue("$li", RemoteLogic.page(li).contains("'/listimport?name='+encodeURIComponent(x.name)+'&code='+encodeURIComponent(code)"))
        }
    }

    @Test fun page_has_settings_and_sport_calls_issues_17_to_21() {
        for (li in listOf(0, 1, 9)) {
            val p = RemoteLogic.page(li)
            for (a in listOf("'pls'", "'vcats'", "'vmove'", "'vhide'", "'adultset'", "'setlang'", "'sport'", "'steams'", "'stfav'", "'spin'", "'swatch'", "id=\"gear\"", "data-k=\"sp\""))
                assertTrue("$li $a", p.contains(a))
            // Issue 17: the list import is no longer a row under the Live TV categories
            assertFalse(p.contains("list.appendChild(row(L.imp,null,null,importList))"))
        }
    }

    @Test fun telefon_suche_zeigt_details_statt_direkt_zu_spielen() {
        for (li in listOf(0, 1, 9)) {
            val p = RemoteLogic.page(li)
            // Movie row: tap opens the detail screen on the TV (synopsis, play button) instead of playing right away
            assertTrue("$li", p.contains("else detail(it.id)"))
            assertFalse("$li", p.contains("else play(it.id)"))
            // Episode row: tap opens the detail screen at that episode (the play button next to it starts it)
            assertTrue("$li", p.contains("detail(it.id,e.s,e.n)"))
            assertTrue("$li", p.contains("function(){detail(it.id,e.s,e.n)}"))
            // The detail call exists and reports back on the TV
            assertTrue("$li", p.contains("function detail(id,s,n)"))
            assertTrue("$li", p.contains("api('detail'"))
            assertTrue("$li", p.contains("L.det"))
            // Live channels and "Continue watching" still start directly (no detail screen for them)
            assertTrue("$li", p.contains("function(){play(it.id)}"))
            assertTrue("$li", p.contains("play(x.id,x.s,x.e)"))
            assertTrue("$li", p.contains("play(x.id)"))
        }
    }

    @Test fun telefon_suche_hat_play_knopf() {
        for (li in listOf(0, 1, 9)) {
            val p = RemoteLogic.page(li)
            // The play button helper: a green chip that stops the row tap and starts playback
            assertTrue("$li", p.contains("function playBtn(fn)"))
            assertTrue("$li", p.contains("el('span','pbtn'"))
            assertTrue("$li", p.contains(".pbtn{"))
            // Movie row: separate play button next to the tap-for-details row
            assertTrue("$li", p.contains("playBtn(function(){play(it.id)})"))
            // Episode row: play button starts that exact episode on the TV
            assertTrue("$li", p.contains("playBtn(function(){play(it.id,e.s,e.n)})"))
            // The play call still goes through the existing "play" API (same as live / continue watching)
            assertTrue("$li", p.contains("function play(id,s,n)"))
            assertTrue("$li", p.contains("api('play'"))
        }
    }

    @Test fun game_json() {
        val j = RemoteLogic.game("Bundesliga|1", "Bundesliga", "", "Bayern \"FC\"", "Dortmund", "2", "1", 1, "67'", 1700000000L, true, false, true)
        assertEquals("{\"k\":\"Bundesliga|1\",\"lg\":\"Bundesliga\",\"ti\":\"\",\"h\":\"Bayern \\\"FC\\\"\",\"a\":\"Dortmund\",\"hs\":\"2\",\"as\":\"1\"," +
            "\"st\":1,\"d\":\"67'\",\"t\":1700000000,\"w\":true,\"f\":false,\"p\":true}", j)
    }
}
