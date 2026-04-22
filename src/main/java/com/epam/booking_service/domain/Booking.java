package com.epam.booking_service.domain;

import java.time.LocalDate;

public record Booking(
        Long id,
        Long userId,
        Long roomId,
        LocalDate startDate,
        LocalDate endDate,
        BookingStatus status
) {
}
