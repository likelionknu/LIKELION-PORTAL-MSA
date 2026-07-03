package com.likelionknu.portal.project.data.repository

import com.likelionknu.portal.project.data.entity.ProjectLike
import com.likelionknu.portal.project.data.entity.ProjectLikeId
import org.springframework.data.jpa.repository.JpaRepository

interface ProjectLikeRepository : JpaRepository<ProjectLike, ProjectLikeId> {
    fun existsByIdProjectIdAndIdUserId(projectId: Long, userId: Long): Boolean
    fun countByIdProjectId(projectId: Long): Int
    fun deleteAllByIdProjectId(projectId: Long)
    fun findAllByIdUserId(userId: Long): List<ProjectLike>
}
