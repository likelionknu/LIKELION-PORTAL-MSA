package com.likelionknu.portal.setting.data.repository

import com.likelionknu.portal.setting.data.entity.UserSetting
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional

interface UserSettingRepository : JpaRepository<UserSetting, Long> {
    fun findByUserId(userId: Long): Optional<UserSetting>
}
