package app.dayglass.data.usage

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import app.dayglass.data.model.AppCategory

object AppCategoryResolver {

    private val packageHints: Map<String, AppCategory> = mapOf(
        // Social
        "com.instagram.android" to AppCategory.SOCIAL,
        "com.zhiliaoapp.musically" to AppCategory.SOCIAL,
        "com.ss.android.ugc.trill" to AppCategory.SOCIAL,
        "com.twitter.android" to AppCategory.SOCIAL,
        "com.facebook.katana" to AppCategory.SOCIAL,
        "com.snapchat.android" to AppCategory.SOCIAL,
        "com.reddit.frontpage" to AppCategory.SOCIAL,
        "com.linkedin.android" to AppCategory.SOCIAL,
        "com.pinterest" to AppCategory.SOCIAL,
        "com.threads.android" to AppCategory.SOCIAL,
        // Video & Media
        "com.google.android.youtube" to AppCategory.VIDEO,
        "com.netflix.mediaclient" to AppCategory.VIDEO,
        "com.spotify.music" to AppCategory.VIDEO,
        "tv.twitch.android.app" to AppCategory.VIDEO,
        "com.disney.disneyplus" to AppCategory.VIDEO,
        "com.amazon.avod.thirdpartyclient" to AppCategory.VIDEO,
        // Messaging
        "com.whatsapp" to AppCategory.MESSAGING,
        "com.whatsapp.w4b" to AppCategory.MESSAGING,
        "org.telegram.messenger" to AppCategory.MESSAGING,
        "com.facebook.orca" to AppCategory.MESSAGING,
        "com.discord" to AppCategory.MESSAGING,
        "com.google.android.apps.messaging" to AppCategory.MESSAGING,
        "org.thoughtcrime.securesms" to AppCategory.MESSAGING,
        // Productivity
        "notion.id" to AppCategory.PRODUCTIVITY,
        "com.slack" to AppCategory.PRODUCTIVITY,
        "com.google.android.gm" to AppCategory.PRODUCTIVITY,
        "com.google.android.apps.docs" to AppCategory.PRODUCTIVITY,
        "com.google.android.calendar" to AppCategory.PRODUCTIVITY,
        "com.microsoft.teams" to AppCategory.PRODUCTIVITY,
        "md.obsidian" to AppCategory.PRODUCTIVITY,
        "com.todoist" to AppCategory.PRODUCTIVITY,
        // Reading
        "com.amazon.kindle" to AppCategory.READING,
        "com.medium.reader" to AppCategory.READING,
        "com.google.android.apps.magazines" to AppCategory.READING,
        "com.substack.app" to AppCategory.READING
    )

    fun resolveCategory(packageManager: PackageManager, packageName: String): AppCategory {
        packageHints[packageName]?.let { return it }

        val lower = packageName.lowercase()
        when {
            lower.contains("game") || lower.contains("clash") || lower.contains("roblox") -> {
                return AppCategory.GAMES
            }
            lower.contains("mail") || lower.contains("docs") || lower.contains("notes") || lower.contains("calendar") -> {
                return AppCategory.PRODUCTIVITY
            }
        }

        return try {
            val info = packageManager.getApplicationInfo(packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                mapAndroidCategory(info.category)
            } else {
                AppCategory.OTHER
            }
        } catch (_: PackageManager.NameNotFoundException) {
            AppCategory.OTHER
        }
    }

    private fun mapAndroidCategory(category: Int): AppCategory {
        return when (category) {
            ApplicationInfo.CATEGORY_SOCIAL -> AppCategory.SOCIAL
            ApplicationInfo.CATEGORY_VIDEO,
            ApplicationInfo.CATEGORY_AUDIO,
            ApplicationInfo.CATEGORY_IMAGE -> AppCategory.VIDEO
            ApplicationInfo.CATEGORY_GAME -> AppCategory.GAMES
            ApplicationInfo.CATEGORY_PRODUCTIVITY -> AppCategory.PRODUCTIVITY
            ApplicationInfo.CATEGORY_NEWS -> AppCategory.READING
            ApplicationInfo.CATEGORY_MAPS,
            ApplicationInfo.CATEGORY_ACCESSIBILITY -> AppCategory.UTILITIES
            else -> AppCategory.OTHER
        }
    }

    fun resolveAppLabel(packageManager: PackageManager, packageName: String): String {
        return try {
            val info = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(info).toString()
        } catch (_: PackageManager.NameNotFoundException) {
            packageName.substringAfterLast('.').replaceFirstChar { it.uppercase() }
        }
    }
}
