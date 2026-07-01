package com.likelionknu.portal.setting.service

import com.likelionknu.portal.common.exception.UserNotFoundException
import com.likelionknu.portal.setting.data.dto.request.UserSettingUpdateRequest
import com.likelionknu.portal.setting.data.dto.response.UserSettingResponse
import com.likelionknu.portal.setting.data.entity.UserSetting
import com.likelionknu.portal.setting.data.enums.Theme
import com.likelionknu.portal.setting.data.repository.UserSettingRepository
import com.likelionknu.portal.user.data.repository.PortalUserRepository
import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceContext
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class SettingService(
    private val portalUserRepository: PortalUserRepository,
    private val userSettingRepository: UserSettingRepository,
) {

    @PersistenceContext
    private lateinit var entityManager: EntityManager

    @Transactional(readOnly = true)
    fun getSettings(email: String): UserSettingResponse {
        val user = portalUserRepository.findByAuthEmail(email)
            .orElseThrow { UserNotFoundException() }

        // 조회는 저장하지 않는다. 설정이 없으면 기본값을 반환.
        return userSettingRepository.findByUserId(user.id)
            .map { UserSettingResponse.from(it) }
            .orElseGet { defaultResponse() }
    }

    @Transactional
    fun updateSettings(email: String, request: UserSettingUpdateRequest): UserSettingResponse {
        val user = portalUserRepository.findByAuthEmail(email)
            .orElseThrow { UserNotFoundException() }

        // 공유 PK(@MapsId) 엔티티는 save()가 merge로 동작해 깨진다 → 신규는 persist로 생성.
        val setting = userSettingRepository.findByUserId(user.id).orElseGet {
            val created = UserSetting(user = user)
            entityManager.persist(created)
            created
        }

        setting.theme = request.theme
        setting.language = request.language
        setting.notifyNotice = request.notifyNotice
        setting.notifyProject = request.notifyProject
        setting.notifyEmail = request.notifyEmail
        setting.updatedAt = LocalDateTime.now()
        return UserSettingResponse.from(setting)
    }

    private fun defaultResponse(): UserSettingResponse = UserSettingResponse(
        theme = Theme.SYSTEM,
        language = "ko",
        notifyNotice = true,
        notifyProject = true,
        notifyEmail = false,
        updatedAt = LocalDateTime.now(),
    )
}
