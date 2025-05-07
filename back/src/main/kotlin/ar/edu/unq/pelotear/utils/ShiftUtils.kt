package ar.edu.unq.pelotear.utils

import ar.edu.unq.pelotear.controller.DTOs.ShiftDTO
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.*

fun generateShiftsWithDates(openingTime: LocalTime, closingTime: LocalTime): List<ShiftDTO> {
    val shifts = mutableListOf<String>()
    var currentTime = openingTime

    while (currentTime.isBefore(closingTime)) {
        shifts.add(currentTime.toString())
        currentTime = currentTime.plusHours(1)
    }

    val today = LocalDate.now()
    val shiftsPerDay = mutableListOf<ShiftDTO>()

    for (i in 0..6) {
        val date = Date
            .from(today.plusDays(i.toLong()).atStartOfDay(ZoneId.systemDefault()).toInstant())
            .time

        shiftsPerDay.add(ShiftDTO(date, shifts))
    }
    return shiftsPerDay
}
