package com.likelionknu.portal.notice.controller

import com.likelionknu.portal.common.response.ApiResponse
import com.likelionknu.portal.notice.data.dto.request.NoticeCreateRequest
import com.likelionknu.portal.notice.data.dto.request.NoticeUpdateRequest
import com.likelionknu.portal.notice.data.dto.response.NoticeResponse
import com.likelionknu.portal.notice.service.NoticeService
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/notices")
class NoticeController(
    private val noticeService: NoticeService,
) {

    @PostMapping
    fun create(
        @RequestHeader("X-User-Email") email: String,
        @Valid @RequestBody request: NoticeCreateRequest,
    ): ApiResponse<NoticeResponse> {
        return ApiResponse.ok(noticeService.create(email, request))
    }

    @PutMapping("/{id}")
    fun update(
        @RequestHeader("X-User-Email") email: String,
        @PathVariable id: Long,
        @Valid @RequestBody request: NoticeUpdateRequest,
    ): ApiResponse<NoticeResponse> {
        return ApiResponse.ok(noticeService.update(email, id, request))
    }

    @DeleteMapping("/{id}")
    fun delete(
        @RequestHeader("X-User-Email") email: String,
        @PathVariable id: Long,
    ): ApiResponse<Unit?> {
        noticeService.delete(email, id)
        return ApiResponse.ok<Unit?>(null)
    }

    @PutMapping("/{id}/pin")
    fun togglePin(
        @RequestHeader("X-User-Email") email: String,
        @PathVariable id: Long,
    ): ApiResponse<NoticeResponse> {
        return ApiResponse.ok(noticeService.togglePin(email, id))
    }
}
