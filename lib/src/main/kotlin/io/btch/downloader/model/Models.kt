package io.btch.downloader.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

// ── TikTok ────────────────────────────────────────────────────────────────

@Serializable
public data class TikTokResponse(
    public val status: Boolean? = null,
    public val developer: String? = null,
    public val message: String? = null,
    public val note: String? = null,
    public val code: Int? = null,
    public val title: String? = null,
    public val title_audio: String? = null,
    public val thumbnail: String? = null,
    public val video: List<String>? = null,
    public val audio: List<String>? = null,
    public val creator: String? = null,
)

// ── Instagram ─────────────────────────────────────────────────────────────

@Serializable
public data class InstagramMediaItem(
    public val status: Boolean? = null,
    public val creator: String? = null,
    public val thumbnail: String? = null,
    public val url: String? = null,
)

// ── Twitter / X ───────────────────────────────────────────────────────────

@Serializable
public data class TwitterMedia(
    public val hd: String? = null,
    public val sd: String? = null,
)

@Serializable
public data class TwitterResponse(
    public val status: Boolean? = null,
    public val developer: String? = null,
    public val message: String? = null,
    public val note: String? = null,
    public val code: Int? = null,
    public val title: String? = null,
    public val url: List<TwitterMedia>? = null,
    public val creator: String? = null,
)

// ── YouTube ───────────────────────────────────────────────────────────────

@Serializable
public data class YouTubeResponse(
    public val status: Boolean? = null,
    public val developer: String? = null,
    public val message: String? = null,
    public val note: String? = null,
    public val code: Int? = null,
    public val title: String? = null,
    public val thumbnail: String? = null,
    public val author: String? = null,
    public val mp3: String? = null,
    public val mp4: String? = null,
)

// ── Facebook ──────────────────────────────────────────────────────────────

@Serializable
public data class FacebookResponse(
    public val status: Boolean? = null,
    public val developer: String? = null,
    public val message: String? = null,
    public val note: String? = null,
    public val code: Int? = null,
    public val Normal_video: String? = null,
    public val HD: String? = null,
)

// ── MediaFire ─────────────────────────────────────────────────────────────

@Serializable
public data class MediaFireResponse(
    public val status: Boolean? = null,
    public val developer: String? = null,
    public val message: String? = null,
    public val note: String? = null,
    public val code: Int? = null,
    public val filename: String? = null,
    public val filesize: String? = null,
    public val filesizeH: String? = null,
    public val type: String? = null,
    public val upload_date: String? = null,
    public val owner: String? = null,
    public val ext: String? = null,
    public val mimetype: String? = null,
    public val url: String? = null,
)

// ── CapCut ────────────────────────────────────────────────────────────────

@Serializable
public data class CapCutResponse(
    public val status: Boolean? = null,
    public val developer: String? = null,
    public val message: String? = null,
    public val note: String? = null,
    public val code: Int? = null,
    public val title: String? = null,
    public val originalVideoUrl: String? = null,
    public val coverUrl: String? = null,
    public val authorName: String? = null,
)

// ── Google Drive ──────────────────────────────────────────────────────────

@Serializable
public data class GoogleDriveFileInfo(
    val status: Boolean? = null,
    val filename: String? = null,
    val filesize: String? = null,
    val downloadUrl: String? = null,
)

@Serializable
public data class GoogleDriveResponse(
    public val success: Boolean? = null,
    public val developer: String? = null,
    public val message: String? = null,
    public val note: String? = null,
    public val code: Int? = null,
    public val data: GoogleDriveFileInfo? = null,
)

// ── Pinterest ─────────────────────────────────────────────────────────────

@Serializable
public data class PinterestUploader(
    val username: String? = null,
    val full_name: String? = null,
    val profile_url: String? = null,
    val avatar_url: String? = null,
)

@Serializable
public data class PinterestPin(
    val id: String? = null,
    val title: String? = null,
    val description: String? = null,
    val pin_url: String? = null,
    val image_url: String? = null,
    val images: Map<String, JsonObject>? = null,
    val video_url: String? = null,
    val is_video: Boolean? = null,
    val uploader: PinterestUploader? = null,
    val user: PinterestUploader? = null,
)

@Serializable
public data class PinterestApiResult(
    val query: String? = null,
    val count: Int? = null,
    val result: List<PinterestPin>? = null,
    val id: String? = null,
    val title: String? = null,
    val description: String? = null,
    val link: String? = null,
    val image: String? = null,
    val images: Map<String, JsonObject>? = null,
    val is_video: Boolean? = null,
    val video_url: String? = null,
    val user: PinterestUploader? = null,
)

