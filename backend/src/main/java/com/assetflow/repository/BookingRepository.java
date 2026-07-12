package com.assetflow.repository;

import com.assetflow.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    // ponytail: strict < and > so back-to-back (10:00-11:00, 11:00-12:00) is allowed
    @Query("""
        SELECT COUNT(b) > 0 FROM Booking b
        WHERE b.asset.id = :assetId AND b.bookingDate = :date
          AND b.status = com.assetflow.enums.BookingStatus.CONFIRMED
          AND b.startTime < :endTime AND b.endTime > :startTime
        """)
    boolean existsOverlap(@Param("assetId") Long assetId,
                           @Param("date") LocalDate date,
                           @Param("startTime") LocalTime startTime,
                           @Param("endTime") LocalTime endTime);

    List<Booking> findByAssetIdAndBookingDate(Long assetId, LocalDate date);
    List<Booking> findByBookedById(Long employeeId);
}
