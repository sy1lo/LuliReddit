package com.bennybar.luli_for_reddit.core

import android.app.LocaleManager
import android.content.Context
import android.content.res.Resources
import android.os.LocaleList
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.bennybar.luli_for_reddit.core.i18n.ZhStrings
import java.util.Locale

/** Supported app UI languages. Persisted by [tag] in prefs (`appLanguage`). */
enum class AppLanguage(val tag: String, val nativeLabel: String) {
    SYSTEM("system", "Follow system"),
    ENGLISH("en", "English"),
    CHINESE_SIMPLIFIED("zh-CN", "简体中文");

    val displayLabel: String
        get() = when (this) {
            SYSTEM -> tr("Follow system", "跟随系统")
            ENGLISH -> "English"
            CHINESE_SIMPLIFIED -> "简体中文"
        }

    companion object {
        fun parse(tag: String?): AppLanguage = when (tag?.lowercase()) {
            "en" -> ENGLISH
            "zh", "zh-cn", "zh-hans", "zh-hans-cn" -> CHINESE_SIMPLIFIED
            else -> SYSTEM
        }

        fun fromLocaleTag(tag: String?): AppLanguage {
            val clean = tag?.trim().orEmpty()
            if (clean.isEmpty()) return SYSTEM
            return when {
                clean.startsWith("zh", ignoreCase = true) -> CHINESE_SIMPLIFIED
                clean.startsWith("en", ignoreCase = true) -> ENGLISH
                else -> SYSTEM
            }
        }
    }
}

/**
 * Lightweight reactive localization layer.
 * - Keeps English strings as lookup keys so English mode is zero-cost and regression-free.
 * - Backs [isZh] with Compose state so switching languages updates every screen immediately.
 * - Syncs with Android 13+'s [LocaleManager] so `res/values-zh-rCN` and system per-app language
 *   settings stay consistent.
 */
object L10n {
    var language by mutableStateOf(AppLanguage.SYSTEM)
        private set

    var isZh by mutableStateOf(false)
        private set

    private var initialSystemLocale: Locale = Locale.getDefault()

    private fun systemLocale(): Locale = runCatching {
        val sys = Resources.getSystem().configuration.locales
        if (!sys.isEmpty) sys[0] else initialSystemLocale
    }.getOrDefault(initialSystemLocale)

    private fun resolvedLocale(lang: AppLanguage): Locale = when (lang) {
        AppLanguage.SYSTEM -> systemLocale()
        AppLanguage.ENGLISH -> Locale.ENGLISH
        AppLanguage.CHINESE_SIMPLIFIED -> Locale.SIMPLIFIED_CHINESE
    }

    fun init(context: Context, prefTag: String?) {
        initialSystemLocale = systemLocale()
        val lm = context.getSystemService(LocaleManager::class.java)
        val osLocales = runCatching { lm?.applicationLocales }.getOrNull()
        val lang = when {
            osLocales != null && !osLocales.isEmpty -> AppLanguage.fromLocaleTag(osLocales.toLanguageTags())
            !prefTag.isNullOrBlank() && prefTag != AppLanguage.SYSTEM.tag -> AppLanguage.parse(prefTag)
            else -> AppLanguage.SYSTEM
        }
        val locale = resolvedLocale(lang)
        language = lang
        isZh = locale.language.equals("zh", ignoreCase = true)
        Locale.setDefault(locale)
    }

    fun apply(context: Context, lang: AppLanguage) {
        val locale = resolvedLocale(lang)
        language = lang
        isZh = locale.language.equals("zh", ignoreCase = true)
        Locale.setDefault(locale)
        runCatching {
            val lm = context.getSystemService(LocaleManager::class.java)
            lm?.applicationLocales = when (lang) {
                AppLanguage.SYSTEM -> LocaleList.getEmptyLocaleList()
                AppLanguage.ENGLISH -> LocaleList.forLanguageTags("en")
                AppLanguage.CHINESE_SIMPLIFIED -> LocaleList.forLanguageTags("zh-CN")
            }
        }
    }

    fun syncFromSystem(context: Context) {
        val lm = context.getSystemService(LocaleManager::class.java)
        val osLocales = runCatching { lm?.applicationLocales }.getOrNull()
        val lang = if (osLocales != null && !osLocales.isEmpty) {
            AppLanguage.fromLocaleTag(osLocales.toLanguageTags())
        } else if (language == AppLanguage.SYSTEM) {
            AppLanguage.SYSTEM
        } else {
            language
        }
        val locale = resolvedLocale(lang)
        language = lang
        isZh = locale.language.equals("zh", ignoreCase = true)
        Locale.setDefault(locale)
    }

    fun tr(en: String): String = if (isZh) ZhStrings.MAP[en] ?: en else en

    fun tr(en: String, zh: String): String = if (isZh) zh else en
}

/** Translate a static UI string using the dictionary in [ZhStrings.MAP]. */
fun tr(en: String): String = L10n.tr(en)

/** Return [zh] when the app is in Simplified Chinese, otherwise [en]. */
fun tr(en: String, zh: String): String = L10n.tr(en, zh)
