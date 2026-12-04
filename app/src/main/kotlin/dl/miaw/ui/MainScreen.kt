package dl.miaw.ui

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import dl.miaw.R
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.tween
import coil.compose.AsyncImage
import io.btch.downloader.BtchDownloader
import kotlinx.coroutines.launch
import kotlinx.serialization.json.*
import android.content.ClipboardManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ArrowDropDown
import compose.icons.FontAwesomeIcons
import compose.icons.fontawesomeicons.Solid
import compose.icons.fontawesomeicons.solid.Clipboard
import compose.icons.fontawesomeicons.solid.Moon
import compose.icons.fontawesomeicons.solid.Sun
import compose.icons.fontawesomeicons.solid.Times
import compose.icons.fontawesomeicons.solid.Adjust
import compose.icons.fontawesomeicons.solid.Download
import compose.icons.fontawesomeicons.solid.Search
import compose.icons.fontawesomeicons.Brands
import compose.icons.fontawesomeicons.brands.Whatsapp
import dl.miaw.utils.UpdateManager
import dl.miaw.utils.UpdateInfo
import dl.miaw.utils.AnalyticsManager
import dl.miaw.utils.HistoryManager
import dl.miaw.utils.HistoryItem
import dl.miaw.utils.PlatformHealthManager
import dl.miaw.utils.HealthStatus
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import android.widget.Toast
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.runtime.DisposableEffect
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.foundation.layout.aspectRatio
import android.widget.VideoView
import android.widget.MediaController
import android.media.MediaPlayer
import compose.icons.fontawesomeicons.solid.Play
import compose.icons.fontawesomeicons.solid.Pause
import compose.icons.fontawesomeicons.solid.Music

data class PlatformInfo(
    val key: String,
    val name: String,
    val category: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private val platformList = listOf(
    PlatformInfo("ttdl", "TikTok", "Short Video", FontAwesomeIcons.Solid.Play),
    PlatformInfo("igdl", "Instagram", "Photo & Video", FontAwesomeIcons.Solid.Play),
    PlatformInfo("twitter", "Twitter / X", "Video", FontAwesomeIcons.Solid.Play),
    PlatformInfo("youtube", "YouTube", "Video & Audio", FontAwesomeIcons.Solid.Play),
    PlatformInfo("fbdown", "Facebook", "Video", FontAwesomeIcons.Solid.Play),
    PlatformInfo("capcut", "CapCut", "Template Video", FontAwesomeIcons.Solid.Play),
    PlatformInfo("gdrive", "Google Drive", "Cloud File", FontAwesomeIcons.Solid.Download),
    PlatformInfo("pinterest", "Pinterest", "Photo & Video", FontAwesomeIcons.Solid.Search),
    PlatformInfo("rednote", "Xiaohongshu", "Social Post", FontAwesomeIcons.Solid.Play),
    PlatformInfo("rednote-profile", "Xiaohongshu Profile", "Profile Info", FontAwesomeIcons.Solid.Search),
    PlatformInfo("douyin", "Douyin", "Short Video", FontAwesomeIcons.Solid.Play),
    PlatformInfo("snackvideo", "SnackVideo", "Short Video", FontAwesomeIcons.Solid.Play),
    PlatformInfo("cocofun", "Cocofun", "Short Video", FontAwesomeIcons.Solid.Play),
    PlatformInfo("spotify", "Spotify", "Music & Audio", FontAwesomeIcons.Solid.Music),
    PlatformInfo("yts", "YouTube Search", "Search Engine", FontAwesomeIcons.Solid.Search),
    PlatformInfo("soundcloud", "SoundCloud", "Music & Audio", FontAwesomeIcons.Solid.Music),
    PlatformInfo("threads", "Threads", "Social Post", FontAwesomeIcons.Solid.Play),
    PlatformInfo("kuaishou", "Kuaishou", "Short Video", FontAwesomeIcons.Solid.Play),
    PlatformInfo("mediafire", "MediaFire", "Cloud File", FontAwesomeIcons.Solid.Download),
)

private val platforms = platformList.map { it.key to it.name }

private val metaKeys = setOf("status", "developer", "message", "note", "code", "creator", "success", "all", "res_data", "author")
private val thumbnailKeys = setOf("thumbnail", "thumb", "cover", "image", "image_url", "coverUrl", "thumbnail_url")
private val json = Json { ignoreUnknownKeys = true }

private val LightBlueWhite = lightColorScheme(
    primary = Color(0xFF1976D2),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFBBDEFB),
    onPrimaryContainer = Color(0xFF0D47A1),
    secondary = Color(0xFF42A5F5),
    onSecondary = Color.White,
    background = Color(0xFFF5F7FA),
    onBackground = Color(0xFF212121),
    surface = Color.White,
    onSurface = Color(0xFF212121),
    surfaceVariant = Color(0xFFF0F2F5),
    onSurfaceVariant = Color(0xFF616161),
)

private val DarkBlue = darkColorScheme(
    primary = Color(0xFF90CAF9),
    onPrimary = Color(0xFF0D47A1),
    primaryContainer = Color(0xFF1565C0),
    onPrimaryContainer = Color(0xFFBBDEFB),
    secondary = Color(0xFF64B5F6),
    onSecondary = Color(0xFF0D47A1),
    background = Color(0xFF0F1117),
    onBackground = Color(0xFFE0E0E0),
    surface = Color(0xFF1A1D26),
    onSurface = Color(0xFFE0E0E0),
    surfaceVariant = Color(0xFF252830),
    onSurfaceVariant = Color(0xFFBDBDBD),
)

private fun isUrl(s: String) = s.startsWith("http://") || s.startsWith("https://")

private fun JsonObject.withoutMeta(): List<Map.Entry<String, JsonElement>> =
    entries.filter { it.key !in metaKeys }


private fun JsonElement?.asString(): String? {
    val s = if (this is JsonPrimitive && this.isString) this.content else null
    val clean = s?.replace("&amp;", "&")
    return if (clean != null && clean.startsWith("//")) "https:$clean" else clean
}

private val platformPatterns = listOf(
    Regex("""\b(tiktok\.(com|v))\b""") to "ttdl",
    Regex("""\b(douyin\.com|iesdouyin\.com)\b""") to "douyin",
    Regex("""\b(instagram\.com|ig\.me)\b""") to "igdl",
    Regex("""\b(twitter\.com|x\.com|t\.co)\b""") to "twitter",
    Regex("""\b(youtube\.com|youtu\.be)\b""") to "youtube",
    Regex("""\b(facebook\.com|fb\.watch|fb\.gg|fb\.me)\b""") to "fbdown",
    Regex("""capcut""") to "capcut",
    Regex("""\b(drive\.google\.com)\b""") to "gdrive",
    Regex("""\b(pinterest\.com|pin\.it)\b""") to "pinterest",
    Regex("""\b(xiaohongshu\.com|xhslink\.com)\b""") to { url: String, path: String ->
        if ("/user/" in path || "/profile/" in path) "rednote-profile" else "rednote"
    },
    Regex("""\b(kuaishou(app)?\.com)\b""") to "kuaishou",
    Regex("""\b(snackvideo\.com|sck\.io)\b""") to "snackvideo",
    Regex("""\b(icocofun\.com|cocofun\.com)\b""") to "cocofun",
    Regex("""\b(spotify\.com|spotify\.link)\b""") to "spotify",
    Regex("""\b(soundcloud\.com)\b""") to "soundcloud",
    Regex("""\b(threads\.(net|com))\b""") to "threads",
    Regex("""\b(mediafire\.com)\b""") to "mediafire",
)

