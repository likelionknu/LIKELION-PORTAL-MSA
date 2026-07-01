package com.likelionknu.portal.schedule.service

import com.likelionknu.portal.common.auth.AdminAuthorizer
import com.likelionknu.portal.common.exception.BadRequestException
import com.likelionknu.portal.common.exception.ScheduleNotFoundException
import com.likelionknu.portal.common.exception.UserNotFoundException
import com.likelionknu.portal.schedule.data.dto.request.ScheduleCreateRequest
import com.likelionknu.portal.schedule.data.dto.request.ScheduleUpdateRequest
import com.likelionknu.portal.schedule.data.dto.response.ScheduleResponse
import com.likelionknu.portal.notification.data.enums.NotificationType
import com.likelionknu.portal.notification.service.NotificationService
import com.likelionknu.portal.schedule.data.entity.Schedule
import com.likelionknu.portal.schedule.data.repository.ScheduleRepository
import com.likelionknu.portal.user.data.repository.PortalUserRepository
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@Service
class ScheduleService(
    private val scheduleRepository: ScheduleRepository,
    private val portalUserRepository: PortalUserRepository,
    private val adminAuthorizer: AdminAuthorizer,
    private val notificationService: NotificationService,
) {

    @Transactional
    fun create(email: String, request: ScheduleCreateRequest): ScheduleResponse {
        adminAuthorizer.requireAdmin(email)
        validatePeriod(request.startAt, request.endAt)
        val createdBy = portalUserRepository.findByAuthEmail(email)
            .orElseThrow { UserNotFoundException() }

        val schedule = Schedule(
            title = request.title,
            startAt = request.startAt,
            endAt = request.endAt,
            isAllDay = request.isAllDay,
            location = request.location,
            category = request.category,
            description = request.description,
            createdBy = createdBy,
        )
        val saved = scheduleRepository.save(schedule)

        // 일정 알림은 마이페이지 알림 설정에 없어 발송 제외 (공지/프로젝트만 발송)
        // notificationService.fanOut(
        //     type = NotificationType.SYSTEM,
        //     title = "새 일정이 등록되었어요",
        //     body = saved.title,
        //     actionLabel = "보러가기",
        //     actionHref = "/calendar",
        //     excludeUserId = null,
        // )
        return ScheduleResponse.from(saved)
    }

    @Transactional
    fun update(email: String, scheduleId: Long, request: ScheduleUpdateRequest): ScheduleResponse {
        adminAuthorizer.requireAdmin(email)
        validatePeriod(request.startAt, request.endAt)
        val schedule = findSchedule(scheduleId)

        schedule.title = request.title
        schedule.startAt = request.startAt
        schedule.endAt = request.endAt
        schedule.isAllDay = request.isAllDay
        schedule.location = request.location
        schedule.category = request.category
        schedule.description = request.description
        return ScheduleResponse.from(schedule)
    }

    @Transactional
    fun delete(email: String, scheduleId: Long) {
        adminAuthorizer.requireAdmin(email)
        val schedule = findSchedule(scheduleId)
        scheduleRepository.delete(schedule)
    }

    @Transactional(readOnly = true)
    fun getDetail(email: String, scheduleId: Long): ScheduleResponse {
        adminAuthorizer.requireAdmin(email)
        return ScheduleResponse.from(findSchedule(scheduleId))
    }

    @Transactional(readOnly = true)
    fun getSchedules(start: LocalDate?, end: LocalDate?): List<ScheduleResponse> {
        val schedules = if (start != null && end != null) {
            // 달력: 해당 기간과 겹치는 일정
            scheduleRepository.findAllInRange(start.atStartOfDay(), end.atTime(LocalTime.MAX))
        } else {
            scheduleRepository.findAll(Sort.by(Sort.Direction.ASC, "startAt"))
        }
        return schedules.map { ScheduleResponse.from(it) }
    }

    private fun findSchedule(scheduleId: Long): Schedule =
        scheduleRepository.findById(scheduleId)
            .orElseThrow { ScheduleNotFoundException() }

    private fun validatePeriod(startAt: LocalDateTime, endAt: LocalDateTime?) {
        if (endAt != null && endAt.isBefore(startAt)) {
            throw BadRequestException("종료 일시는 시작 일시보다 빠를 수 없습니다.")
        }
    }
}
