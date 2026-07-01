package com.likelionknu.portal.setting.data.dto.response

import com.likelionknu.portal.setting.data.entity.UserSetting
import com.likelionknu.portal.setting.data.enums.Theme
import java.time.LocalDateTime

data class UserSettingResponse(
    val theme: Theme,
    val language: String,
    val notifyNotice: Boolean,
    val notifyProject: Boolean,
    val notifyEmail: Boolean,
    val updatedAt: LocalDateTime,
) {
    companion object {
        fun from(setting: UserSetting): UserSettingResponse = UserSettingResponse(
            theme = setting.theme,
            language = setting.language,
            notifyNotice = setting.notifyNotice,
            notifyProject = setting.notifyProject,
            notifyEmail = setting.notifyEmail,
            updatedAt = setting.updatedAt,
        )
    }
}
