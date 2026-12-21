package com.example.animeapp

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.exifinterface.media.ExifInterface
import java.io.File
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.ActivityInfo
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

// Boş bırakırsan uygulama içindeki örnek liste (assets/catalog.json) kullanılır.
// (Derleme sırasında otomatik olarak depondaki catalog.json adresi yazılır.)
val SUPABASE_URL: String = BuildConfig.SUPABASE_URL
val SUPABASE_PUBLISHABLE_KEY: String = BuildConfig.SUPABASE_PUBLISHABLE_KEY

val Orange = Color(0xFFFF8A1A)
val Navy = Color(0xFF0E1726)
val NavySurface = Color(0xFF182A40)
val Cyan = Color(0xFF19C6F5)

data class Episode(val title: String, val url: String, val videoType: String = "direct")
data class Anime(
    val id: String,
    val title: String,
    val cover: String,
    val banner: String,
    val description: String,
    val category: String,
    val featured: Boolean,
    val episodes: List<Episode>
)

fun parseCatalog(text: String): List<Anime> {
    val arr = JSONObject(text).getJSONArray("animes")
    val result = ArrayList<Anime>()
    for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        val eps = o.getJSONArray("episodes")
        val episodes = ArrayList<Episode>()
        for (j in 0 until eps.length()) {
            val e = eps.getJSONObject(j)
            episodes.add(Episode(e.getString("title"), e.getString("url")))
        }
        if (episodes.isEmpty()) continue
        result.add(
            Anime(
                id = o.getString("id"),
                title = o.getString("title"),
                cover = o.optString("cover"),
                banner = o.optString("banner"),
                description = o.optString("description"),
                category = o.optString("category", "Genel"),
                featured = o.optBoolean("featured", false),
                episodes = episodes
            )
        )
    }
    return result
}














private fun supabaseGet(resource: String): String {
    val connection = URL("$SUPABASE_URL/rest/v1/$resource").openConnection() as HttpURLConnection
    try {
        connection.requestMethod = "GET"
        connection.connectTimeout = 15000
        connection.readTimeout = 20000
        connection.setRequestProperty("apikey", SUPABASE_PUBLISHABLE_KEY)
        connection.setRequestProperty("Accept", "application/json")
        val code = connection.responseCode
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        if (code !in 200..299) {
            throw IllegalStateException("Supabase bağlantı hatası ($code)")
        }
        return body
    } finally {
        connection.disconnect()
    }
}

private fun buildSupabaseCatalog(): String {
    val animeRows = JSONArray(
        supabaseGet("animes?select=*&is_published=eq.true")
    )
    val episodeRows = JSONArray(
        supabaseGet("episodes?select=*&is_published=eq.true")
    )
    val result = JSONArray()

    for (i in 0 until animeRows.length()) {
        val anime = animeRows.getJSONObject(i)
        val animeId = anime.optString("id")
        if (animeId.isBlank()) continue
        val animeTitle = anime.optString("title").ifBlank { anime.optString("name") }.ifBlank { anime.optString("anime_name") }
        val poster = anime.optString("poster_url")
            .ifBlank { anime.optString("cover_url") }
            .ifBlank { anime.optString("image_url") }
            .ifBlank { anime.optString("cover_image_url") }
            .ifBlank { anime.optString("poster") }
            .ifBlank { anime.optString("cover") }
        val description = anime.optString("description")
            .ifBlank { anime.optString("synopsis") }

        val episodes = JSONArray()
        for (j in 0 until episodeRows.length()) {
            val episode = episodeRows.getJSONObject(j)
            if (episode.optString("anime_id") != animeId) continue
            val videoUrl = episode.optString("video_url")
                .ifBlank { episode.optString("url") }
            if (videoUrl.isBlank()) continue

            val season = episode.optInt("season_number", 1)
            val number = episode.optInt("episode_number", j + 1)
            val episodeTitle = episode.optString("episode_title")
                .ifBlank { episode.optString("title") }
                .ifBlank { "Sezon $season · Bölüm $number" }
            episodes.put(JSONObject().put("title", episodeTitle).put("url", videoUrl))
        }
        if (episodes.length() == 0) continue

        val genreArray = anime.optJSONArray("genres")
        val genres = when {
            genreArray != null -> (0 until genreArray.length())
                .mapNotNull { genreArray.optString(it).takeIf { value -> value.isNotBlank() } }
                .joinToString(", ")
                .ifBlank { "Genel" }
            anime.optString("genres").isNotBlank() -> anime.optString("genres")
            anime.optString("genre").isNotBlank() -> anime.optString("genre")
            else -> anime.optString("category").ifBlank { "Genel" }
        }

        result.put(
            JSONObject()
                .put("id", animeId)
                .put("title", animeTitle)
                .put("cover", poster)
                .put("banner", "")
                .put("description", description)
                .put("category", genres)
                .put("featured", false)
                .put("episodes", episodes)
        )
    }
    return JSONObject().put("animes", result).toString()
}

