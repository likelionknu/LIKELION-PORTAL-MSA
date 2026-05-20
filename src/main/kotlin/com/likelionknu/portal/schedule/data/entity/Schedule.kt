package com.likelionknu.portal.schedule.data.entity

import com.likelionknu.portal.common.entity.BaseEntity
import com.likelionknu.portal.schedule.data.enums.ScheduleCategory
import com.likelionknu.portal.user.data.entity.PortalUser
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(
    name = "schedule",
    indexes = [Index(name = "idx_schedule_range", columnList = "start_at, end_at")]
)
class Schedule(

    @Column(length = 255, nullable = false)
    var title: String,

    @Column(nullable = false)
    var startAt: LocalDateTime,

    var endAt: LocalDateTime? = null,

    @Column(nullable = false)
    var isAllDay: Boolean = false,

    @Column(length = 255)
    var location: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var category: ScheduleCategory,

    @Column(columnDefinition = "TEXT")
    var description: String? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    val createdBy: PortalUser,

) : BaseEntity() {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0
}
