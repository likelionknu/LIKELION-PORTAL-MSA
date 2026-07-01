package com.likelionknu.portal.notification.data.entity

import com.likelionknu.portal.notification.data.enums.NotificationType
import com.likelionknu.portal.user.data.entity.PortalUser
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(
    name = "notification",
    indexes = [
        Index(name = "idx_notification_inbox", columnList = "user_id, read, created_at"),
        Index(name = "uk_notification_source", columnList = "source_service, source_id", unique = true),
    ]
)
class Notification(

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: PortalUser,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val type: NotificationType,

    @Column(length = 255, nullable = false)
    val title: String,

    @Column(columnDefinition = "TEXT")
    val body: String? = null,

    @Column(length = 64)
    val actionLabel: String? = null,

    @Column(length = 500)
    val actionHref: String? = null,

    // `read`는 MariaDB 예약어 → 백틱으로 이스케이프
    @Column(name = "`read`", nullable = false)
    var read: Boolean = false,

    var readAt: LocalDateTime? = null,

    @Column(length = 64)
    val sourceService: String? = null,

    @Column(length = 64)
    val sourceId: String? = null,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

) {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0
}
