package com.likelionknu.portal.document.data.dto.response

import com.likelionknu.portal.document.data.entity.Document
import com.likelionknu.portal.document.data.enums.DocumentCategory
import java.time.LocalDateTime

/** 문서 목록 카드용 요약 응답 (본문 bodyMd 제외) */
data class DocumentSummaryResponse(
    val id: Long,
    val title: String,
    val category: DocumentCategory,
    val summary: String?,
    val pinned: Boolean,
    val authorName: String,
    val authorEmail: String,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
) {
    companion object {
        fun from(document: Document, authorName: String): DocumentSummaryResponse = DocumentSummaryResponse(
            id = document.id,
            title = document.title,
            category = document.category,
            summary = document.summary,
            pinned = document.pinned,
            authorName = authorName,
            authorEmail = document.author.authEmail,
            createdAt = document.createdAt,
            updatedAt = document.updatedAt,
        )
    }
}
