package com.likelionknu.portal.notice.data.dto.response

import com.likelionknu.portal.notice.data.entity.Notice
import com.likelionknu.portal.notice.data.enums.NoticeSource
import java.time.LocalDateTime

data class NoticeResponse(
    val id: Long,
    val source: NoticeSource,
    val title: String,
    val contentMd: String?,
    val externalUrl: String?,
    val isPinned: Boolean,
    val views: Int,
    val authorName: String,
    val authorEmail: String,
    val publishedAt: LocalDateTime,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
) {
    companion object {
        fun from(notice: Notice, authorName: String): NoticeResponse = NoticeResponse(
            id = notice.id,
            source = notice.source,
            title = notice.title,
            contentMd = notice.contentMd,
            externalUrl = notice.externalUrl,
            isPinned = notice.isPinned,
            views = notice.views,
            authorName = authorName,
            authorEmail = notice.author.authEmail,
            publishedAt = notice.publishedAt,
            createdAt = notice.createdAt,
            updatedAt = notice.updatedAt,
        )
    }
}
