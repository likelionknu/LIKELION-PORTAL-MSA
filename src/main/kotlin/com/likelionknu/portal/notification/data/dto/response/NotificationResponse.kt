package com.likelionknu.portal.notification.data.dto.response

import com.likelionknu.portal.notification.data.entity.Notification
import com.likelionknu.portal.notification.data.enums.NotificationType
import java.time.LocalDateTime

data class NotificationResponse(
    val id: Long,
    val type: NotificationType,
    val title: String,
    val body: String?,
    val actionLabel: String?,
    val actionHref: String?,
    val read: Boolean,
    val readAt: LocalDateTime?,
    val createdAt: LocalDateTime,
) {
    companion object {
        fun from(notification: Notification): NotificationResponse = NotificationResponse(
            id = notification.id,
            type = notification.type,
            title = notification.title,
            body = notification.body,
            actionLabel = notification.actionLabel,
            actionHref = notification.actionHref,
            read = notification.read,
            readAt = notification.readAt,
            createdAt = notification.createdAt,
        )
    }
}
