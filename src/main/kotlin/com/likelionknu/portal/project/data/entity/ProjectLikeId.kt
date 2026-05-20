package com.likelionknu.portal.project.data.entity

import jakarta.persistence.Embeddable
import java.io.Serializable

@Embeddable
data class ProjectLikeId(
    val projectId: Long = 0,
    val userId: Long = 0,
) : Serializable
