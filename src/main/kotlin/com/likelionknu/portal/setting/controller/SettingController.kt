package com.likelionknu.portal.setting.controller

import com.likelionknu.portal.common.response.ApiResponse
import com.likelionknu.portal.setting.data.dto.request.UserSettingUpdateRequest
import com.likelionknu.portal.setting.data.dto.response.UserSettingResponse
import com.likelionknu.portal.setting.service.SettingService
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/users/settings")
class SettingController(
    private val settingService: SettingService,
) {

    @GetMapping
    fun getSettings(
        @RequestHeader("X-User-Email") email: String,
    ): ApiResponse<UserSettingResponse> {
        return ApiResponse.ok(settingService.getSettings(email))
    }

    @PutMapping
    fun updateSettings(
        @RequestHeader("X-User-Email") email: String,
        @Valid @RequestBody request: UserSettingUpdateRequest,
    ): ApiResponse<UserSettingResponse> {
        return ApiResponse.ok(settingService.updateSettings(email, request))
    }
}
