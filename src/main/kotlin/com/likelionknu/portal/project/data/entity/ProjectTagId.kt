package com.likelionknu.portal.project.data.entity

import jakarta.persistence.Embeddable
import java.io.Serializable

@Embeddable
data class ProjectTagId(
    val projectId: Long = 0,
    val tag: String = "",
) : Serializable
