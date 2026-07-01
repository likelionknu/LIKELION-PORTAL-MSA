package com.likelionknu.portal.document.data.dto.response

import com.likelionknu.portal.document.data.entity.Document
import com.likelionknu.portal.document.data.enums.DocumentCategory
import java.time.LocalDateTime

data class DocumentResponse(
    val id: Long,
    val title: String,
    val category: DocumentCategory,
    val summary: String?,
    val bodyMd: String,
    val pinned: Boolean,
    val authorName: String,
    val authorEmail: String,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
) {
    companion object {
        fun from(document: Document, authorName: String): DocumentResponse = DocumentResponse(
            id = document.id,
            title = document.title,
            category = document.category,
            summary = document.summary,
            bodyMd = document.bodyMd,
            pinned = document.pinned,
            authorName = authorName,
            authorEmail = document.author.authEmail,
            createdAt = document.createdAt,
            updatedAt = document.updatedAt,
        )
    }
}
