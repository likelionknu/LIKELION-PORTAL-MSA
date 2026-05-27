package com.likelionknu.portal.user.controller

import com.likelionknu.portal.common.response.ApiResponse
import com.likelionknu.portal.user.data.dto.response.UserInfoResponseDto
import com.likelionknu.portal.user.service.UserService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/users")
class UserController(
    private val userService: UserService,
) {

    @GetMapping
    fun getMyInfo(
        @RequestHeader("X-User-Email") email: String,
    ): ApiResponse<UserInfoResponseDto> {
        return ApiResponse.ok(userService.getMyInfo(email))
    }
}
