package com.likelionknu.portal.notice.service

import com.likelionknu.portal.common.auth.AdminAuthorizer
import com.likelionknu.portal.common.exception.NoticeNotFoundException
import com.likelionknu.portal.common.exception.UserNotFoundException
import com.likelionknu.portal.notice.data.dto.request.NoticeCreateRequest
import com.likelionknu.portal.notice.data.dto.request.NoticeUpdateRequest
import com.likelionknu.portal.notice.data.dto.response.NoticeResponse
import com.likelionknu.portal.notice.data.entity.Notice
import com.likelionknu.portal.notice.data.enums.NoticeSource
import com.likelionknu.portal.notice.data.repository.NoticeRepository
import com.likelionknu.portal.user.data.repository.PortalUserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class NoticeService(
    private val noticeRepository: NoticeRepository,
    private val portalUserRepository: PortalUserRepository,
    private val adminAuthorizer: AdminAuthorizer,
) {

    @Transactional
    fun create(email: String, request: NoticeCreateRequest): NoticeResponse {
        adminAuthorizer.requireAdmin(email)
        val author = portalUserRepository.findByAuthEmail(email)
            .orElseThrow { UserNotFoundException() }

        val notice = Notice(
            source = NoticeSource.PORTAL,
            title = request.title,
            contentMd = request.contentMd,
            author = author,
            isPinned = request.isPinned,
        )
        return NoticeResponse.from(noticeRepository.save(notice))
    }

    @Transactional
    fun update(email: String, noticeId: Long, request: NoticeUpdateRequest): NoticeResponse {
        adminAuthorizer.requireAdmin(email)
        val notice = findPortalNotice(noticeId)

        notice.title = request.title
        notice.contentMd = request.contentMd
        return NoticeResponse.from(notice)
    }

    @Transactional
    fun delete(email: String, noticeId: Long) {
        adminAuthorizer.requireAdmin(email)
        val notice = findPortalNotice(noticeId)
        noticeRepository.delete(notice)
    }

    @Transactional
    fun togglePin(email: String, noticeId: Long): NoticeResponse {
        adminAuthorizer.requireAdmin(email)
        val notice = findPortalNotice(noticeId)

        notice.isPinned = !notice.isPinned
        return NoticeResponse.from(notice)
    }

    private fun findPortalNotice(noticeId: Long): Notice {
        val notice = noticeRepository.findById(noticeId)
            .orElseThrow { NoticeNotFoundException() }
        // 외부 연동(ECAMPUS) 공지는 portal에서 수정/삭제 대상이 아니다.
        if (notice.source != NoticeSource.PORTAL) {
            throw NoticeNotFoundException()
        }
        return notice
    }
}
