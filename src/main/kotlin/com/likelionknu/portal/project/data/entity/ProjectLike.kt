package com.likelionknu.portal.project.data.entity

import com.likelionknu.portal.user.data.entity.PortalUser
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "project_like")
class ProjectLike(

    @EmbeddedId
    val id: ProjectLikeId,

    @MapsId("projectId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    val project: Project,

    @MapsId("userId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: PortalUser,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),
)
