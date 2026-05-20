package com.likelionknu.portal.document.data.repository

import com.likelionknu.portal.document.data.entity.DocumentRevision
import org.springframework.data.jpa.repository.JpaRepository

interface DocumentRevisionRepository : JpaRepository<DocumentRevision, Long> {
    fun findAllByDocumentIdOrderByVersionDesc(documentId: Long): List<DocumentRevision>
    fun findTopByDocumentIdOrderByVersionDesc(documentId: Long): DocumentRevision?
}
