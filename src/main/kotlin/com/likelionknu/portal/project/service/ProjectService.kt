package com.likelionknu.portal.project.service

import com.likelionknu.portal.common.exception.ProjectNotFoundException
import com.likelionknu.portal.common.exception.UserNotFoundException
import com.likelionknu.portal.common.response.PageResponse
import com.likelionknu.portal.project.data.dto.request.ProjectCreateRequest
import com.likelionknu.portal.project.data.dto.response.ProjectDetailResponse
import com.likelionknu.portal.project.data.dto.response.ProjectSummaryResponse
import com.likelionknu.portal.project.data.entity.Project
import com.likelionknu.portal.project.data.entity.ProjectTag
import com.likelionknu.portal.project.data.entity.ProjectTagId
import com.likelionknu.portal.project.data.enums.ProjectCategory
import com.likelionknu.portal.project.data.repository.ProjectRepository
import com.likelionknu.portal.project.data.repository.ProjectTagRepository
import com.likelionknu.portal.user.data.repository.PortalUserRepository
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ProjectService(
    private val projectRepository: ProjectRepository,
    private val projectTagRepository: ProjectTagRepository,
    private val portalUserRepository: PortalUserRepository,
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
                githubUrl = request.githubUrl,
                demoUrl = request.demoUrl,
                status = request.status,
                contributorsCount = request.contributorsCount,
                startedAt = request.startedAt,
            )
        )

        val tags = saveTags(project, request.tags)
        return ProjectDetailResponse.of(project, tags)
    }

    @Transactional(readOnly = true)
    fun getProjects(category: ProjectCategory?, page: Int, size: Int): PageResponse<ProjectSummaryResponse> {
        val pageable: Pageable = PageRequest.of(page, size)
        val projects = if (category != null) {
            projectRepository.findAllByHiddenAtIsNullAndCategoryOrderByCreatedAtDesc(category, pageable)
        } else {
            projectRepository.findAllByHiddenAtIsNullOrderByCreatedAtDesc(pageable)
        }
        return PageResponse.from(projects.map { ProjectSummaryResponse.of(it, findTags(it.id)) })
    }

    @Transactional
    fun getDetail(projectId: Long): ProjectDetailResponse {
        val project = projectRepository.findById(projectId)
            .orElseThrow { ProjectNotFoundException() }
        // 숨김 처리된 프로젝트는 노출하지 않는다.
        if (project.hiddenAt != null) {
            throw ProjectNotFoundException()
        }

        project.views += 1
        return ProjectDetailResponse.of(project, findTags(project.id))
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
