package ar.edu.unq.pelotear.utils

import ar.edu.unq.pelotear.controller.DTOs.ShiftDTO
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.*

fun generateShiftsWithDates(openingTime: String, closingTime: String): List<ShiftDTO> {
    val shifts = mutableListOf<String>()
    var currentTime = LocalDate.now().atTime(LocalTime.parse(openingTime))
    val closeTime = if (LocalTime.parse(openingTime).isAfter(LocalTime.parse(closingTime))) {
        LocalDate.now().plusDays(1).atTime(LocalTime.parse(closingTime))
    } else {
        LocalDate.now().atTime(LocalTime.parse(closingTime))
    }

    while (currentTime.isBefore(closeTime)) {
        shifts.add(currentTime.toLocalTime().toString())
        currentTime = currentTime.plusHours(1)
    }

    val today = LocalDate.now()
    val shiftsPerDay = mutableListOf<ShiftDTO>()

    for (i in 0..6) {
        val date = Date
            .from(today.plusDays(i.toLong()).atStartOfDay(ZoneId.systemDefault()).toInstant())
            .time

        shiftsPerDay.add(ShiftDTO(date, if (i == 0) {
            val todayShifts = shifts.filter { LocalTime.parse(it).isAfter(LocalTime.now())}
            orderShiftsMinToMax(todayShifts)
        } else {
            orderShiftsMinToMax(shifts)
        }))
    }
    return shiftsPerDay
}

fun orderShiftsMinToMax(shifts: List<String>): List<String> {
    return shifts.map { it.replace(":", "").toInt() }
        .sorted()
        .map {
            val timeStr = it.toString().padStart(4, '0')
            "${timeStr.substring(0, 2)}:${timeStr.substring(2)}"
        }
}

fun subtractShifts(list1: List<ShiftDTO>, list2: List<ShiftDTO>): List<ShiftDTO> {
    val map2 = list2.associateBy({ it.date }, { it.shifts })

    return list1.map { shiftDTO1 ->
        val shifts2 = map2[shiftDTO1.date] ?: emptyList()

        val remainingShifts = if (shifts2.isEmpty()) {
            shiftDTO1.shifts
        } else {
            shiftDTO1.shifts.filterNot { it in shifts2 }
        }

        ShiftDTO(shiftDTO1.date, remainingShifts)
    }.filter { it.shifts.isNotEmpty() }

}

