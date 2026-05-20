package com.likelionknu.portal.user.data.repository

import com.likelionknu.portal.user.data.entity.PortalUser
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional

interface PortalUserRepository : JpaRepository<PortalUser, Long> {
    fun findByAuthEmail(authEmail: String): Optional<PortalUser>
    fun existsByAuthEmail(authEmail: String): Boolean
}
