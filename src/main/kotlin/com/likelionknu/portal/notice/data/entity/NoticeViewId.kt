package com.likelionknu.portal.notice.data.entity

import jakarta.persistence.Embeddable
import java.io.Serializable

@Embeddable
data class NoticeViewId(
    val noticeId: Long = 0,
    val userId: Long = 0,
) : Serializable
