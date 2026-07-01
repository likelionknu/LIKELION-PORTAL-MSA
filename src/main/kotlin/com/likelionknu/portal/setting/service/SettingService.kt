package com.likelionknu.portal.setting.service

import com.likelionknu.portal.common.exception.UserNotFoundException
import com.likelionknu.portal.setting.data.dto.request.UserSettingUpdateRequest
import com.likelionknu.portal.setting.data.dto.response.UserSettingResponse
import com.likelionknu.portal.setting.data.entity.UserSetting
import com.likelionknu.portal.setting.data.repository.UserSettingRepository
import com.likelionknu.portal.user.data.repository.PortalUserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class SettingService(
    private val portalUserRepository: PortalUserRepository,
    private val userSettingRepository: UserSettingRepository,
) {

    @Transactional
    fun getSettings(email: String): UserSettingResponse {
        return UserSettingResponse.from(getOrCreateSetting(email))
    }

    @Transactional
    fun updateSettings(email: String, request: UserSettingUpdateRequest): UserSettingResponse {
        val setting = getOrCreateSetting(email)

        setting.theme = request.theme
        setting.language = request.language
        setting.notifyNotice = request.notifyNotice
        setting.notifyProject = request.notifyProject
        setting.notifyEmail = request.notifyEmail
        setting.updatedAt = LocalDateTime.now()
        return UserSettingResponse.from(setting)
    }

    private fun getOrCreateSetting(email: String): UserSetting {
        val user = portalUserRepository.findByAuthEmail(email)
            .orElseThrow { UserNotFoundException() }

        return userSettingRepository.findByUserId(user.id)
            .orElseGet { userSettingRepository.save(UserSetting(userId = user.id, user = user)) }
    }
}
