package com.likelionknu.portal.user.service

import com.likelionknu.portal.client.AuthFeignClient
import com.likelionknu.portal.common.exception.UserNotFoundException
import com.likelionknu.portal.user.data.dto.response.LionHistoryItem
import com.likelionknu.portal.user.data.dto.response.UserInfoResponseDto
import com.likelionknu.portal.user.data.repository.PortalUserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserService(
    private val portalUserRepository: PortalUserRepository,
    private val authFeignClient: AuthFeignClient,
) {

    @Transactional(readOnly = true)
    fun getMyInfo(email: String): UserInfoResponseDto {
        val portalUser = portalUserRepository.findByAuthEmail(email)
            .orElseThrow { UserNotFoundException() }

        val authUser = authFeignClient.getUserDetail(email).data

        return UserInfoResponseDto(
            // auth 기본 정보
            name = authUser?.name,
            email = authUser?.email,
            profileUrl = authUser?.profileUrl,
            userRole = authUser?.userRole,
            // auth 추가 정보
            studentId = authUser?.studentId,
            depart = authUser?.depart,
            grade = authUser?.grade,
            phone = authUser?.phone,
            academicStatus = authUser?.academicStatus,
            // auth 기수/파트/활동 이력
            currentCourse = authUser?.currentCourse,
            currentPart = authUser?.currentPart,
            lionHistory = authUser?.lionHistory?.map { LionHistoryItem(it.course, it.part) } ?: emptyList(),
            // portal 고유 정보
            bio = portalUser.bio,
            githubId = portalUser.githubId,
            velogId = portalUser.velogId,
            tistoryId = portalUser.tistoryId,
        )
    }
}
