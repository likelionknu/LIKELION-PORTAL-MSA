package com.likelionknu.portal.project.data.entity

import com.likelionknu.portal.common.entity.BaseEntity
import com.likelionknu.portal.project.data.enums.ProjectCategory
import com.likelionknu.portal.project.data.enums.ProjectStatus
import com.likelionknu.portal.user.data.entity.PortalUser
import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(
    name = "project",
    indexes = [
        Index(name = "idx_project_author", columnList = "author_id"),
        Index(name = "idx_project_visible", columnList = "hidden_at, created_at"),
    ]
)
class Project(

    @Column(length = 255, nullable = false)
    var title: String,

    @Column(length = 500)
    var summary: String? = null,

    @Column(columnDefinition = "TEXT")
    var description: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var category: ProjectCategory,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    val author: PortalUser,

    @Column(length = 255)
    var authorNameSnapshot: String? = null,

    @Column(length = 500)
    var authorAvatarSnapshot: String? = null,

    @Column(length = 64)
    var thumbnailColor: String? = null,

    @Column(length = 500)
    var githubUrl: String? = null,

    @Column(length = 500)
    var demoUrl: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: ProjectStatus = ProjectStatus.IN_PROGRESS,

    var hiddenAt: LocalDateTime? = null,

    @Column(nullable = false)
    var likesCount: Int = 0,

    @Column(nullable = false)
    var views: Int = 0,

    @Column(nullable = false)
    var contributorsCount: Int = 1,

    var startedAt: LocalDate? = null,

) : BaseEntity() {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0
}
