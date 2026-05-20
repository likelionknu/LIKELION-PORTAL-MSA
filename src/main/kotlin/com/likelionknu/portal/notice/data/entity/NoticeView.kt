package com.likelionknu.portal.notice.data.entity

import com.likelionknu.portal.user.data.entity.PortalUser
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "notice_view")
class NoticeView(

    @EmbeddedId
    val id: NoticeViewId,

    @MapsId("noticeId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "notice_id", nullable = false)
    val notice: Notice,

    @MapsId("userId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: PortalUser,

    @Column(nullable = false)
    var viewedAt: LocalDateTime = LocalDateTime.now(),
)
