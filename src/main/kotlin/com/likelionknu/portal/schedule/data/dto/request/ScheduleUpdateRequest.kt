package com.likelionknu.portal.schedule.data.dto.request

import com.likelionknu.portal.schedule.data.enums.ScheduleCategory
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

data class ScheduleUpdateRequest(
    @field:NotBlank(message = "제목은 필수입니다.")
    @field:Size(max = 255, message = "제목은 255자 이하여야 합니다.")
    val title: String,

    @field:NotNull(message = "시작 일시는 필수입니다.")
    val startAt: LocalDateTime,

    val endAt: LocalDateTime? = null,

    val isAllDay: Boolean = false,

    @field:Size(max = 255, message = "장소는 255자 이하여야 합니다.")
    val location: String? = null,

    @field:NotNull(message = "카테고리는 필수입니다.")
    val category: ScheduleCategory,

    val description: String? = null,
)
