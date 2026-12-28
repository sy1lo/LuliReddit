package com.bennybar.luli_for_reddit.feature.media

import androidx.media3.common.PlaybackException
import com.bennybar.luli_for_reddit.core.tr

/**
 * A Reddit video's other addresses (its DASH manifest, its plain mp4), by the address
 * the players start with (#371): Reddit sometimes refuses one of them (an HLS playlist
 * answering 403) while another plays, so a failed load tries the next before giving up.
 * Filled by [postVideoUrl]; the most recent few hundred videos are kept.
 */
object VideoFallbacks {
    private const val MAX = 300
    private val map = object : LinkedHashMap<String, List<String>>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<String>>) = size > MAX
    }

    fun remember(primary: String, others: List<String>) {
        val rest = others.filter { it.isNotBlank() && it != primary }.distinct()
        synchronized(map) { if (rest.isEmpty()) map.remove(primary) else map[primary] = rest }
    }

    /** The address to try after [current] failed, for the video that starts at [primary]; null when none is left. */
    fun next(primary: String, current: String): String? {
        val all = listOf(primary) + synchronized(map) { map[primary].orEmpty() }
        val i = all.indexOf(current)
        return if (i < 0) null else all.getOrNull(i + 1)
    }

    internal fun clear() = synchronized(map) { map.clear() }
}

/** What the full-screen player says when a video can't be played at all, by Media3's error code. */
internal fun videoErrorText(code: Int): String = when (code) {
    PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS, PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND,
    PlaybackException.ERROR_CODE_IO_NO_PERMISSION,
    -> tr("Reddit didn't let Ilay load this video. It may have been removed, or be restricted.", "Reddit 不允许 Ilay 加载此视频，它可能已被删除或受限制。")
    PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED, PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT,
    PlaybackException.ERROR_CODE_TIMEOUT,
    -> tr("Couldn't load this video. Check your connection and try again.", "无法加载此视频，请检查网络连接后重试。")
    PlaybackException.ERROR_CODE_DECODER_INIT_FAILED, PlaybackException.ERROR_CODE_DECODER_QUERY_FAILED,
    PlaybackException.ERROR_CODE_DECODING_FAILED, PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES,
    PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED, PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED,
    PlaybackException.ERROR_CODE_PARSING_MANIFEST_UNSUPPORTED,
    -> tr("This video can't be played in the app — its format isn't supported on this device.", "无法在应用内播放此视频——此设备不支持该格式。")
    else -> tr("This video couldn't be played in the app.", "无法在应用内播放此视频。")
}
