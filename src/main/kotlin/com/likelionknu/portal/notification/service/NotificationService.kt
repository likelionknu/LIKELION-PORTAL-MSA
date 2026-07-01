package com.likelionknu.portal.notification.service

import com.likelionknu.portal.common.exception.NotificationNotFoundException
import com.likelionknu.portal.common.exception.UserNotFoundException
import com.likelionknu.portal.notification.data.dto.request.NotificationCreateRequest
import com.likelionknu.portal.notification.data.dto.response.NotificationListResponse
import com.likelionknu.portal.notification.data.dto.response.NotificationResponse
import com.likelionknu.portal.notification.data.entity.Notification
import com.likelionknu.portal.notification.data.enums.NotificationType
import com.likelionknu.portal.notification.data.repository.NotificationRepository
import com.likelionknu.portal.setting.data.entity.UserSetting
import com.likelionknu.portal.setting.data.repository.UserSettingRepository
import com.likelionknu.portal.user.data.repository.PortalUserRepository
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class NotificationService(
    private val notificationRepository: NotificationRepository,
    private val portalUserRepository: PortalUserRepository,
    private val userSettingRepository: UserSettingRepository,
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
     * portal 내부 이벤트(공지/프로젝트 등)를 전체 유저에게 알림으로 뿌린다(fan-out).
     * 각 유저의 알림 설정(user_setting)을 존중하고, 이벤트를 일으킨 본인은 제외한다.
     * source_service/source_id는 비운다 — 유니크 제약 때문에 다중 유저 적재가 막히기 때문.
     */
    @Transactional
    fun fanOut(
        type: NotificationType,
        title: String,
        body: String?,
        actionLabel: String?,
        actionHref: String?,
        excludeUserId: Long?,
    ) {
        val settingsByUserId = userSettingRepository.findAll().associateBy { it.userId }
        val recipients = portalUserRepository.findAll().filter { user ->
            user.id != excludeUserId && isNotifyEnabled(settingsByUserId[user.id], type)
        }
        if (recipients.isEmpty()) return

        val notifications = recipients.map { user ->
            Notification(
                user = user,
                type = type,
                title = title,
                body = body,
                actionLabel = actionLabel,
                actionHref = actionHref,
            )
        }
        notificationRepository.saveAll(notifications)
    }

    /** 설정 행이 없으면 기본값(공지·프로젝트 알림 on)으로 본다. SYSTEM은 항상 발송. */
    private fun isNotifyEnabled(setting: UserSetting?, type: NotificationType): Boolean =
        when (type) {
            NotificationType.NOTICE -> setting?.notifyNotice ?: true
            NotificationType.PROJECT -> setting?.notifyProject ?: true
            NotificationType.SYSTEM -> true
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
