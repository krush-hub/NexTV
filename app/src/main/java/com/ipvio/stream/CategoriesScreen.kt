package com.ipvio.stream

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

data class CatReq(
    val title: String,
    val ipvio: Map<String, List<Item>>,
    val provider: Map<String, List<Item>>,
    val sort: Int,
    val recent: List<Item> = emptyList(),
    val watch: List<Item> = emptyList(),
    /** [CatOrder.MOVIE] / [CatOrder.SERIES]: provider categories use the saved sorting and can be moved. null = only Standard/A–Z. */
    val area: String? = null
)

const val CAT_RECENT = "Zuletzt geschaut"
const val CAT_WATCH = "Meine Liste"

fun isTopEntry(name: String) = name == CAT_RECENT || name == CAT_WATCH

/** Row text of a folder built from shared category patterns (#96): "FR  ›". */
fun folderLabel(prefix: String) = "$prefix  ›"

private fun sortFor(name: String, sort: Int) = if (isTopEntry(name)) 8 else sort

object CatPrefs {
    var listView by mutableStateOf(true)
    private var inited = false
    fun init(c: Context) {
        if (inited) return
        inited = true
        listView = Profiles.sp(c, "ipvio_cat").getBoolean("list", true)
    }
    fun set(c: Context, v: Boolean) {
        listView = v
        Profiles.sp(c, "ipvio_cat").edit().putBoolean("list", v).apply()
    }
}

private val TILE_COLORS = listOf(
    0xFF3B2A8F, 0xFF064E55, 0xFF7A2E45, 0xFF7A5516, 0xFF1F4E8C, 0xFF5B2B86
).map { Color(it) }

