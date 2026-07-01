package com.likelionknu.portal.setting.data.entity

import com.likelionknu.portal.setting.data.enums.Theme
import com.likelionknu.portal.user.data.entity.PortalUser
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "user_setting")
class UserSetting(

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    val user: PortalUser,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var theme: Theme = Theme.SYSTEM,

    @Column(length = 8, nullable = false)
    var language: String = "ko",

    @Column(nullable = false)
    var notifyNotice: Boolean = true,

    @Column(nullable = false)
    var notifyProject: Boolean = true,

    @Column(nullable = false)
    var notifyEmail: Boolean = false,

    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now(),
) {

    @Id
    var userId: Long = 0
}
