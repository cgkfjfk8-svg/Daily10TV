package com.example.daily10tv

import android.content.Context
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class StreakState(
    val currentStreak: Int,
    val bestStreak: Int,
    val completedTodayCount: Int,
    val goalReachedToday: Boolean,
    val dayPackNumber: Int
)

class StreakManager(context: Context) {

    private val prefs = context.getSharedPreferences("daily10_tv_prefs", Context.MODE_PRIVATE)

    fun refreshAndGetState(): StreakState {
        val today = LocalDate.now()
        val todayStr = today.toString()

        val lastActiveStr = prefs.getString(KEY_LAST_ACTIVE_DATE, null)
        val goalDateStr = prefs.getString(KEY_GOAL_REACHED_DATE, null)
        var currentStreak = prefs.getInt(KEY_CURRENT_STREAK, 0)
        var bestStreak = prefs.getInt(KEY_BEST_STREAK, 0)
        var dayPackNumber = prefs.getInt(KEY_DAY_PACK, 1)

        if (lastActiveStr != null && lastActiveStr != todayStr) {
            val lastDate = LocalDate.parse(lastActiveStr)
            val daysGap = ChronoUnit.DAYS.between(lastDate, today)

            val achievedYesterday = (goalDateStr == lastActiveStr)
            if (!achievedYesterday || daysGap > 1) {
                currentStreak = 0
            }

            if (achievedYesterday) {
                dayPackNumber += 1
            }

            prefs.edit()
                .putStringSet(KEY_COMPLETED_TODAY_IDS, emptySet())
                .putInt(KEY_CURRENT_STREAK, currentStreak)
                .putInt(KEY_DAY_PACK, dayPackNumber)
                .apply()
        }

        prefs.edit().putString(KEY_LAST_ACTIVE_DATE, todayStr).apply()

        val completedIds = prefs.getStringSet(KEY_COMPLETED_TODAY_IDS, emptySet()) ?: emptySet()
        val goalReachedToday = goalDateStr == todayStr

        if (currentStreak > bestStreak) {
            bestStreak = currentStreak
            prefs.edit().putInt(KEY_BEST_STREAK, bestStreak).apply()
        }

        return StreakState(
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            completedTodayCount = completedIds.size.coerceAtMost(10),
            goalReachedToday = goalReachedToday,
            dayPackNumber = dayPackNumber
        )
    }

    fun toggleWordCompleted(wordId: Int): StreakState {
        val todayStr = LocalDate.now().toString()
        val currentSet = (prefs.getStringSet(KEY_COMPLETED_TODAY_IDS, emptySet()) ?: emptySet()).toMutableSet()
        val idStr = wordId.toString()

        if (currentSet.contains(idStr)) {
            currentSet.remove(idStr)
        } else {
            currentSet.add(idStr)
        }

        prefs.edit().putStringSet(KEY_COMPLETED_TODAY_IDS, currentSet).apply()

        var currentStreak = prefs.getInt(KEY_CURRENT_STREAK, 0)
        var bestStreak = prefs.getInt(KEY_BEST_STREAK, 0)
        val goalDateStr = prefs.getString(KEY_GOAL_REACHED_DATE, null)

        if (currentSet.size >= 10 && goalDateStr != todayStr) {
            currentStreak += 1
            if (currentStreak > bestStreak) {
                bestStreak = currentStreak
            }
            prefs.edit()
                .putInt(KEY_CURRENT_STREAK, currentStreak)
                .putInt(KEY_BEST_STREAK, bestStreak)
                .putString(KEY_GOAL_REACHED_DATE, todayStr)
                .apply()
        }

        return refreshAndGetState()
    }

    fun isWordCompletedToday(wordId: Int): Boolean {
        val set = prefs.getStringSet(KEY_COMPLETED_TODAY_IDS, emptySet()) ?: emptySet()
        return set.contains(wordId.toString())
    }

    companion object {
        private const val KEY_LAST_ACTIVE_DATE = "last_active_date"
        private const val KEY_GOAL_REACHED_DATE = "goal_reached_date"
        private const val KEY_CURRENT_STREAK = "current_streak"
        private const val KEY_BEST_STREAK = "best_streak"
        private const val KEY_COMPLETED_TODAY_IDS = "completed_today_ids"
        private const val KEY_DAY_PACK = "day_pack"
    }
}
