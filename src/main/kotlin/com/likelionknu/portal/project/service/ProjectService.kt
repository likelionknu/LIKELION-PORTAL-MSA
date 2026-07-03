package com.likelionknu.portal.project.service

import com.likelionknu.portal.common.auth.AdminAuthorizer
import com.likelionknu.portal.common.auth.AuthorNameResolver
import com.likelionknu.portal.common.exception.ForbiddenException
import com.likelionknu.portal.common.exception.ProjectNotFoundException
import com.likelionknu.portal.common.exception.UserNotFoundException
import com.likelionknu.portal.common.response.PageResponse
import com.likelionknu.portal.project.data.dto.request.ProjectCreateRequest
import com.likelionknu.portal.project.data.dto.request.ProjectUpdateRequest
import com.likelionknu.portal.project.data.dto.response.ProjectDetailResponse
import com.likelionknu.portal.project.data.dto.response.ProjectSummaryResponse
import com.likelionknu.portal.project.data.dto.response.ProjectLikeResponse
import com.likelionknu.portal.project.data.entity.Project
import com.likelionknu.portal.project.data.entity.ProjectLike
import com.likelionknu.portal.project.data.entity.ProjectLikeId
import com.likelionknu.portal.project.data.entity.ProjectTag
import com.likelionknu.portal.project.data.entity.ProjectTagId
import com.likelionknu.portal.project.data.enums.ProjectCategory
import com.likelionknu.portal.notification.data.enums.NotificationType
import com.likelionknu.portal.notification.service.NotificationService
import com.likelionknu.portal.project.data.repository.ProjectLikeRepository
import com.likelionknu.portal.project.data.repository.ProjectRepository
import com.likelionknu.portal.project.data.repository.ProjectTagRepository
import com.likelionknu.portal.user.data.repository.PortalUserRepository
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class ProjectService(
    private val projectRepository: ProjectRepository,
    private val projectTagRepository: ProjectTagRepository,
    private val projectLikeRepository: ProjectLikeRepository,
    private val portalUserRepository: PortalUserRepository,
    private val adminAuthorizer: AdminAuthorizer,
    private val authorNameResolver: AuthorNameResolver,
    private val notificationService: NotificationService,
) {

    @Transactional
    fun create(email: String, request: ProjectCreateRequest): ProjectDetailResponse {
        val author = portalUserRepository.findByAuthEmail(email)
            .orElseThrow { UserNotFoundException() }

        val project = projectRepository.save(
            Project(
                title = request.title,
                summary = request.summary,
                description = request.description,
                category = request.category,
                author = author,
                thumbnailColor = request.thumbnailColor,
                thumbnailUrl = request.thumbnailUrl,
                githubUrl = request.githubUrl,
                demoUrl = request.demoUrl,
                status = request.status,
                contributorsCount = request.contributorsCount,
                startedAt = request.startedAt,
            )
        )

        val tags = saveTags(project, request.tags)

        // 새 프로젝트를 전체 유저에게 알림으로 뿌린다 (등록자 본인 포함).
        notificationService.fanOut(
            type = NotificationType.PROJECT,
            title = "새 프로젝트가 공유되었어요",
            body = "\"${project.title}\" 프로젝트가 등록되었어요.",
            actionLabel = "보러가기",
            actionHref = "/projects/${project.id}",
            excludeUserId = null,
        )
        return ProjectDetailResponse.of(project, tags, authorNameResolver.resolve(author.authEmail))
    }

    @Transactional(readOnly = true)
    fun getProjects(
        category: ProjectCategory?,
        page: Int,
        size: Int,
        includeHidden: Boolean,
        email: String?,
    ): PageResponse<ProjectSummaryResponse> {
        val pageable: Pageable = PageRequest.of(page, size)

        val projects = if (includeHidden) {
            // 숨김 포함은 관리자 전용
            adminAuthorizer.requireAdmin(email ?: throw ForbiddenException("관리자만 사용할 수 있는 기능입니다."))
            if (category != null) {
                projectRepository.findAllByCategoryOrderByCreatedAtDesc(category, pageable)
            } else {
                projectRepository.findAllByOrderByCreatedAtDesc(pageable)
            }
        } else if (category != null) {
            projectRepository.findAllByHiddenAtIsNullAndCategoryOrderByCreatedAtDesc(category, pageable)
        } else {
            projectRepository.findAllByHiddenAtIsNullOrderByCreatedAtDesc(pageable)
        }

        val nameMap = authorNameResolver.resolveAll(projects.content.map { it.author.authEmail })
        val likedIds = likedProjectIds(email)
        return PageResponse.from(
            projects.map {
                ProjectSummaryResponse.of(
                    it,
                    findTags(it.id),
                    nameMap[it.author.authEmail] ?: it.author.authEmail,
                    likedByMe = it.id in likedIds,
                )
            }
        )
    }

    @Transactional
    fun getDetail(email: String?, projectId: Long): ProjectDetailResponse {
        val project = findVisibleProject(projectId)
        project.views += 1
        val liked = email != null && likedProjectIds(email).contains(project.id)
        return ProjectDetailResponse.of(project, findTags(project.id), authorNameResolver.resolve(project.author.authEmail), liked)
    }

    @Transactional
    fun toggleLike(email: String, projectId: Long): ProjectLikeResponse {
        val user = portalUserRepository.findByAuthEmail(email)
            .orElseThrow { UserNotFoundException() }
        val project = findVisibleProject(projectId)

        val liked: Boolean
        if (projectLikeRepository.existsByIdProjectIdAndIdUserId(projectId, user.id)) {
            projectLikeRepository.deleteById(ProjectLikeId(projectId, user.id))
            project.likesCount = maxOf(0, project.likesCount - 1)
            liked = false
        } else {
            projectLikeRepository.save(ProjectLike(ProjectLikeId(projectId, user.id), project, user))
            project.likesCount += 1
            liked = true
        }
        return ProjectLikeResponse(liked = liked, likesCount = project.likesCount)
    }

    /** 해당 유저가 좋아요한 프로젝트 id 집합 (email 없으면 빈 집합). */
    private fun likedProjectIds(email: String?): Set<Long> {
        if (email == null) return emptySet()
        val user = portalUserRepository.findByAuthEmail(email).orElse(null) ?: return emptySet()
        return projectLikeRepository.findAllByIdUserId(user.id).map { it.id.projectId }.toSet()
    }

    @Transactional
    fun update(email: String, projectId: Long, request: ProjectUpdateRequest): ProjectDetailResponse {
        adminAuthorizer.requireAdmin(email)
        val project = findVisibleProject(projectId)

        project.title = request.title
        project.summary = request.summary
        project.description = request.description
        project.category = request.category
        project.status = request.status
        project.thumbnailColor = request.thumbnailColor
        project.thumbnailUrl = request.thumbnailUrl
        project.githubUrl = request.githubUrl
        project.demoUrl = request.demoUrl
        project.startedAt = request.startedAt
        project.contributorsCount = request.contributorsCount

        projectTagRepository.deleteAllByIdProjectId(project.id)
        val tags = saveTags(project, request.tags)
        return ProjectDetailResponse.of(project, tags, authorNameResolver.resolve(project.author.authEmail))
    }

    @Transactional
    fun toggleHide(email: String, projectId: Long): ProjectDetailResponse {
        adminAuthorizer.requireAdmin(email)
        val project = projectRepository.findById(projectId)
            .orElseThrow { ProjectNotFoundException() }

        project.hiddenAt = if (project.hiddenAt == null) LocalDateTime.now() else null
        return ProjectDetailResponse.of(project, findTags(project.id), authorNameResolver.resolve(project.author.authEmail))
    }

    @Transactional
    fun delete(email: String, projectId: Long) {
        adminAuthorizer.requireAdmin(email)
        val project = projectRepository.findById(projectId)
            .orElseThrow { ProjectNotFoundException() }

        projectTagRepository.deleteAllByIdProjectId(projectId)
        projectLikeRepository.deleteAllByIdProjectId(projectId)
        projectRepository.delete(project)
    }

    private fun findVisibleProject(projectId: Long): Project {
        val project = projectRepository.findById(projectId)
            .orElseThrow { ProjectNotFoundException() }
        if (project.hiddenAt != null) {
            throw ProjectNotFoundException()
        }
        return project
    }

    private fun saveTags(project: Project, tags: List<String>): List<String> {
        val distinctTags = tags.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        if (distinctTags.isEmpty()) return emptyList()

        projectTagRepository.saveAll(
            distinctTags.map { ProjectTag(ProjectTagId(project.id, it), project) }
        )
        return distinctTags
    }

    private fun findTags(projectId: Long): List<String> =
        projectTagRepository.findAllByIdProjectId(projectId).map { it.id.tag }
}
