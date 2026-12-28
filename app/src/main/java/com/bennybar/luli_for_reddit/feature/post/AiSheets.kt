package com.bennybar.luli_for_reddit.feature.post

import com.bennybar.luli_for_reddit.ui.Loading
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bennybar.luli_for_reddit.nav.LocalNavigator
import android.net.Uri
import com.bennybar.luli_for_reddit.app
import com.bennybar.luli_for_reddit.core.Translate
import com.bennybar.luli_for_reddit.core.isShareLink
import com.bennybar.luli_for_reddit.core.resolveShareLink
import com.bennybar.luli_for_reddit.core.routeForRedditUrl
import com.bennybar.luli_for_reddit.core.tr
import com.bennybar.luli_for_reddit.nav.Route
import com.bennybar.luli_for_reddit.state.SavedSummary
import com.bennybar.luli_for_reddit.feature.markdown.IconTooltip
import com.bennybar.luli_for_reddit.feature.markdown.RedditMarkdown
import com.bennybar.luli_for_reddit.model.Comment
import com.bennybar.luli_for_reddit.model.Post
import com.bennybar.luli_for_reddit.ui.Overlays
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

private fun aiBaseUrl(): String = app.settings.value.let { if (it.aiUseCustomUrl) it.aiBaseUrl else "https://api.openai.com" }

/** Runs an AI thread summary and shows the result (markdown) with copy. */
fun showSummarySheet(post: Post, comments: List<Comment>) {
    val key = app.post.aiKey.value
    if (key.isNullOrEmpty()) {
        snack(tr("Add an OpenAI key in Settings → AI.", "请在“设置 → AI”中添加 OpenAI 密钥。"))
        return
    }
    val s = app.settings.value
    val style = SummaryPrompts.resolve(s.aiSummaryStyle, s.aiSummaryPrompt, s.aiPrompts)
    val threadText = AiService.buildThreadText(post, comments, s.aiMaxChars)
    val baseUrl = aiBaseUrl()
    Overlays.launch { done ->
        SummarySheet(baseUrl, s.aiModel, style, s.aiSummaryLanguage, { SummaryInput(post, threadText, key) }, done)
    }
}

/**
 * "Summarize with Ilay" from another app's share sheet: the summary sheet over
 * that app (SummarizeActivity), fetching the shared post's thread first.
 * [onOpen] opens the post in Ilay.
 */
@Composable
fun SharedSummarySheet(link: String?, onOpen: (Post) -> Unit, done: () -> Unit) {
    val s = remember { app.settings.value }
    val style = SummaryPrompts.resolve(s.aiSummaryStyle, s.aiSummaryPrompt, s.aiPrompts)
    SummarySheet(aiBaseUrl(), s.aiModel, style, s.aiSummaryLanguage, load = {
        val key = app.secureStore.openaiKey()
        if (key.isNullOrEmpty()) throw Exception(tr("Add an OpenAI key in Ilay's Settings → AI.", "请在 Ilay 的“设置 → AI”中添加 OpenAI 密钥。"))
        var uri = Uri.parse(link ?: throw Exception(tr("There's no Reddit link in what was shared.", "分享内容中没有 Reddit 链接。")))
        // Share links (/r/<sub>/s/<code>) redirect to the real post first.
        if (isShareLink(uri)) uri = resolveShareLink(uri) ?: throw Exception(tr("Couldn't open that link.", "无法打开该链接。"))
        val route = routeForRedditUrl(uri) as? Route.Post ?: throw Exception(tr("That link isn't a Reddit post.", "该链接不是 Reddit 帖子。"))
        val t = app.repository.getComments(route.subreddit, route.postId, s.defaultCommentSort, limit = 500)
        val comments = CommentTree.flatten(t.comments, emptySet())
        SummaryInput(t.post, AiService.buildThreadText(t.post, comments, s.aiMaxChars), key)
    }, done = done, onOpen = onOpen)
}

