package com.likelionknu.portal.notification.service

import com.likelionknu.portal.common.exception.NotificationNotFoundException
import com.likelionknu.portal.common.exception.UserNotFoundException
import com.likelionknu.portal.notification.data.dto.request.NotificationCreateRequest
import com.likelionknu.portal.notification.data.dto.response.NotificationListResponse
import com.likelionknu.portal.notification.data.dto.response.NotificationResponse
import com.likelionknu.portal.notification.data.entity.Notification
import com.likelionknu.portal.notification.data.repository.NotificationRepository
import com.likelionknu.portal.user.data.repository.PortalUserRepository
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class NotificationService(
    private val notificationRepository: NotificationRepository,
    private val portalUserRepository: PortalUserRepository,
) {

    @Transactional(readOnly = true)
    fun getNotifications(email: String): NotificationListResponse {
        val user = portalUserRepository.findByAuthEmail(email)
            .orElseThrow { UserNotFoundException() }

        val notifications = notificationRepository
            .findAllByUserIdOrderByCreatedAtDesc(user.id, Pageable.unpaged())
            .content
        val unreadCount = notificationRepository.countByUserIdAndReadFalse(user.id)

        return NotificationListResponse(
            unreadCount = unreadCount,
            notifications = notifications.map { NotificationResponse.from(it) },
        )
    }

    @Transactional
    fun markAsRead(email: String, notificationId: Long) {
        val user = portalUserRepository.findByAuthEmail(email)
            .orElseThrow { UserNotFoundException() }
        val notification = notificationRepository.findById(notificationId)
            .orElseThrow { NotificationNotFoundException() }
        // 남의 알림은 없는 것으로 취급한다.
        if (notification.user.id != user.id) {
            throw NotificationNotFoundException()
        }

        if (!notification.read) {
            notification.read = true
            notification.readAt = LocalDateTime.now()
        }
    }

    @Transactional
    fun markAllAsRead(email: String) {
        val user = portalUserRepository.findByAuthEmail(email)
            .orElseThrow { UserNotFoundException() }

        val now = LocalDateTime.now()
        notificationRepository.findAllByUserIdAndReadFalseOrderByCreatedAtDesc(user.id)
            .forEach {
                it.read = true
                it.readAt = now
            }
    }

    /**
     * 서비스 간 알림 적재. (source_service, source_id)로 멱등 처리한다.
     * TODO: 호출자 인증(내부 전용/공유 시크릿) 필요 — 현재는 열려 있음.
     */
    @Transactional
    fun create(request: NotificationCreateRequest): NotificationResponse {
        val user = portalUserRepository.findByAuthEmail(request.email)
            .orElseThrow { UserNotFoundException() }

        // 동일 (source_service, source_id) 재전송 시 중복 생성하지 않는다.
        if (request.sourceService != null && request.sourceId != null) {
            val existing = notificationRepository
                .findBySourceServiceAndSourceId(request.sourceService, request.sourceId)
            if (existing.isPresent) {
                return NotificationResponse.from(existing.get())
            }
        }

        val notification = notificationRepository.save(
            Notification(
                user = user,
                type = request.type,
                title = request.title,
                body = request.body,
                actionLabel = request.actionLabel,
                actionHref = request.actionHref,
                sourceService = request.sourceService,
                sourceId = request.sourceId,
            )
        )
        return NotificationResponse.from(notification)
    }
}
