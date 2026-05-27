package com.likelionknu.portal.client

import com.likelionknu.portal.client.dto.AuthApiResponse
import com.likelionknu.portal.client.dto.AuthUserDto
import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader

@FeignClient(name = "auth-service", url = "\${services.auth.url}")
interface AuthFeignClient {

    @GetMapping("/auth/v1/users")
    fun getUserDetail(@RequestHeader("X-User-Email") email: String): AuthApiResponse<AuthUserDto>
}
