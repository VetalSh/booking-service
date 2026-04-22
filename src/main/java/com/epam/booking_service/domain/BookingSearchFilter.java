package com.epam.booking_service.domain;

public record BookingSearchFilter(
        Long roomId,
        Long userId,
        Integer pageSize,
        Integer pageNumber
) {
}
