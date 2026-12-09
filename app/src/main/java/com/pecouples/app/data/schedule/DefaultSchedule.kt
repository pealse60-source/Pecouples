package com.pecouples.app.data.schedule

import com.pecouples.app.data.local.entity.Subject

/**
 * The default study schedule used by the "Загрузить расписание по умолчанию"
 * action.
 *
 * Lessons that alternate between weeks are represented by two separate
 * records: one marked [Subject.isOddWeek] (upper row in the timetable) and one
 * marked [Subject.isEvenWeek] (lower row).
 *
 * Lessons for one group only are marked with [Subject.subgroup] 1 or 2;
 * common lessons use 0.
 */
object DefaultSchedule {

    val subjects: List<Subject> = listOf(
        // Monday
        everyWeek(
            day = 1,
            pair = 1,
            name = "Физ-ра",
            room = "с/3",
            first = "08:35-09:20",
            second = "09:25-10:10"
        ),
        everyWeek(1, 2, "Англ. яз", "23/19", "10:20-11:05", "11:10-11:55"),
        everyWeek(1, 3, "ОБЗР", "12", "12:40-13:25", "13:30-14:15"),

        // Tuesday
        everyWeek(2, 1, "Математика", "18", "08:00-08:45", "08:50-09:35"),
        everyWeek(2, 2, "Биология", "16", "09:45-10:30", "10:35-11:20"),
        everyWeek(2, 3, "Информатика", "5", "12:05-12:50", "12:55-13:40"),

        // Wednesday
        everyWeek(3, 1, "Математика", "18", "08:00-08:45", "08:50-09:35"),
        everyWeek(3, 2, "Русс.яз", "3", "09:45-10:30", "10:35-11:20"),
        everyWeek(3, 3, "Физика", "8", "12:05-12:50", "12:55-13:40"),

        // Thursday
        oddWeek(4, 1, "Информатика", "5", "08:00-08:45", "08:50-09:35"),
        evenWeek(4, 1, "Математика", "10", "08:00-08:45", "08:50-09:35"),
        everyWeek(4, 2, "ОБЗР", "12", "09:45-10:30", "10:35-11:20"),
        everyWeek(4, 3, "Литература", "3", "12:05-12:50", "12:55-13:40"),
        everyWeek(4, 4, "Информатика", "5", "13:50-14:35", "14:40-15:25", subgroup = 1),

        // Friday
        everyWeek(5, 1, "Литература", "3", "08:00-08:45", "08:50-09:35"),
        everyWeek(5, 2, "Математика", "18", "09:45-10:30", "10:35-11:20"),
        oddWeek(5, 3, "Физ-ра", "с/3", "12:05-12:50", "12:55-13:40", subgroup = 1),
        evenWeek(5, 3, "Англ. яз", "23/19", "12:05-12:50", "12:55-13:40", subgroup = 2),

        // Saturday
        everyWeek(6, 1, "Математика", "18", "08:00-08:45", "08:50-09:35"),
        oddWeek(6, 2, "ОБЗР", "12", "09:45-10:30", "10:35-11:20", subgroup = 0),
        evenWeek(6, 2, "Физика", "8", "09:45-10:30", "10:35-11:20", subgroup = 0),
        everyWeek(6, 3, "История", "9", "12:05-12:50", "12:55-13:40")
    )

    private fun everyWeek(
        day: Int,
        pair: Int,
        name: String,
        room: String,
        first: String,
        second: String,
        subgroup: Int = 0
    ) = subject(
        day, pair, name, room, first, second,
        isEvenWeek = true, isOddWeek = true, subgroup = subgroup
    )

    private fun oddWeek(
        day: Int,
        pair: Int,
        name: String,
        room: String,
        first: String,
        second: String,
        subgroup: Int = 0
    ) = subject(
        day, pair, name, room, first, second,
        isEvenWeek = false, isOddWeek = true, subgroup = subgroup
    )

    private fun evenWeek(
        day: Int,
        pair: Int,
        name: String,
        room: String,
        first: String,
        second: String,
        subgroup: Int = 0
    ) = subject(
        day, pair, name, room, first, second,
        isEvenWeek = true, isOddWeek = false, subgroup = subgroup
    )

    private fun subject(
        day: Int,
        pair: Int,
        name: String,
        room: String,
        first: String,
        second: String,
        isEvenWeek: Boolean,
        isOddWeek: Boolean,
        subgroup: Int
    ) = Subject(
        name = name,
        dayOfWeek = day,
        pairNumber = pair,
        lesson1Time = first,
        lesson2Time = second,
        room = room,
        isEvenWeek = isEvenWeek,
        isOddWeek = isOddWeek,
        subgroup = subgroup
    )
}
