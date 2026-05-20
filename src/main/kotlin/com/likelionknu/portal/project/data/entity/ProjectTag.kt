package com.likelionknu.portal.project.data.entity

import jakarta.persistence.*

@Entity
@Table(
    name = "project_tag",
    indexes = [Index(name = "idx_project_tag_tag", columnList = "tag")]
)
class ProjectTag(

    @EmbeddedId
    val id: ProjectTagId,

    @MapsId("projectId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    val project: Project,
)
