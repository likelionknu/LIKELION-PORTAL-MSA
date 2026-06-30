package com.likelionknu.portal.notice.data.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class NoticeCreateRequest(
    @field:NotBlank(message = "제목은 필수입니다.")
    @field:Size(max = 255, message = "제목은 255자 이하여야 합니다.")
    val title: String,

    val contentMd: String? = null,

    val isPinned: Boolean = false,
)
