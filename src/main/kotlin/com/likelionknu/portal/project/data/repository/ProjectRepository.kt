package com.likelionknu.portal.project.data.repository

import com.likelionknu.portal.project.data.entity.Project
import com.likelionknu.portal.project.data.enums.ProjectCategory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository

interface ProjectRepository : JpaRepository<Project, Long> {
    fun findAllByHiddenAtIsNullOrderByCreatedAtDesc(pageable: Pageable): Page<Project>
    fun findAllByHiddenAtIsNullAndCategoryOrderByCreatedAtDesc(category: ProjectCategory, pageable: Pageable): Page<Project>
    fun findAllByAuthorIdOrderByCreatedAtDesc(authorId: Long): List<Project>

    // 관리자용: 숨김 포함 전체 조회
    fun findAllByOrderByCreatedAtDesc(pageable: Pageable): Page<Project>
    fun findAllByCategoryOrderByCreatedAtDesc(category: ProjectCategory, pageable: Pageable): Page<Project>
}
