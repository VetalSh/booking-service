package com.epam.booking_service.db;

import com.epam.booking_service.domain.BookingStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<BookingEntity, Long> {

    @Modifying
    @Query("""
            update BookingEntity r
             set r.status = :status
              where r.id = :id
             """)
    void setStatus(@Param("id") Long id, @Param("status") BookingStatus reservationStatus);

    @Query("""
            select r.id from BookingEntity r
             where r.roomId = :roomId
               and r.status = :status
               and r.startDate < :endDate
               and r.endDate > :startDate
             """)
    List<Long> findConflictBookingIds(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("status") BookingStatus status
    );

    @Query("""
            select r from BookingEntity r
             where (:roomId IS NULL OR r.roomId = :roomId)
               and (:userId IS NULL OR r.userId = :userId)
             """)
    List<BookingEntity> searchAllByFilter(
            Long roomId,
            Long userId,
            Pageable pageable
    );
}
