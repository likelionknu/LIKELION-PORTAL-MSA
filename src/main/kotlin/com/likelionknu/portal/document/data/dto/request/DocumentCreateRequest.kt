package com.likelionknu.portal.document.data.dto.request

import com.likelionknu.portal.document.data.enums.DocumentCategory
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

data class DocumentCreateRequest(
    @field:NotBlank(message = "제목은 필수입니다.")
    @field:Size(max = 255, message = "제목은 255자 이하여야 합니다.")
    val title: String,

    @field:NotNull(message = "카테고리는 필수입니다.")
    val category: DocumentCategory,

    val summary: String? = null,

    @field:NotBlank(message = "본문은 필수입니다.")
    val bodyMd: String,

    val pinned: Boolean = false,
)
