package com.likelionknu.portal.project.data.repository

import com.likelionknu.portal.project.data.entity.ProjectTag
import com.likelionknu.portal.project.data.entity.ProjectTagId
import org.springframework.data.jpa.repository.JpaRepository

interface ProjectTagRepository : JpaRepository<ProjectTag, ProjectTagId> {
    fun findAllByIdProjectId(projectId: Long): List<ProjectTag>
    fun deleteAllByIdProjectId(projectId: Long)
}
