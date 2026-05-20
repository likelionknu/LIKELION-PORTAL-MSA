package com.likelionknu.portal.notification.data.repository

import com.likelionknu.portal.notification.data.entity.Notification
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Slice
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional

interface NotificationRepository : JpaRepository<Notification, Long> {
    fun findAllByUserIdOrderByCreatedAtDesc(userId: Long, pageable: Pageable): Slice<Notification>
    fun findAllByUserIdAndReadFalseOrderByCreatedAtDesc(userId: Long): List<Notification>
    fun countByUserIdAndReadFalse(userId: Long): Long
    fun findBySourceServiceAndSourceId(sourceService: String, sourceId: String): Optional<Notification>
}
