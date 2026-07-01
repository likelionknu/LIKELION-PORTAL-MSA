package com.likelionknu.portal.notice.data.dto.response

import com.likelionknu.portal.notice.data.entity.Notice
import com.likelionknu.portal.notice.data.enums.NoticeSource
import java.time.LocalDateTime

/** 공지 목록 카드용 요약 응답 (본문 contentMd 제외) */
data class NoticeSummaryResponse(
    val id: Long,
    val source: NoticeSource,
    val title: String,
    val externalUrl: String?,
    val isPinned: Boolean,
    val views: Int,
    val authorName: String,
    val authorEmail: String,
    val publishedAt: LocalDateTime,
) {
    companion object {
        fun from(notice: Notice, authorName: String): NoticeSummaryResponse = NoticeSummaryResponse(
            id = notice.id,
            source = notice.source,
            title = notice.title,
            externalUrl = notice.externalUrl,
            isPinned = notice.isPinned,
            views = notice.views,
            authorName = authorName,
            authorEmail = notice.author.authEmail,
            publishedAt = notice.publishedAt,
        )
    }
}
