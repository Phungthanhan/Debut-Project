package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.coaching_group.enums.DayOfWeekEnum;

@Entity
@Table(name = "booking_time_slots")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingTimeSlot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_id", nullable = false)
    private Long bookingId;

    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week")
    private DayOfWeekEnum dayOfWeek;

    @Column(name = "time_slot", length = 50)
    private String timeSlot;
}