suspend fun loadCatalog(ctx: Context): List<Anime> = withContext(Dispatchers.IO) {
    val prefs = ctx.getSharedPreferences("anime", Context.MODE_PRIVATE)
    try {
        val text = buildSupabaseCatalog()
        val parsed = parseCatalog(text)
        if (parsed.isNotEmpty()) {
            prefs.edit().putString("catalog_cache", text).apply()
            parsed
        } else {
            val cached = prefs.getString("catalog_cache", null)
            if (cached != null) parseCatalog(cached)
            else parseCatalog(ctx.assets.open("catalog.json").bufferedReader().use { it.readText() })
        }
    } catch (e: Exception) {
        val cached = prefs.getString("catalog_cache", null)
        if (cached != null) parseCatalog(cached)
        else parseCatalog(ctx.assets.open("catalog.json").bufferedReader().use { it.readText() })
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Navy.toArgb()
        window.navigationBarColor = NavySurface.toArgb()
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Orange,
                    onPrimary = Color.Black,
                    secondary = Cyan,
                    background = Navy,
                    surface = Navy,
                    onBackground = Color.White,
                    onSurface = Color.White
                )
            ) {
                Surface(Modifier.fillMaxSize(), color = Navy) { App() }
            }
        }
    }
}

@Composable
fun App() {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("anime", Context.MODE_PRIVATE) }
    var catalog by remember { mutableStateOf<List<Anime>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var splash by remember { mutableStateOf(true) }
    var reload by remember { mutableIntStateOf(0) }
    LaunchedEffect(reload) {
        error = null
        try {
            catalog = loadCatalog(ctx)
        } catch (e: Exception) {
            error = e.message ?: "Bağlantı hatası"
        }
    }
    LaunchedEffect(Unit) {
        delay(1200)
        splash = false
    }
    val list = catalog
    if (splash || (list == null && error == null)) {
        SplashScreen()
    } else if (list == null) {
        ErrorScreen(error ?: "") { reload++ }
    } else {
        MainNav(list, prefs)
    }
}

@Composable
fun SplashScreen() {
    Column(
        Modifier.fillMaxSize().background(Navy),
        Arrangement.Center,
        Alignment.CenterHorizontally
    ) {
        Image(painterResource(R.drawable.ic_launcher_fg), contentDescription = null, modifier = Modifier.size(200.dp))
        Text("AniJW", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Orange)
    }
}

@Composable
fun ErrorScreen(message: String, onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        Arrangement.Center,
        Alignment.CenterHorizontally
    ) {
        Text("Liste yüklenemedi", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(message, fontSize = 12.sp, modifier = Modifier.padding(vertical = 8.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = Orange, contentColor = Color.Black)
        ) { Text("Tekrar dene") }
    }
}

