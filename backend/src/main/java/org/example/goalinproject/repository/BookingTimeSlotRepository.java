package org.example.goalinproject.repository;

import org.example.goalinproject.entity.BookingTimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingTimeSlotRepository extends JpaRepository<BookingTimeSlot, Long> {
    List<BookingTimeSlot> findByBookingIdIn(List<Long> bookingIds);
    List<BookingTimeSlot> findByBookingId(Long bookingId);

}
