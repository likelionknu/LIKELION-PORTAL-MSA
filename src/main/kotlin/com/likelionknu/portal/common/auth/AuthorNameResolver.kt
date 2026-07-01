package com.likelionknu.portal.common.auth

import com.likelionknu.portal.client.AuthFeignClient
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

/**
 * 작성자 이메일 → 이름을 AuthService에서 조회한다.
 * 이름은 portal에 없고 auth 소유이므로 Feign으로 가져온다.
 * 조회 실패/이름 없음 시 이메일로 폴백해 목록 자체가 깨지지 않게 한다.
 */
@Component
class AuthorNameResolver(
    private val authFeignClient: AuthFeignClient,
) {

    private val log = LoggerFactory.getLogger(AuthorNameResolver::class.java)

    /** 단건 조회 (상세·작성/수정 응답용) */
    fun resolve(email: String): String {
        return try {
            authFeignClient.getUserDetail(email).data?.name ?: email
        } catch (e: Exception) {
            log.warn("작성자 이름 조회 실패: {} ({})", email, e.message)
            email
        }
    }

    /** 목록용 일괄 조회. 중복 이메일은 한 번만 호출한다(N+1 완화). */
    fun resolveAll(emails: Collection<String>): Map<String, String> {
        return emails.toSet().associateWith { resolve(it) }
    }
}
