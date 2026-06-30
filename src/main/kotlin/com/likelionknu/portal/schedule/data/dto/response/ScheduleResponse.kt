package com.likelionknu.portal.schedule.data.dto.response

import com.likelionknu.portal.schedule.data.entity.Schedule
import com.likelionknu.portal.schedule.data.enums.ScheduleCategory
import java.time.LocalDateTime

data class ScheduleResponse(
    val id: Long,
    val title: String,
    val startAt: LocalDateTime,
    val endAt: LocalDateTime?,
    val isAllDay: Boolean,
    val location: String?,
    val category: ScheduleCategory,
    val description: String?,
    val createdByEmail: String,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
) {
    companion object {
        fun from(schedule: Schedule): ScheduleResponse = ScheduleResponse(
            id = schedule.id,
            title = schedule.title,
            startAt = schedule.startAt,
            endAt = schedule.endAt,
            isAllDay = schedule.isAllDay,
            location = schedule.location,
            category = schedule.category,
            description = schedule.description,
            createdByEmail = schedule.createdBy.authEmail,
            createdAt = schedule.createdAt,
            updatedAt = schedule.updatedAt,
        )
    }
}
