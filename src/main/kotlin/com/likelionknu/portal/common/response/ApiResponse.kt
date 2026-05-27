package com.likelionknu.portal.common.response

data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null,
) {
    companion object {
        fun <T> ok(data: T): ApiResponse<T> = ApiResponse(
            success = true,
            message = "성공",
            data = data,
        )

        fun <T> error(message: String): ApiResponse<T> = ApiResponse(
            success = false,
            message = message,
            data = null,
        )
    }
}
