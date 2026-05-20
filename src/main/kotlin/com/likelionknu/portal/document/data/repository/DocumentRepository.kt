package com.likelionknu.portal.document.data.repository

import com.likelionknu.portal.document.data.entity.Document
import com.likelionknu.portal.document.data.enums.DocumentCategory
import org.springframework.data.jpa.repository.JpaRepository

interface DocumentRepository : JpaRepository<Document, Long> {
    fun findAllByDeletedAtIsNullOrderByPinnedDescCreatedAtDesc(): List<Document>
    fun findAllByDeletedAtIsNullAndCategoryOrderByCreatedAtDesc(category: DocumentCategory): List<Document>
}
