package com.likelionknu.portal.notice.data.repository

import com.likelionknu.portal.notice.data.entity.NoticeView
import com.likelionknu.portal.notice.data.entity.NoticeViewId
import org.springframework.data.jpa.repository.JpaRepository

interface NoticeViewRepository : JpaRepository<NoticeView, NoticeViewId> {
    fun existsByIdNoticeIdAndIdUserId(noticeId: Long, userId: Long): Boolean
    fun deleteAllByIdNoticeId(noticeId: Long)
}
