package org.example.goalinproject.repository;

import org.example.goalinproject.entity.BookingTimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingTimeSlotRepository extends JpaRepository<BookingTimeSlot, Long> {
}
