package com.likelionknu.portal.project.controller

import com.likelionknu.portal.common.response.ApiResponse
import com.likelionknu.portal.common.response.PageResponse
import com.likelionknu.portal.project.data.dto.request.ProjectCreateRequest
import com.likelionknu.portal.project.data.dto.response.ProjectDetailResponse
import com.likelionknu.portal.project.data.dto.response.ProjectSummaryResponse
import com.likelionknu.portal.project.data.enums.ProjectCategory
import com.likelionknu.portal.project.service.ProjectService
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/projects")
class ProjectController(
    private val projectService: ProjectService,
) {

    @GetMapping
    fun getProjects(
        @RequestParam(required = false) category: ProjectCategory?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "12") size: Int,
    ): ApiResponse<PageResponse<ProjectSummaryResponse>> {
        return ApiResponse.ok(projectService.getProjects(category, page, size))
    }

    @PostMapping
    fun create(
        @RequestHeader("X-User-Email") email: String,
        @Valid @RequestBody request: ProjectCreateRequest,
    ): ApiResponse<ProjectDetailResponse> {
        return ApiResponse.ok(projectService.create(email, request))
    }

    @GetMapping("/{id}")
    fun getDetail(
        @PathVariable id: Long,
    ): ApiResponse<ProjectDetailResponse> {
        return ApiResponse.ok(projectService.getDetail(id))
    }
}
