package ar.edu.unq.pelotear.controller.DTOs

import ar.edu.unq.pelotear.model.Pitch
import ar.edu.unq.pelotear.model.Surface
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.Date

data class PitchDTO(
    val complexId: Long,
    val id: Long,
    val name: String,
    val image: String,
    val playerCapacity: Int,
    val surfaceType: Surface,
    val isIndoor: Boolean,
    val price: Double,
    val shifts: List<ShiftDTO>,
    val extraComments: String
) {
    companion object {
        fun fromModel(pitch: Pitch, shifts: List<ShiftDTO>): PitchDTO {
            return PitchDTO(
                complexId = pitch.complex!!.id!!,
                id = pitch.id!!,
                name = pitch.name,
                image = pitch.image,
                playerCapacity = pitch.playerCapacity,
                surfaceType = pitch.surfaceType,
                isIndoor = pitch.isIndoor,
                price = pitch.price,
                shifts = shifts,
                extraComments = pitch.extraComments
            )
        }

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
    }}