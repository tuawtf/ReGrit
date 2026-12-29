/*
 * Copyright (C) 2026  Shubham Gorai
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.shub39.grit.shared.ui.habit

import com.shub39.grit.core.habits.HabitTimeOfDay
import com.shub39.grit.core.habits.HabitWithAnalytics
import com.shub39.grit.core.now
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

fun currentHabitTimeOfDay(): HabitTimeOfDay =
    when (LocalDateTime.now().hour) {
        in 5..11 -> HabitTimeOfDay.MORNING
        in 12..17 -> HabitTimeOfDay.AFTERNOON
        else -> HabitTimeOfDay.EVENING
    }

fun List<HabitWithAnalytics>.filterByCategory(categoryId: Long?): List<HabitWithAnalytics> =
    if (categoryId == null) this else filter { it.habit.categoryId == categoryId }

fun List<HabitWithAnalytics>.filterBy(habitFilter: HabitFilter): List<HabitWithAnalytics> =
    when (habitFilter) {
        HabitFilter.CurrentTime -> {
            val today = LocalDate.now().dayOfWeek
            val currentTime = currentHabitTimeOfDay()
            filter {
                    today in it.habit.days &&
                        (it.habit.timeOfDay == currentTime ||
                            it.habit.timeOfDay == HabitTimeOfDay.ANYTIME)
                }
                .sortedBy { if (it.habit.timeOfDay == currentTime) 0 else 1 }
        }
        HabitFilter.All -> this
        HabitFilter.Today -> filter { LocalDate.now().dayOfWeek in it.habit.days }
        is HabitFilter.Category -> filter { it.habit.categoryId == habitFilter.categoryId }
    }

fun daysStartingFrom(start: DayOfWeek): Set<DayOfWeek> {
    val allDays = DayOfWeek.entries
    val startIndex = start.ordinal

    return buildSet {
        for (i in allDays.indices) {
            add(allDays[(startIndex + i) % allDays.size])
        }
    }
}