private fun extractUrl(text: String): String {
    val regex = Regex("""https?://[^\s]+""", RegexOption.IGNORE_CASE)
    val match = regex.find(text) ?: return text
    var url = match.value.trim()
    val trailingPunct = setOf('.', ',', '!', '?', ')', ']', '}')
    while (url.isNotEmpty() && url.last() in trailingPunct) {
        url = url.substring(0, url.length - 1)
    }
    return url
}

private fun autoDetectPlatform(url: String): String? {
    if (url.isBlank()) return null
    val targetUrl = extractUrl(url)
    val lowerUrl = targetUrl.lowercase()
    val path = try { android.net.Uri.parse(targetUrl).path?.lowercase() ?: "" } catch (e: Exception) { "" }
    
    for ((pattern, platform) in platformPatterns) {
        if (pattern.containsMatchIn(lowerUrl)) {
            return if (platform is Function2<*, *, *>) {
                @Suppress("UNCHECKED_CAST")
                (platform as (String, String) -> String)(lowerUrl, path)
            } else {
                platform as String
            }
        }
    }
    return null
}

private fun JsonElement?.asArray(): JsonArray? = this as? JsonArray
private fun JsonElement?.asObject(): JsonObject? = this as? JsonObject
private fun extractThumbnail(obj: JsonObject): String? {
    val payload = obj["result"]?.asObject() ?: obj["data"]?.asObject() ?: obj
    for (key in thumbnailKeys) {
        val url = payload[key]?.asString()
        if (url != null && isUrl(url)) return url
    }
    val images = payload["images"]?.asArray()
    if (images != null && images.isNotEmpty()) {
        val url = images.firstOrNull()?.asString()
        if (url != null && isUrl(url)) return url
    }
    return null
}

private fun sanitizeFilename(name: String): String {
    val clean = name.replace(Regex("[\\\\/:*?\"<>|\\s\\p{Cntrl}]+"), "_")
        .replace(Regex("_+"), "_")
        .trim('_')
    val maxLen = 120
    val finalName = if (clean.length > maxLen) {
        clean.substring(0, maxLen).trim('_')
    } else {
        clean
    }
    return finalName.ifEmpty { "media" }
}

private suspend fun saveFile(context: Context, url: String, suggestedName: String? = null): Pair<Long, String?> {
    val cleanUrl = url.replace("&amp;", "&")
    
    val (guessedName, serverMime) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        var finalName = suggestedName
        var mime: String? = null
        try {
            val connection = java.net.URL(cleanUrl).openConnection() as java.net.HttpURLConnection
            connection.requestMethod = "HEAD"
            connection.connect()
            
            val contentDisposition = connection.getHeaderField("Content-Disposition")
            mime = connection.getHeaderField("Content-Type") ?: connection.contentType
            
            val fallback = android.webkit.URLUtil.guessFileName(cleanUrl, contentDisposition, mime)
            if (finalName == null) {
                finalName = fallback
            } else if (!finalName.contains(".")) {
                val ext = fallback.substringAfterLast('.', "")
                if (ext.isNotEmpty()) {
                    finalName = "$finalName.$ext"
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            if (finalName == null) {
                finalName = android.webkit.URLUtil.guessFileName(cleanUrl, null, null)
            }
        }
        Pair(finalName ?: "media_file", mime)
    }

    val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    
    val sanitizedName = sanitizeFilename(guessedName)
    val request = DownloadManager.Request(Uri.parse(cleanUrl))
        .setTitle(sanitizedName)
        .setDescription("Downloading...")
        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "miaw-dl/$sanitizedName")
        .setAllowedOverMetered(true)
        .setAllowedOverRoaming(true)
    
    // Strip parameters ("; charset=...") and reject wildcards: DownloadManager skips
    // extension guessing for "audio/*" and friends, so pass only concrete types.
    val concreteMime = serverMime?.substringBefore(';')?.trim()
        ?.takeIf { it.contains('/') && !it.endsWith("/*") }
    concreteMime?.let { request.setMimeType(it) }
    
    val id = try {
        dm.enqueue(request)
    } catch (e: Exception) {
        e.printStackTrace()
        -1L
    }
    return Pair(id, concreteMime)
}



