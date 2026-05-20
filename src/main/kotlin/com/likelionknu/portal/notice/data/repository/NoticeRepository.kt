package com.likelionknu.portal.notice.data.repository

import com.likelionknu.portal.notice.data.entity.Notice
import com.likelionknu.portal.notice.data.enums.NoticeSource
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional

interface NoticeRepository : JpaRepository<Notice, Long> {
    fun findBySourceAndExternalSourceId(source: NoticeSource, externalSourceId: Long): Optional<Notice>
    fun findAllByOrderByIsPinnedDescPublishedAtDesc(pageable: Pageable): Page<Notice>
}
