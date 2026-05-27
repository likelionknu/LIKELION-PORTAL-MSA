package com.likelionknu.portal.client.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@JsonIgnoreProperties(ignoreUnknown = true)
data class AuthApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null,
)
