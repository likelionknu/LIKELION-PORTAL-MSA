package com.likelionknu.portal.common.exception

sealed class PortalException(message: String) : RuntimeException(message)

class UserNotFoundException : PortalException("사용자를 찾을 수 없습니다.")

class NoticeNotFoundException : PortalException("공지사항을 찾을 수 없습니다.")

class DocumentNotFoundException : PortalException("문서를 찾을 수 없습니다.")

class ScheduleNotFoundException : PortalException("일정을 찾을 수 없습니다.")

class ProjectNotFoundException : PortalException("프로젝트를 찾을 수 없습니다.")

class NotificationNotFoundException : PortalException("알림을 찾을 수 없습니다.")

class ForbiddenException(message: String = "권한이 없습니다.") : PortalException(message)

class BadRequestException(message: String) : PortalException(message)
