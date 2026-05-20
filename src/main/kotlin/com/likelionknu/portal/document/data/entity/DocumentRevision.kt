package com.likelionknu.portal.document.data.entity

import com.likelionknu.portal.user.data.entity.PortalUser
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(
    name = "document_revision",
    indexes = [Index(name = "uk_document_revision_version", columnList = "document_id, version", unique = true)]
)
class DocumentRevision(

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false)
    val document: Document,

    @Column(nullable = false)
    val version: Int,

    @Column(columnDefinition = "TEXT", nullable = false)
    val bodyMd: String,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "edited_by", nullable = false)
    val editedBy: PortalUser,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

) {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0
}
