package com.likelionknu.portal.schedule.data.repository

import com.likelionknu.portal.schedule.data.entity.Schedule
import com.likelionknu.portal.schedule.data.enums.ScheduleCategory
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime

interface ScheduleRepository : JpaRepository<Schedule, Long> {

    @Query("SELECT s FROM Schedule s WHERE s.startAt <= :end AND (s.endAt IS NULL OR s.endAt >= :start)")
    fun findAllInRange(
        @Param("start") start: LocalDateTime,
        @Param("end") end: LocalDateTime,
    ): List<Schedule>

    fun findAllByCategoryOrderByStartAtAsc(category: ScheduleCategory): List<Schedule>
}
