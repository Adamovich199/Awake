package app.dayglass.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import app.dayglass.data.model.AppCategory
import app.dayglass.data.model.AppUsageEntry
import app.dayglass.data.model.CategoryBreakdown
import app.dayglass.data.model.DailyReport
import app.dayglass.data.model.RhythmArchetype
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

class DayglassDatabase(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_REPORTS (
                date TEXT PRIMARY KEY,
                total_minutes INTEGER NOT NULL,
                goal_minutes INTEGER NOT NULL,
                focus_score INTEGER NOT NULL,
                archetype TEXT NOT NULL,
                unlock_count INTEGER NOT NULL,
                session_count INTEGER NOT NULL,
                longest_break_minutes INTEGER NOT NULL,
                first_active_minute INTEGER,
                peak_hour INTEGER NOT NULL,
                delta_minutes INTEGER,
                streak_days INTEGER NOT NULL,
                hourly_json TEXT NOT NULL,
                categories_json TEXT NOT NULL,
                top_apps_json TEXT NOT NULL,
                headline TEXT NOT NULL,
                narrative TEXT NOT NULL,
                tip TEXT NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_REPORTS")
        onCreate(db)
    }

    fun upsertReport(report: DailyReport) {
        val hourlyJson = JSONArray(report.hourlyMinutes).toString()
        val categoriesJson = JSONArray().apply {
            report.categories.forEach {
                put(
                    JSONObject()
                        .put("category", it.category.name)
                        .put("minutes", it.durationMinutes)
                        .put("percentage", it.percentage)
                )
            }
        }.toString()
        val topAppsJson = JSONArray().apply {
            report.topApps.forEach {
                put(
                    JSONObject()
                        .put("packageName", it.packageName)
                        .put("appName", it.appName)
                        .put("category", it.category.name)
                        .put("durationMillis", it.durationMillis)
                        .put("sessionCount", it.sessionCount)
                        .put("lastUsedMillis", it.lastUsedMillis)
                        .put("dailyLimitMinutes", it.dailyLimitMinutes ?: JSONObject.NULL)
                )
            }
        }.toString()

        val values = ContentValues().apply {
            put("date", report.date.toString())
            put("total_minutes", report.totalMinutes)
            put("goal_minutes", report.dailyGoalMinutes)
            put("focus_score", report.focusScore)
            put("archetype", report.archetype.name)
            put("unlock_count", report.unlockCount)
            put("session_count", report.sessionCount)
            put("longest_break_minutes", report.longestBreakMinutes)
            if (report.firstActiveMinuteOfDay != null) {
                put("first_active_minute", report.firstActiveMinuteOfDay)
            } else {
                putNull("first_active_minute")
            }
            put("peak_hour", report.peakHour)
            if (report.deltaFromPreviousMinutes != null) {
                put("delta_minutes", report.deltaFromPreviousMinutes)
            } else {
                putNull("delta_minutes")
            }
            put("streak_days", report.streakDaysUnderGoal)
            put("hourly_json", hourlyJson)
            put("categories_json", categoriesJson)
            put("top_apps_json", topAppsJson)
            put("headline", report.headline)
            put("narrative", report.narrative)
            put("tip", report.tip)
            put("updated_at", System.currentTimeMillis())
        }

        writableDatabase.insertWithOnConflict(
            TABLE_REPORTS,
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun getRecentReports(limit: Int = 14): List<DailyReport> {
        val list = mutableListOf<DailyReport>()
        readableDatabase.query(
            TABLE_REPORTS,
            null,
            null,
            null,
            null,
            null,
            "date DESC",
            limit.toString()
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val hourlyArr = JSONArray(cursor.getString(cursor.getColumnIndexOrThrow("hourly_json")))
                val hourly = List(24) { idx -> hourlyArr.optInt(idx, 0) }

                val catArr = JSONArray(cursor.getString(cursor.getColumnIndexOrThrow("categories_json")))
                val categories = buildList {
                    for (i in 0 until catArr.length()) {
                        val obj = catArr.getJSONObject(i)
                        val cat = runCatching {
                            AppCategory.valueOf(obj.getString("category"))
                        }.getOrDefault(AppCategory.OTHER)
                        add(
                            CategoryBreakdown(
                                category = cat,
                                durationMinutes = obj.optInt("minutes", 0),
                                percentage = obj.optInt("percentage", 0)
                            )
                        )
                    }
                }

                val appArr = JSONArray(cursor.getString(cursor.getColumnIndexOrThrow("top_apps_json")))
                val topApps = buildList {
                    for (i in 0 until appArr.length()) {
                        val obj = appArr.getJSONObject(i)
                        val cat = runCatching {
                            AppCategory.valueOf(obj.getString("category"))
                        }.getOrDefault(AppCategory.OTHER)
                        val limitMin = if (obj.isNull("dailyLimitMinutes")) null else obj.optInt("dailyLimitMinutes")
                        add(
                            AppUsageEntry(
                                packageName = obj.getString("packageName"),
                                appName = obj.getString("appName"),
                                category = cat,
                                durationMillis = obj.optLong("durationMillis", 0L),
                                sessionCount = obj.optInt("sessionCount", 0),
                                lastUsedMillis = obj.optLong("lastUsedMillis", 0L),
                                dailyLimitMinutes = limitMin
                            )
                        )
                    }
                }

                val firstActiveIdx = cursor.getColumnIndexOrThrow("first_active_minute")
                val deltaIdx = cursor.getColumnIndexOrThrow("delta_minutes")
                val archetypeName = cursor.getString(cursor.getColumnIndexOrThrow("archetype"))
                val archetype = runCatching {
                    RhythmArchetype.valueOf(archetypeName)
                }.getOrDefault(RhythmArchetype.GENTLE_PAUSE)

                list.add(
                    DailyReport(
                        date = LocalDate.parse(cursor.getString(cursor.getColumnIndexOrThrow("date"))),
                        totalMinutes = cursor.getInt(cursor.getColumnIndexOrThrow("total_minutes")),
                        dailyGoalMinutes = cursor.getInt(cursor.getColumnIndexOrThrow("goal_minutes")),
                        focusScore = cursor.getInt(cursor.getColumnIndexOrThrow("focus_score")),
                        archetype = archetype,
                        unlockCount = cursor.getInt(cursor.getColumnIndexOrThrow("unlock_count")),
                        sessionCount = cursor.getInt(cursor.getColumnIndexOrThrow("session_count")),
                        longestBreakMinutes = cursor.getInt(cursor.getColumnIndexOrThrow("longest_break_minutes")),
                        firstActiveMinuteOfDay = if (cursor.isNull(firstActiveIdx)) null else cursor.getInt(firstActiveIdx),
                        peakHour = cursor.getInt(cursor.getColumnIndexOrThrow("peak_hour")),
                        deltaFromPreviousMinutes = if (cursor.isNull(deltaIdx)) null else cursor.getInt(deltaIdx),
                        streakDaysUnderGoal = cursor.getInt(cursor.getColumnIndexOrThrow("streak_days")),
                        hourlyMinutes = hourly,
                        categories = categories,
                        topApps = topApps,
                        headline = cursor.getString(cursor.getColumnIndexOrThrow("headline")),
                        narrative = cursor.getString(cursor.getColumnIndexOrThrow("narrative")),
                        tip = cursor.getString(cursor.getColumnIndexOrThrow("tip"))
                    )
                )
            }
        }
        return list
    }

    fun getReport(date: LocalDate): DailyReport? {
        return getRecentReports(limit = 60).firstOrNull { it.date == date }
    }

    fun computeStreakUnderGoal(today: LocalDate, todayTotalMinutes: Int, goalMinutes: Int): Int {
        var streak = if (todayTotalMinutes <= goalMinutes) 1 else 0
        val pastByDate = getRecentReports(limit = 60).associateBy { it.date }
        var cursor = today.minusDays(1)
        while (true) {
            val report = pastByDate[cursor] ?: break
            if (report.totalMinutes <= report.dailyGoalMinutes) {
                streak++
                cursor = cursor.minusDays(1)
            } else {
                break
            }
        }
        return streak
    }

    companion object {
        private const val DB_NAME = "dayglass.db"
        private const val DB_VERSION = 1
        private const val TABLE_REPORTS = "daily_reports"
    }
}
