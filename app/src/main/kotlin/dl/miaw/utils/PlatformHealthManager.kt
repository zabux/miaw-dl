package dl.miaw.utils

import io.btch.downloader.BtchDownloader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.util.concurrent.ConcurrentHashMap

enum class HealthStatus {
    ONLINE,    // 🟢 Green - Service responding normally
    DEGRADED,  // 🟡 Yellow - Slow / status note returned
    OFFLINE,   // 🔴 Red - HTTP 500 or Connection failed
    CHECKING   // ⏳ Grey - Status check in progress
}

data class PlatformHealthInfo(
    val status: HealthStatus,
    val timestamp: Long = System.currentTimeMillis(),
    val message: String? = null
)

object PlatformHealthManager {

    private val cache = ConcurrentHashMap<String, PlatformHealthInfo>()
    private val json = Json { ignoreUnknownKeys = true }
    private val errorText = Regex("(?i)(fail|error|invalid|no pins|could not|not found)")

    // Sample test inputs for each platform for fast status pinging
    private val testInputs = mapOf(
        "ttdl"              to "https://vt.tiktok.com/ZSsq7CbQe/",
        "igdl"              to "https://www.instagram.com/p/ByxKbUSnubS/",
        "twitter"           to "https://twitter.com/gofoodindonesia/status/1229369819511709697",
        "youtube"           to "https://youtu.be/dQw4w9WgXcQ",
        "fbdown"            to "https://www.facebook.com/watch/?v=10153231379946729",
        "capcut"            to "https://www.capcut.com/template-detail/7299286607478181121",
        "gdrive"            to "https://drive.google.com/file/d/1thDYWcS5p5FFhzTpTev7RUv0VFnNQyZ4/view",
        "pinterest"         to "wallpaper",
        "rednote"            to "http://xhslink.com/o/21DKXV988zp",
        "rednote-profile"    to "https://www.xiaohongshu.com/user/profile/sample",
        "douyin"            to "https://v.douyin.com/ikq8axJ/",
        "snackvideo"        to "https://s.snackvideo.com/p/j9jKr9dR",
        "cocofun"           to "https://www.icocofun.com/share/post/302494355703",
        "spotify"           to "https://open.spotify.com/track/4cOdK2wGLETKBW3PvgPWqT",
        "yts"               to "cats",
        "soundcloud"        to "https://soundcloud.com/forss/flickermood",
        "threads"           to "https://www.threads.net/@cindyyuvia/post/C_Nqx3khgkI",
        "kuaishou"          to "https://v.kuaishou.com/sample",
        "mediafire"         to "https://www.mediafire.com/file/941xczxhn27qbby/sample.apk/file",
        "aio"               to "https://vt.tiktok.com/ZSkGPK9Kj/"
    )

    fun getStatus(platformKey: String): HealthStatus {
        return cache[platformKey]?.status ?: HealthStatus.CHECKING
    }

    fun getAllStatuses(): Map<String, HealthStatus> {
        return cache.mapValues { it.value.status }
    }

    private fun JsonObject.text(key: String): String? =
        (this[key] as? JsonPrimitive)?.contentOrNull

    private fun JsonObject.hasItems(key: String): Boolean =
        (this[key] as? JsonArray)?.any { it.toString() != "null" } == true

    /**
     * The backend reports failures with HTTP 200 and a body such as
     * `{"status": false}`, `{"status": 500}`, a plain error string, or a
     * success flag with no media. Treat each of those as degraded.
     */
    internal fun isFailureBody(platformKey: String, body: String): Boolean {
        val element = runCatching { json.parseToJsonElement(body) }.getOrNull() ?: return true

        if (element is JsonPrimitive) return element.isString
        if (element is JsonArray) {
            return if (platformKey == "igdl") {
                element.none { (it as? JsonObject)?.text("url")?.isNotBlank() == true }
            } else {
                element.isEmpty()
            }
        }

        val obj = element as? JsonObject ?: return true
        val status = obj.text("status")
        if (status?.toIntOrNull()?.let { it >= 400 } == true) return true
        if (status.equals("false", ignoreCase = true)) return true
        if (obj.text("success").equals("false", ignoreCase = true)) return true
        if (obj.text("type").equals("error", ignoreCase = true)) return true
        if (listOf("message", "mess", "error").any { key ->
                obj.text(key)?.let { errorText.containsMatchIn(it) } == true
            }
        ) return true

        return when (platformKey) {
            "ttdl" -> {
                val data = obj["data"] as? JsonObject
                data == null || (data.text("hdplay").isNullOrBlank() && data.text("play").isNullOrBlank())
            }
            "twitter" -> (obj["url"] as? JsonArray)?.any { it is JsonObject && it.isNotEmpty() } != true
            "youtube" -> obj.text("mp4").isNullOrBlank() && obj.text("mp3").isNullOrBlank()
            "fbdown" -> obj.text("HD").isNullOrBlank() && obj.text("Normal_video").isNullOrBlank()
            "capcut" -> obj.text("originalVideoUrl").isNullOrBlank()
            "gdrive" -> obj["data"] !is JsonObject
            "pinterest" -> obj["result"] !is JsonObject
            "soundcloud" -> obj.text("audio").isNullOrBlank() && obj.text("downloadMp3").isNullOrBlank()
            "douyin" -> obj["data"] !is JsonObject
            "cocofun" -> obj.text("no_watermark").isNullOrBlank() && obj.text("watermark").isNullOrBlank()
            "spotify" -> obj["res_data"] !is JsonObject
            "mediafire" -> obj.text("url").isNullOrBlank()
            "yts" -> !obj.hasItems("all")
            "aio" -> obj["data"] !is JsonObject
            "kuaishou" -> obj.text("videoUrl").isNullOrBlank()
            else -> false
        }
    }

    suspend fun checkPlatform(api: BtchDownloader, platformKey: String): HealthStatus = withContext(Dispatchers.IO) {
        val testUrl = testInputs[platformKey] ?: "test"
        cache[platformKey] = PlatformHealthInfo(HealthStatus.CHECKING)

        try {
            // ttdl is broken server-side; the mobile-API tiktok endpoint still works.
            val endpoint = if (platformKey == "ttdl") "api/downloader/tiktok" else platformKey
            val rawResponse = api.raw(endpoint, testUrl)
            val newStatus = if (isFailureBody(platformKey, rawResponse)) {
                HealthStatus.DEGRADED
            } else {
                HealthStatus.ONLINE
            }
            cache[platformKey] = PlatformHealthInfo(newStatus)
            newStatus
        } catch (e: Exception) {
            val status = if (e.message?.contains("500") == true) HealthStatus.OFFLINE else HealthStatus.DEGRADED
            cache[platformKey] = PlatformHealthInfo(status, message = e.message)
            status
        }
    }

    suspend fun checkAllPlatforms(
        api: BtchDownloader,
        platforms: List<String>,
        onStatusUpdate: (Map<String, HealthStatus>) -> Unit
    ) = withContext(Dispatchers.IO) {
        // Set all to checking initially if not already in cache
        platforms.forEach { key ->
            if (!cache.containsKey(key)) {
                cache[key] = PlatformHealthInfo(HealthStatus.CHECKING)
            }
        }
        onStatusUpdate(getAllStatuses())

        // Run health checks concurrently (chunks of 5 to avoid overwhelming)
        platforms.chunked(5).forEach { batch ->
            batch.map { key ->
                async {
                    checkPlatform(api, key)
                }
            }.awaitAll()
            onStatusUpdate(getAllStatuses())
        }
    }
}
