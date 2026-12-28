package com.bennybar.luli_for_reddit.feature.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.bennybar.luli_for_reddit.core.tr
import com.bennybar.luli_for_reddit.nav.LocalNavigator

/**
 * In-app content & conduct policy (EULA). Required for app-store distribution
 * of an app that surfaces user-generated content.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PolicyScreen() {
    val nav = LocalNavigator.current
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    fun open(url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    @Composable
    fun H(t: String) = Text(
        t,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = cs.primary,
        modifier = Modifier.padding(top = 18.dp, bottom = 6.dp),
    )

    @Composable
    fun P(t: String) = Text(
        t,
        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 1.45.em),
        modifier = Modifier.padding(bottom = 8.dp),
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tr("Content & conduct policy", "内容与行为准则")) },
                navigationIcon = {
                    IconButton(onClick = { nav.pop() }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, tr("Back", "返回")) }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 32.dp,
            ),
        ) {
            item {
                P(
                    tr(
                        "Ilay is an independent, third-party client for Reddit. It is not made by, endorsed by, or " +
                            "affiliated with Reddit, Inc. All content is hosted by Reddit and provided through your own " +
                            "Reddit account.",
                        "Ilay 是一款独立的第三方 Reddit 客户端，并非由 Reddit, Inc. 制作、背书或与其存在关联。所有内容均托管于 Reddit，并通过你自己的 Reddit 账户提供。",
                    ),
                )
                H(tr("No tolerance for objectionable content", "对不良内容零容忍"))
                P(
                    tr(
                        "By using Ilay you agree not to use it to post, share, or promote content that is illegal, " +
                            "abusive, harassing, hateful, sexually exploitative, or otherwise objectionable. There is " +
                            "zero tolerance for objectionable content or abusive users.",
                        "使用 Ilay 即表示你同意不会利用本应用发布、分享或传播违法、辱骂、骚扰、仇恨、性剥削或其他令人反感的内容。我们对不良内容和滥用行为采取零容忍政策。",
                    ),
                )
                H(tr("Reporting and moderation", "举报与管理"))
                P(
                    tr(
                        "You can report any post or comment from its menu, block users so you no longer see their " +
                            "content or messages, and hide posts. Reports are sent to Reddit and the relevant subreddit " +
                            "moderators, who review and act on them. Where you moderate, you can remove content directly.",
                        "你可以通过菜单举报任何帖子或评论、屏蔽用户以不再看到其内容或消息，以及隐藏帖子。举报将提交给 Reddit 及相关社区版主审核处理。如果你是版主，可以直接移除内容。",
                    ),
                )
                H(tr("Reddit rules apply", "适用 Reddit 规则"))
                P(
                    tr(
                        "All activity is also governed by Reddit's Content Policy and User Agreement. Violations may be " +
                            "actioned by Reddit independently of this app.",
                        "所有活动同时受 Reddit 的《内容政策》和《用户协议》约束。违规行为可能会由 Reddit 独立于本应用进行处理。",
                    ),
                )
                FlowRow(Modifier.padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    TextButton(onClick = { open("https://www.redditinc.com/policies/content-policy") }) {
                        Text(tr("Reddit Content Policy", "Reddit 内容政策"))
                    }
                    TextButton(onClick = { open("https://www.redditinc.com/policies/user-agreement") }) {
                        Text(tr("Reddit User Agreement", "Reddit 用户协议"))
                    }
                }
                H(tr("Adult content", "成人内容"))
                P(
                    tr(
                        "Mature (NSFW) content is off by default and blurred until revealed. By enabling it you confirm " +
                            "you are of legal age to view such content in your jurisdiction.",
                        "成人（NSFW）内容默认关闭并处于模糊状态，需点击才会显示。开启此选项即表示你确认已达到所在司法管辖区观看此类内容的法定年龄。",
                    ),
                )
                H(tr("Your data", "你的数据"))
                P(
                    tr(
                        "Ilay stores your API credentials, tokens, history, and settings only on this device, and talks " +
                            "directly to Reddit. Apart from the optional features below, the only other data it sends is anonymous usage stats and crash reports, " +
                            "to Ilay's own server (Countly): sessions, which screens are used, load times, errors and crashes, " +
                            "app version, OS and the phone's region — no account info, no ad identifiers, nothing that " +
                            "identifies you or what you read. You can turn it off in Settings › About. " +
                            "\"Sign out and delete keys\" in Settings › Account signs you out and deletes your saved keys " +
                            "(AI, Giphy, Azure, DeepL, a Reddit client ID); it leaves your history and settings. Those go when you uninstall " +
                            "Ilay, or one by one: Clear history on the History page, Clear cache and Clear translation " +
                            "cache in Settings. To delete your Reddit account, visit Reddit's settings.",
                        "Ilay 仅在本设备保存你的 API 凭据、令牌、历史记录和设置，并直接与 Reddit 通信。除下述可选功能外，本应用唯一发送的其他数据是发送到 Ilay 自有服务器（Countly）的匿名使用统计和崩溃报告：包括会话、使用的界面、加载耗时、错误与崩溃、应用版本、操作系统和设备地区——不包含任何账户信息、广告标识符，也不会识别你的身份或阅读内容。你可以在“设置 › 关于”中关闭此项。在“设置 › 账户”中点击“退出登录并删除密钥”将退出登录并删除已保存的密钥（AI、Giphy、Azure、DeepL、Reddit 客户端 ID），但保留历史记录和设置。卸载 Ilay 会清除所有本地数据，你也可以逐项清除：在历史记录页面清除历史，在设置中清除缓存和翻译缓存。如需删除 Reddit 账户，请前往 Reddit 设置页面。",
                    ),
                )
                H(tr("Features that send content to other services (optional)", "向其他服务发送内容的功能（可选）"))
                P(
                    tr(
                        "A few features send content to a service other than Reddit. Each is off until you set it up " +
                            "or use it:\n\n" +
                            "• AI summaries, Digest's \"Use AI\" and translation with your AI service send the posts and " +
                            "comments involved to the AI endpoint you configure (OpenAI by default, or your own URL), " +
                            "with your own key. What an AI writes may be inaccurate.\n" +
                            "• Translation with Azure Translator or DeepL sends the text to Microsoft or DeepL, with " +
                            "your own key. Translation by your phone stays on it.\n" +
                            "• Videos you attach to a comment, and anything you attach to a private message, are " +
                            "uploaded to catbox.moe, where anyone with the link can see them; so is a comment's image " +
                            "where the community doesn't allow images.\n" +
                            "• The GIF picker sends your search to Giphy, with your own key.\n\n" +
                            "Your keys are stored securely and never included in backups.",
                        "少数功能会将内容发送到除 Reddit 外的其他服务。这些功能在你主动配置或使用前默认关闭：\n\n" +
                            "• AI 摘要、精选摘要中的“使用 AI”以及使用你的 AI 服务进行翻译时，会将相关帖子和评论发送至你配置的 AI 接口（默认为 OpenAI，或你的自定义地址），并使用你自己的密钥。AI 生成的内容可能存在不准确之处。\n" +
                            "• 使用 Azure 翻译或 DeepL 翻译时，会将文本发送至 Microsoft 或 DeepL，并使用你自己的密钥。使用设备本地翻译时，数据不会离开本设备。\n" +
                            "• 你在评论中附加的视频以及在私信中附加的任何文件都会上传至 catbox.moe，任何拥有链接的人均可查看；当社区不允许图片评论时，评论图片也会以此方式上传。\n" +
                            "• GIF 选择器会使用你自己的密钥将搜索词发送至 Giphy。\n\n" +
                            "你的密钥采用安全存储，绝不包含在备份中。",
                    ),
                )
                H(tr("No warranty", "无担保声明"))
                P(
                    tr(
                        "Ilay is provided \"as is\", without warranty of any kind. You use it at your own risk.",
                        "Ilay 按“原样”提供，不附带任何形式的担保。使用本应用的风险由你自行承担。",
                    ),
                )
            }
        }
    }
}