@Composable
fun CategoriesScreen(
    req: CatReq, tab: Int,
    onPick: (String, List<Item>, Int) -> Unit,
    onBack: () -> Unit, onGoTab: (Int) -> Unit
) {
    val ctx = LocalContext.current
    var mode by remember { mutableIntStateOf(if (AppSettings.ipvioFilter && req.ipvio.isNotEmpty()) 0 else 1) }
    var az by remember { mutableStateOf(false) }
    val area = req.area
    if (area != null) CatOrder.init(ctx)
    // Saved sorting (Standard / A–Z / own order) only for provider categories; auto genres keep the simple A–Z switch
    val saved = area != null && mode == 1
    val sideFocus = remember { FocusRequester() }
    val pillFocus = remember { FocusRequester() }
    val firstFocus = ContentFocus.req
    var inPills by remember { mutableStateOf(false) }
    var inSidebar by remember { mutableStateOf(false) }
    BackHandler(enabled = !inPills) { runCatching { pillFocus.requestFocus() } }
    BackHandler(enabled = inPills) { onBack() }
    // #96: an open folder ("FR ›") — back leaves the folder first
    var folder by remember { mutableStateOf<String?>(null) }
    BackHandler(enabled = folder != null) { folder = null }

    // #96: provider categories with a shared pattern ("FR - SPORTS", "FR - AMAZON") are shown as one folder row
    val folders = remember(req.provider) { if (req.provider.isEmpty()) emptyList() else GroupPatternLogic.analyze(req.provider.keys.toList()).first }
    val folderByLabel = remember(folders) { folders.associateBy { folderLabel(it.prefix) } }
    val providerView: Map<String, List<Item>> = remember(req.provider, folders) {
        if (folders.isEmpty()) req.provider else {
            val firstOf = HashMap<String, GroupPatternLogic.Folder>()
            val member = HashSet<String>()
            for (f in folders) { firstOf[f.subs.first().second] = f; f.subs.forEach { member.add(it.second) } }
            val m = LinkedHashMap<String, List<Item>>()
            for ((k, v) in req.provider) {
                val f = firstOf[k]
                if (f != null) m[folderLabel(f.prefix)] = f.subs.flatMap { req.provider[it.second].orEmpty() }
                else if (k !in member) m[k] = v
            }
            m
        }
    }
    val openFolder = folder?.let { p -> folders.firstOrNull { it.prefix == p } }
    val map = if (mode == 0) req.ipvio else if (openFolder != null) openFolder.subs.associate { it.second to req.provider[it.second].orEmpty() } else providerView
    // A folder row opens the folder; every other row works as before
    val pickOrOpen: (String, List<Item>, Int) -> Unit = { name, items, s ->
        val f = folderByLabel[name]
        if (mode == 1 && f != null) { folder = f.prefix } else { onPick(name, items, s) }
    }
    val entries = remember(map, az, saved, CatOrder.version, req.recent, req.watch) {
        val l = map.entries.map { it.key to it.value }
        val base = if (saved && area != null) CatOrder.sorted(area, map.keys.toList()).mapNotNull { k -> map[k]?.let { k to it } }
            else if (az) l.sortedBy { it.first.lowercase() } else l
        val top = ArrayList<Pair<String, List<Item>>>()
        if (req.recent.isNotEmpty()) top.add(CAT_RECENT to req.recent)
        if (req.watch.isNotEmpty()) top.add(CAT_WATCH to req.watch)
        top + base
    }
    val restoring = remember { CatMemory.restore[req.title] == true }
    LaunchedEffect(Unit) { if (!restoring) runCatching { firstFocus.requestFocus() } }

    Box(Modifier.fillMaxSize().background(Bg)) {
        Column(Modifier.fillMaxSize().sidebarPad().padding(horizontal = 32.dp, vertical = DS.PageY)) {
            Text(req.title, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(10.dp))
            Box(Modifier.onFocusChanged { inPills = it.hasFocus }) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    // Provider categories first; the choice is saved (same setting as "Automatic genres")
                    val modes = listOf("Anbieter-Kategorien", "Auto-Genres")
                    val sel = if (mode == 0) 1 else 0
                    DropdownPill("Filter", modes[sel], modes, sel, modifier = Modifier.focusRequester(pillFocus), icon = FIcon.Genre) {
                        mode = if (it == 1) 0 else 1
                        folder = null
                        AppSettings.set(ctx, mode == 0)
                    }
                    if (saved && area != null) {
                        val sorts = listOf("Standard", "A–Z", "Eigene Reihenfolge")
                        val si = CatOrder.mode(area).coerceIn(0, 2)
                        DropdownPill("Sortierung", sorts[si], sorts, si, icon = FIcon.Sort) { CatOrder.setMode(ctx, area, it) }
                    } else {
                        val sorts = listOf("Standard", "A–Z")
                        DropdownPill("Sortierung", sorts[if (az) 1 else 0], sorts, if (az) 1 else 0, icon = FIcon.Sort) { az = it == 1 }
                    }
                    Text("${entries.size} Kategorien", color = Muted, fontSize = 14.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            if (mode == 0 && req.ipvio.isEmpty()) AutoGenresOff()
            else {
                if (mode == 0 && Classifier.running) Text("Genres werden gerade im Hintergrund erkannt. Die Kategorien erscheinen nach und nach.", color = Muted, fontSize = 14.sp, modifier = Modifier.padding(bottom = 8.dp))
                // Auto genres: titles sorted by rating (best first); provider categories keep their sorting
                val catSort = if (mode == 0) 2 else req.sort
                // Categories always show as blocks (tiles) — the standard display (user's wish, 29/11/2026)
                TileMode(entries, catSort, firstFocus, pickOrOpen)
            }
        }
        Sidebar(tab, onGoTab, Modifier.align(SidebarPrefs.align()), sideFocus) { inSidebar = it }
    }
}


object CatMemory {
    val sel = HashMap<String, Int>()
    /** #65: name of the selected category per list. Restored by name, because an index can point to another row after a rebuild. */
    val selName = HashMap<String, String>()
    val item = HashMap<String, Int>()
    val restore = HashMap<String, Boolean>()

    fun reset() {
        sel.clear()
        selName.clear()
        item.clear()
        restore.clear()
    }
}

@Composable
private fun TileMode(entries: List<Pair<String, List<Item>>>, sort: Int, firstFocus: FocusRequester, onPick: (String, List<Item>, Int) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 8.dp, horizontal = 4.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(entries) { i, e ->
            CatTile(e.first, e.second, if (i == 0) Modifier.focusRequester(firstFocus) else Modifier) { onPick(e.first, e.second, sortFor(e.first, sort)) }
        }
    }
}

