package com.likelionknu.portal.user.service

import com.likelionknu.portal.client.AuthFeignClient
import com.likelionknu.portal.common.exception.UserNotFoundException
import com.likelionknu.portal.user.data.dto.response.UserInfoResponseDto
import com.likelionknu.portal.user.data.repository.PortalUserHistoryRepository
import com.likelionknu.portal.user.data.repository.PortalUserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserService(
    private val portalUserRepository: PortalUserRepository,
    private val portalUserHistoryRepository: PortalUserHistoryRepository,
    private val authFeignClient: AuthFeignClient,
) {

    @Transactional(readOnly = true)
    fun getMyInfo(email: String): UserInfoResponseDto {
        val user = portalUserRepository.findByAuthEmail(email)
            .orElseThrow { UserNotFoundException() }

        val authUser = authFeignClient.getUserDetail(email).data

        val lionHistory = portalUserHistoryRepository
            .findAllByUserIdOrderByGenerationDesc(user.id)
            .map { UserInfoResponseDto.LionHistoryDto(course = it.generation, part = it.part.name) }

        return UserInfoResponseDto(
            userRole = authUser?.userRole,
            lionHistory = lionHistory,
            name = authUser?.name,
            email = authUser?.email,
            depart = authUser?.depart,
            grade = authUser?.grade,
            phone = authUser?.phone,
            academicStatus = authUser?.academicStatus,
        )
    }
}
