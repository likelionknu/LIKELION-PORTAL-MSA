package com.likelionknu.portal.project.data.dto.response

import com.likelionknu.portal.project.data.entity.Project
import com.likelionknu.portal.project.data.enums.ProjectCategory
import com.likelionknu.portal.project.data.enums.ProjectStatus
import java.time.LocalDate
import java.time.LocalDateTime

/** 프로젝트 상세 조회 응답 */
data class ProjectDetailResponse(
    val id: Long,
    val title: String,
    val summary: String?,
    val description: String?,
    val category: ProjectCategory,
    val status: ProjectStatus,
    val thumbnailColor: String?,
    val thumbnailUrl: String?,
    val githubUrl: String?,
    val demoUrl: String?,
    val authorName: String,
    val authorEmail: String,
    val likesCount: Int,
    val likedByMe: Boolean,
    val views: Int,
    val contributorsCount: Int,
    val startedAt: LocalDate?,
    val hidden: Boolean,
    val tags: List<String>,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
) {
    companion object {
        fun of(
            project: Project,
            tags: List<String>,
            authorName: String,
            likedByMe: Boolean = false,
        ): ProjectDetailResponse = ProjectDetailResponse(
            id = project.id,
            title = project.title,
            summary = project.summary,
            description = project.description,
            category = project.category,
            status = project.status,
            thumbnailColor = project.thumbnailColor,
            thumbnailUrl = project.thumbnailUrl,
            githubUrl = project.githubUrl,
            demoUrl = project.demoUrl,
            authorName = authorName,
            authorEmail = project.author.authEmail,
            likesCount = project.likesCount,
            likedByMe = likedByMe,
            views = project.views,
            contributorsCount = project.contributorsCount,
            startedAt = project.startedAt,
            hidden = project.hiddenAt != null,
            tags = tags,
            createdAt = project.createdAt,
            updatedAt = project.updatedAt,
        )
    }
}
