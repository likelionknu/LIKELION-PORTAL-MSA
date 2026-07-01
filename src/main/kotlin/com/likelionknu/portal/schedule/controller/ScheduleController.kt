package com.likelionknu.portal.schedule.controller

import com.likelionknu.portal.common.response.ApiResponse
import com.likelionknu.portal.schedule.data.dto.request.ScheduleCreateRequest
import com.likelionknu.portal.schedule.data.dto.request.ScheduleUpdateRequest
import com.likelionknu.portal.schedule.data.dto.response.ScheduleResponse
import com.likelionknu.portal.schedule.service.ScheduleService
import jakarta.validation.Valid
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
@RequestMapping("/v1/schedules")
class ScheduleController(
    private val scheduleService: ScheduleService,
) {

    @GetMapping
    fun getSchedules(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) start: LocalDate?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) end: LocalDate?,
    ): ApiResponse<List<ScheduleResponse>> {
        return ApiResponse.ok(scheduleService.getSchedules(start, end))
    }

    @PostMapping
    fun create(
        @RequestHeader("X-User-Email") email: String,
        @Valid @RequestBody request: ScheduleCreateRequest,
    ): ApiResponse<ScheduleResponse> {
        return ApiResponse.ok(scheduleService.create(email, request))
    }

    @PutMapping("/{id}")
    fun update(
        @RequestHeader("X-User-Email") email: String,
        @PathVariable id: Long,
        @Valid @RequestBody request: ScheduleUpdateRequest,
    ): ApiResponse<ScheduleResponse> {
        return ApiResponse.ok(scheduleService.update(email, id, request))
    }

    @DeleteMapping("/{id}")
    fun delete(
        @RequestHeader("X-User-Email") email: String,
        @PathVariable id: Long,
    ): ApiResponse<Unit?> {
        scheduleService.delete(email, id)
        return ApiResponse.ok<Unit?>(null)
    }

    @GetMapping("/{id}")
    fun getDetail(
        @RequestHeader("X-User-Email") email: String,
        @PathVariable id: Long,
    ): ApiResponse<ScheduleResponse> {
        return ApiResponse.ok(scheduleService.getDetail(email, id))
    }
}