@Serializable
public data class PinterestResponse(
    public val success: Boolean? = null,
    public val developer: String? = null,
    public val message: String? = null,
    public val note: String? = null,
    public val code: Int? = null,
    public val result: PinterestApiResult? = null,
)

// ── All-In-One (AIO) ──────────────────────────────────────────────────────

@Serializable
public data class AioLink(
    public val q_text: String? = null,
    public val size: String? = null,
    public val url: String? = null,
)

@Serializable
public data class AioLinks(
    public val video: List<AioLink>? = null,
    public val audio: List<AioLink>? = null,
)

@Serializable
public data class AioAuthor(
    public val username: String? = null,
    public val full_name: String? = null,
    public val avatar: String? = null,
)

@Serializable
public data class AioData(
    public val page: String? = null,
    public val extractor: String? = null,
    public val status: String? = null,
    public val keyword: String? = null,
    public val title: String? = null,
    public val thumbnail: String? = null,
    public val links: AioLinks? = null,
    public val author: AioAuthor? = null,
)

@Serializable
public data class AioResponse(
    public val status: String? = null,
    public val mess: String? = null,
    public val p: String? = null,
    public val developer: String? = null,
    public val message: String? = null,
    public val note: String? = null,
    public val code: Int? = null,
    public val data: AioData? = null,
)

// ── Xiaohongshu ───────────────────────────────────────────────────────────

@Serializable
public data class XHSAuthor(
    val id: String? = null,
    val nickname: String? = null,
    val avatar: String? = null,
    val profileUrl: String? = null,
)

@Serializable
public data class XHSEngagement(
    val likes: Int? = null,
    val comments: Int? = null,
    val collects: Int? = null,
    val shares: Int? = null,
)

@Serializable
public data class XHSDownloadLink(
    val quality: String? = null,
    val url: String? = null,
)

@Serializable
public data class XHSNoteResult(
    val noteId: String? = null,
    val author: XHSAuthor? = null,
    val title: String? = null,
    val desc: String? = null,
    val keywords: String? = null,
    val duration: String? = null,
    val engagement: XHSEngagement? = null,
    val images: List<String>? = null,
    val downloads: List<XHSDownloadLink>? = null,
)

@Serializable
public data class RednoteResponse(
    public val status: Boolean? = null,
    public val developer: String? = null,
    public val message: String? = null,
    public val note: String? = null,
    public val code: Int? = null,
    public val result: XHSNoteResult? = null,
)
// ── Rednote Profile ───────────────────────────────────────────────────

@Serializable
public data class XHSProfileUser(
    val id: String? = null,
    val redId: String? = null,
    val nickname: String? = null,
    val avatar: String? = null,
    val profileUrl: String? = null,
    val bio: String? = null,
    val gender: Int? = null,
    val ipLocation: String? = null,
    val verified: Boolean? = null,
    val verifyType: Int? = null,
)

@Serializable
public data class XHSProfileStats(
    val followers: Int? = null,
    val followings: Int? = null,
    val likes: Int? = null,
    val notes: Int? = null,
)

@Serializable
public data class XHSProfileNote(
    val noteId: String? = null,
    val title: String? = null,
    val type: String? = null,
    val cover: String? = null,
    val likes: Int? = null,
)

@Serializable
public data class XHSPagination(
    val hasMore: Boolean? = null,
    val nextCursor: String? = null,
)


@Serializable
public data class RednoteProfileResponse(
    public val status: Boolean? = null,
    public val developer: String? = null,
    public val message: String? = null,
    public val note: String? = null,
    public val code: Int? = null,
    public val user: XHSProfileUser? = null,
    public val stats: XHSProfileStats? = null,
    public val notes: List<XHSProfileNote>? = null,
    public val pagination: XHSPagination? = null,
)

// ── Douyin ────────────────────────────────────────────────────────────────

@Serializable
public data class DouyinLink(
    val quality: String? = null,
    val url: String? = null,
)

@Serializable
public data class DouyinResult(
    val status: Boolean? = null,
    val title: String? = null,
    val thumbnail: String? = null,
    val links: List<DouyinLink>? = null,
)

@Serializable
public data class DouyinResponse(
    public val status: Boolean? = null,
    public val developer: String? = null,
    public val message: String? = null,
    public val note: String? = null,
    public val code: Int? = null,
    public val result: DouyinResult? = null,
    public val data: DouyinResult? = null,
)

// ── SnackVideo ────────────────────────────────────────────────────────────

@Serializable
public data class SnackVideoInteraction(
    val views: Int? = null,
    val likes: Int? = null,
    val shares: Int? = null,
)

@Serializable
public data class SnackVideoCreator(
    val name: String? = null,
    val profileUrl: String? = null,
    val bio: String? = null,
)

