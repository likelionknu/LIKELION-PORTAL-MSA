package com.likelionknu.portal.notification.data.dto.response

/** 알림 목록 + 안 읽은 개수(벨 뱃지·읽지않음 탭용) */
data class NotificationListResponse(
    val unreadCount: Long,
    val notifications: List<NotificationResponse>,
)
