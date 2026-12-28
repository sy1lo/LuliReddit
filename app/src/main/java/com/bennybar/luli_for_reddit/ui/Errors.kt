@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.bennybar.luli_for_reddit.ui

import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bennybar.luli_for_reddit.app
import com.bennybar.luli_for_reddit.core.Analytics
import com.bennybar.luli_for_reddit.core.tr
import com.bennybar.luli_for_reddit.core.net.RedditApiException
import java.io.IOException
import java.util.concurrent.CancellationException

/** Turns raw exceptions into friendly, human copy. */
fun friendlyError(e: Any?): String {
    // A bug (not a Reddit or connection error, nor one of our own messages,
    // which are plain Exceptions): counted as a non-fatal crash, once per kind.
    if (e is RuntimeException && e !is CancellationException) Analytics.nonFatal(e)
    if (e is RedditApiException) {
        when (e.reason) {
            "private" -> return tr("This community is private.", "这是一个私密社区。")
            "banned" -> return tr("This community has been banned by Reddit.", "此社区已被 Reddit 封禁。")
            "quarantined" -> return tr("This community is quarantined: it may have shocking or highly offensive content.", "此社区已被隔离：可能包含令人不适或极具冒犯性的内容。")
            "gated" -> return tr("This community may have sensitive content, such as mature themes or graphic images.", "此社区可能包含敏感内容，如成人主题或血腥图像。")
            "gold_only" -> return tr("This community is for premium members only.", "此社区仅限高级会员访问。")
        }
        when (e.statusCode) {
            403 -> return tr("You don't have permission to do that.", "你没有权限执行此操作。")
            404 -> return tr("Not found — it may have been removed.", "未找到内容，可能已被删除。")
            429 -> return rateLimited()
            in 500..599 -> return tr("Reddit is having problems right now. Try again later.", "Reddit 当前出现故障，请稍后重试。")
        }
    }
    if (e is IOException) return tr("You appear to be offline. Check your connection and try again.", "当前似乎处于离线状态，请检查网络连接后重试。")
    val s = (if (e is Throwable) e.message ?: e.toString() else e.toString()).removePrefix("Exception: ")
    val lower = s.lowercase()
    return when {
        "socket" in lower || "connection" in lower || "unable to resolve host" in lower ->
            tr("You appear to be offline. Check your connection and try again.", "当前似乎处于离线状态，请检查网络连接后重试。")
        "403" in lower -> tr("You don't have permission to do that.", "你没有权限执行此操作。")
        "404" in lower -> tr("Not found — it may have been removed.", "未找到内容，可能已被删除。")
        "429" in lower -> rateLimited()
        "500" in lower || "502" in lower || "503" in lower -> tr("Reddit is having problems right now. Try again later.", "Reddit 当前出现故障，请稍后重试。")
        else -> s
    }
}

/** Rate-limited: when Reddit said the window resets, say how long to wait. */
private fun rateLimited(): String {
    val left = runCatching { app.rateLimit.value?.secondsLeft() }.getOrNull() ?: 0
    return when {
        left <= 0 -> tr("You're going a bit fast — Reddit is rate-limiting. Try again shortly.", "操作太快，Reddit 正在限流，请稍后再试。")
        left < 60 -> tr("Reddit is rate-limiting for a moment. Try again in ${left}s.", "Reddit 暂时限流，请在 ${left} 秒后重试。")
        else -> tr("Reddit is rate-limiting. Try again in about ${(left + 59) / 60} min.", "Reddit 正在限流，请约 ${(left + 59) / 60} 分钟后重试。")
    }
}

/** Consistent empty / error state with an optional retry. */
@Composable
fun ErrorView(
    message: Any?,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
    icon: ImageVector = Icons.Rounded.CloudOff,
    retryLabel: String = tr("Retry", "重试"),
) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        Text(if (message is String) message else friendlyError(message), textAlign = TextAlign.Center)
        if (onRetry != null) {
            Spacer(Modifier.height(16.dp))
            FilledTonalButton(onClick = onRetry, shapes = ButtonDefaults.shapes()) { Text(retryLabel) }
        }
    }
}