@Serializable
public data class SnackVideoResponse(
    public val status: Boolean? = null,
    public val developer: String? = null,
    public val message: String? = null,
    public val note: String? = null,
    public val code: Int? = null,
    public val url: String? = null,
    public val title: String? = null,
    public val description: String? = null,
    public val thumbnail: String? = null,
    public val uploadDate: String? = null,
    public val videoUrl: String? = null,
    public val duration: String? = null,
    public val interaction: SnackVideoInteraction? = null,
    public val creator: SnackVideoCreator? = null,
)

// ── Cocofun ───────────────────────────────────────────────────────────────

@Serializable
public data class CocofunResponse(
    public val status: Boolean? = null,
    public val developer: String? = null,
    public val message: String? = null,
    public val note: String? = null,
    public val code: Int? = null,
    public val topic: String? = null,
    public val caption: String? = null,
    public val play: Int? = null,
    public val like: Int? = null,
    public val share: Int? = null,
    public val duration: Int? = null,
    public val thumbnail: String? = null,
    public val watermark: String? = null,
    public val no_watermark: String? = null,
)

// ── Spotify ───────────────────────────────────────────────────────────────

@Serializable
public data class SpotifyFormat(
    val status: Boolean? = null,
    val url: String? = null,
    val filesize: String? = null,
    val quality: String? = null,
    val acodec: String? = null,
    val vcodec: String? = null,
    val ext: String? = null,
    val protocol: String? = null,
)

@Serializable
public data class SpotifyResult(
    val status: Boolean? = null,
    val title: String? = null,
    val source: String? = null,
    val server: String? = null,
    val thumbnail: String? = null,
    val duration: Double? = null,
    val message: String? = null,
    val subtitles: List<JsonObject>? = null,
    val formats: List<SpotifyFormat>? = null,
)

@Serializable
public data class SpotifyResponse(
    public val status: Boolean? = null,
    public val developer: String? = null,
    public val message: String? = null,
    public val note: String? = null,
    public val code: Int? = null,
    @SerialName("res_data") public val resData: SpotifyResult? = null,
)

// ── YouTube Search (YTS) ──────────────────────────────────────────────────

@Serializable
public data class YtsAuthor(
    public val name: String? = null,
    public val url: String? = null,
)

@Serializable
public data class YtsDuration(
    public val seconds: Int? = null,
    public val timestamp: String? = null,
)

@Serializable
public data class YtsVideo(
    public val type: String? = null,
    public val videoId: String? = null,
    public val url: String? = null,
    public val title: String? = null,
    public val description: String? = null,
    public val image: String? = null,
    public val thumbnail: String? = null,
    public val seconds: Int? = null,
    public val timestamp: String? = null,
    public val duration: YtsDuration? = null,
    public val ago: String? = null,
    public val views: Int? = null,
    public val author: YtsAuthor? = null,
)

@Serializable
public data class YtsResponse(
    public val status: Boolean? = null,
    public val developer: String? = null,
    public val message: String? = null,
    public val note: String? = null,
    public val code: Int? = null,
    public val all: List<YtsVideo>? = null,
)

// ── SoundCloud ────────────────────────────────────────────────────────────

@Serializable
public data class SoundCloudResponse(
    public val status: Boolean? = null,
    public val developer: String? = null,
    public val message: String? = null,
    public val note: String? = null,
    public val code: Int? = null,
    public val title: String? = null,
    public val thumbnail: String? = null,
    public val audio: String? = null,
    public val downloadMp3: String? = null,
    public val downloadArtwork: String? = null,
)

// ── Threads ───────────────────────────────────────────────────────────────

@Serializable
public data class ThreadsResponse(
    public val status: JsonElement? = null,
    public val developer: String? = null,
    public val message: String? = null,
    public val note: String? = null,
    public val code: Int? = null,
    public val type: String? = null,
    public val image: String? = null,
    public val video: String? = null,
    public val download: String? = null,
)

// ── Kuaishou ──────────────────────────────────────────────────────────────

@Serializable
public data class KuaishouResponse(
    public val status: Boolean? = null,
    public val developer: String? = null,
    public val message: String? = null,
    public val note: String? = null,
    public val code: Int? = null,
    public val success: Boolean? = null,
    public val videoUrl: String? = null,
    public val title: String? = null,
    public val author: String? = null,
    public val username: String? = null,
    public val likeCount: Int? = null,
    public val commentCount: Int? = null,
    public val viewCount: Int? = null,
    public val width: Int? = null,
    public val height: Int? = null,
    public val duration: Long? = null,
    public val rawUrl: String? = null,
)
