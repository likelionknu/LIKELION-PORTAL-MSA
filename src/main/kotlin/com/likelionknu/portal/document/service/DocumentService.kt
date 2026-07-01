package com.likelionknu.portal.document.service

import com.likelionknu.portal.common.auth.AdminAuthorizer
import com.likelionknu.portal.common.auth.AuthorNameResolver
import com.likelionknu.portal.common.exception.DocumentNotFoundException
import com.likelionknu.portal.common.exception.UserNotFoundException
import com.likelionknu.portal.document.data.dto.request.DocumentCreateRequest
import com.likelionknu.portal.document.data.dto.request.DocumentUpdateRequest
import com.likelionknu.portal.document.data.dto.response.DocumentResponse
import com.likelionknu.portal.document.data.dto.response.DocumentSummaryResponse
import com.likelionknu.portal.document.data.entity.Document
import com.likelionknu.portal.document.data.enums.DocumentCategory
import com.likelionknu.portal.document.data.repository.DocumentRepository
import com.likelionknu.portal.notification.data.enums.NotificationType
import com.likelionknu.portal.notification.service.NotificationService
import com.likelionknu.portal.user.data.repository.PortalUserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class DocumentService(
    private val documentRepository: DocumentRepository,
    private val portalUserRepository: PortalUserRepository,
    private val adminAuthorizer: AdminAuthorizer,
    private val authorNameResolver: AuthorNameResolver,
    private val notificationService: NotificationService,
) {

    @Transactional
    fun create(email: String, request: DocumentCreateRequest): DocumentResponse {
        adminAuthorizer.requireAdmin(email)
        val author = portalUserRepository.findByAuthEmail(email)
            .orElseThrow { UserNotFoundException() }

        val document = Document(
            title = request.title,
            category = request.category,
            summary = request.summary,
            bodyMd = request.bodyMd,
            pinned = request.pinned,
            author = author,
        )
        val saved = documentRepository.save(document)

        // 문서 알림은 마이페이지 알림 설정에 없어 발송 제외 (공지/프로젝트만 발송)
        // notificationService.fanOut(
        //     type = NotificationType.SYSTEM,
        //     title = "새 문서가 등록되었어요",
        //     body = saved.title,
        //     actionLabel = "보러가기",
        //     actionHref = "/documents/${saved.id}",
        //     excludeUserId = null,
        // )
        return DocumentResponse.from(saved, authorNameResolver.resolve(saved.author.authEmail))
    }

    @Transactional
    fun update(email: String, documentId: Long, request: DocumentUpdateRequest): DocumentResponse {
        adminAuthorizer.requireAdmin(email)
        val document = findActiveDocument(documentId)

        document.title = request.title
        document.category = request.category
        document.summary = request.summary
        document.bodyMd = request.bodyMd
        document.pinned = request.pinned
        return DocumentResponse.from(document, authorNameResolver.resolve(document.author.authEmail))
    }

    @Transactional
    fun delete(email: String, documentId: Long) {
        adminAuthorizer.requireAdmin(email)
        val document = findActiveDocument(documentId)

        document.deletedAt = LocalDateTime.now()
    }

    @Transactional
    fun togglePin(email: String, documentId: Long): DocumentResponse {
        adminAuthorizer.requireAdmin(email)
        val document = findActiveDocument(documentId)

        document.pinned = !document.pinned
        return DocumentResponse.from(document, authorNameResolver.resolve(document.author.authEmail))
    }

    @Transactional(readOnly = true)
    fun getDocuments(category: DocumentCategory?): List<DocumentSummaryResponse> {
        val documents = if (category != null) {
            documentRepository.findAllByDeletedAtIsNullAndCategoryOrderByCreatedAtDesc(category)
        } else {
            documentRepository.findAllByDeletedAtIsNullOrderByPinnedDescCreatedAtDesc()
        }
        val nameMap = authorNameResolver.resolveAll(documents.map { it.author.authEmail })
        return documents.map { DocumentSummaryResponse.from(it, nameMap[it.author.authEmail] ?: it.author.authEmail) }
    }

    @Transactional(readOnly = true)
    fun getDetail(documentId: Long): DocumentResponse {
        val document = findActiveDocument(documentId)
        return DocumentResponse.from(document, authorNameResolver.resolve(document.author.authEmail))
    }

    private fun findActiveDocument(documentId: Long): Document {
        val document = documentRepository.findById(documentId)
            .orElseThrow { DocumentNotFoundException() }
        // 이미 소프트 삭제된 문서는 없는 것으로 취급한다.
        if (document.deletedAt != null) {
            throw DocumentNotFoundException()
        }
        return document
    }
}
