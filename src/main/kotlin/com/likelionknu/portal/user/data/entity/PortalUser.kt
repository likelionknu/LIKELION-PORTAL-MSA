package com.likelionknu.portal.user.data.entity

import com.likelionknu.portal.common.entity.BaseEntity
import com.likelionknu.portal.user.data.enums.ClubRole
import com.likelionknu.portal.user.data.enums.MemberStatus
import com.likelionknu.portal.user.data.enums.Part
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "portal_user")
class PortalUser(

    @Column(unique = true, nullable = false)
    val authEmail: String,

    @Column(length = 255)
    var nameSnapshot: String? = null,

    @Column(length = 500)
    var avatarUrl: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var part: Part = Part.RESERVE,

    var generation: Int? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var clubRole: ClubRole = ClubRole.PENDING,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var memberStatus: MemberStatus = MemberStatus.ACTIVE,

    var joinedAt: LocalDateTime? = null,

    @Column(columnDefinition = "TEXT")
    var bio: String? = null,

    @Column(length = 64)
    var tistoryId: String? = null,

    @Column(length = 64)
    var velogId: String? = null,

    @Column(length = 64)
    var githubId: String? = null,

    @Column(nullable = false)
    var ecampusAllowedSnapshot: Boolean = false,

    var lastAccessedAt: LocalDateTime? = null,

) : BaseEntity() {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0
}