/**
 * Category tile: background image from the newest title, in front a small fan of up to three covers,
 * name and count on the left. Without images a calm gradient in the accent color remains.
 */
@Composable
private fun CatTile(name: String, items: List<Item>, modifier: Modifier, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    val s by animateFloatAsState(if (f) focusScale(1.04f) else 1f, label = "tile")
    val shape = RoundedCornerShape(DS.RadiusL)
    val picks = remember(items) { (if (isTopEntry(name)) items.take(3) else items.takeLast(3).reversed()) }
    val ver = Classifier.version
    val posters = remember(picks, ver) { picks.mapNotNull { MetaRepo.cached(it)?.poster?.let { p -> cardPoster(p) } } }
    val backdrop = remember(picks, ver) { picks.firstNotNullOfOrNull { MetaRepo.cached(it)?.backdrop } }
    val tint = TILE_COLORS[(name.hashCode() and 0x7fffffff) % TILE_COLORS.size]
    Box(
        modifier.graphicsLayer { scaleX = s; scaleY = s }.fillMaxWidth().height(132.dp).focusGlow(f, shape).clip(shape)
            .background(Brush.linearGradient(listOf(tint, Surf)))
            .border(DS.FocusBorder, if (f) Accent2 else DS.Overlay1, shape)
            .onFocusChanged { f = it.isFocused }
            .clickable(onClick = onClick)
    ) {
        if (backdrop != null) AsyncImage(backdrop, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop, alpha = 0.5f)
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Surf.copy(alpha = .96f), Surf.copy(alpha = .55f), Color.Transparent))))
        Column(
            Modifier.fillMaxHeight().fillMaxWidth(0.62f).padding(start = 20.dp, top = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(name, color = if (isTopEntry(name)) Accent2 else Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text("${items.size} Titel", color = Muted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
        if (posters.isNotEmpty()) {
            Box(Modifier.align(Alignment.CenterEnd).padding(end = 16.dp).width(118.dp).height(100.dp)) {
                posters.indices.reversed().forEach { i ->
                    AsyncImage(
                        posters[i], null,
                        Modifier.align(Alignment.CenterEnd).offset(x = (-i * 26).dp).height(100.dp - (i * 10).dp).aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(DS.RadiusS)).border(1.dp, DS.Overlay3, RoundedCornerShape(DS.RadiusS)),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }
}

/** Explains why the automatic genres are empty (library too large) and what you can do. */
@Composable
private fun AutoGenresOff() {
    val all = PlaylistStore.channels
    val n = remember(all) { all.count { it.kind != Kind.LIVE } }
    val nf = java.text.NumberFormat.getIntegerInstance()
    val shape = RoundedCornerShape(DS.RadiusL)
    Column(
        Modifier.widthIn(max = 720.dp).clip(shape).background(Surf).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Automatische Genres sind für diese Auswahl ausgeschaltet", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        if (!MetaRepo.enabled()) Text("Automatische Genres brauchen die TMDB-Anbindung.", color = Muted, fontSize = 15.sp, lineHeight = 21.sp)
        else Text(
            "Deine Bibliothek hat " + nf.format(n) + " Filme und Serien – die Grenze für automatische Genres liegt bei " + nf.format(Classifier.MAX_TITLES) +
                ". Blende in Einstellungen > Playlists > „Sprachen der Inhalte“ die Sprachen aus, die du nicht brauchst. Danach werden die Genres im Hintergrund erkannt.",
            color = Muted, fontSize = 15.sp, lineHeight = 21.sp
        )
    }
}
