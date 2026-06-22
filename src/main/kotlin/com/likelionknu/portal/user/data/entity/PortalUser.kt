package com.likelionknu.portal.user.data.entity

import com.likelionknu.portal.common.entity.BaseEntity
import jakarta.persistence.*

@Entity
@Table(name = "portal_user")
class PortalUser(

    @Column(unique = true, nullable = false)
    val authEmail: String,

    @Column(columnDefinition = "TEXT")
    var bio: String? = null,

    @Column(length = 64)
    var tistoryId: String? = null,

    @Column(length = 64)
    var velogId: String? = null,

    @Column(length = 64)
    var githubId: String? = null,

) : BaseEntity() {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0
}
