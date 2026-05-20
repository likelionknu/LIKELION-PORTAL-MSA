package com.likelionknu.portal.notice.data.entity

import com.likelionknu.portal.common.entity.BaseEntity
import com.likelionknu.portal.notice.data.enums.NoticeSource
import com.likelionknu.portal.user.data.entity.PortalUser
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(
    name = "notice",
    indexes = [
        Index(name = "uk_notice_external", columnList = "source, external_source_id", unique = true),
        Index(name = "idx_notice_list", columnList = "source, is_pinned, published_at"),
    ]
)
class Notice(

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val source: NoticeSource,

    @Column(length = 255, nullable = false)
    var title: String,

    @Column(columnDefinition = "TEXT")
    var contentMd: String? = null,

    @Column(length = 500)
    var externalUrl: String? = null,

    var externalSourceId: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    val author: PortalUser,

    @Column(length = 255)
    var authorNameSnapshot: String? = null,

    @Column(nullable = false)
    var isPinned: Boolean = false,

    @Column(nullable = false)
    var views: Int = 0,

    @Column(nullable = false)
    var publishedAt: LocalDateTime = LocalDateTime.now(),

) : BaseEntity() {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0
}