@Composable
fun MainNav(list: List<Anime>, prefs: SharedPreferences) {
    val nav = rememberNavController()
    val backEntry by nav.currentBackStackEntryAsState()
    val route = backEntry?.destination?.route
    val tabs = listOf(
        Triple("home", "Ana Sayfa", Icons.Filled.Home),
        Triple("search", "Ara", Icons.Filled.Search),
        Triple("favs", "Favoriler", Icons.Filled.Favorite),
        Triple("profile", "Profil", Icons.Filled.Person)
    )
    Scaffold(
        containerColor = Navy,
        bottomBar = {
            if (tabs.any { it.first == route }) {
                NavigationBar(containerColor = NavySurface) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.first,
                            onClick = {
                                nav.navigate(tab.first) {
                                    popUpTo("home")
                                    launchSingleTop = true
                                }
                            },
                            icon = { Icon(tab.third, contentDescription = tab.second) },
                            label = { Text(tab.second) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.Black,
                                selectedTextColor = Orange,
                                indicatorColor = Orange,
                                unselectedIconColor = Color.White.copy(alpha = 0.7f),
                                unselectedTextColor = Color.White.copy(alpha = 0.7f)
                            )
                        )
                    }
                }
            }
        }
    ) { pad ->
        NavHost(navController = nav, startDestination = "home", modifier = Modifier.padding(pad)) {
            composable("home") {
                HomeScreen(
                    list, prefs,
                    onOpen = { id -> nav.navigate("detail/$id") },
                    onPlay = { id, ep -> nav.navigate("player/$id/$ep") },
                    onProfile = {
                        nav.navigate("profile") {
                            popUpTo("home")
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable("search") { SearchScreen(list) { id -> nav.navigate("detail/$id") } }
            composable("favs") { FavsScreen(list, prefs) { id -> nav.navigate("detail/$id") } }
            composable("profile") { ProfileScreen(list, prefs) { nav.navigate("profile_edit") } }
            composable("profile_edit") { EditProfileScreen(prefs) { nav.popBackStack() } }
            composable("detail/{id}") { b ->
                val a = list.firstOrNull { it.id == b.arguments?.getString("id") } ?: return@composable
                DetailScreen(a, prefs, onBack = { nav.popBackStack() }, onPlay = { i -> nav.navigate("player/${a.id}/$i") })
            }
            composable("player/{id}/{ep}") { b ->
                val a = list.firstOrNull { it.id == b.arguments?.getString("id") } ?: return@composable
                val ep = b.arguments?.getString("ep")?.toIntOrNull() ?: 0
                PlayerScreen(a, ep.coerceIn(0, a.episodes.lastIndex), prefs)
            }
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        title, fontSize = 18.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp)
    )
}

@Composable
fun Poster(a: Anime, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(modifier.clickable { onClick() }) {
        AsyncImage(
            model = a.cover, contentDescription = a.title,
            modifier = Modifier.fillMaxWidth().aspectRatio(2f / 3f).clip(RoundedCornerShape(12.dp)).background(NavySurface),
            contentScale = ContentScale.Crop
        )
        Text(
            a.title, maxLines = 2, overflow = TextOverflow.Ellipsis, fontSize = 13.sp,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Banner(featured: List<Anime>, prefs: SharedPreferences, onOpen: (String) -> Unit, onPlay: (String, Int) -> Unit) {
    val pager = rememberPagerState(pageCount = { featured.size })
    LaunchedEffect(featured.size) {
        while (featured.size > 1) {
            delay(5000)
            pager.animateScrollToPage((pager.currentPage + 1) % featured.size)
        }
    }
    Box {
        HorizontalPager(state = pager, modifier = Modifier.fillMaxWidth().height(380.dp)) { i ->
            val a = featured[i]
            Box(Modifier.fillMaxSize().clickable { onOpen(a.id) }) {
                AsyncImage(
                    model = a.banner.ifBlank { a.cover }, contentDescription = a.title,
                    modifier = Modifier.fillMaxSize().background(NavySurface),
                    contentScale = ContentScale.Crop
                )
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(listOf(Color.Transparent, Navy), startY = 350f)
                    )
                )
                Column(Modifier.align(Alignment.BottomStart).padding(start = 16.dp, end = 16.dp, bottom = 30.dp)) {
                    Text(a.category, color = Orange, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(a.title, fontSize = 26.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            val last = prefs.getInt("lastep_${a.id}", 0)
                            onPlay(a.id, last.coerceIn(0, a.episodes.lastIndex))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Orange, contentColor = Color.Black)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Text("Hemen İzle", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        if (featured.size > 1) {
            Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp)) {
                for (i in featured.indices) {
                    val on = pager.currentPage == i
                    Box(
                        Modifier.padding(3.dp).size(if (on) 9.dp else 6.dp).clip(CircleShape)
                            .background(if (on) Orange else Color.White.copy(alpha = 0.5f))
                    )
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    list: List<Anime>,
    prefs: SharedPreferences,
    onOpen: (String) -> Unit,
    onPlay: (String, Int) -> Unit,
    onProfile: () -> Unit
) {
    val featured = remember(list) { list.filter { it.featured }.ifEmpty { list.take(3) } }
    val recent = remember(list) {
        list.filter { prefs.getLong("ts_${it.id}", 0L) > 0L }
            .sortedByDescending { prefs.getLong("ts_${it.id}", 0L) }
    }
    val byCat = remember(list) { list.groupBy { it.category } }
    LazyColumn(Modifier.fillMaxSize()) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(painterResource(R.drawable.ic_launcher_fg), contentDescription = null, modifier = Modifier.size(48.dp))
                Text("AniJW", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Orange)
                Spacer(Modifier.weight(1f))
                Avatar(
                    prefs.getString("profile_photo", null),
                    prefs.getString("profile_name", "") ?: "",
                    38.dp,
                    Modifier.clickable { onProfile() }
                )
            }
        }
        if (list.isEmpty()) {
            item { Text("Henüz anime eklenmedi.", modifier = Modifier.padding(16.dp)) }
        }
        if (featured.isNotEmpty()) {
            item { Banner(featured, prefs, onOpen, onPlay) }
        }
        if (recent.isNotEmpty()) {
            item { SectionTitle("İzlemeye devam et") }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recent) { a ->
                        val ep = prefs.getInt("lastep_${a.id}", 0).coerceIn(0, a.episodes.lastIndex)
                        Column(Modifier.width(170.dp).clickable { onPlay(a.id, ep) }) {
                            Box {
                                AsyncImage(
                                    model = a.banner.ifBlank { a.cover }, contentDescription = a.title,
                                    modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                                        .clip(RoundedCornerShape(12.dp)).background(NavySurface),
                                    contentScale = ContentScale.Crop
                                )
                                Icon(
                                    Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White,
                                    modifier = Modifier.align(Alignment.Center).size(40.dp)
                                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                )
                            }
                            Text(a.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
                            Text("Bölüm ${ep + 1}", fontSize = 12.sp, color = Cyan)
                        }
                    }
                }
            }
        }
        for ((cat, animes) in byCat) {
            item { SectionTitle(cat) }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(animes) { a -> Poster(a, Modifier.width(120.dp)) { onOpen(a.id) } }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun SearchScreen(list: List<Anime>, onOpen: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    val shown = list.filter { it.title.contains(query, ignoreCase = true) }
    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp),
            placeholder = { Text("Anime ara...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true
        )
        if (shown.isEmpty()) {
            Text("Sonuç bulunamadı.", modifier = Modifier.padding(16.dp))
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(110.dp),
            contentPadding = PaddingValues(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            gridItems(shown) { a -> Poster(a) { onOpen(a.id) } }
        }
    }
}

@Composable
fun FavsScreen(list: List<Anime>, prefs: SharedPreferences, onOpen: (String) -> Unit) {
    val favs = remember { prefs.getStringSet("favs", emptySet())!!.toSet() }
    val shown = list.filter { it.id in favs }
    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        Text("Favorilerim", fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
        if (shown.isEmpty()) {
            Text("Henüz favorin yok. Bir animenin sayfasında kalbe dokunarak ekleyebilirsin.", modifier = Modifier.padding(vertical = 8.dp))
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(110.dp),
            contentPadding = PaddingValues(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            gridItems(shown) { a -> Poster(a) { onOpen(a.id) } }
        }
    }
}

@Composable
fun DetailScreen(a: Anime, prefs: SharedPreferences, onBack: () -> Unit, onPlay: (Int) -> Unit) {
    var fav by remember { mutableStateOf(a.id in prefs.getStringSet("favs", emptySet())!!) }
    val lastEp = prefs.getInt("lastep_${a.id}", -1)
    val hasProgress = prefs.getLong("ts_${a.id}", 0L) > 0L && lastEp in a.episodes.indices
    val playEp = if (hasProgress) lastEp else 0
    LazyColumn(Modifier.fillMaxSize()) {
        item {
            Box {
                AsyncImage(
                    model = a.banner.ifBlank { a.cover }, contentDescription = a.title,
                    modifier = Modifier.fillMaxWidth().height(300.dp).background(NavySurface),
                    contentScale = ContentScale.Crop
                )
                Box(
                    Modifier.matchParentSize().background(
                        Brush.verticalGradient(listOf(Color.Transparent, Navy), startY = 350f)
                    )
                )
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.statusBarsPadding().padding(8.dp)
                        .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color.White)
                }
            }
        }
        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Text(a.title, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(50), color = NavySurface) {
                        Text(a.category, color = Cyan, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                    }
                    Text("  ${a.episodes.size} bölüm", fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f))
                }
                Row(Modifier.padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = { onPlay(playEp) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Orange, contentColor = Color.Black)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Text(if (hasProgress) "Devam et · Bölüm ${playEp + 1}" else "İzle", fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = {
                        val s = prefs.getStringSet("favs", emptySet())!!.toMutableSet()
                        if (fav) s.remove(a.id) else s.add(a.id)
                        prefs.edit().putStringSet("favs", s).apply()
                        fav = !fav
                    }) {
                        Icon(
                            if (fav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favori", tint = Orange
                        )
                    }
                }
                Text(a.description, color = Color.White.copy(alpha = 0.85f), modifier = Modifier.padding(top = 14.dp))
                Text("Bölümler", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 22.dp, bottom = 6.dp))
            }
        }
        itemsIndexed(a.episodes) { i, e ->
            val current = hasProgress && i == lastEp
            Row(
                Modifier.fillMaxWidth().clickable { onPlay(i) }.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(40.dp).clip(CircleShape).background(NavySurface), contentAlignment = Alignment.Center) {
                    Text("${i + 1}", fontWeight = FontWeight.Bold, color = if (current) Orange else Color.White)
                }
                Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                    Text(e.title)
                    if (current) Text("Kaldığın yer", color = Cyan, fontSize = 12.sp)
                }
                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Orange)
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@androidx.annotation.OptIn(UnstableApi::class)

@Composable
fun PlayerScreen(a: Anime, start: Int, prefs: SharedPreferences) {
    val episode = a.episodes.getOrNull(start)
    val isEmbed = episode != null && isDriveUrl(episode.url)
    if (isEmbed && episode != null) {
        EmbedPlayerScreen(a, start, episode, prefs)
    } else {
        DirectPlayerScreen(a, start, prefs)
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun DirectPlayerScreen(a: Anime, start: Int, prefs: SharedPreferences) {
    val ctx = LocalContext.current
    fun posKey(i: Int) = "pos_" + a.id + "_" + i
    val exo = remember {
        ExoPlayer.Builder(ctx)
            .setSeekBackIncrementMs(10_000L)
            .setSeekForwardIncrementMs(10_000L)
            .build().apply {
                setMediaItems(a.episodes.map { MediaItem.fromUri(it.url) }, start, prefs.getLong(posKey(start), 0L))
                prepare()
                playWhenReady = true
            }
    }
    DisposableEffect(Unit) {
        val activity = ctx as Activity
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        val ctrl = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
        ctrl.hide(WindowInsetsCompat.Type.systemBars())
        ctrl.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        onDispose {
            val i = exo.currentMediaItemIndex
            val ended = exo.playbackState == Player.STATE_ENDED
            val pos = if (ended) 0L else exo.currentPosition
            val ed = prefs.edit().putLong(posKey(i), pos)
            if (ended || pos > 3000L) {
                val w = prefs.getStringSet("watched", emptySet())!!.toMutableSet()
                w.add(a.id)
                ed.putStringSet("watched", w)
                val we = prefs.getStringSet("watched_eps", emptySet())!!.toMutableSet()
                we.add(a.id + "_" + i)
                ed.putStringSet("watched_eps", we)
            }
            if (ended && i >= a.episodes.lastIndex) {
                ed.remove("ts_" + a.id).remove("lastep_" + a.id)
            } else if (ended || pos > 3000L) {
                ed.putLong("ts_" + a.id, System.currentTimeMillis())
                ed.putInt("lastep_" + a.id, if (ended) i + 1 else i)
            }
            ed.apply()
            exo.release()
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            ctrl.show(WindowInsetsCompat.Type.systemBars())
        }
    }
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            factory = { c ->
                PlayerView(c).apply {
                    player = exo
                    useController = true
                    keepScreenOn = true
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun EmbedPlayerScreen(a: Anime, index: Int, episode: Episode, prefs: SharedPreferences) {
    val ctx = LocalContext.current
    DisposableEffect(Unit) {
        val activity = ctx as Activity
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        val ctrl = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
        ctrl.hide(WindowInsetsCompat.Type.systemBars())
        ctrl.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        onDispose {
            val watched = prefs.getStringSet("watched_eps", emptySet())!!.toMutableSet()
            watched.add(a.id + "_" + index)
            val allWatched = prefs.getStringSet("watched", emptySet())!!.toMutableSet()
            allWatched.add(a.id)
            prefs.edit()
                .putStringSet("watched_eps", watched)
                .putStringSet("watched", allWatched)
                .putLong("ts_" + a.id, System.currentTimeMillis())
                .putInt("lastep_" + a.id, index)
                .apply()
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            ctrl.show(WindowInsetsCompat.Type.systemBars())
        }
    }
    val targetUrl = remember(episode.url) {
        val raw = episode.url.trim()
        if (isDriveUrl(raw)) {
            val id = Regex("""/file/d/([^/?]+)""").find(raw)?.groupValues?.getOrNull(1)
            if (id != null) "https://drive.google.com/file/d/" + id + "/preview" else raw
        } else "about:blank"
    }
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            factory = { c ->
                WebView(c).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.mediaPlaybackRequiresUserGesture = false
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    webViewClient = WebViewClient()
                    webChromeClient = WebChromeClient()
                    keepScreenOn = true
                    loadUrl(targetUrl)
                }
            },
            update = { view ->
                if (view.url != targetUrl) view.loadUrl(targetUrl)
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}



// ---------------- PROFİL ----------------

fun saveProfilePhoto(ctx: Context, uri: Uri): String? {
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / sample > 1200 && bounds.outHeight / sample > 1200) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        var bmp = ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            ?: return null
        val exif = ctx.contentResolver.openInputStream(uri)?.use { ExifInterface(it) }
        val deg = when (exif?.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (deg != 0f) {
            val m = Matrix()
            m.postRotate(deg)
            bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
        }
        val side = minOf(bmp.width, bmp.height)
        val cropped = Bitmap.createBitmap(bmp, (bmp.width - side) / 2, (bmp.height - side) / 2, side, side)
        val scaled = Bitmap.createScaledBitmap(cropped, 480, 480, true)
        val file = File(ctx.filesDir, "profile_${System.currentTimeMillis()}.jpg")
        file.outputStream().use { scaled.compress(Bitmap.CompressFormat.JPEG, 88, it) }
        file.absolutePath
    } catch (e: Exception) {
        null
    }
}

@Composable
fun Avatar(path: String?, name: String, size: Dp, modifier: Modifier = Modifier) {
    val file = if (path != null) File(path) else null
    if (file != null && file.exists()) {
        AsyncImage(
            model = file, contentDescription = null,
            modifier = modifier.size(size).clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier.size(size).clip(CircleShape).background(Orange),
            contentAlignment = Alignment.Center
        ) {
            Text(
                name.trim().take(1).uppercase().ifBlank { "?" },
                color = Color.Black, fontWeight = FontWeight.Bold,
                fontSize = (size.value / 2.2f).sp
            )
        }
    }
}

@Composable
fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(14.dp)).background(NavySurface).padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Orange)
        Text(label, fontSize = 12.sp, color = Color.White.copy(alpha = 0.75f))
    }
}

@Composable
fun ProfileScreen(list: List<Anime>, prefs: SharedPreferences, onEdit: () -> Unit) {
    val name = prefs.getString("profile_name", "") ?: ""
    val bio = prefs.getString("profile_bio", "") ?: ""
    val photo = prefs.getString("profile_photo", null)
    val ids = prefs.getStringSet("watched", emptySet())!!.toMutableSet()
    for (a in list) {
        if (prefs.getLong("ts_${a.id}", 0L) > 0L) ids.add(a.id)
    }
    val animeCount = list.count { it.id in ids }
    val eps = prefs.getStringSet("watched_eps", emptySet())!!
    val epCount = eps.count { e -> list.any { e.startsWith(it.id + "_") } }
    val favCount = prefs.getStringSet("favs", emptySet())!!.count { id -> list.any { it.id == id } }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(16.dp))
        if (name.isBlank()) {
            Avatar(null, "", 120.dp)
            Text("Profilini oluştur", fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
            Text(
                "Adını, fotoğrafını ve kısa bir biyografini ekle.",
                textAlign = TextAlign.Center, color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.padding(top = 8.dp, bottom = 20.dp)
            )
            Button(
                onClick = onEdit,
                colors = ButtonDefaults.buttonColors(containerColor = Orange, contentColor = Color.Black)
            ) { Text("Profil oluştur", fontWeight = FontWeight.Bold) }
        } else {
            Avatar(photo, name, 120.dp)
            Text(name, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 14.dp))
            if (bio.isNotBlank()) {
                Text(
                    bio, textAlign = TextAlign.Center, color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.padding(top = 8.dp, start = 12.dp, end = 12.dp)
                )
            }
            OutlinedButton(onClick = onEdit, modifier = Modifier.padding(top = 16.dp)) { Text("Profili düzenle") }
            Row(
                Modifier.fillMaxWidth().padding(top = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard("$animeCount", "İzlenen anime", Modifier.weight(1f))
                StatCard("$epCount", "İzlenen bölüm", Modifier.weight(1f))
                StatCard("$favCount", "Favori", Modifier.weight(1f))
            }
            Text(
                "Profil bilgilerin sadece bu telefonda saklanır.",
                fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f),
                modifier = Modifier.padding(top = 20.dp)
            )
        }
    }
}

@Composable
fun EditProfileScreen(prefs: SharedPreferences, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var name by remember { mutableStateOf(prefs.getString("profile_name", "") ?: "") }
    var bio by remember { mutableStateOf(prefs.getString("profile_bio", "") ?: "") }
    var photo by remember { mutableStateOf(prefs.getString("profile_photo", null)) }
    var confirmReset by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val saved = saveProfilePhoto(ctx, uri)
            if (saved != null) photo = saved
        }
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
            }
            Text("Profili düzenle", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        Avatar(
            photo, name, 120.dp,
            Modifier.clickable { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
        )
        TextButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
            Text("Fotoğraf seç", color = Orange)
        }
        OutlinedTextField(
            value = name, onValueChange = { if (it.length <= 20) name = it },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            label = { Text("Kullanıcı adı") }, singleLine = true
        )
        OutlinedTextField(
            value = bio, onValueChange = { if (it.length <= 150) bio = it },
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            label = { Text("Biyografi") }, minLines = 3,
            supportingText = { Text("${bio.length}/150") }
        )
        Button(
            onClick = {
                val old = prefs.getString("profile_photo", null)
                if (old != null && old != photo) File(old).delete()
                prefs.edit()
                    .putString("profile_name", name.trim())
                    .putString("profile_bio", bio.trim())
                    .putString("profile_photo", photo)
                    .apply()
                onBack()
            },
            enabled = name.isNotBlank(),
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Orange, contentColor = Color.Black)
        ) { Text("Kaydet", fontWeight = FontWeight.Bold) }
        TextButton(onClick = { confirmReset = true }, modifier = Modifier.padding(top = 8.dp)) {
            Text("Profili sil", color = Color(0xFFFF5C5C))
        }
    }
    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Profil silinsin mi?") },
            text = { Text("Adın, fotoğrafın ve biyografin bu telefondan silinir.") },
            confirmButton = {
                TextButton(onClick = {
                    val old = prefs.getString("profile_photo", null)
                    if (old != null) File(old).delete()
                    if (photo != null && photo != old) File(photo!!).delete()
                    prefs.edit().remove("profile_name").remove("profile_bio").remove("profile_photo").apply()
                    confirmReset = false
                    onBack()
                }) { Text("Sil", color = Color(0xFFFF5C5C)) }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Vazgeç") } }
        )
    }
}


// WebView yalnizca https://drive.google.com/file/d/... adreslerini acabilir.
fun isDriveUrl(u: String): Boolean = try {
    val x = java.net.URI(u.trim())
    x.scheme.equals("https", true) && x.host.equals("drive.google.com", true) &&
        (x.path ?: "").startsWith("/file/d/")
} catch (e: Exception) {
    false
}