/** What a summary is made from: the post (kept in Summaries with it), its thread text and the API key. */
private class SummaryInput(val post: Post, val threadText: String, val apiKey: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SummarySheet(
    baseUrl: String,
    model: String,
    style: SummaryPrompt,
    language: String,
    load: suspend () -> SummaryInput,
    done: () -> Unit,
    onOpen: ((Post) -> Unit)? = null,
) {
    var loading by remember { mutableStateOf(true) }
    var result by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var attempt by remember { mutableIntStateOf(0) }
    var post by remember { mutableStateOf<Post?>(null) }
    // Translate, as on the thread: the phone's language and the second one.
    var summaryLanguage by remember { mutableStateOf<String?>(null) }
    var targets by remember { mutableStateOf(emptyList<String>()) }
    val translated = remember { mutableStateMapOf<String, String>() }
    var shownIn by remember { mutableStateOf<String?>(null) }
    var translating by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val cs = MaterialTheme.colorScheme
    val shown = shownIn?.let { translated[it] } ?: result

    fun translateTo(to: String?) {
        if (to == null || to in translated) {
            shownIn = to
            return
        }
        val text = result ?: return
        val from = summaryLanguage ?: return
        translating = true
        scope.launch {
            val out = try {
                Translate.translate(app.context, listOf(text), from, to)?.single()
            } catch (e: CancellationException) {
                throw e // the sheet closed mid-translation: nothing to report
            } catch (e: Exception) {
                snack(tr("Couldn't translate: ${e.message}", "翻译失败：${e.message}"))
                null
            }
            translating = false
            if (out != null) {
                translated[to] = out
                shownIn = to
            }
        }
    }

    LaunchedEffect(attempt) {
        loading = true
        error = null
        try {
            val input = load()
            post = input.post
            val post = input.post
            result = AiService.summarize(baseUrl, input.apiKey, model, style, input.threadText, language).also {
                // Kept in You → Summaries, with a link back to the post.
                app.summaries.add(
                    SavedSummary(
                        postId = post.id,
                        subreddit = post.subreddit,
                        title = post.title,
                        permalink = post.permalink,
                        style = style.name,
                        model = model,
                        text = it,
                        createdAt = System.currentTimeMillis(),
                    ),
                )
            }
        } catch (e: CancellationException) {
            throw e // the sheet closed
        } catch (e: Exception) {
            error = (e.message ?: e.toString()).removePrefix("Exception: ")
        }
        loading = false
        val text = result ?: return@LaunchedEffect
        val lang = Translate.detect(app.context, text) ?: return@LaunchedEffect
        summaryLanguage = lang
        targets = Translate.targets(app.context, lang)
        val s = app.settings.value
        if (s.autoTranslate) Translate.autoTarget(lang, targets)?.let(::translateTo)
    }

    // Opens fully, at most 92% tall, and scrolls inside. (It used to open half
    // way with a 92%-tall body, so the end of a long summary sat off-screen
    // where scrolling couldn't bring it into view.)
    val maxHeight = LocalConfiguration.current.screenHeightDp.dp * 0.92f
    ModalBottomSheet(onDismissRequest = done, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier
                .fillMaxWidth()
                .heightIn(max = maxHeight)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp)
                .navigationBarsPadding(),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.AutoAwesome, null, Modifier.size(18.dp), tint = cs.primary)
                Spacer(Modifier.width(8.dp))
                Text(
                    tr("AI summary · ${SummaryPrompts.displayName(style.name)}", "AI 摘要 · ${SummaryPrompts.displayName(style.name)}"),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1f),
                )
                if (result != null && !loading && targets.isNotEmpty()) {
                    TranslateButton(targets, shownIn, translating, ::translateTo, size = 18.dp)
                }
                if (result != null && !loading) {
                    IconTooltip(tr("Copy", "复制")) {
                        IconButton(onClick = { copyToClipboard(shown ?: "") }) {
                            Icon(Icons.Rounded.ContentCopy, tr("Copy", "复制"), Modifier.size(18.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            when {
                loading -> Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                    Loading()
                }
                error != null -> {
                    Text(error!!, color = cs.error)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { attempt++ }) { Text(tr("Retry", "重试")) }
                }
                else -> RedditMarkdown(shown ?: "", selectable = true)
            }
            if (!loading && error == null) {
                Spacer(Modifier.height(16.dp))
                Text(
                    tr("Generated by $model. AI summaries can be wrong.", "由 $model 生成，AI 摘要可能有误。"),
                    fontSize = 11.sp,
                    color = cs.onSurfaceVariant,
                )
            }
            val shown = post
            if (onOpen != null && shown != null && !loading) {
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { onOpen(shown) }) { Text(tr("Open in Ilay", "在 Ilay 中打开")) }
            }
        }
    }
}

