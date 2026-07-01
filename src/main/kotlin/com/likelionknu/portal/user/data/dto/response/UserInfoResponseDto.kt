package com.likelionknu.portal.user.data.dto.response

data class UserInfoResponseDto(
    // auth 기본 정보
    val name: String?,
    val email: String?,
    val profileUrl: String?,
    val userRole: String?,
    // auth 추가 정보
    val studentId: String?,
    val depart: String?,
    val grade: Int?,
    val phone: String?,
    val academicStatus: String?,
    // auth 기수/파트/활동 이력
    val currentCourse: Int?,
    val currentPart: String?,
    val lionHistory: List<LionHistoryItem>,
    // portal 고유 정보
    val bio: String?,
    val githubId: String?,
    val velogId: String?,
    val tistoryId: String?,
)

data class LionHistoryItem(
    val course: Int?,
    val part: String?,
)
