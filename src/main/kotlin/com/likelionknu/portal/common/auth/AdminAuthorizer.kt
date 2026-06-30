package com.likelionknu.portal.common.auth

import com.likelionknu.portal.client.AuthFeignClient
import com.likelionknu.portal.common.exception.ForbiddenException
import org.springframework.stereotype.Component

/**
 * AuthService(`/auth/v1/users`)의 userRole(= auth_user.role)을 조회해
 * 관리자 권한을 검증한다. role은 portal DB에 없으므로 Feign으로 매번 조회한다.
 */
@Component
class AdminAuthorizer(
    private val authFeignClient: AuthFeignClient,
) {

    fun requireAdmin(email: String) {
        val role = authFeignClient.getUserDetail(email).data?.userRole
        if (role != ROLE_ADMIN) {
            throw ForbiddenException("관리자만 사용할 수 있는 기능입니다.")
        }
    }

    companion object {
        private const val ROLE_ADMIN = "ADMIN"
    }
}
