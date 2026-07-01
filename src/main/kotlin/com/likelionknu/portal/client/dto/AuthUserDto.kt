package com.likelionknu.portal.client.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@JsonIgnoreProperties(ignoreUnknown = true)
data class AuthUserDto(
    val name: String? = null,
    val email: String? = null,
    val userRole: String? = null,
    val depart: String? = null,
    val grade: Int? = null,
    val phone: String? = null,
    val academicStatus: String? = null,
    // 아래 필드명은 auth `/auth/v1/users` 응답의 JSON 키와 동일해야 매핑됨 (ERD의 generation 아님)
    val currentCourse: Int? = null, // 기수
    val currentPart: String? = null, // 파트
)
