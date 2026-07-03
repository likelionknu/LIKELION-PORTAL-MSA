package com.likelionknu.portal.project.data.dto.request

import com.likelionknu.portal.project.data.enums.ProjectCategory
import com.likelionknu.portal.project.data.enums.ProjectStatus
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.LocalDate

data class ProjectCreateRequest(
    @field:NotBlank(message = "제목은 필수입니다.")
    @field:Size(max = 255, message = "제목은 255자 이하여야 합니다.")
    val title: String,

    @field:NotBlank(message = "한 줄 요약은 필수입니다.")
    @field:Size(max = 500, message = "요약은 500자 이하여야 합니다.")
    val summary: String,

    val description: String? = null,

    @field:NotNull(message = "카테고리는 필수입니다.")
    val category: ProjectCategory,

    val status: ProjectStatus = ProjectStatus.IN_PROGRESS,

    @field:Size(max = 64, message = "썸네일 색상은 64자 이하여야 합니다.")
    val thumbnailColor: String? = null,

    @field:Size(max = 500, message = "대표 이미지 URL은 500자 이하여야 합니다.")
    val thumbnailUrl: String? = null,

    @field:Size(max = 500, message = "GitHub URL은 500자 이하여야 합니다.")
    val githubUrl: String? = null,

    @field:Size(max = 500, message = "데모 URL은 500자 이하여야 합니다.")
    val demoUrl: String? = null,

    val startedAt: LocalDate? = null,

    val contributorsCount: Int = 1,

    val tags: List<String> = emptyList(),
)
