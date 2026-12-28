package com.bennybar.luli_for_reddit.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bennybar.luli_for_reddit.app
import com.bennybar.luli_for_reddit.core.AppIcon
import com.bennybar.luli_for_reddit.core.L10n
import com.bennybar.luli_for_reddit.core.tr
import com.bennybar.luli_for_reddit.feature.settings.pickAppLanguage
import com.bennybar.luli_for_reddit.ui.AppIconPreview
import com.bennybar.luli_for_reddit.nav.LocalNavigator
import com.bennybar.luli_for_reddit.nav.Route
import kotlinx.coroutines.launch

/**
 * The first-run flow: the user signs in through the website. Reddit stopped issuing
 * API keys and is ending them in 2027, so new sign-ins no longer take one, and
 * browsing without an account (an app-only token from a saved Client ID) isn't
 * offered any more: from January 12, 2027 Reddit refuses those. Accounts already
 * signed in with a key, and sessions already browsing without one, keep working
 * until then. The root navigates on its own once a session exists.
 */
@Composable
fun LoginScreen() {
    val nav = LocalNavigator.current
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Website-session login (no API key): a Reddit login page inside Ilay,
    // which stores the session itself. Its caveat is shown in the panel.
    fun webLogin() {
        nav.push(Route.WebLogin())
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(cs.surface)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 32.dp),
    ) {
        // Brand + quick language switch
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            AppIconPreview(AppIcon.parse(app.settings.value.appIcon), 72.dp)
            TextButton(onClick = { scope.launch { pickAppLanguage(context) } }) {
                Icon(Icons.Rounded.Language, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(L10n.language.displayLabel)
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("Ilay for Reddit", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold))
        Spacer(Modifier.height(8.dp))
        Text(
            tr("Sign in with your Reddit account.", "使用你的 Reddit 账号登录。"),
            style = MaterialTheme.typography.bodyMedium,
            color = cs.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))

        BloomCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text(tr("Sign in on reddit.com", "在 reddit.com 登录"), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    tr(
                        "Reddit's own sign-in page opens inside Ilay. No API key needed, and your password " +
                            "goes only to Reddit.",
                        "将在 Ilay 内打开 Reddit 官方登录页面。无需 API 密钥，你的密码只会发送给 Reddit。",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    tr(
                        "This uses the website rather than Reddit's official API. It can stop working if Reddit " +
                            "changes its site, and Reddit could treat it as against its usage policy.",
                        "此方式使用网页端而非 Reddit 官方 API。如果 Reddit 更改网站结构，可能会失效，且 Reddit 可能将其视为违反使用政策。",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = ::webLogin,
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp),
        ) {
            Icon(Icons.AutoMirrored.Rounded.Login, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(tr("Sign in with Reddit", "使用 Reddit 登录"), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
