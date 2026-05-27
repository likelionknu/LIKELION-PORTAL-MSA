package com.likelionknu.portal.user.data.dto.response

data class UserInfoResponseDto(
    val userRole: String?,
    val lionHistory: List<LionHistoryDto>,
    val name: String?,
    val email: String?,
    val depart: String?,
    val grade: Int?,
    val phone: String?,
    val academicStatus: String?,
) {
    data class LionHistoryDto(
        val course: Int,
        val part: String,
    )
}