/**
 * "Ask about this thread": a short chat with the AI about the post and its
 * comments. Follow-up questions keep the conversation; nothing is kept after
 * the sheet closes.
 */
fun showAskSheet(post: Post, comments: List<Comment>, onOpenComment: (fullname: String) -> Unit) {
    val key = app.post.aiKey.value
    if (key.isNullOrEmpty()) return
    val s = app.settings.value
    val thread = AiService.buildCitedThread(post, comments, s.aiMaxChars)
    val baseUrl = aiBaseUrl()
    // What the answers can draw on: the comments that fit, of those loaded, of the thread's total.
    val coverage = tr(
        "Reads ${thread.included} of ${maxOf(post.numComments, thread.loaded)} comments, most upvoted first",
        "已读取 ${thread.included} / ${maxOf(post.numComments, thread.loaded)} 条评论（按赞同数降序）",
    )
    Overlays.launch { done ->
        AskThreadSheet(baseUrl, key, s.aiModel, thread, coverage, done) { fullname ->
            done()
            onOpenComment(fullname)
        }
    }
}

private fun starters(): List<String> = listOf(
    tr("What do most people agree on?", "大多数人的共识是什么？"),
    tr("Did OP add anything in the comments?", "楼主在评论区补充了什么吗？"),
    tr("Any useful links or sources?", "有没有有用的链接或来源？"),
    tr("What are the strongest counterarguments?", "最有力的反对观点有哪些？"),
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AskThreadSheet(
    baseUrl: String,
    apiKey: String,
    model: String,
    thread: AiService.CitedThread,
    coverage: String,
    done: () -> Unit,
    onOpenComment: (String) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val messages = remember { mutableStateListOf<AiMessage>() }
    var input by remember { mutableStateOf("") }
    var waiting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var failedQuestion by remember { mutableStateOf<String?>(null) } // retried by "Try again"
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()

    fun toBottom() = scope.launch {
        val n = list.layoutInfo.totalItemsCount
        if (n > 0) list.animateScrollToItem(n - 1)
    }

    fun send(raw: String) {
        val question = raw.trim()
        if (question.isEmpty() || waiting) return
        val history = messages.toList()
        messages.add(AiMessage(true, question))
        waiting = true
        error = null
        failedQuestion = null
        input = ""
        toBottom()
        scope.launch {
            try {
                val answer = AiService.ask(baseUrl, apiKey, model, thread.text, history, question)
                // Citations ([c3]) become links that jump to that comment.
                messages.add(AiMessage(false, AiService.linkCitations(answer, thread.refs)))
                waiting = false
            } catch (e: CancellationException) {
                throw e // the sheet closed
            } catch (e: Exception) {
                messages.removeAt(messages.lastIndex) // the question goes back into the box
                input = question
                waiting = false
                error = (e.message ?: e.toString()).removePrefix("Exception: ")
                failedQuestion = question
            }
            delay(16)
            toBottom()
        }
    }

    val height = LocalConfiguration.current.screenHeightDp.dp * 0.75f
    ModalBottomSheet(onDismissRequest = done, sheetState = sheet) {
        Column(Modifier.height(height).imePadding()) {
            Row(Modifier.padding(start = 20.dp, end = 20.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(36.dp).clip(CircleShape).background(cs.primaryContainer), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Forum, null, Modifier.size(19.dp), tint = cs.onPrimaryContainer)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(tr("Ask about this thread", "围绕此帖提问"), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Text(tr("$model · answers can be wrong", "$model · 回答可能有误"), fontSize = 12.sp, color = cs.onSurfaceVariant)
                    Text(coverage, fontSize = 12.sp, color = cs.onSurfaceVariant)
                }
            }
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                state = list,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp),
            ) {
                if (messages.isEmpty() && !waiting) {
                    item(key = "intro") {
                        Column {
                            Text(tr("Answers come only from this post and its comments.", "回答仅基于此帖子及其评论内容。"), color = cs.onSurfaceVariant)
                            Spacer(Modifier.height(12.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (q in starters()) SuggestionChip(onClick = { send(q) }, label = { Text(q) })
                            }
                        }
                    }
                }
                itemsIndexed(messages, key = { i, _ -> "m$i" }) { _, m -> Bubble(m, onOpenComment) }
                if (waiting) item(key = "thinking") { Thinking() }
                if (error != null) {
                    item(key = "error") {
                        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.ErrorOutline, null, Modifier.size(18.dp), tint = cs.error)
                            Spacer(Modifier.width(8.dp))
                            Text(error!!, color = cs.error, modifier = Modifier.weight(1f))
                            failedQuestion?.let { q -> TextButton(onClick = { send(q) }) { Text(tr("Try again", "重试")) } }
                        }
                    }
                }
            }
            // One rounded pill: the field (no underline, no outline) with the
            // send button inside it.
            Row(
                Modifier
                    .navigationBarsPadding()
                    .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 12.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(cs.surfaceContainerHigh)
                    .padding(start = 18.dp, end = 5.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f).padding(vertical = 8.dp)) {
                    if (input.isEmpty()) Text(tr("Ask anything about this thread…", "向 AI 提问关于此帖的任何内容…"), color = cs.onSurfaceVariant)
                    BasicTextField(
                        value = input,
                        onValueChange = { input = it },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = cs.onSurface),
                        cursorBrush = SolidColor(cs.primary),
                        minLines = 1,
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { send(input) }),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.width(6.dp))
                val ready = !waiting && input.isNotBlank()
                val bg by animateColorAsState(if (ready) cs.primary else cs.surfaceContainerHighest, tween(200), label = "send")
                Box(Modifier.size(42.dp).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
                    IconTooltip(tr("Send", "发送")) {
                        IconButton(onClick = { send(input) }, enabled = ready) {
                            Icon(
                                Icons.Rounded.ArrowUpward,
                                tr("Send", "发送"),
                                tint = if (ready) cs.onPrimary else cs.onSurfaceVariant.copy(alpha = 0.6f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Bubble(m: AiMessage, onOpenComment: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val maxW = LocalConfiguration.current.screenWidthDp.dp * 0.82f
    Box(Modifier.fillMaxWidth().padding(top = 10.dp), contentAlignment = if (m.fromUser) Alignment.CenterEnd else Alignment.CenterStart) {
        Box(
            Modifier
                .widthIn(max = maxW)
                .clip(RoundedCornerShape(18.dp))
                .background(if (m.fromUser) cs.primaryContainer else cs.surfaceContainerHigh)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            if (m.fromUser) Text(m.text, color = cs.onPrimaryContainer)
            else {
                val nav = LocalNavigator.current
                RedditMarkdown(m.text, selectable = true, onLinkClick = { url ->
                    if (url.startsWith(AiService.COMMENT_LINK)) onOpenComment(url.removePrefix(AiService.COMMENT_LINK)) else nav.openLink(url)
                })
            }
        }
    }
}

private val easeInOutCubic = CubicBezierEasing(0.645f, 0.045f, 0.355f, 1f)
private fun thinkingStatus(): List<String> = listOf(
    tr("Reading the post…", "正在阅读帖子…"),
    tr("Going through the comments…", "正在浏览评论…"),
    tr("Weighing the replies…", "正在分析回复…"),
    tr("Writing an answer…", "正在生成回答…"),
)
private val reelWidths = listOf(0.9f, 0.62f, 0.78f, 0.5f, 0.7f)

/**
 * While the AI works: a little reel of comment cards scrolls past while a
 * highlight reads each one, with a pulsing sparkle and a status line that
 * moves from reading to writing. In the spirit of Home's loading deck.
 */
@Composable
private fun Thinking() {
    val cs = MaterialTheme.colorScheme
    val reel = remember { Animatable(0f) }
    var shift by remember { mutableIntStateOf(0) } // rows already scrolled past, so the reel never repeats
    var phase by remember { mutableIntStateOf(0) }
    // "Remove animations" (system animator scale 0): the reel stands still.
    val context = LocalContext.current
    val still = remember { Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
    LaunchedEffect(still) {
        while (!still) {
            reel.animateTo(1f, tween(900, easing = LinearEasing))
            shift++
            reel.snapTo(0f)
        }
    }
    LaunchedEffect(Unit) {
        while (phase < 3) {
            delay(2600)
            phase++
        }
    }
    val status = thinkingStatus()
    val rowH = 22.dp
    Box(Modifier.fillMaxWidth().padding(top = 10.dp), contentAlignment = Alignment.CenterStart) {
        Column(
            Modifier
                .width(250.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(cs.surfaceContainerHigh)
                .padding(start = 12.dp, top = 10.dp, end = 14.dp, bottom = 10.dp),
        ) {
            val v = reel.value
            val t = easeInOutCubic.transform(v)
            val pulse = 0.5f + 0.5f * sin(v * PI.toFloat())
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.AutoAwesome,
                    null,
                    Modifier.size(22.dp).scale(0.85f + 0.25f * pulse).rotate((shift + v) * 30f),
                    tint = lerp(cs.primary, cs.tertiary, pulse),
                )
                Spacer(Modifier.width(10.dp))
                // Three rows visible; the middle one is being "read".
                Box(Modifier.weight(1f).height(rowH * 3).clipToBounds()) {
                    for (i in 0 until 4) {
                        val focus = when (i) { 2 -> t; 1 -> 1 - t; else -> 0f }
                        ReelRow(
                            width = reelWidths[(i + shift) % reelWidths.size],
                            focus = focus,
                            modifier = Modifier.offset(y = rowH * (i - t)).height(rowH),
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            AnimatedContent(
                targetState = phase,
                transitionSpec = {
                    (fadeIn(tween(350)) + slideInVertically(tween(350)) { (it * 0.4f).toInt() }) togetherWith fadeOut(tween(350))
                },
                label = "status",
            ) { p ->
                Text(status[p], fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurfaceVariant)
            }
        }
    }
}

/** One mini comment in the reel: an avatar dot and a text bar, tinted by [focus] (0–1) while it's read. */
@Composable
private fun ReelRow(width: Float, focus: Float, modifier: Modifier) {
    val cs = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(14.dp).clip(CircleShape).background(lerp(cs.surfaceContainerHighest, cs.tertiary, focus)))
        Spacer(Modifier.width(8.dp))
        Box(Modifier.weight(1f)) {
            Box(
                Modifier
                    .fillMaxWidth(width)
                    .height(8.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(lerp(cs.surfaceContainerHighest, cs.primary, focus * 0.55f)),
            )
        }
    }
}
