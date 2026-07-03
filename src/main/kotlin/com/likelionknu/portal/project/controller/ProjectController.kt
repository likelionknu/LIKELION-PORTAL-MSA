package com.likelionknu.portal.project.controller

import com.likelionknu.portal.common.response.ApiResponse
import com.likelionknu.portal.common.response.PageResponse
import com.likelionknu.portal.project.data.dto.request.ProjectCreateRequest
import com.likelionknu.portal.project.data.dto.request.ProjectUpdateRequest
import com.likelionknu.portal.project.data.dto.response.ProjectDetailResponse
import com.likelionknu.portal.project.data.dto.response.ProjectLikeResponse
import com.likelionknu.portal.project.data.dto.response.ProjectSummaryResponse
import com.likelionknu.portal.project.data.enums.ProjectCategory
import com.likelionknu.portal.project.service.ProjectImageService
import com.likelionknu.portal.project.service.ProjectService
import jakarta.validation.Valid
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/v1/projects")
class ProjectController(
    private val projectService: ProjectService,
    private val projectImageService: ProjectImageService,
) {

    @GetMapping
    fun getProjects(
        @RequestParam(required = false) category: ProjectCategory?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "12") size: Int,
        @RequestParam(defaultValue = "false") includeHidden: Boolean,
        @RequestHeader(value = "X-User-Email", required = false) email: String?,
    ): ApiResponse<PageResponse<ProjectSummaryResponse>> {
        return ApiResponse.ok(projectService.getProjects(category, page, size, includeHidden, email))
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
        @RequestHeader(value = "X-User-Email", required = false) email: String?,
    ): ApiResponse<ProjectDetailResponse> {
        return ApiResponse.ok(projectService.getDetail(email, id))
    }

    @PutMapping("/{id}")
    fun update(
        @RequestHeader("X-User-Email") email: String,
        @PathVariable id: Long,
        @Valid @RequestBody request: ProjectUpdateRequest,
    ): ApiResponse<ProjectDetailResponse> {
        return ApiResponse.ok(projectService.update(email, id, request))
    }

    @DeleteMapping("/{id}")
    fun delete(
        @RequestHeader("X-User-Email") email: String,
        @PathVariable id: Long,
    ): ApiResponse<Unit?> {
        projectService.delete(email, id)
        return ApiResponse.ok<Unit?>(null)
    }

    @PutMapping("/{id}/hide")
    fun toggleHide(
        @RequestHeader("X-User-Email") email: String,
        @PathVariable id: Long,
    ): ApiResponse<ProjectDetailResponse> {
        return ApiResponse.ok(projectService.toggleHide(email, id))
    }

    @PostMapping("/{id}/like")
    fun toggleLike(
        @RequestHeader("X-User-Email") email: String,
        @PathVariable id: Long,
    ): ApiResponse<ProjectLikeResponse> {
        return ApiResponse.ok(projectService.toggleLike(email, id))
    }

    /** 대표 이미지 업로드 → S3 URL 반환. 프론트가 이 URL을 thumbnailUrl로 등록/수정에 사용. */
    @PostMapping("/images", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun uploadImage(
        @RequestHeader("X-User-Email") email: String,
        @RequestPart("file") file: MultipartFile,
    ): ApiResponse<String> {
        return ApiResponse.ok(projectImageService.upload(file))
    }
}
