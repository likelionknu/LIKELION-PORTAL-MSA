package com.likelionknu.portal.document.data.entity

import com.likelionknu.portal.common.entity.BaseEntity
import com.likelionknu.portal.document.data.enums.DocumentCategory
import com.likelionknu.portal.user.data.entity.PortalUser
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "document")
class Document(

    @Column(length = 255, nullable = false)
    var title: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var category: DocumentCategory,

    @Column(columnDefinition = "TEXT")
    var summary: String? = null,

    @Column(columnDefinition = "TEXT", nullable = false)
    var bodyMd: String,

    @Column(nullable = false)
    var pinned: Boolean = false,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    val author: PortalUser,

    @Column(length = 255)
    var authorNameSnapshot: String? = null,

    var deletedAt: LocalDateTime? = null,

) : BaseEntity() {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0
}
