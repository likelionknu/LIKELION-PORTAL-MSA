package com.likelionknu.portal.setting.data.dto.request

import com.likelionknu.portal.setting.data.enums.Theme
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

data class UserSettingUpdateRequest(
    @field:NotNull(message = "테마는 필수입니다.")
    val theme: Theme,

    @field:NotBlank(message = "언어는 필수입니다.")
    @field:Size(max = 8, message = "언어 코드는 8자 이하여야 합니다.")
    val language: String,

    val notifyNotice: Boolean = true,

    val notifyProject: Boolean = true,

    val notifyEmail: Boolean = false,
)
