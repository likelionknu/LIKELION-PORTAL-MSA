package com.likelionknu.portal.user.data.repository

import com.likelionknu.portal.user.data.entity.PortalUserHistory
import org.springframework.data.jpa.repository.JpaRepository

interface PortalUserHistoryRepository : JpaRepository<PortalUserHistory, Long> {
    fun findAllByUserIdOrderByGenerationDesc(userId: Long): List<PortalUserHistory>
    fun countByUserId(userId: Long): Long
}
