package com.likelionknu.portal.user.service

import com.likelionknu.portal.client.AuthFeignClient
import com.likelionknu.portal.common.exception.UserNotFoundException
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
        portalUserRepository.findByAuthEmail(email)
            .orElseThrow { UserNotFoundException() }

        val authUser = authFeignClient.getUserDetail(email).data

        return UserInfoResponseDto(
            userRole = authUser?.userRole,
            name = authUser?.name,
            email = authUser?.email,
            depart = authUser?.depart,
            grade = authUser?.grade,
            phone = authUser?.phone,
            academicStatus = authUser?.academicStatus,
        )
    }
}
