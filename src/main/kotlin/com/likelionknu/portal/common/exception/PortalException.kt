package com.likelionknu.portal.common.exception

sealed class PortalException(message: String) : RuntimeException(message)

class UserNotFoundException : PortalException("사용자를 찾을 수 없습니다.")
