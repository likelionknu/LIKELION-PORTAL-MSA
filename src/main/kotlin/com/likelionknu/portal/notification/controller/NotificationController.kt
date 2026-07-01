package com.likelionknu.portal.notification.controller

import com.likelionknu.portal.common.response.ApiResponse
import com.likelionknu.portal.notification.data.dto.request.NotificationCreateRequest
import com.likelionknu.portal.notification.data.dto.response.NotificationListResponse
import com.likelionknu.portal.notification.data.dto.response.NotificationResponse
import com.likelionknu.portal.notification.service.NotificationService
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/notifications")
class NotificationController(
    private val notificationService: NotificationService,
) {

    @GetMapping
    fun getNotifications(
        @RequestHeader("X-User-Email") email: String,
    ): ApiResponse<NotificationListResponse> {
        return ApiResponse.ok(notificationService.getNotifications(email))
    }

    @PostMapping("/{id}/read")
    fun markAsRead(
        @RequestHeader("X-User-Email") email: String,
        @PathVariable id: Long,
    ): ApiResponse<Unit?> {
        notificationService.markAsRead(email, id)
        return ApiResponse.ok<Unit?>(null)
    }

    @PostMapping("/read")
    fun markAllAsRead(
        @RequestHeader("X-User-Email") email: String,
    ): ApiResponse<Unit?> {
        notificationService.markAllAsRead(email)
        return ApiResponse.ok<Unit?>(null)
    }

    /** 서비스 간 알림 적재 (E-Campus 등이 호출). 유저 헤더 없음. */
    @PostMapping
    fun create(
        @Valid @RequestBody request: NotificationCreateRequest,
    ): ApiResponse<NotificationResponse> {
        return ApiResponse.ok(notificationService.create(request))
    }
}