@Composable
private fun MediaDownloadRow(
    label: String,
    url: String,
    onDownload: suspend () -> Pair<Long, String?>,
    onSuccess: (String, String, String, String) -> Unit = { _, _, _, _ -> }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var downloadId by remember { mutableStateOf<Long?>(null) }
    var progress by remember { mutableFloatStateOf(0f) }
    var isDownloading by remember { mutableStateOf(false) }
    var isCompleted by remember { mutableStateOf(false) }
    var isPreparing by remember { mutableStateOf(false) }
    var downloadedDownloadId by remember { mutableStateOf<Long?>(null) }
    // MIME reported by the server during the HEAD probe; most reliable media-type signal.
    var serverMime by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(downloadId) {
        val id = downloadId ?: return@LaunchedEffect
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        isDownloading = true
        var downloading = true
        while (downloading) {
            val cursor = dm.query(DownloadManager.Query().setFilterById(id))
            try {
                // Row may be absent right after enqueue — keep polling instead of giving up.
                if (cursor == null || !cursor.moveToFirst()) {
                    kotlinx.coroutines.delay(200)
                    continue
                }
                val statusIndex = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                val downloadedIndex = cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                val totalIndex = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                val status = if (statusIndex != -1) cursor.getInt(statusIndex) else DownloadManager.STATUS_PENDING

                if (downloadedIndex != -1 && totalIndex != -1) {
                    val downloaded = cursor.getLong(downloadedIndex)
                    val total = cursor.getLong(totalIndex)
                    if (total > 0) {
                        progress = downloaded.toFloat() / total.toFloat()
                    }
                }

                if (status == DownloadManager.STATUS_SUCCESSFUL || status == DownloadManager.STATUS_FAILED) {
                    downloading = false
                    isDownloading = false
                    if (status == DownloadManager.STATUS_SUCCESSFUL) {
                        progress = 1f
                        isCompleted = true
                        downloadedDownloadId = id
                        val mimeIndex = cursor.getColumnIndex(DownloadManager.COLUMN_MEDIA_TYPE)
                        val mime = if (mimeIndex != -1) cursor.getString(mimeIndex) else null
                        val finalMime = mime?.substringBefore(';')?.trim()?.takeIf { it.contains('/') && !it.endsWith("/*") }
                            ?: serverMime
                            ?: guessMimeFromUrl(url, label)
                        onSuccess(id.toString(), finalMime, url, mediaCategory(finalMime))
                    }
                }
            } finally {
                cursor?.close()
            }
            if (downloading) kotlinx.coroutines.delay(200)
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    label, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                if (isPreparing) {
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 2.dp
                    )
                } else if (isDownloading) {
                    Text(
                        "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else if (isCompleted && downloadedDownloadId != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        // "Buka" button — hands off to DownloadManager, which owns the file
                        Button(
                            onClick = {
                                downloadedDownloadId?.let { openDownloadedFile(context, it) }
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(34.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Buka", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                } else {
                    Button(
                        onClick = { 
                            AnalyticsManager.trackEvent("Download_Media", mapOf("label" to label))
                            scope.launch { 
                                isPreparing = true
                                val (id, mime) = onDownload()
                                isPreparing = false
                                serverMime = mime
                                if (id != -1L) {
                                    downloadId = id
                                }
                            } 
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) { 
                        Text("Download", style = MaterialTheme.typography.labelMedium) 
                    }
                }
            }
            if (isDownloading || (isCompleted && progress > 0f)) {
                androidx.compose.material3.LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier.fillMaxWidth().height(4.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                )
            }
        }
    }

}

@Composable
private fun ContentField(
    key: String,
    value: JsonElement,
    context: Context,
    suggestedNamePrefix: String? = null,
    onSuccessDownload: (String, String, String, String, String) -> Unit
) {
    if (key in metaKeys) return
    when (value) {
        is JsonPrimitive -> when {
            value.isString -> {
                val s = value.asString()
                if (s != null && isUrl(s)) {
                    val suggestedName = if (!suggestedNamePrefix.isNullOrBlank()) "${suggestedNamePrefix}_$key" else null
                    MediaDownloadRow(
                        label = key,
                        url = s,
                        onDownload = { saveFile(context, s, suggestedName) },
                        onSuccess = { localUri, mimeType, mediaUrl, mediaType ->
                            onSuccessDownload(suggestedNamePrefix ?: key, localUri, mimeType, mediaUrl, mediaType)
                        }
                    )
                }
                else if (s != null) LabeledTextRow(key = key, value = s)
            }
            value.booleanOrNull != null -> {} // skip booleans
            else -> {} // skip numbers
        }
        is JsonArray -> {
            if (value.isEmpty()) return
            val first = value.firstOrNull()?.asString()
            if (first != null && isUrl(first)) {
                value.forEachIndexed { i, el ->
                    val u = el.asString()
                    if (u != null && isUrl(u)) {
                        val label = if (value.size > 1) "$key ${i + 1}" else key
                        val suggestedName = if (!suggestedNamePrefix.isNullOrBlank()) "${suggestedNamePrefix}_$label" else null
                        MediaDownloadRow(
                            label = label,
                            url = u,
                            onDownload = { saveFile(context, u, suggestedName) },
                            onSuccess = { localUri, mimeType, mediaUrl, mediaType ->
                                onSuccessDownload(suggestedNamePrefix ?: label, localUri, mimeType, mediaUrl, mediaType)
                            }
                        )
                    }
                }
            }
        }
        is JsonObject -> {} // skip — nested result/metadata objects
        is JsonNull -> {}
    }
}

@Composable
private fun LabeledTextRow(key: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            key, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.3f)
        )
        Text(
            value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.7f),
            maxLines = 3, overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ThumbnailCard(url: String?) {
    if (url == null || !isUrl(url)) return
    Card(
        modifier = Modifier.fillMaxWidth().height(220.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        AsyncImage(
            model = url, contentDescription = "Thumbnail",
            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
private fun PlatformSpecificContent(
    platform: String,
    element: JsonObject,
    context: Context,
    onSuccessDownload: (String, String, String, String, String) -> Unit,
    onYtDownload: (String) -> Unit = {}
) {
    val payload = element["result"]?.asObject() ?: element["data"]?.asObject() ?: element["res_data"]?.asObject() ?: element

    val title = payload["title"]?.asString()
        ?: payload["filename"]?.asString()
        ?: payload["caption"]?.asString()
        ?: payload["topic"]?.asString()
        ?: payload["description"]?.asString()
        ?: payload["desc"]?.asString()

    @Composable
    fun RenderRow(label: String, url: String?) {
        if (url != null && isUrl(url)) {
            val suggestedName = if (!title.isNullOrBlank()) "${title}_$label" else null
            MediaDownloadRow(
                label = label,
                url = url,
                onDownload = { saveFile(context, url, suggestedName) },
                onSuccess = { localUri, mimeType, mediaUrl, mediaType ->
                    onSuccessDownload(title ?: label, localUri, mimeType, mediaUrl, mediaType)
                }
            )
        }
    }

    @Composable
    fun RenderText(label: String, value: JsonElement?) {
        val text = when (value) {
            is JsonPrimitive -> value.content
            is JsonArray -> value.mapNotNull { if (it is JsonPrimitive) it.content else null }.joinToString(", ")
            else -> null
        }
        if (!text.isNullOrBlank() && text != "null") {
            LabeledTextRow(label, text)
        }
    }

    when (platform) {
        "tiktok" -> {
            RenderText("Title", payload["title"])
            RenderText("Creator", payload["author"]?.asObject()?.get("nickname"))
            RenderText("Creator ID", payload["author"]?.asObject()?.get("unique_id"))
            RenderText("Region", payload["region"])
            RenderText("Plays", payload["play"])
            RenderText("Duration", payload["duration"])
            RenderText("Music Title", payload["music_info"]?.asObject()?.get("title"))
            RenderText("Music Author", payload["music_info"]?.asObject()?.get("author"))
            RenderText("Music Album", payload["music_info"]?.asObject()?.get("album"))
            Spacer(Modifier.height(8.dp))
            RenderRow("Video (HD)", payload["hdplay"]?.asString())
            RenderRow("Audio", payload["music"]?.asString())
        }
        "ttdl" -> {
            RenderText("Title", payload["title"])
            RenderText("Creator", payload["author"]?.asObject()?.get("nickname"))
            RenderText("Creator ID", payload["author"]?.asObject()?.get("unique_id"))
            Spacer(Modifier.height(8.dp))
            RenderRow("Video (HD)", payload["hdplay"]?.asString())
            RenderRow("Video", payload["play"]?.asString())
            RenderRow("Audio", payload["music"]?.asString())
            // Legacy ttdl shape, kept as a fallback.
            payload["video"]?.asArray()?.forEachIndexed { i, el -> RenderRow("Video ${i+1}", el.asString()) }
            payload["audio"]?.asArray()?.forEachIndexed { i, el -> RenderRow("Audio ${i+1}", el.asString()) }
        }
        "igdl" -> {
            payload["url"]?.let { RenderRow("Media", it.asString()) }
            payload.entries.forEach { (_, v) ->
                if (v is JsonArray) {
                    v.forEachIndexed { i, el ->
                        val u = el.asObject()?.get("url")?.asString() ?: el.asString()
                        RenderRow("Media ${i+1}", u)
                    }
                }
            }
        }
        "twitter" -> {
            RenderText("Title", payload["title"])
            Spacer(Modifier.height(8.dp))
            payload["url"]?.asArray()?.forEachIndexed { i, el ->
                val obj = el.asObject() ?: return@forEachIndexed
                RenderRow("HD Video ${i+1}", obj["hd"]?.asString())
                RenderRow("SD Video ${i+1}", obj["sd"]?.asString())
            }
        }
        "youtube" -> {
            RenderText("Title", payload["title"])
            RenderText("Author", payload["author"])
            Spacer(Modifier.height(8.dp))
            RenderRow("Video (MP4)", payload["mp4"]?.asString())
            RenderRow("Audio (MP3)", payload["mp3"]?.asString())
        }
        "fbdown" -> {
            RenderRow("HD Video", payload["HD"]?.asString())
            RenderRow("Normal Video", payload["Normal_video"]?.asString())
        }
        "mediafire" -> {
            RenderText("Filename", payload["filename"])
            RenderText("Filesize", payload["filesize"])
            RenderText("Upload Date", payload["upload_date"])
            RenderText("MIME Type", payload["mimetype"])
            Spacer(Modifier.height(8.dp))
            val filename = payload["filename"]?.asString() ?: "MediaFire File"
            RenderRow(filename, payload["url"]?.asString())
        }
        "capcut" -> {
            RenderText("Title", payload["title"])
            RenderText("Author", payload["authorName"])
            Spacer(Modifier.height(8.dp))
            RenderRow("Original Video", payload["originalVideoUrl"]?.asString())
        }
        "aio" -> {
            RenderText("Title", payload["title"])
            RenderText("Source", payload["extractor"])
            Spacer(Modifier.height(8.dp))
            val links = payload["links"]?.asObject()
            listOf("video", "audio").forEach { type ->
                links?.get(type)?.asArray()?.forEachIndexed { i, el ->
                    val obj = el.asObject() ?: return@forEachIndexed
                    val quality = obj["q_text"]?.asString() ?: ""
                    val label = if (type == "video") "Video" else "Audio"
                    RenderRow("$label $quality".trim(), obj["url"]?.asString())
                }
            }
        }
        "pinterest" -> {
            val res = payload["result"]?.asObject() ?: payload
            RenderText("Username", res["user"]?.asObject()?.get("username"))
            RenderText("Description", res["description"])
            Spacer(Modifier.height(8.dp))
            val isVideo = res["is_video"]?.let { if (it is JsonPrimitive) it.booleanOrNull else null } == true
            if (isVideo) {
                RenderRow("Video", res["video_url"]?.asString())
            } else {
                RenderRow("Image", res["image"]?.asString())
            }
        }
        "rednote" -> {
            RenderText("Title", payload["title"])
            RenderText("Description", payload["desc"])
            RenderText("Duration", payload["duration"])
            RenderText("Keywords", payload["keywords"])
            payload["author"]?.asObject()?.let {
                RenderText("Author", it["nickname"])
            }
            payload["engagement"]?.asObject()?.let {
                RenderText("Likes", it["likes"])
                RenderText("Comments", it["comments"])
                RenderText("Shares", it["shares"])
                RenderText("Collects", it["collects"])
            }
            Spacer(Modifier.height(8.dp))
            payload["downloads"]?.asArray()?.forEachIndexed { i, el ->
                val obj = el.asObject() ?: return@forEachIndexed
                val q = obj["quality"]?.asString() ?: "Video ${i+1}"
                RenderRow(q, obj["url"]?.asString())
            }
            payload["images"]?.asArray()?.forEachIndexed { i, img ->
                val imgUrl = img.asString()
                ThumbnailCard(imgUrl)
                RenderRow("Image ${i+1}", imgUrl)
                Spacer(Modifier.height(8.dp))
            }
        }
        "rednote-profile" -> {
            val user = payload["user"]?.asObject()
            if (user != null) {
                val avatar = user["avatar"]?.asString()
                if (avatar != null && isUrl(avatar)) {
                    ThumbnailCard(avatar)
                    Spacer(Modifier.height(8.dp))
                }
                RenderText("Nickname", user["nickname"])
                RenderText("Red ID", user["redId"])
                RenderText("Bio", user["bio"])
                RenderText("IP Location", user["ipLocation"])
                val genderVal = when (user["gender"]?.asString() ?: user["gender"]?.toString()) {
                    "1", "1.0" -> "Male"
                    "2", "2.0" -> "Female"
                    else -> null
                }
                if (genderVal != null) {
                    RenderText("Gender", JsonPrimitive(genderVal))
                }
                if (user["verified"]?.asString() == "true" || user["verified"]?.toString() == "true") {
                    RenderText("Verified", JsonPrimitive("Yes"))
                }
            }
            val stats = payload["stats"]?.asObject()
            if (stats != null) {
                RenderText("Followers", stats["followers"])
                RenderText("Following", stats["followings"])
                RenderText("Likes", stats["likes"])
                RenderText("Notes Count", stats["notes"])
            }
            payload["notes"]?.asArray()?.forEachIndexed { i, el ->
                val obj = el.asObject() ?: return@forEachIndexed
                RenderText("Note ${i+1} Title", obj["title"])
                RenderText("Note ${i+1} Likes", obj["likes"])
                val cover = obj["cover"]?.asString()
                if (cover != null && isUrl(cover)) {
                    ThumbnailCard(cover)
                    Spacer(Modifier.height(8.dp))
                }
                RenderRow("Note ${i+1} Cover", cover)
                Spacer(Modifier.height(8.dp))
            }
        }
        "douyin" -> {
            RenderText("Title", payload["title"] ?: payload["data"]?.asObject()?.get("title"))
            Spacer(Modifier.height(8.dp))
            val links = payload["links"]?.asArray() ?: payload["data"]?.asObject()?.get("links")?.asArray()
            links?.forEachIndexed { i, el ->
                val obj = el.asObject() ?: return@forEachIndexed
                val q = obj["quality"]?.asString() ?: "Video ${i+1}"
                RenderRow(q, obj["url"]?.asString())
            }
        }
        "spotify" -> {
            val data = payload["res_data"]?.asObject() ?: payload
            RenderText("Title", data["title"])
            RenderText("Duration", data["duration"])
            Spacer(Modifier.height(8.dp))
            data["formats"]?.asArray()?.forEachIndexed { i, el ->
                val obj = el.asObject() ?: return@forEachIndexed
                val q = obj["quality"]?.asString() ?: ""
                val ext = obj["ext"]?.asString() ?: ""
                val label = "Audio $q $ext".trim()
                RenderRow(label.ifEmpty { "Audio ${i+1}" }, obj["url"]?.asString())
            }
        }
        "threads" -> {
            RenderText("Type", payload["type"])
            Spacer(Modifier.height(8.dp))
            RenderRow("Video", payload["video"]?.asString())
            RenderRow("Image", payload["image"]?.asString())
        }
        "kuaishou", "snackvideo" -> {
            RenderText("Title", payload["title"])
            RenderText("Upload Date", payload["uploadDate"])
            payload["creator"]?.asObject()?.let { RenderText("Creator", it["name"]) }
            RenderText("Username", payload["username"])
            RenderText("Author", payload["author"])
            RenderText("Width", payload["width"])
            RenderText("Height", payload["height"])
            RenderText("Description", payload["description"])
            Spacer(Modifier.height(8.dp))
            RenderRow("Video", payload["videoUrl"]?.asString())
        }
        "cocofun" -> {
            RenderText("Topic", payload["topic"])
            RenderText("Caption", payload["caption"])
            Spacer(Modifier.height(8.dp))
            RenderRow("No Watermark", payload["no_watermark"]?.asString())
            RenderRow("Watermark", payload["watermark"]?.asString())
        }
        "soundcloud" -> {
            RenderText("Title", payload["title"])
            Spacer(Modifier.height(8.dp))
            RenderRow("Audio", payload["audio"]?.asString())
            RenderRow("Download MP3", payload["downloadMp3"]?.asString())
            RenderRow("Artwork", payload["downloadArtwork"]?.asString())
        }
        "gdrive" -> {
            val data = payload["data"]?.asObject() ?: payload
            RenderText("Filename", data["filename"])
            RenderText("Filesize", data["filesize"])
            Spacer(Modifier.height(8.dp))
            RenderRow("Download", data["downloadUrl"]?.asString())
        }
        "yts" -> {
            payload["all"]?.asArray()?.forEachIndexed { i, el ->
                val obj = el.asObject() ?: return@forEachIndexed
                val title = obj["title"]?.asString() ?: "Result ${i+1}"
                RenderText("Result ${i+1}", JsonPrimitive(title))
                val thumb = obj["thumbnail"]?.asString()
                if (thumb != null && isUrl(thumb)) {
                    Spacer(Modifier.height(8.dp))
                    ThumbnailCard(thumb)
                    Spacer(Modifier.height(8.dp))
                }
                RenderText("Uploaded", obj["ago"])
                RenderText("Views", obj["views"])
                RenderText("Author", obj["author"]?.asObject()?.get("name"))
                RenderText("Duration", obj["timestamp"])
                val ytUrl = obj["url"]?.asString()
                if (ytUrl != null) {
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = { onYtDownload(ytUrl) },
                        modifier = Modifier.fillMaxWidth().height(40.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(imageVector = FontAwesomeIcons.Solid.Download, contentDescription = "Get Links", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Get Download Links")
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun StatusBadge(status: HealthStatus, modifier: Modifier = Modifier) {
    val (color, text) = when (status) {
        HealthStatus.ONLINE -> Color(0xFF4CAF50) to "Aktif"
        HealthStatus.DEGRADED -> Color(0xFFFFB300) to "Terbatas"
        HealthStatus.OFFLINE -> Color(0xFFF44336) to "Error"
        HealthStatus.CHECKING -> Color(0xFF9E9E9E) to "Mengecek"
    }

    Surface(
        color = color.copy(alpha = 0.15f),
        shape = CircleShape,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(color, CircleShape)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = color
            )
        }
    }
}

@Composable
private fun ModernPlatformSelector(
    selectedKey: String,
    healthMap: Map<String, HealthStatus>,
    onClick: () -> Unit
) {
    val currentPlatform = platformList.find { it.key == selectedKey } ?: platformList.first()
    val status = healthMap[selectedKey] ?: HealthStatus.CHECKING

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = currentPlatform.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Column {
                    Text(
                        text = currentPlatform.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = currentPlatform.category,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusBadge(status = status)
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Pilih Platform",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlatformSelectionModal(
    selectedKey: String,
    healthMap: Map<String, HealthStatus>,
    isRefreshing: Boolean,
    onSelect: (String) -> Unit,
    onRefreshStatus: () -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Semua") }

    val categories = remember {
        listOf("Semua", "Short Video", "Video & Audio", "Music & Audio", "Photo & Video", "Cloud File")
    }

    val filteredPlatforms = remember(searchQuery, selectedCategory) {
        platformList.filter { platform ->
            val matchesQuery = platform.name.contains(searchQuery, ignoreCase = true) ||
                    platform.key.contains(searchQuery, ignoreCase = true) ||
                    platform.category.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategory == "Semua" || platform.category.contains(selectedCategory, ignoreCase = true)
            matchesQuery && matchesCategory
        }
    }

    val onlineCount = healthMap.values.count { it == HealthStatus.ONLINE }
    val errorCount = healthMap.values.count { it == HealthStatus.OFFLINE || it == HealthStatus.DEGRADED }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        },
        title = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pilih Downloader",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    IconButton(onClick = onRefreshStatus, enabled = !isRefreshing) {
                        if (isRefreshing) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh Status",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = Color(0xFF4CAF50).copy(alpha = 0.15f),
                        shape = CircleShape
                    ) {
                        Text(
                            text = "🟢 $onlineCount Aktif",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF2E7D32),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    if (errorCount > 0) {
                        Surface(
                            color = Color(0xFFF44336).copy(alpha = 0.15f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = "🔴 $errorCount Error/Terbatas",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFC62828),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari platform...", style = MaterialTheme.typography.bodyMedium) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(20.dp)) },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        { IconButton(onClick = { searchQuery = "" }) { Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp)) } }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.bodyMedium
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(categories) { cat ->
                        val isSelected = cat == selectedCategory
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 340.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredPlatforms.size) { index ->
                        val platform = filteredPlatforms[index]
                        val isCurrent = platform.key == selectedKey
                        val status = healthMap[platform.key] ?: HealthStatus.CHECKING

                        Surface(
                            onClick = { onSelect(platform.key) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            border = if (isCurrent) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = platform.icon,
                                                contentDescription = null,
                                                tint = if (isCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }

                                    Column {
                                        Text(
                                            text = platform.name,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = platform.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                StatusBadge(status = status)
                            }
                        }
                    }
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(sharedText: String? = null, onSharedTextHandled: () -> Unit = {}) {
    val api = remember { BtchDownloader() }
    // remember{} never releases the client on activity recreation — close it explicitly.
    DisposableEffect(Unit) { onDispose { api.close() } }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
    
    LaunchedEffect(Unit) {
        try {
            val currentVersion = context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
            updateInfo = UpdateManager.checkForUpdate(currentVersion)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    val prefs = remember { context.getSharedPreferences("settings", Context.MODE_PRIVATE) }

    var selectedPlatform by remember { mutableStateOf(platforms.first().first) }
    var url by remember { mutableStateOf("") }
    var historyList by remember { mutableStateOf(emptyList<HistoryItem>()) }
    
    var healthMap by remember { mutableStateOf<Map<String, HealthStatus>>(emptyMap()) }
    var isRefreshingHealth by remember { mutableStateOf(false) }
    var showPlatformModal by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isRefreshingHealth = true
        PlatformHealthManager.checkAllPlatforms(api, platformList.map { it.key }) { updatedMap ->
            healthMap = updatedMap
        }
        isRefreshingHealth = false
    }
    
    LaunchedEffect(Unit) {
        historyList = HistoryManager.getHistory(context)
    }

    val onSuccessDownload = { caption: String, localUri: String, mimeType: String, mediaUrl: String, mediaType: String ->
        HistoryManager.addToHistory(
            context = context,
            caption = caption,
            sourceUrl = url,
            platform = selectedPlatform,
            localUri = localUri,
            mimeType = mimeType,
            mediaUrl = mediaUrl,
            mediaType = mediaType
        )
        historyList = HistoryManager.getHistory(context)
    }
    var result by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var isDarkMode by remember { mutableStateOf(prefs.getBoolean("dark_mode", true)) }
    val snackbarHostState = remember { SnackbarHostState() }

    suspend fun fetchMedia() {
        if (url.isBlank()) return
        val isSearch = selectedPlatform == "yts"
        AnalyticsManager.trackEvent("Fetch_Media", mapOf("platform" to selectedPlatform))
        loading = true; result = null; error = null
        try {
            var targetUrl = if (isSearch) url else extractUrl(url)
            if (selectedPlatform == "threads") {
                targetUrl = targetUrl.replace("threads.net", "threads.com")
            }
            result = api.raw(
                if (selectedPlatform == "ttdl") "api/downloader/tiktok" else selectedPlatform,
                targetUrl
            )
        } catch (e: Exception) {
            error = e.message ?: "Failed to fetch data"
        } finally {
            loading = false
        }
    }

    // Link shared from another app: prefill, pick the platform, fetch.
    LaunchedEffect(sharedText) {
        if (sharedText != null) {
            val link = extractUrl(sharedText)
            autoDetectPlatform(link)?.let { selectedPlatform = it }
            url = link
            if (isUrl(link)) fetchMedia()
            onSharedTextHandled()
        }
    }

    val scheme = if (isDarkMode) DarkBlue else LightBlueWhite

    MaterialTheme(colorScheme = scheme) {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = { AdBanner() },
            topBar = {
                TopAppBar(
                    title = {
                        val gradientBrush = Brush.linearGradient(
                            colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                        )
                        Text(
                            "miaw-dl",
                            style = MaterialTheme.typography.titleLarge.copy(brush = gradientBrush, fontWeight = FontWeight.Bold)
                        )
                    },
                    actions = {
                        val uriHandler = LocalUriHandler.current
                        
                        // Manual Update Check Button
                        var checkingUpdate by remember { mutableStateOf(false) }
                        IconButton(
                            onClick = {
                                if (checkingUpdate) return@IconButton
                                checkingUpdate = true
                                Toast.makeText(context, "Mengecek pembaruan...", Toast.LENGTH_SHORT).show()
                                scope.launch {
                                    try {
                                        val currentVersion = context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
                                        val info = UpdateManager.checkForUpdate(currentVersion)
                                        if (info != null) {
                                            updateInfo = info
                                        } else {
                                            Toast.makeText(context, "Anda sudah menggunakan versi terbaru (v$currentVersion)", Toast.LENGTH_LONG).show()
                                        }
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Gagal mengecek pembaruan", Toast.LENGTH_SHORT).show()
                                    } finally {
                                        checkingUpdate = false
                                    }
                                }
                            }
                        ) {
                            if (checkingUpdate) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Cek Pembaruan",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        IconButton(onClick = {
                            uriHandler.openUri("https://wa.me/6285182813774?text=Halo%20Admin%2C%20saya%20menemukan%20bug%2Ferror%20di%20Miaw-dl...")
                        }) {
                            Icon(
                                imageVector = FontAwesomeIcons.Brands.Whatsapp,
                                contentDescription = "Laporkan bug ke Admin",
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        val rotation by animateFloatAsState(targetValue = if (isDarkMode) 180f else 0f, label = "dark_mode_rotation", animationSpec = tween(500))
                        IconButton(onClick = {
                            isDarkMode = !isDarkMode
                            prefs.edit().putBoolean("dark_mode", isDarkMode).apply()
                        }) {
                            Icon(
                                imageVector = FontAwesomeIcons.Solid.Adjust,
                                contentDescription = "Toggle dark mode",
                                modifier = Modifier.rotate(rotation).size(20.dp)
                            )
                        }
                    }
                )
            }
        ) { padding ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                // Input card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Platform Downloader", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            
                            ModernPlatformSelector(
                                selectedKey = selectedPlatform,
                                healthMap = healthMap,
                                onClick = { showPlatformModal = true }
                            )

                            if (showPlatformModal) {
                                PlatformSelectionModal(
                                    selectedKey = selectedPlatform,
                                    healthMap = healthMap,
                                    isRefreshing = isRefreshingHealth,
                                    onSelect = { key ->
                                        selectedPlatform = key
                                        result = null
                                        error = null
                                        showPlatformModal = false
                                    },
                                    onRefreshStatus = {
                                        scope.launch {
                                            isRefreshingHealth = true
                                            PlatformHealthManager.checkAllPlatforms(api, platformList.map { it.key }) { updatedMap ->
                                                healthMap = updatedMap
                                            }
                                            isRefreshingHealth = false
                                        }
                                    },
                                    onDismiss = { showPlatformModal = false }
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            OutlinedTextField(
                                value = url, onValueChange = { 
                                    url = it; result = null; error = null
                                    autoDetectPlatform(it)?.let { detected -> selectedPlatform = detected }
                                },
                                modifier = Modifier.fillMaxWidth(), singleLine = true,
                                placeholder = { Text(if (selectedPlatform == "yts") "Search for videos, music, tutorials..." else "Paste link here...") },
                                leadingIcon = {
                                    IconButton(onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clip = clipboard.primaryClip
                                        if (clip != null && clip.itemCount > 0) {
                                            url = clip.getItemAt(0).text.toString()
                                            autoDetectPlatform(url)?.let { detected -> selectedPlatform = detected }
                                            result = null
                                            error = null
                                        }
                                    }) {
                                        Icon(imageVector = FontAwesomeIcons.Solid.Clipboard, contentDescription = "Paste from clipboard", modifier = Modifier.size(20.dp))
                                    }
                                },
                                trailingIcon = if (url.isNotEmpty()) {
                                    {
                                        IconButton(onClick = { url = ""; result = null; error = null }) {
                                            Icon(imageVector = FontAwesomeIcons.Solid.Times, contentDescription = "Clear", modifier = Modifier.size(20.dp))
                                        }
                                    }
                                } else null
                            )
                            Spacer(Modifier.height(12.dp))
                            val isSearch = selectedPlatform == "yts"
                            Button(
                                onClick = {
                                    scope.launch { fetchMedia() }
                                },
                                modifier = Modifier.fillMaxWidth().height(44.dp),
                                enabled = !loading && (isSearch && url.isNotBlank() || isUrl(extractUrl(url))),
                                shape = CircleShape
                            ) {
                                Icon(
                                    imageVector = if (isSearch) FontAwesomeIcons.Solid.Search else FontAwesomeIcons.Solid.Download,
                                    contentDescription = if (isSearch) "Search" else "Download",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(if (isSearch) "Search" else "Download")
                            }
                        }
                    }
                }

                // Riwayat Unduhan Section
                if (historyList.isNotEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Riwayat Unduhan",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    TextButton(onClick = {
                                        HistoryManager.clearHistory(context)
                                        historyList = emptyList()
                                    }) {
                                        Text("Hapus Semua", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    historyList.take(5).forEach { item ->
                                        HistoryItemRow(item, context, onItemClick = { selectedItem ->
                                             val targetUri = if (selectedItem.localUri.isNotEmpty()) selectedItem.localUri else selectedItem.mediaUrl
                                             val targetMime = if (selectedItem.mimeType.isNotEmpty()) selectedItem.mimeType else {
                                                 when (selectedItem.mediaType) {
                                                     "audio" -> "audio/mpeg"
                                                     "image" -> "image/jpeg"
                                                     else -> "video/mp4"
                                                 }
                                             }
                                             if (targetUri.isNotEmpty()) {
                                                 // localUri is now a DownloadManager id, not a file URI.
                                                 targetUri.toLongOrNull()?.let { openDownloadedFile(context, it) }
                                                     ?: openFileInGallery(context, targetUri, targetMime)
                                             } else {
                                                 url = selectedItem.sourceUrl
                                                 autoDetectPlatform(selectedItem.sourceUrl)?.let { detected -> selectedPlatform = detected }
                                                 result = null
                                                 error = null
                                             }
                                         }) { removedItem ->
                                            HistoryManager.removeFromHistory(context, removedItem.id)
                                            historyList = HistoryManager.getHistory(context)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (loading) {
                    item {
                        val transition = rememberInfiniteTransition()
                        val alpha by transition.animateFloat(
                            initialValue = 0.3f, targetValue = 0.8f,
                            animationSpec = infiniteRepeatable(animation = tween(1000), repeatMode = RepeatMode.Reverse),
                            label = "skeleton_alpha"
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            repeat(3) {
                                Card(
                                    modifier = Modifier.fillMaxWidth().height(100.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Box(modifier = Modifier.fillMaxSize().alpha(alpha).background(Color.Gray.copy(alpha = 0.3f)))
                                }
                            }
                        }
                    }
                }

                // Error
                error?.let { msg ->
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("\u26A0", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.width(8.dp))
                                Text(msg, color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                // Result section
                result?.let { rawJson ->
                    val element = try { json.parseToJsonElement(rawJson) } catch (_: Exception) { null }
                    when (element) {
                        is JsonObject -> {
                            // Thumbnail
                            item(key = "thumb") { ThumbnailCard(extractThumbnail(element)) }
                            // Content
                            item(key = "content") {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        PlatformSpecificContent(selectedPlatform, element, context, onSuccessDownload) { ytUrl ->
                                            url = ytUrl
                                            selectedPlatform = "youtube"
                                            result = null
                                            error = null
                                            loading = true
                                            scope.launch {
                                                try { result = api.raw("youtube", ytUrl) }
                                                catch (e: Exception) { error = e.message ?: "Failed to fetch data" }
                                                finally { loading = false }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        is JsonArray -> {
                            element.forEachIndexed { idx, el ->
                                item(key = "ig_result_$idx") {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            val obj = el.asObject()
                                            if (obj != null) {
                                                ThumbnailCard(extractThumbnail(obj))
                                                val title = obj["title"]?.asString()
                                                    ?: obj["filename"]?.asString()
                                                    ?: obj["caption"]?.asString()
                                                    ?: obj["topic"]?.asString()
                                                    ?: obj["description"]?.asString()
                                                    ?: obj["desc"]?.asString()
                                                val url = obj["url"]?.asString()
                                                if (url != null && isUrl(url)) {
                                                    Spacer(Modifier.height(8.dp))
                                                    val suggestedName = if (!title.isNullOrBlank()) "${title}_Media_${idx + 1}" else null
                                                    MediaDownloadRow(
                                                        label = "Media ${idx + 1}",
                                                        url = url,
                                                        onDownload = { saveFile(context, url, suggestedName) },
                                                        onSuccess = { localUri, mimeType, mediaUrl, mediaType ->
                                                            onSuccessDownload(title ?: "Media ${idx + 1}", localUri, mimeType, mediaUrl, mediaType)
                                                        }
                                                    )
                                                }
                                                val entries = obj.entries.filter { (k, _) -> k !in metaKeys && k != "url" }
                                                if (entries.isNotEmpty()) {
                                                    Spacer(Modifier.height(8.dp))
                                                     entries.forEach { (k, v) -> ContentField(k, v, context, title, onSuccessDownload) }
                                                }
                                            } else {
                                                val url = el.asString()
                                                if (url != null && isUrl(url)) {
                                                    MediaDownloadRow(
                                                        label = "Media ${idx + 1}",
                                                        url = url,
                                                        onDownload = { saveFile(context, url) },
                                                        onSuccess = { localUri, mimeType, mediaUrl, mediaType ->
                                                            onSuccessDownload("Media ${idx + 1}", localUri, mimeType, mediaUrl, mediaType)
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        is JsonPrimitive -> {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("\u26A0", style = MaterialTheme.typography.titleMedium)
                                        Spacer(Modifier.width(8.dp))
                                        Text(element.content, color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                        else -> {}
                    }
                }

                // How to use
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Cara Menggunakan", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(6.dp))
                            listOf(
                                "1. Buka TikTok / Instagram / YouTube atau aplikasi lainnya",
                                "2. Salin tautan (link) video yang ingin Anda unduh",
                                "3. Pilih platform yang sesuai dari menu pilihan",
                                "4. Tempel tautan & ketuk tombol Unduh",
                                "5. Ketuk Unduh pada setiap media yang muncul",
                                "File akan otomatis tersimpan di folder Unduhan (Downloads) Anda"
                            ).forEach {
                                Text("\u2022 $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 1.dp))
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Platform yang didukung: TikTok, Instagram, Twitter/X, YouTube, Facebook, CapCut, Google Drive, Pinterest, Xiaohongshu, Douyin, SnackVideo, Cocofun, Spotify, SoundCloud, Threads, Kuaishou, MediaFire",
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, lineHeight = 18.sp
                            )
                        }
                    }
                }

                // Footer
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(horizontalArrangement = Arrangement.Center) {
                            Text("© Powered by ", style = MaterialTheme.typography.bodySmall)
                            val uriHandler = LocalUriHandler.current
                            Text(
                                "awy.my.id",
                                style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.Underline),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable { uriHandler.openUri("https://awy.my.id") }
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }
        updateInfo?.let { info ->
            LaunchedEffect(info.version) {
                AnalyticsManager.trackEvent("Update_Prompted", mapOf("version" to info.version))
            }
            UpdateDialog(info = info, onDismiss = { updateInfo = null })
        }


    }
}

@Composable
fun UpdateDialog(info: UpdateInfo, onDismiss: () -> Unit) {
    var isDownloading by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = { if (!isDownloading) onDismiss() },
        title = { Text("Pembaruan Tersedia: v${info.version}", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column {
                Text(info.changelog, style = MaterialTheme.typography.bodySmall, maxLines = 10, overflow = TextOverflow.Ellipsis)
                if (isDownloading) {
                    Spacer(Modifier.height(16.dp))
                    Text("Mengunduh... ${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth())
                }
            }
        },
        confirmButton = {
            if (!isDownloading) {
                Button(onClick = {
                    isDownloading = true
                    AnalyticsManager.trackEvent("Update_Started", mapOf("version" to info.version))
                    scope.launch {
                        UpdateManager.downloadAndInstall(context, info.downloadUrl) { p -> progress = p }
                        if (progress < 0f) {
                            isDownloading = false
                        }
                    }
                }) { Text("Perbarui Sekarang") }
            }
        },
        dismissButton = {
            if (!isDownloading) {
                TextButton(onClick = onDismiss) { Text("Nanti") }
            }
        }
    )
}

@Composable
private fun HistoryItemRow(
    item: HistoryItem,
    context: Context,
    onItemClick: (HistoryItem) -> Unit,
    onDelete: (HistoryItem) -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onItemClick(item) },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color = getPlatformColor(item.platform, MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.platform.take(2).uppercase(),
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.caption,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = item.sourceUrl,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable {
                        clipboardManager.setText(AnnotatedString(item.sourceUrl))
                        Toast.makeText(context, "Link disalin ke clipboard", Toast.LENGTH_SHORT).show()
                    }
                )
            }
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = { onDelete(item) }, modifier = Modifier.size(24.dp)) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Hapus Riwayat",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private fun getPlatformColor(platform: String, defaultColor: Color): Color {
    return when (platform.lowercase()) {
        "tiktok", "ttdl" -> Color(0xFF000000)
        "instagram", "igdl" -> Color(0xFFE1306C)
        "youtube", "yts" -> Color(0xFFFF0000)
        "facebook", "fbdown" -> Color(0xFF1877F2)
        "twitter", "x" -> Color(0xFF1DA1F2)
        "threads" -> Color(0xFF000000)
        "spotify" -> Color(0xFF1DB954)
        "soundcloud" -> Color(0xFFFF5500)
        else -> defaultColor
    }
}

private fun openDownloadedFile(context: Context, downloadId: Long) {
    val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    val uri = try {
        dm.getUriForDownloadedFile(downloadId)
    } catch (e: Exception) {
        null
    }
    if (uri == null) {
        Toast.makeText(context, "File tidak ditemukan, coba unduh ulang", Toast.LENGTH_SHORT).show()
        return
    }
    val mime = try {
        dm.getMimeTypeForDownloadedFile(downloadId)?.takeIf { it.isNotBlank() }
    } catch (e: Exception) {
        null
    } ?: "*/*"
    launchViewer(context, uri, mime)
}

/** Fire ACTION_VIEW at whatever app the device registered for this MIME. */
private fun launchViewer(context: Context, uri: android.net.Uri, mimeType: String) {
    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
        setDataAndType(uri, mimeType)
        addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(intent)
    } catch (e: android.content.ActivityNotFoundException) {
        e.printStackTrace()
        // No player installed for this MIME — let the chooser offer everything.
        val fallback = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "*/*")
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(fallback)
        } catch (e2: Exception) {
            Toast.makeText(context, "Tidak ada aplikasi untuk membuka file ini", Toast.LENGTH_SHORT).show()
        }
    }
}

private fun openFileInGallery(context: Context, localUriStr: String, mimeType: String) {
    try {
        val uri = android.net.Uri.parse(localUriStr)
        val viewUri = if (uri.scheme == "file") {
            val file = java.io.File(uri.path ?: "")
            androidx.core.content.FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        } else {
            uri
        }
        launchViewer(context, viewUri, mimeType)
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Tidak ada aplikasi untuk membuka file ini", Toast.LENGTH_SHORT).show()
    }
}

/**
 * Guess a concrete MIME type from the URL path and the UI label.
 * Prefer [DownloadManager.COLUMN_MEDIA_TYPE] when available — the server's
 * Content-Type beats any guess, which is why TikTok CDN URLs (no extension)
 * fall back to the label.
 */
private fun guessMimeFromUrl(url: String, label: String): String {
    val path = url.lowercase().substringBefore('?')
    val cleanLabel = label.lowercase()
    return when {
        path.endsWith(".mp3") -> "audio/mpeg"
        path.endsWith(".m4a") -> "audio/mp4"
        path.endsWith(".wav") -> "audio/wav"
        path.endsWith(".ogg") || path.endsWith(".opus") -> "audio/ogg"
        path.endsWith(".aac") -> "audio/aac"
        path.endsWith(".jpg") || path.endsWith(".jpeg") -> "image/jpeg"
        path.endsWith(".png") -> "image/png"
        path.endsWith(".webp") -> "image/webp"
        path.endsWith(".gif") -> "image/gif"
        path.endsWith(".heic") -> "image/heic"
        path.endsWith(".mp4") -> "video/mp4"
        path.endsWith(".mkv") -> "video/x-matroska"
        path.endsWith(".webm") -> "video/webm"
        path.endsWith(".mov") -> "video/quicktime"
        cleanLabel.contains("audio") || cleanLabel.contains("music") || cleanLabel.contains("mp3") -> "audio/mpeg"
        cleanLabel.contains("image") || cleanLabel.contains("photo") ||
            cleanLabel.contains("thumbnail") || cleanLabel.contains("thumb") ||
            cleanLabel.contains("cover") -> "image/jpeg"
        // Concrete type: "video/*" is not a valid ACTION_VIEW type and many players reject it.
        else -> "video/mp4"
    }
}

/** Map a MIME type to the history media category used for icons and fallbacks. */
private fun mediaCategory(mime: String): String = when {
    mime.startsWith("audio/") -> "audio"
    mime.startsWith("image/") -> "image"
    else -> "video"
}


