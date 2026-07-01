package com.likelionknu.portal.notice.service

import com.likelionknu.portal.common.auth.AdminAuthorizer
import com.likelionknu.portal.common.auth.AuthorNameResolver
import com.likelionknu.portal.common.exception.NoticeNotFoundException
import com.likelionknu.portal.common.exception.UserNotFoundException
import com.likelionknu.portal.notice.data.dto.request.NoticeCreateRequest
import com.likelionknu.portal.notice.data.dto.request.NoticeUpdateRequest
import com.likelionknu.portal.notice.data.dto.response.NoticeResponse
import com.likelionknu.portal.notice.data.dto.response.NoticeSummaryResponse
import com.likelionknu.portal.notice.data.entity.Notice
import com.likelionknu.portal.notice.data.entity.NoticeView
import com.likelionknu.portal.notice.data.entity.NoticeViewId
import com.likelionknu.portal.notice.data.enums.NoticeSource
import com.likelionknu.portal.notice.data.repository.NoticeRepository
import com.likelionknu.portal.notice.data.repository.NoticeViewRepository
import com.likelionknu.portal.notification.data.enums.NotificationType
import com.likelionknu.portal.notification.service.NotificationService
import com.likelionknu.portal.user.data.repository.PortalUserRepository
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class NoticeService(
    private val noticeRepository: NoticeRepository,
    private val noticeViewRepository: NoticeViewRepository,
    private val portalUserRepository: PortalUserRepository,
    private val adminAuthorizer: AdminAuthorizer,
    private val authorNameResolver: AuthorNameResolver,
    private val notificationService: NotificationService,
) {

    @Transactional(readOnly = true)
    fun getNotices(source: NoticeSource?): List<NoticeSummaryResponse> {
        val notices = noticeRepository
            .findAllByOrderByIsPinnedDescPublishedAtDesc(Pageable.unpaged())
            .content
        val filtered = if (source != null) notices.filter { it.source == source } else notices
        val nameMap = authorNameResolver.resolveAll(filtered.map { it.author.authEmail })
        return filtered.map { NoticeSummaryResponse.from(it, nameMap[it.author.authEmail] ?: it.author.authEmail) }
    }

    @Transactional
    fun getDetail(email: String, noticeId: Long): NoticeResponse {
        val notice = noticeRepository.findById(noticeId)
            .orElseThrow { NoticeNotFoundException() }
        val user = portalUserRepository.findByAuthEmail(email)
            .orElseThrow { UserNotFoundException() }

        // 같은 유저의 재조회는 조회수 반영하지 않음.
        if (!noticeViewRepository.existsByIdNoticeIdAndIdUserId(noticeId, user.id)) {
            noticeViewRepository.save(NoticeView(NoticeViewId(noticeId, user.id), notice, user))
            notice.views += 1
        }
        return NoticeResponse.from(notice, authorNameResolver.resolve(notice.author.authEmail))
    }

    @Transactional
    fun create(email: String, request: NoticeCreateRequest): NoticeResponse {
        adminAuthorizer.requireAdmin(email)
        val author = portalUserRepository.findByAuthEmail(email)
            .orElseThrow { UserNotFoundException() }

        val notice = noticeRepository.save(
            Notice(
                source = NoticeSource.PORTAL,
                title = request.title,
                contentMd = request.contentMd,
                author = author,
                isPinned = request.isPinned,
            )
        )

        // 새 공지를 전체 유저에게 알림으로 발송.(작성자 제외)
        notificationService.fanOut(
            type = NotificationType.NOTICE,
            title = "새 공지가 올라왔어요",
            body = notice.title,
            actionLabel = "보러가기",
            actionHref = "/notices/${notice.id}",
            excludeUserId = author.id,
        )
        return NoticeResponse.from(notice, authorNameResolver.resolve(author.authEmail))
    }

    @Transactional
    fun update(email: String, noticeId: Long, request: NoticeUpdateRequest): NoticeResponse {
        adminAuthorizer.requireAdmin(email)
        val notice = findPortalNotice(noticeId)

        notice.title = request.title
        notice.contentMd = request.contentMd
        return NoticeResponse.from(notice, authorNameResolver.resolve(notice.author.authEmail))
    }

    @Transactional
    fun delete(email: String, noticeId: Long) {
        adminAuthorizer.requireAdmin(email)
        val notice = findPortalNotice(noticeId)
        // FK 제약: 조회 기록(notice_view)을 먼저 정리한 뒤 공지를 삭제한다.
        noticeViewRepository.deleteAllByIdNoticeId(noticeId)
        noticeRepository.delete(notice)
    }

    @Transactional
    fun togglePin(email: String, noticeId: Long): NoticeResponse {
        adminAuthorizer.requireAdmin(email)
        val notice = findPortalNotice(noticeId)

        notice.isPinned = !notice.isPinned
        return NoticeResponse.from(notice, authorNameResolver.resolve(notice.author.authEmail))
    }

    private fun findPortalNotice(noticeId: Long): Notice {
        val notice = noticeRepository.findById(noticeId)
            .orElseThrow { NoticeNotFoundException() }
        if (notice.source != NoticeSource.PORTAL) {
            throw NoticeNotFoundException()
        }
        return notice
    }
}
