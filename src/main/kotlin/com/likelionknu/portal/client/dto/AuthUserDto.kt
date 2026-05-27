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
)
