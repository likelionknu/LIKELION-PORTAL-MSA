package com.likelionknu.portal.notification.data.dto.request

import com.likelionknu.portal.notification.data.enums.NotificationType
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

/**
 * 서비스 간(E-Campus 등) 알림 적재 요청.
 * 대상 유저는 이메일로 지정한다(호출 서비스는 portal 내부 user_id를 모름).
 */
data class NotificationCreateRequest(
    @field:NotBlank(message = "대상 유저 이메일은 필수입니다.")
    @field:Email(message = "이메일 형식이 올바르지 않습니다.")
    val email: String,

    @field:NotNull(message = "알림 유형은 필수입니다.")
    val type: NotificationType,

    @field:NotBlank(message = "제목은 필수입니다.")
    @field:Size(max = 255, message = "제목은 255자 이하여야 합니다.")
    val title: String,

    val body: String? = null,

    @field:Size(max = 64, message = "액션 라벨은 64자 이하여야 합니다.")
    val actionLabel: String? = null,

    @field:Size(max = 500, message = "액션 링크는 500자 이하여야 합니다.")
    val actionHref: String? = null,

    @field:Size(max = 64, message = "source_service는 64자 이하여야 합니다.")
    val sourceService: String? = null,

    @field:Size(max = 64, message = "source_id는 64자 이하여야 합니다.")
    val sourceId: String? = null,
)
