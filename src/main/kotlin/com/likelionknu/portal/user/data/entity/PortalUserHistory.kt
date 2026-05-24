package com.likelionknu.portal.user.data.entity

import com.likelionknu.portal.user.data.enums.Part
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(
    name = "portal_user_history",
    indexes = [
        Index(name = "idx_user_history_user", columnList = "user_id"),
        Index(name = "uk_user_history_gen", columnList = "user_id, generation", unique = true),
    ]
)
class PortalUserHistory(

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: PortalUser,

    @Column(nullable = false)
    val generation: Int,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val part: Part,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

) {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0
}
