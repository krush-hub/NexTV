package com.ipvio.stream

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.launch

/** Targets in the header that other parts address directly (e.g. "Show all" of the first row: Up = first tab). */
object HeaderFocus {
    val firstTab = FocusRequester()
    /** Tab that is highlighted again after coming back (e.g. from "All movies"). */
    var returnTo: String? = null
}

/** Tabs at the top next to the search (movies/series: All, Newly added, Top rated, Categories). */
class HeaderTab(val label: String, val icon: AIcon, val id: String, val onClick: () -> Unit)

/**
 * Header: search field, on movies/series the tabs. Profile, notifications and clock were removed
 * (user's wish, 29/11/2026): they added nothing and only cluttered the header.
 */
@Composable
fun HeaderBar(
    modifier: Modifier,
    onSearch: () -> Unit,
    tabs: List<HeaderTab> = emptyList(),
    showView: Boolean = false,
    firstIsContent: Boolean = false,
    /** Area for the playlist selection: 1 movies, 2 series, otherwise the general switch. */
    areaTab: Int = -1
) {
    Row(
        modifier.fillMaxWidth().padding(start = dpx(38), end = dpx(36), top = dpx(14)).height(dpx(52)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SearchPill(if (tabs.isEmpty()) 467 else 330, onSearch)
        if (tabs.isNotEmpty()) {
            Spacer(Modifier.width(dpx(22)))
            Row(horizontalArrangement = Arrangement.spacedBy(dpx(8)), verticalAlignment = Alignment.CenterVertically) {
                tabs.forEachIndexed { i, t ->
                    NavTab(t, if (i == 0) (if (firstIsContent) ContentFocus.req else HeaderFocus.firstTab) else null)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        if (showView) {
            ViewButton()
            Spacer(Modifier.width(dpx(14)))
        }
        if (PlaylistStore.lists.size > 1) {
            if (areaTab in 1..2) AreaPlaylistPill(areaTab) else PlaylistSwitchButton()
            Spacer(Modifier.width(dpx(14)))
        }
    }
}

@Composable
private fun SearchPill(w: Int, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(50)
    Row(
        Modifier.width(dpx(w)).height(dpx(50)).clip(shape)
            .background(if (f) DS.FocusFill else Color(0xCC0E0E12))
            .border(1.dp, if (f) DS.FocusFill else Color(0x33FFFFFF), shape)
            .onFocusChanged { f = it.isFocused }
            .trackFocus()
            .clickable(onClick = onClick)
            .padding(horizontal = dpx(20)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dpx(14))
    ) {
        MenuIcon(4, if (f) DS.FocusInk else Color(0xFFD0D0D6), Modifier.size(dpx(22)))
        Text("Suche nach Sendern, Filmen, Serien …", color = if (f) DS.FocusInk else Tok.TextLow, fontSize = spx(16), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Tab: calm (text and icon on a light surface), selected: white surface with dark text. */
@Composable
private fun NavTab(t: HeaderTab, fixedReq: FocusRequester?) {
    var f by remember { mutableStateOf(false) }
    val s by animateFloatAsState(if (f) focusScale(1.05f) else 1f, label = "navtab")
    val shape = RoundedCornerShape(50)
    // Back from "All …", "Newly added", "Top rated" or "Categories": highlight the same tab again
    // Only ONE focusRequester per element (two on one element: the return focus did not work for the first tab)
    val own = remember { FocusRequester() }
    val back = fixedReq ?: own
    LaunchedEffect(Unit) {
        if (HeaderFocus.returnTo == t.id) {
            HeaderFocus.returnTo = null
            repeat(40) { kotlinx.coroutines.delay(100); if (runCatching { back.requestFocus() }.getOrDefault(false)) return@LaunchedEffect }
        }
    }
    Row(
        Modifier.graphicsLayer { scaleX = s; scaleY = s }.height(dpx(44)).clip(shape)
            .background(if (f) DS.FocusFill else Color(0x14FFFFFF))
            .onFocusChanged { f = it.isFocused }
            .trackFocus(back)
            .clickable { HeaderFocus.returnTo = t.id; t.onClick() }
            .padding(horizontal = dpx(18)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dpx(9))
    ) {
        AppIcon(t.icon, if (f) DS.FocusInk else Color(0xFFD8D8DE), size = dpx(18))
        Text(t.label, color = if (f) DS.FocusInk else Color.White, fontSize = spx(16), fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
private fun RoundHeaderButton(icon: AIcon, modifier: Modifier = Modifier, onClick: () -> Unit, extra: @Composable () -> Unit = {}) {
    var f by remember { mutableStateOf(false) }
    Box(
        modifier.size(dpx(48)).clip(CircleShape)
            .background(if (f) DS.FocusFill else Tok.Glass)
            .border(1.dp, if (f) DS.FocusFill else Color(0x26FFFFFF), CircleShape)
            .onFocusChanged { f = it.isFocused }
            .trackFocus()
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        AppIcon(icon, if (f) DS.FocusInk else Color.White, size = dpx(22))
        extra()
    }
}

/** Pill-shaped header button with a text label (same height and focus look as [RoundHeaderButton]). */
@Composable
private fun TextHeaderButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    Box(
        modifier.height(dpx(48)).clip(CircleShape)
            .background(if (f) DS.FocusFill else Tok.Glass)
            .border(1.dp, if (f) DS.FocusFill else Color(0x26FFFFFF), CircleShape)
            .onFocusChanged { f = it.isFocused }
            .trackFocus()
            .clickable(onClick = onClick)
            .padding(horizontal = dpx(20)),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (f) DS.FocusInk else Color.White, fontSize = spx(16), fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

/** "View": card size and image type of the rows (applies immediately, is remembered). */
@Composable
private fun ViewButton() {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var open by remember { mutableStateOf(false) }
    Box {
        RoundHeaderButton(AIcon.Sliders, onClick = { open = true })
        if (open) {
            val first = remember { FocusRequester() }
            LaunchedEffect(Unit) { runCatching { first.requestFocus() } }
            Popup(
                alignment = Alignment.TopEnd, offset = IntOffset(0, 140),
                onDismissRequest = { open = false }, properties = PopupProperties(focusable = true)
            ) {
                Column(
                    Modifier.width(dpx(600)).clip(RoundedCornerShape(dpx(16))).background(Color(0xF5141418))
                        .border(1.dp, Color(0x26FFFFFF), RoundedCornerShape(dpx(16))).padding(dpx(22)),
                    verticalArrangement = Arrangement.spacedBy(dpx(14))
                ) {
                    Text("Ansicht", color = Color.White, fontSize = spx(20), fontWeight = FontWeight.Bold)
                    Text("Kartengröße", color = Muted, fontSize = spx(14))
                    Row(horizontalArrangement = Arrangement.spacedBy(dpx(8))) {
                        listOf("Klein", "Normal", "Groß").forEachIndexed { i, l ->
                            ChoiceChip(l, General.cardSize == i, if (i == General.cardSize) Modifier.focusRequester(first) else Modifier) {
                                General.setCardView(ctx, i, General.cardArt)
                            }
                        }
                    }
                    Text("Bilder bei Filmen und Serien", color = Muted, fontSize = spx(14))
                    Row(horizontalArrangement = Arrangement.spacedBy(dpx(8))) {
                        listOf("Cover", "Szenenbild").forEachIndexed { i, l ->
                            ChoiceChip(l, General.cardArt == i, Modifier) { General.setCardView(ctx, General.cardSize, i) }
                        }
                    }
                    Text("Vorschau beim Markieren", color = Muted, fontSize = spx(14))
                    Row(horizontalArrangement = Arrangement.spacedBy(dpx(8))) {
                        listOf("Infos auf dem Poster", "Breites Szenenbild").forEachIndexed { i, l ->
                            ChoiceChip(l, General.previewStyle == i, Modifier) { General.setPreviewStyle(ctx, i) }
                        }
                    }
                    Text("Schriftgröße (gilt für die ganze App)", color = Muted, fontSize = spx(14))
                    Row(horizontalArrangement = Arrangement.spacedBy(dpx(8))) {
                        General.TEXT_SCALES.forEachIndexed { i, l ->
                            ChoiceChip(l, General.textScaleIdx == i, Modifier) { General.setTextScale(ctx, i) }
                        }
                    }
                    Text("Zurück schließt dieses Fenster", color = Muted, fontSize = spx(13))
                }
            }
        }
    }
}

@Composable
private fun ChoiceChip(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(50)
    Row(
        modifier.height(dpx(42)).clip(shape)
            .background(if (f) DS.FocusFill else if (selected) Accent1.copy(alpha = .22f) else Color(0x1AFFFFFF))
            .border(1.dp, if (f) DS.FocusFill else if (selected) Accent1 else Color.Transparent, shape)
            .onFocusChanged { f = it.isFocused }
            .clickable(onClick = onClick)
            .padding(horizontal = dpx(16)),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dpx(8))
    ) {
        if (selected) AppIcon(AIcon.Check, if (f) DS.FocusInk else Accent1, size = dpx(16))
        Text(label, color = if (f) DS.FocusInk else Color.White, fontSize = spx(15), fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

/**
 * Playlist selection for movies and series (separate per area): "All playlists" or one of the shown playlists.
 * A playlist that is not shown is activated and loaded (as in Live TV).
 */
@Composable
private fun AreaPlaylistPill(tab: Int) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val pls = PlaylistStore.lists.toList()
    val multiView = PlaylistStore.sourceNames.size > 1
    val k = if (multiView) AreaSource.get(tab) else -1
    val opts = (if (multiView) listOf(Lang.tr("Alle Playlists")) else emptyList()) + pls.map { it.name }
    val off = if (multiView) 1 else 0
    val cur = if (multiView && k < 0) 0 else {
        val si = if (multiView) k else 0
        (pls.indices.firstOrNull { PlaylistStore.shownIndex(it) == si } ?: PlaylistStore.active) + off
    }
    DropdownPill("Playlist", opts.getOrElse(cur) { "" }, opts, cur, active = multiView && k >= 0, icon = FIcon.Grid) { pick ->
        if (multiView && pick == 0) AreaSource.set(tab, -1)
        else {
            val pi = pick - off
            val si = PlaylistStore.shownIndex(pi)
            if (si >= 0) { if (multiView) AreaSource.set(tab, si) }
            else { AreaSource.set(tab, -1); PlaylistStore.switchAsync(ctx, pi) }
        }
    }
}

/** Switch playlist (only with several playlists): applies to movies, series, Live TV and the home screen. */
@Composable
private fun PlaylistSwitchButton() {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var open by remember { mutableStateOf(false) }
    val pls = PlaylistStore.lists.toList()
    Box {
        TextHeaderButton("Playlist", onClick = { open = true })
        if (open) OptionPopup(pls.map { it.name }, PlaylistStore.active, { open = false }) { i ->
            open = false
            if (i != PlaylistStore.active) PlaylistStore.switchAsync(ctx, i)
        }
    }
}

