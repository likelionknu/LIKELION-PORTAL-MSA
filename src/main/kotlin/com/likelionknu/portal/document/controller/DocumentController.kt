package com.likelionknu.portal.document.controller

import com.likelionknu.portal.common.response.ApiResponse
import com.likelionknu.portal.document.data.dto.request.DocumentCreateRequest
import com.likelionknu.portal.document.data.dto.request.DocumentUpdateRequest
import com.likelionknu.portal.document.data.dto.response.DocumentResponse
import com.likelionknu.portal.document.data.dto.response.DocumentSummaryResponse
import com.likelionknu.portal.document.data.enums.DocumentCategory
import com.likelionknu.portal.document.service.DocumentService
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/documents")
class DocumentController(
    private val documentService: DocumentService,
) {

    @GetMapping
    fun getDocuments(
        @RequestParam(required = false) category: DocumentCategory?,
    ): ApiResponse<List<DocumentSummaryResponse>> {
        return ApiResponse.ok(documentService.getDocuments(category))
    }

    @GetMapping("/{id}")
    fun getDetail(
        @PathVariable id: Long,
    ): ApiResponse<DocumentResponse> {
        return ApiResponse.ok(documentService.getDetail(id))
    }

    @PostMapping
    fun create(
        @RequestHeader("X-User-Email") email: String,
        @Valid @RequestBody request: DocumentCreateRequest,
    ): ApiResponse<DocumentResponse> {
        return ApiResponse.ok(documentService.create(email, request))
    }

    @PutMapping("/{id}")
    fun update(
        @RequestHeader("X-User-Email") email: String,
        @PathVariable id: Long,
        @Valid @RequestBody request: DocumentUpdateRequest,
    ): ApiResponse<DocumentResponse> {
        return ApiResponse.ok(documentService.update(email, id, request))
    }

    @DeleteMapping("/{id}")
    fun delete(
        @RequestHeader("X-User-Email") email: String,
        @PathVariable id: Long,
    ): ApiResponse<Unit?> {
        documentService.delete(email, id)
        return ApiResponse.ok<Unit?>(null)
    }

    @PutMapping("/{id}/pin")
    fun togglePin(
        @RequestHeader("X-User-Email") email: String,
        @PathVariable id: Long,
    ): ApiResponse<DocumentResponse> {
        return ApiResponse.ok(documentService.togglePin(email, id))
    }
}
