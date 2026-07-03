package com.likelionknu.portal.project.data.dto.response

/** 좋아요 토글 결과: 현재 내가 눌렀는지 + 총 좋아요 수 */
data class ProjectLikeResponse(
    val liked: Boolean,
    val likesCount: Int,
)
